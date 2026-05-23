package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.Cursor;
import app.SceneManager;
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;

public class ConfiguracionController implements Initializable {

    @FXML private ComboBox<String> cmbIdioma;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private final Preferences prefs = Preferences.userNodeForPackage(ConfiguracionController.class);
    
    public static final String KEY_IDIOMA = "idioma_preferido";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Asignación de cursores de mano para los botones de acción
        btnGuardar.setCursor(Cursor.HAND);
        btnCancelar.setCursor(Cursor.HAND);

        // Carga de idiomas disponibles
        ObservableList<String> idiomasDisponibles = FXCollections.observableArrayList(
            "Español", 
            "English"
        );
        cmbIdioma.setItems(idiomasDisponibles);

        // Recuperar preferencia de idioma del usuario actual
        String idiomaActual = prefs.get(getClaveIdiomaUsuario(), "Español");
        cmbIdioma.setValue(idiomaActual);
    }

    @FXML
    private void handleGuardar(ActionEvent event) {
        String idiomaSeleccionado = cmbIdioma.getValue();

        if (idiomaSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Configuración Incompleta", "Por favor, elija un idioma base antes de guardar.");
            return;
        }

        try {
            // Guardar solo el idioma en el registro de preferencias del usuario
            prefs.put(getClaveIdiomaUsuario(), idiomaSeleccionado);

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "La configuración se ha guardado correctamente.");
            
            // Regresar a la pantalla principal
            SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
            
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Sistema", "No se pudieron escribir los cambios en el disco.");
        }
    }

    @FXML
    private void handleCancelar(ActionEvent event) {
        SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
    }

    /**
     * Helper modular para generar diálogos de alertas nativos con código limpio.
     */
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    private String getNickUsuarioActual() {
        User user = SportActivityApp.getInstance().getCurrentUser();
        if (user == null) {
            return "default";
        }
        return user.getNickName();
    }

    private String getClaveIdiomaUsuario() {
        return ConfiguracionController.KEY_IDIOMA + "_" + getNickUsuarioActual();
    }
}