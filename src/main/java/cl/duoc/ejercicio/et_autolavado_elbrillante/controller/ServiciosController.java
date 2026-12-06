package cl.duoc.ejercicio.et_autolavado_elbrillante.controller;

import cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd.PersistenciaException;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ClienteDAO;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ClienteDAOImpl;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ServicioLavadoDAO;
import cl.duoc.ejercicio.et_autolavado_elbrillante.dao.ServicioLavadoDAOImpl;
import cl.duoc.ejercicio.et_autolavado_elbrillante.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ServiciosController {

    private final ServicioLavadoDAO dao = new ServicioLavadoDAOImpl();

    @FXML
    private TextField txtBuscar;

    @FXML
    private Button btnNuevo, btnEditar, btnAvanzarEstado, btnEliminar, btnRefrescar;

    @FXML
    private Label lblMensaje;

    @FXML
    private TableView<ServicioLavado> tblServicios;

    @FXML
    private TableColumn<ServicioLavado, String> colCodigo, colTipo, colVehiculo, colCliente, colEstado, colTiempo, colPrecio;

    private final List<ServicioLavado> listaMaestra = new ArrayList<>();

    @FXML
    public void initialize() {
        // Configurar columnas con lambdas (RF2)
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoOrden()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoServicio()));
        colVehiculo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoVehiculo() + " (" + c.getValue().getNivelSuciedad() + ")"));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClienteResumen()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colTiempo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().calcularTiempoMinutos() + " min"));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPesos(c.getValue().calcularPrecioTotal())));

        // RF3: Búsqueda en tiempo real por código de orden o dato de cliente (RUT o nombre)
        txtBuscar.textProperty().addListener((obs, ant, texto) -> filtrarTabla(texto));

        // R1: Actualizar estado de botones según selección (si está Entregado, no se puede editar, avanzar ni eliminar)
        tblServicios.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> actualizarEstadoBotones(sel));

//        btnNuevo.setOnAction(e -> abrirFormularioNuevo());
//        btnEditar.setOnAction(e -> abrirFormularioEditar());
        btnAvanzarEstado.setOnAction(e -> avanzarEstadoSeleccionado());
        btnEliminar.setOnAction(e -> eliminarSeleccionado());
        btnRefrescar.setOnAction(e -> {
            txtBuscar.clear();
            cargarServicios();
            mostrarInfo("Listado actualizado desde la base de datos.");
        });

        cargarServicios();
        actualizarEstadoBotones(null);
        mostrarInfo("Seleccione una orden para editarla, avanzar su estado o eliminarla, o presione 'NUEVA ORDEN'.");
    }

    private void filtrarTabla(String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        List<ServicioLavado> filtrados = new ArrayList<>();

        for (ServicioLavado servicio : listaMaestra) {
            if (filtro.isEmpty()) {
                filtrados.add(servicio);
            } else {
                boolean coincideCodigo = servicio.getCodigoOrden().toLowerCase().contains(filtro);
                boolean coincideRut = servicio.getCliente().getRut().toLowerCase().contains(filtro);
                boolean coincideNombre = servicio.getCliente().getNombreCompleto().toLowerCase().contains(filtro);

                if (coincideCodigo || coincideRut || coincideNombre) {
                    filtrados.add(servicio);
                }
            }
        }

        tblServicios.setItems(FXCollections.observableArrayList(filtrados));
    }

    private void actualizarEstadoBotones(ServicioLavado seleccionado) {
        if (seleccionado == null) {
            btnEditar.setDisable(false);
            btnAvanzarEstado.setDisable(false);
            btnEliminar.setDisable(false);
            return;
        }
        boolean entregado = seleccionado.estaEntregado();
        btnEditar.setDisable(entregado);
        btnAvanzarEstado.setDisable(entregado);
        btnEliminar.setDisable(entregado);
        if (entregado) {
            mostrarInfo("La orden " + seleccionado.getCodigoOrden() + " está en estado 'Entregado' (último estado) y no puede editarse ni eliminarse (R1).");
        }
    }

//    private void abrirFormularioNuevo() {
//        abrirModalFormulario(null);
//    }
//
//    private void abrirFormularioEditar() {
//        ServicioLavado seleccionado = tblServicios.getSelectionModel().getSelectedItem();
//        if (seleccionado == null) {
//            mostrarError("Seleccione una orden de lavado de la tabla para editar.");
//            return;
//        }
//        if (seleccionado.estaEntregado()) {
//            mostrarError("R1: Una orden en estado 'Entregado' no puede editarse.");
//            return;
//        }
//        abrirModalFormulario(seleccionado);
//    }

