package cl.duoc.ejercicio.et_autolavado_elbrillante;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Autolavado_Application extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                Autolavado_Application.class.getResource("/cl/duoc/ejercicio/et_autolavado_elbrillante/View/main-view.fxml")
        );
        Scene scene = new Scene(fxmlLoader.load());
        scene.getStylesheets().add(
                Autolavado_Application.class.getResource("/cl/duoc/ejercicio/et_autolavado_elbrillante/Css/estilos.css").toExternalForm()
        );
        stage.setTitle("Autolavado El Brillante");
        stage.setScene(scene);
        stage.show();
    }
}
