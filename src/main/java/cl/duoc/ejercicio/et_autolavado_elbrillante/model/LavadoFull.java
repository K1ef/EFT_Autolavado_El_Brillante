package cl.duoc.ejercicio.et_autolavado_elbrillante.model;

import java.util.List;

public class LavadoFull extends ServicioLavado{

    public static final String TIPO = "Lavado Full";
    public static final List<String> TIPOS_ENCERADO = List.of("Cera normal", "Pulido simple", "Pulido completo");

    private static final double PRECIO_BASE = 25000;
    private static final double RECARGO_PULIDO_SIMPLE = 5000;
    private static final double RECARGO_PULIDO_COMPLETO = 10000;
    private static final double VALOR_CAPA_CERA = 3000;

    private String tipoEncerado;
    private int capasCera;

    public LavadoFull(String codigoOrden, String tipoVehiculo, String nivelSuciedad, String estado, Cliente cliente,
                      String tipoEncerado, int capasCera) {
        super(codigoOrden, tipoVehiculo, nivelSuciedad, estado, cliente);
        setTipoEncerado(tipoEncerado);
        setCapasCera(capasCera);
    }

    public String getTipoEncerado() {
        return tipoEncerado;
    }

    public void setTipoEncerado(String tipoEncerado) {
        if (tipoEncerado == null || !TIPOS_ENCERADO.contains(tipoEncerado)) {
            throw new IllegalArgumentException("Seleccione un tipo de encerado válido (Cera normal, Pulido simple o Pulido completo).");
        }
        this.tipoEncerado = tipoEncerado;
    }

    public int getCapasCera() {
        return capasCera;
    }

    public void setCapasCera(int capasCera) {
        if (capasCera < 1 || capasCera > 3) {
            throw new IllegalArgumentException("La cantidad de capas de cera debe estar entre 1 y 3.");
        }
        this.capasCera = capasCera;
    }

    @Override
    public String getTipoServicio() {
        return TIPO;
    }

    @Override
    public double calcularPrecioTotal() {
        double total = PRECIO_BASE;
        if ("Pulido simple".equals(tipoEncerado)) {
            total += RECARGO_PULIDO_SIMPLE;
        } else if ("Pulido completo".equals(tipoEncerado)) {
            total += RECARGO_PULIDO_COMPLETO;
        }
        total += capasCera * VALOR_CAPA_CERA;
        return total;
    }

    @Override
    public int calcularTiempoMinutos() {
        int minutos = 75;
        if ("Pulido simple".equals(tipoEncerado)) {
            minutos += 20;
        } else if ("Pulido completo".equals(tipoEncerado)) {
            minutos += 40;
        }
        minutos += capasCera * 10;
        if ("Muy sucio".equals(getNivelSuciedad())) {
            minutos += 15;
        }
        return minutos;
    }

}
