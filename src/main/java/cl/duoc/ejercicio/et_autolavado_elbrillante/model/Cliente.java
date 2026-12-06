package cl.duoc.ejercicio.et_autolavado_elbrillante.model;

public class Cliente {

    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT del cliente no puede estar vacío.");
        }

        String limpio = rut.trim().toUpperCase();

        // Validar longitud mínima
        if (limpio.length() < 3) {
            throw new IllegalArgumentException("El RUT es demasiado corto.");
        }

        // Obtener los dos últimos caracteres
        char penultimo = limpio.charAt(limpio.length() - 2);
        char ultimo = limpio.charAt(limpio.length() - 1);

        // Validar que el penúltimo carácter sea un guion
        if (penultimo != '-') {
            throw new IllegalArgumentException("El RUT debe contener un guion antes del dígito verificador (ej: 12345678-9).");
        }

        // Validar que el último carácter sea un número o K
        if (!Character.isDigit(ultimo) && ultimo != 'K') {
            throw new IllegalArgumentException("El dígito verificador debe ser un número o K.");
        }

        // Validar que el cuerpo antes del guion sea solo números positivos (sin puntos ni signos)
        String cuerpo = limpio.substring(0, limpio.length() - 2);
        if (cuerpo.contains(".") || cuerpo.contains("+") || cuerpo.contains("-")) {
            throw new IllegalArgumentException("El RUT debe ingresarse sin puntos ni signos (ej: 12345678-9).");
        }

        try {
            int numero = Integer.parseInt(cuerpo);
            if (numero <= 0) {
                throw new IllegalArgumentException("El RUT debe ser un número válido.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El cuerpo del RUT solo debe contener números (ej: 12345678-9).");
        }
        this.rut = limpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono del cliente no puede estar vacío.");
        }

        String limpio = telefono.trim();
        if (limpio.length() != 9 || limpio.contains("+") || limpio.contains("-")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }

        try {
            Integer.parseInt(limpio);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El teléfono solo debe contener números (ej: 912345678).");
        }

        this.telefono = limpio;
    }

    @Override
    public String toString() {
        return rut + " - " + nombreCompleto;
    }

}
