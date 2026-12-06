package cl.duoc.ejercicio.et_autolavado_elbrillante.bbdd;

public class PersistenciaException extends Exception {

    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
