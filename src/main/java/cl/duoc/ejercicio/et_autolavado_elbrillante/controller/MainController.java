package cl.duoc.ejercicio.et_autolavado_elbrillante.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    @FXML
    private MenuItem itemAdministrarServicios;

    @FXML
    private MenuItem itemCerrarSesion;

    @FXML
    private Button btnAbrirServicios;

    @FXML
    public void initialize() {
        itemAdministrarServicios.setOnAction(event -> abrirServicios());
        btnAbrirServicios.setOnAction(event -> abrirServicios());
        itemCerrarSesion.setOnAction(event -> Platform.exit());
    }

    private void abrirServicios() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/ejercicio/et_autolavado_elbrillante/View/servicios-view.fxml")
            );
            Parent root = loader.load();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/cl/duoc/ejercicio/et_autolavado_elbrillante/Css/estilos.css").toExternalForm()
            );

            Stage ventana = new Stage();
            ventana.setTitle("Autolavado El Brillante — Gestión de Órdenes de Lavado");
            ventana.setScene(scene);
            ventana.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}