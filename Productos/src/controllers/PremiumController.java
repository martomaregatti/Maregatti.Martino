package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

public class PremiumController {

    @FXML
    private TextArea txtAreaContenido;

    public void setContenido(String contenido) {
        this.txtAreaContenido.setText(contenido);
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) this.txtAreaContenido.getScene().getWindow();
        stage.close();
    }
}
