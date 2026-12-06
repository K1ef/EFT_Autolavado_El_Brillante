package cl.duoc.ejercicio.et_autolavado_elbrillante.controller;

import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.PersistenciaException;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ClienteDAO;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ClienteDAOImpl;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ServicioLavadoDAO;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ServicioLavadoDAOImpl;
import cl.duoc.ejercicio.et_autolavado_elbrillante.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class FormularioServicioController {

    private final ServicioLavadoDAO servicioDAO = new ServicioLavadoDAOImpl();
    private final ClienteDAO clienteDAO = new ClienteDAOImpl();

    @FXML
    private Label lblTituloFormulario, lblSubtituloFormulario, lblMensajeForm;

    // Datos comunes (C1, C5, C6)
    @FXML
    private TextField txtCodigoOrden;

    @FXML
    private ComboBox<String> cmbTipoServicio, cmbTipoVehiculo, cmbNivelSuciedad, cmbEstado;

    // Entidad relacionada: Cliente (C4 / RF1)
    @FXML
    private ComboBox<Cliente> cmbClientesExistentes;

    @FXML
    private TextField txtRutCliente, txtNombreCliente, txtTelefonoCliente;

    // Datos propios Lavado Básico (RF6)
    @FXML
    private ComboBox<String> cmbTipoSecado;

    @FXML
    private Spinner<Integer> spnAromatizantes;

    // Datos propios Lavado Completo (RF6)
    @FXML
    private ComboBox<String> cmbTipoAspirado;

    @FXML
    private Spinner<Integer> spnAsientos;

    // Datos propios Lavado Full (RF6)
    @FXML
    private ComboBox<String> cmbTipoEncerado;

    @FXML
    private Spinner<Integer> spnCapasCera;

    @FXML
    private Button btnGuardar, btnCancelar;

    private ServicioLavado servicioEnEdicion;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbTipoServicio.getItems().addAll(LavadoBasico.TIPO, LavadoCompleto.TIPO, LavadoFull.TIPO);
        cmbTipoVehiculo.getItems().addAll(ServicioLavado.TIPOS_VEHICULO);
        cmbNivelSuciedad.getItems().addAll(ServicioLavado.NIVELES_SUCIEDAD);
        cmbEstado.getItems().addAll(ServicioLavado.ESTADOS_ORDENADOS);

        cmbTipoSecado.getItems().addAll(LavadoBasico.TIPOS_SECADO);
        spnAromatizantes.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 3, 1));

        cmbTipoAspirado.getItems().addAll(LavadoCompleto.TIPOS_ASPIRADO);
        spnAsientos.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 7, 5));

        cmbTipoEncerado.getItems().addAll(LavadoFull.TIPOS_ENCERADO);
        spnCapasCera.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 3, 1));

        // RF6: Al elegir el tipo, solo quedan habilitados los datos propios de ese tipo
        cmbTipoServicio.valueProperty().addListener((obs, ant, act) -> habilitarCamposPorTipo());

        // RF1: Permitir seleccionar cliente existente o ingresar datos nuevos
        cargarClientesExistentes();
        cmbClientesExistentes.valueProperty().addListener((obs, ant, seleccionado) -> {
            if (seleccionado != null) {
                txtRutCliente.setText(seleccionado.getRut());
                txtNombreCliente.setText(seleccionado.getNombreCompleto());
                txtTelefonoCliente.setText(seleccionado.getTelefono());
            }
        });

        btnGuardar.setOnAction(e -> guardar());
        btnCancelar.setOnAction(e -> cerrarVentana());

        // Por defecto en creación: estado inicia en "En espera" (C6)
        cmbEstado.setValue(ServicioLavado.ESTADO_EN_ESPERA);
        cmbEstado.setDisable(true);
        habilitarCamposPorTipo();
    }

    public boolean isGuardado() {
        return guardado;
    }

    /**
     * Configura el formulario en modo edición (RF4 y R1).
     */
    public void cargarParaEdicion(ServicioLavado servicio) {
        this.servicioEnEdicion = servicio;
        lblTituloFormulario.setText("EDITAR ORDEN DE LAVADO — " + servicio.getCodigoOrden());
        lblSubtituloFormulario.setText("Modifique los datos del servicio o avance su estado secuencialmente.");

        // C5 & RF4: El identificador único no es editable
        txtCodigoOrden.setText(servicio.getCodigoOrden());
        txtCodigoOrden.setDisable(true);

        cmbTipoServicio.setValue(servicio.getTipoServicio());
        cmbTipoServicio.setDisable(true);

        cmbTipoVehiculo.setValue(servicio.getTipoVehiculo());
        cmbNivelSuciedad.setValue(servicio.getNivelSuciedad());

        // R1: En edición solo se puede mantener el estado actual o avanzar al inmediatamente siguiente
        cmbEstado.setDisable(false);
        cmbEstado.getItems().clear();
        String estadoActual = servicio.getEstado();
        int idx = ServicioLavado.ESTADOS_ORDENADOS.indexOf(estadoActual);
        cmbEstado.getItems().add(estadoActual);
        if (idx >= 0 && idx + 1 < ServicioLavado.ESTADOS_ORDENADOS.size()) {
            cmbEstado.getItems().add(ServicioLavado.ESTADOS_ORDENADOS.get(idx + 1));
        }
        cmbEstado.setValue(estadoActual);

        Cliente c = servicio.getCliente();
        txtRutCliente.setText(c.getRut());
        txtNombreCliente.setText(c.getNombreCompleto());
        txtTelefonoCliente.setText(c.getTelefono());

        if (servicio instanceof LavadoBasico b) {
            cmbTipoSecado.setValue(b.getTipoSecado());
            spnAromatizantes.getValueFactory().setValue(b.getCantidadAromatizantes());
        } else if (servicio instanceof LavadoCompleto comp) {
            cmbTipoAspirado.setValue(comp.getTipoAspirado());
            spnAsientos.getValueFactory().setValue(comp.getCantidadAsientos());
        } else if (servicio instanceof LavadoFull full) {
            cmbTipoEncerado.setValue(full.getTipoEncerado());
            spnCapasCera.getValueFactory().setValue(full.getCapasCera());
        }
        habilitarCamposPorTipo();
    }

    private void cargarClientesExistentes() {
        try {
            List<Cliente> clientes = clienteDAO.obtenerTodos();
            cmbClientesExistentes.getItems().setAll(clientes);
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los clientes: " + e.getMessage());
        }
    }

    private void habilitarCamposPorTipo() {
        String tipo = cmbTipoServicio.getValue();
        boolean esBasico = LavadoBasico.TIPO.equals(tipo);
        boolean esCompleto = LavadoCompleto.TIPO.equals(tipo);
        boolean esFull = LavadoFull.TIPO.equals(tipo);

        cmbTipoSecado.setDisable(!esBasico);
        spnAromatizantes.setDisable(!esBasico);

        cmbTipoAspirado.setDisable(!esCompleto);
        spnAsientos.setDisable(!esCompleto);

        cmbTipoEncerado.setDisable(!esFull);
        spnCapasCera.setDisable(!esFull);
    }

    private void guardar() {
        try {
            String tipo = cmbTipoServicio.getValue();
            if (tipo == null) {
                throw new IllegalArgumentException("Seleccione el tipo de servicio de lavado.");
            }

            String codigo = txtCodigoOrden.getText();
            String tipoVehiculo = cmbTipoVehiculo.getValue();
            String nivelSuciedad = cmbNivelSuciedad.getValue();
            String estado = cmbEstado.getValue();

            // Validar R1 en edición
            if (servicioEnEdicion != null) {
                if (servicioEnEdicion.estaEntregado()) {
                    throw new IllegalArgumentException("R1: Un servicio en estado 'Entregado' no puede modificarse.");
                }
                if (!ServicioLavado.esTransicionEstadoValida(servicioEnEdicion.getEstado(), estado)) {
                    throw new IllegalArgumentException("R1: El estado solo puede avanzar al siguiente paso en el orden definido.");
                }
            } else {
                // C6: Siempre se registra en el primer estado ("En espera")
                estado = ServicioLavado.ESTADO_EN_ESPERA;
            }

            // Construir y validar cliente (C4 / RF1)
            Cliente cliente = new Cliente(
                    txtRutCliente.getText(),
                    txtNombreCliente.getText(),
                    txtTelefonoCliente.getText()
            );

            ServicioLavado servicio;
            if (LavadoBasico.TIPO.equals(tipo)) {
                servicio = new LavadoBasico(
                        codigo, tipoVehiculo, nivelSuciedad, estado, cliente,
                        cmbTipoSecado.getValue(), spnAromatizantes.getValue()
                );
            } else if (LavadoCompleto.TIPO.equals(tipo)) {
                servicio = new LavadoCompleto(
                        codigo, tipoVehiculo, nivelSuciedad, estado, cliente,
                        cmbTipoAspirado.getValue(), spnAsientos.getValue()
                );
            } else {
                servicio = new LavadoFull(
                        codigo, tipoVehiculo, nivelSuciedad, estado, cliente,
                        cmbTipoEncerado.getValue(), spnCapasCera.getValue()
                );
            }

            // Verificar unicidad de código al crear (C5)
            if (servicioEnEdicion == null && servicioDAO.existeCodigo(servicio.getCodigoOrden())) {
                throw new IllegalArgumentException("El código de orden " + servicio.getCodigoOrden() + " ya existe. Ingrese otro código único.");
            }

            // Persistir cliente y servicio en BBDD (RF8)
            clienteDAO.guardarOActualizar(cliente);
            if (servicioEnEdicion == null) {
                servicioDAO.insertar(servicio);
            } else {
                servicioDAO.actualizar(servicio);
            }

            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        lblMensajeForm.getStyleClass().removeAll("mensaje-info", "mensaje-exito");
        if (!lblMensajeForm.getStyleClass().contains("mensaje-error")) {
            lblMensajeForm.getStyleClass().add("mensaje-error");
        }
        lblMensajeForm.setText(mensaje);
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

}
