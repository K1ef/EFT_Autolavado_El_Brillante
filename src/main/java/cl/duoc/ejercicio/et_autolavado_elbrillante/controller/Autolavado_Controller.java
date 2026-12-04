package cl.duoc.ejercicio.et_autolavado_elbrillante.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class Autolavado_Controller {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
