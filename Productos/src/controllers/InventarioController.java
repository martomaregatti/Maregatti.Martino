package controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class InventarioController {

    @FXML
    private Label lblTotal;

    public void setTotal(double total) {
        this.lblTotal.setText(String.format("$%.2f", total));
    }

    @FXML
    private void cerrar() {
        Stage stage = (Stage) this.lblTotal.getScene().getWindow();
        stage.close();
    }
}
