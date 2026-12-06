module cl.duoc.ejercicio.et_autolavado_elbrillante {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.ejercicio.et_autolavado_elbrillante to javafx.fxml;
    opens cl.duoc.ejercicio.et_autolavado_elbrillante.controller to javafx.fxml;

    exports cl.duoc.ejercicio.et_autolavado_elbrillante;
    exports cl.duoc.ejercicio.et_autolavado_elbrillante.controller;
}