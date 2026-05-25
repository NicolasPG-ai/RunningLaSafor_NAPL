package mapademo;

import app.SceneManager;
import java.io.File;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import upv.ipc.sportlib.MapRegion;
import upv.ipc.sportlib.SportActivityApp;

public class AddMapController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtRutaImagen;
    @FXML private TextField txtLatMin;
    @FXML private TextField txtLatMax;
    @FXML private TextField txtLonMin;
    @FXML private TextField txtLonMax;
    @FXML private Label lblMensaje;

    private File imagenSeleccionada;

    @FXML
    private void seleccionarImagen(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Seleccionar imagen del mapa");
        fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Imágenes JPG", "*.jpg", "*.jpeg")
        );

        imagenSeleccionada = fc.showOpenDialog(txtNombre.getScene().getWindow());

        if (imagenSeleccionada != null) {
            txtRutaImagen.setText(imagenSeleccionada.getAbsolutePath());
        }
    }

    //IA: Validación de datos y alta de mapas 
    //personalizados con bounding box.
    @FXML
    private void guardarMapa(ActionEvent event) {
        try {
            if (txtNombre.getText().trim().isEmpty()) {
                mostrarError("El nombre del mapa es obligatorio.");
                return;
            }

            if (imagenSeleccionada == null) {
                mostrarError("Debes seleccionar una imagen JPG.");
                return;
            }

            String nombre = txtNombre.getText().trim();
            
            if (txtLatMin.getText().trim().isEmpty()
                    || txtLatMax.getText().trim().isEmpty()
                    || txtLonMin.getText().trim().isEmpty()
                    || txtLonMax.getText().trim().isEmpty()) {
                mostrarError("Debes introducir todas las coordenadas.");
                return;
            }

            double latMin = Double.parseDouble(txtLatMin.getText().trim());
            double latMax = Double.parseDouble(txtLatMax.getText().trim());
            double lonMin = Double.parseDouble(txtLonMin.getText().trim());
            double lonMax = Double.parseDouble(txtLonMax.getText().trim());

            if (latMin >= latMax) {
                mostrarError("La latitud mínima debe ser menor que la máxima.");
                return;
            }

            if (lonMin >= lonMax) {
                mostrarError("La longitud mínima debe ser menor que la máxima.");
                return;
            }

            MapRegion mapa = SportActivityApp.getInstance().addMapRegion(
                nombre,
                imagenSeleccionada,
                latMin,
                latMax,
                lonMin,
                lonMax
            );

            if (mapa != null) {
                mostrarInfo("Mapa añadido correctamente.");
                SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
            } else {
                mostrarError("No se pudo añadir el mapa.");
            }

        } catch (NumberFormatException e) {
            mostrarError("Las coordenadas deben ser números válidos. Usa punto decimal, no coma.");
        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("Error al guardar el mapa: " + e.getMessage());
        }
    }

    @FXML
    private void cancelar(ActionEvent event) {
        SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("No se puede guardar el mapa");
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Mapa añadido");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}