//    private void abrirModalFormulario(ServicioLavado servicioAEditar) {
//        try {
//            FXMLLoader loader = new FXMLLoader(
//                    getClass().getResource("/com/example/autolavado/view/formulario-servicio-view.fxml")
//            );
//            Parent root = loader.load();
//
//            FormularioServicioController controller = loader.getController();
//            if (servicioAEditar != null) {
//                controller.cargarParaEdicion(servicioAEditar);
//            }
//
//            Scene scene = new Scene(root);
//            scene.getStylesheets().add(
//                    getClass().getResource("/com/example/autolavado/css/estilos.css").toExternalForm()
//            );
//
//            Stage modal = new Stage();
//            modal.initModality(Modality.APPLICATION_MODAL);
//            modal.setTitle(servicioAEditar == null
//                    ? "Autolavado El Brillante — Nueva Orden"
//                    : "Autolavado El Brillante — Editar Orden " + servicioAEditar.getCodigoOrden());
//            modal.setScene(scene);
//            modal.showAndWait();
//
//            if (controller.isGuardado()) {
//                cargarServicios();
//                if (servicioAEditar == null) {
//                    mostrarExito("Nueva orden de lavado registrada correctamente.");
//                } else {
//                    mostrarExito("Orden " + servicioAEditar.getCodigoOrden() + " actualizada correctamente.");
//                }
//            }
//        } catch (IOException e) {
//            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
//        }
//    }

    /**
     * R1: Avanza directamente al siguiente estado en el orden definido:
     * En espera -> Lavando -> Secando -> Entregado.
     */
    private void avanzarEstadoSeleccionado() {
        ServicioLavado seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione una orden de la tabla para avanzar su estado.");
            return;
        }
        if (seleccionado.estaEntregado()) {
            mostrarError("R1: La orden ya se encuentra en el último estado ('Entregado').");
            return;
        }

        int idxActual = ServicioLavado.ESTADOS_ORDENADOS.indexOf(seleccionado.getEstado());
        String siguienteEstado = ServicioLavado.ESTADOS_ORDENADOS.get(idxActual + 1);

        try {
            seleccionado.setEstado(siguienteEstado);
            dao.actualizar(seleccionado);
            cargarServicios();
            mostrarExito("Orden " + seleccionado.getCodigoOrden() + " avanzó al estado: " + siguienteEstado + ".");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarSeleccionado() {
        ServicioLavado seleccionado = tblServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione una orden de lavado de la tabla para eliminar.");
            return;
        }
        if (seleccionado.estaEntregado()) {
            mostrarError("R1: Una orden en estado 'Entregado' no puede eliminarse.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Desea eliminar la orden " + seleccionado.getCodigoOrden() + "?");
        confirmacion.setContentText("Cliente: " + seleccionado.getClienteResumen()
                + "\nServicio: " + seleccionado.getTipoServicio());

        confirmacion.showAndWait();
        if (confirmacion.getResult() != ButtonType.OK) {
            return;
        }

        try {
            dao.eliminar(seleccionado.getCodigoOrden());
            cargarServicios();
            mostrarExito("Orden " + seleccionado.getCodigoOrden() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarServicios() {
        try {
            listaMaestra.clear();
            listaMaestra.addAll(dao.obtenerTodos());
            filtrarTabla(txtBuscar.getText());
        } catch (PersistenciaException e) {
            listaMaestra.clear();
            tblServicios.getItems().clear();
            mostrarError("Error al cargar órdenes: " + e.getMessage());
        }
    }

    private String formatearPesos(double valor) {
        return String.format("$%,.0f", valor);
    }

    private void mostrarExito(String mensaje) {
        aplicarEstiloMensaje(mensaje, "mensaje-exito");
    }

    private void mostrarInfo(String mensaje) {
        aplicarEstiloMensaje(mensaje, "mensaje-info");
    }

    private void mostrarError(String mensaje) {
        aplicarEstiloMensaje(mensaje, "mensaje-error");
    }

    private void aplicarEstiloMensaje(String mensaje, String claseCss) {
        lblMensaje.getStyleClass().removeAll("mensaje-exito", "mensaje-info", "mensaje-error");
        lblMensaje.getStyleClass().add(claseCss);
        lblMensaje.setText(mensaje);
    }
}
