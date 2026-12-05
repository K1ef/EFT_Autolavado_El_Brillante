package cl.duoc.ejercicio.et_autolavado_elbrillante.model;

import java.util.List;

public class LavadoCompleto extends  ServicioLavado {

    public static final String TIPO = "Lavado Completo";
    public static final List<String> TIPOS_ASPIRADO = List.of("Normal", "Profundo");

    private static final double PRECIO_BASE = 15000;
    private static final double RECARGO_ASPIRADO_PROFUNDO = 3000;
    private static final double VALOR_POR_ASIENTO = 1500;

    private String tipoAspirado;
    private int cantidadAsientos;

    public LavadoCompleto(String codigoOrden, String tipoVehiculo, String nivelSuciedad, String estado, Cliente cliente,
                          String tipoAspirado, int cantidadAsientos) {
        super(codigoOrden, tipoVehiculo, nivelSuciedad, estado, cliente);
        setTipoAspirado(tipoAspirado);
        setCantidadAsientos(cantidadAsientos);
    }

    public String getTipoAspirado() {
        return tipoAspirado;
    }

    public void setTipoAspirado(String tipoAspirado) {
        if (tipoAspirado == null || !TIPOS_ASPIRADO.contains(tipoAspirado)) {
            throw new IllegalArgumentException("Seleccione un tipo de aspirado válido (Normal o Profundo).");
        }
        this.tipoAspirado = tipoAspirado;
    }

    public int getCantidadAsientos() {
        return cantidadAsientos;
    }

    public void setCantidadAsientos(int cantidadAsientos) {
        if (cantidadAsientos < 2 || cantidadAsientos > 7) {
            throw new IllegalArgumentException("La cantidad de asientos debe estar entre 2 y 7.");
        }
        this.cantidadAsientos = cantidadAsientos;
    }

    @Override
    public String getTipoServicio() {
        return TIPO;
    }

    @Override
    public double calcularPrecioTotal() {
        double total = PRECIO_BASE;
        if ("Profundo".equals(tipoAspirado)) {
            total += RECARGO_ASPIRADO_PROFUNDO;
        }
        total += cantidadAsientos * VALOR_POR_ASIENTO;
        return total;
    }

    @Override
    public int calcularTiempoMinutos() {
        int minutos = 45;
        if ("Profundo".equals(tipoAspirado)) {
            minutos += 15;
        }
        minutos += cantidadAsientos * 3;
        if ("Muy sucio".equals(getNivelSuciedad())) {
            minutos += 15;
        }
        return minutos;
    }
}
