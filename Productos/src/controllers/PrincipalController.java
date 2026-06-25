package controllers;

import exceptions.ProductoDuplicadoException;
import exceptions.StockInvalidoException;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import models.Alimenticio;
import models.Electronico;
import models.Producto;
import models.Proveedor;
import models.SerializableCSV;
import models.Tienda;
import utils.ServicioCSV;
import utils.ServicioExportacion;
import utils.ServicioJSON;

public class PrincipalController implements Initializable {

    @FXML
    private Button btnAgregar;
    @FXML
    private Button btnModificar;
    @FXML
    private Button btnEliminar;
    @FXML
    private Button btnExportar;
    @FXML
    private Button btnVerPremium;
    @FXML
    private Button btnInventario;
    @FXML
    private ListView<Producto> listViewProductos;

    private Tienda tienda;
    private List<Proveedor> proveedores;
    private ServicioCSV<SerializableCSV> servicioCSV;
    private ServicioJSON servicioJSON;
    private ServicioExportacion servicioExportacion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        this.tienda = new Tienda();
        this.servicioCSV = new ServicioCSV<>();
        this.servicioJSON = new ServicioJSON();
        this.servicioExportacion = new ServicioExportacion();
        this.proveedores = this.servicioJSON.cargarProveedores("proveedores.json");
        this.cargarDatos();
        this.refrescarLista();
    }

    @FXML
    private void agregarProducto(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/formulario.fxml"));
            Parent root = loader.load();

            FormularioController controller = loader.getController();
            controller.setProveedores(proveedores);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Agregar Producto");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            Producto nuevo = controller.getProducto();
            if (nuevo != null) {
                this.tienda.agregarProducto(nuevo);
                this.guardarDatos();
                this.refrescarLista();
            }

        } catch (IOException e) {
            e.printStackTrace();
        } catch (ProductoDuplicadoException e) {
            mostrarError("Producto duplicado", e.getMessage());
        } catch (StockInvalidoException e) {
            mostrarError("Stock invalido", e.getMessage());
        }
    }

    @FXML
    private void modificarProducto(ActionEvent event) {
        Producto seleccionado = this.listViewProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/formulario.fxml"));
                Parent root = loader.load();

                FormularioController controller = loader.getController();
                controller.setProveedores(proveedores);
                controller.setProductoOriginal(seleccionado);

                Stage stage = new Stage();
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setTitle("Modificar Producto");
                stage.setScene(new Scene(root));
                stage.showAndWait();

                Producto resultado = controller.getProducto();
                if (resultado != null) {
                    this.guardarDatos();
                    this.refrescarLista();
                }

            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @FXML
    private void eliminarProducto(ActionEvent event) {
        Producto seleccionado = this.listViewProductos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
            alerta.setTitle("Confirmar eliminacion");
            alerta.setHeaderText("¿Seguro que queres eliminar este producto?");
            alerta.setContentText(seleccionado.toString());

            Optional<ButtonType> resultado = alerta.showAndWait();
            if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
                this.tienda.eliminarProducto(seleccionado);
                this.guardarDatos();
                this.refrescarLista();
            }
        }
    }

    @FXML
    private void exportarPremium(ActionEvent event) {
        try {
            this.servicioExportacion.exportarProductosPremium("productos_premium.txt", this.tienda.getProductos());
            mostrarInfo("Exportacion exitosa", "Se exportaron los productos con precio > $500.000");
        } catch (IOException e) {
            mostrarError("Error al exportar", e.getMessage());
        }
    }

    @FXML
    private void verPremium(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/premium.fxml"));
            Parent root = loader.load();

            PremiumController controller = loader.getController();
            controller.setContenido(this.servicioExportacion.leerArchivo("productos_premium.txt"));

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Productos Premium");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void verInventario(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/inventario.fxml"));
            Parent root = loader.load();

            InventarioController controller = loader.getController();
            controller.setTotal(this.tienda.calcularValorInventario());

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Valor del Inventario");
            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void guardarDatos() {
        List<SerializableCSV> datos = new ArrayList<>();
        for (Producto p : this.tienda.getProductos()) {
            if (p instanceof SerializableCSV s) {
                datos.add(s);
            }
        }
        try {
            this.servicioCSV.guardar("productos.csv", datos);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void cargarDatos() {
        try {
            for (String linea : this.servicioCSV.cargar("productos.csv")) {
                if (linea == null || linea.isEmpty()) continue;
                String[] partes = linea.split(";");
                String tipo = partes[0];

                Producto p = null;
                switch (tipo) {
                    case "Electronico" -> p = new Electronico().fromCSV(linea);
                    case "Alimenticio" -> p = new Alimenticio().fromCSV(linea);
                    default -> System.out.println("Tipo desconocido: " + tipo);
                }

                if (p != null) {
                    // reemplazamos el proveedor temporal por el real
                    int idProv = p.getProveedor().getId();
                    for (Proveedor prov : proveedores) {
                        if (prov.getId() == idProv) {
                            p.setProveedor(prov);
                            break;
                        }
                    }
                    this.tienda.getProductos().add(p);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void refrescarLista() {
        this.listViewProductos.getItems().clear();
        this.listViewProductos.getItems().addAll(this.tienda.getProductos());
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void mostrarInfo(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
