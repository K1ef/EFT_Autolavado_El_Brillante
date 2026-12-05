package cl.duoc.ejercicio.et_autolavado_elbrillante.model;

import java.util.List;

public class LavadoBasico extends ServicioLavado {

    public static final String TIPO = "Lavado Básico";
    public static final List<String> TIPOS_SECADO = List.of("Manual", "Máquina");

    private static final double PRECIO_BASE = 8000;
    private static final double RECARGO_SECADO_MANUAL = 2000;
    private static final double VALOR_AROMATIZANTE = 1000;

    private String tipoSecado;
    private int cantidadAromatizantes;

    public LavadoBasico(String codigoOrden, String tipoVehiculo, String nivelSuciedad, String estado, Cliente cliente,
                        String tipoSecado, int cantidadAromatizantes) {
        super(codigoOrden, tipoVehiculo, nivelSuciedad, estado, cliente);
        setTipoSecado(tipoSecado);
        setCantidadAromatizantes(cantidadAromatizantes);
    }

    public String getTipoSecado() {
        return tipoSecado;
    }

    public void setTipoSecado(String tipoSecado) {
        if (tipoSecado == null || !TIPOS_SECADO.contains(tipoSecado)) {
            throw new IllegalArgumentException("Seleccione un tipo de secado válido (Manual o Máquina).");
        }
        this.tipoSecado = tipoSecado;
    }

    public int getCantidadAromatizantes() {
        return cantidadAromatizantes;
    }

    public void setCantidadAromatizantes(int cantidadAromatizantes) {
        if (cantidadAromatizantes < 0 || cantidadAromatizantes > 3) {
            throw new IllegalArgumentException("La cantidad de aromatizantes debe estar entre 0 y 3.");
        }
        this.cantidadAromatizantes = cantidadAromatizantes;
    }

    @Override
    public String getTipoServicio() {
        return TIPO;
    }

    @Override
    public double calcularPrecioTotal() {
        double total = PRECIO_BASE;
        if ("Manual".equals(tipoSecado)) {
            total += RECARGO_SECADO_MANUAL;
        }
        total += cantidadAromatizantes * VALOR_AROMATIZANTE;
        return total;
    }

    @Override
    public int calcularTiempoMinutos() {
        int minutos = 25;
        if ("Manual".equals(tipoSecado)) {
            minutos += 10;
        }
        minutos += cantidadAromatizantes * 2;
        if ("Muy sucio".equals(getNivelSuciedad())) {
            minutos += 10;
        }
        return minutos;
    }

}
