package cl.duoc.ejercicio.et_autolavado_elbrillante.model;

import java.util.List;

public abstract class ServicioLavado implements TiempoServicio {
    public static final List<String> TIPOS_VEHICULO = List.of("Auto", "SUV", "Camioneta");
    public static final List<String> NIVELES_SUCIEDAD = List.of("Normal", "Sucio", "Muy sucio");

    public static final String ESTADO_EN_ESPERA = "En espera";
    public static final String ESTADO_LAVANDO = "Lavando";
    public static final String ESTADO_SECANDO = "Secando";
    public static final String ESTADO_ENTREGADO = "Entregado";
    public static final List<String> ESTADOS_ORDENADOS = List.of(
            ESTADO_EN_ESPERA, ESTADO_LAVANDO, ESTADO_SECANDO, ESTADO_ENTREGADO
    );

    private String codigoOrden;
    private String tipoVehiculo;
    private String nivelSuciedad;
    private String estado;
    private Cliente cliente;

    protected ServicioLavado(String codigoOrden, String tipoVehiculo, String nivelSuciedad, String estado, Cliente cliente) {
        setCodigoOrden(codigoOrden);
        setTipoVehiculo(tipoVehiculo);
        setNivelSuciedad(nivelSuciedad);
        setEstado(estado);
        setCliente(cliente);
    }

    public String getCodigoOrden() {
        return codigoOrden;
    }

    private void setCodigoOrden(String codigoOrden) {
        if (codigoOrden == null || codigoOrden.isBlank()) {
            throw new IllegalArgumentException("El código de orden no puede estar vacío.");
        }

        String limpio = codigoOrden.trim().toUpperCase();

        // 1. Validar largo exacto (3 letras + 1 guion + 4 números = 8 caracteres)
        if (limpio.length() != 8) {
            throw new IllegalArgumentException("El código de orden debe tener 8 caracteres (ej: LAV-0001).");
        }

        // 2. Validar que comience con "LAV-"
        if (!limpio.startsWith("LAV-")) {
            throw new IllegalArgumentException("El código de orden debe comenzar con 'LAV-' (ej: LAV-0001).");
        }

        // 3. Quitar "LAV-" y verificar que lo restante sean 4 números
        String soloNumeros = limpio.replace("LAV-", "");
        if (soloNumeros.length() != 4 || soloNumeros.contains("+") || soloNumeros.contains("-")) {
            throw new IllegalArgumentException("Los últimos 4 caracteres del código deben ser números (ej: LAV-0001).");
        }

        try {
            Integer.parseInt(soloNumeros);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los últimos 4 caracteres del código deben ser números (ej: LAV-0001).");
        }


        this.codigoOrden = limpio;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(String tipoVehiculo) {
        if (tipoVehiculo == null || !TIPOS_VEHICULO.contains(tipoVehiculo)) {
            throw new IllegalArgumentException("Seleccione un tipo de vehículo válido (Auto, SUV o Camioneta).");
        }
        this.tipoVehiculo = tipoVehiculo;
    }

    public String getNivelSuciedad() {
        return nivelSuciedad;
    }

    public void setNivelSuciedad(String nivelSuciedad) {
        if (nivelSuciedad == null || !NIVELES_SUCIEDAD.contains(nivelSuciedad)) {
            throw new IllegalArgumentException("Seleccione un nivel de suciedad válido (Normal, Sucio o Muy sucio).");
        }
        this.nivelSuciedad = nivelSuciedad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || !ESTADOS_ORDENADOS.contains(estado)) {
            throw new IllegalArgumentException("Seleccione un estado válido (En espera, Lavando, Secando o Entregado).");
        }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Debe asociar un cliente válido al servicio.");
        }
        this.cliente = cliente;
    }

    /**
     * R1: Verifica si el cambio desde un estado actual hacia un nuevo estado es válido.
     * Solo se permite mantener el mismo estado o avanzar exactamente al siguiente en el orden definido.
     */
    public static boolean esTransicionEstadoValida(String estadoActual, String nuevoEstado) {
        if (ESTADO_ENTREGADO.equals(estadoActual)) {
            return false;
        }
        int idxActual = ESTADOS_ORDENADOS.indexOf(estadoActual);
        int idxNuevo = ESTADOS_ORDENADOS.indexOf(nuevoEstado);
        if (idxActual < 0 || idxNuevo < 0) {
            return false;
        }
        return idxNuevo == idxActual || idxNuevo == idxActual + 1;
    }

    /**
     * R1: Indica si el servicio se encuentra en el último estado (Entregado).
     */
    public boolean estaEntregado() {
        return ESTADO_ENTREGADO.equals(this.estado);
    }

    public String getClienteResumen() {
        return cliente != null ? cliente.getRut() + " (" + cliente.getNombreCompleto() + ")" : "";
    }

    public abstract String getTipoServicio();

    public abstract double calcularPrecioTotal();
}
