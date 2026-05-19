/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.Cursor;
import app.SceneManager;

public class ConfiguracionController implements Initializable {

    @FXML private ComboBox<String> cmbMapaDefecto;
    @FXML private CheckBox chkVelocidadColores;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    // Nodo API Preferences para almacenar datos persistentes localmente
    private final Preferences prefs = Preferences.userNodeForPackage(ConfiguracionController.class);
    
    // Constantes claves para identificar las propiedades guardadas
    public static final String KEY_MAPA_DEFECTO = "mapa_defecto";
    public static final String KEY_VELOCIDAD_COLORES = "velocidad_colores";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // 1. Asignar cursores interactivos a los botones
        btnGuardar.setCursor(Cursor.HAND);
        btnCancelar.setCursor(Cursor.HAND);

        // 2. Cargar opciones del ComboBox
        ObservableList<String> opcionesMapas = FXCollections.observableArrayList(
            "Mapa Base España",
            "Vista Satélite Safor",
            "Mapa Topográfico Alternativo"
        );
        cmbMapaDefecto.setItems(opcionesMapas);

        // 3. Recuperar valores guardados anteriormente (Si no existen, se cargan los de por defecto)
        String mapaGuardado = prefs.get(KEY_MAPA_DEFECTO, "Mapa Base España");
        boolean coloresGuardados = prefs.getBoolean(KEY_VELOCIDAD_COLORES, false);

        // 4. Plasmar la configuración recuperada en la interfaz de usuario
        cmbMapaDefecto.setValue(mapaGuardado);
        chkVelocidadColores.setSelected(coloresGuardados);
    }

    @FXML
    private void handleGuardar(ActionEvent event) {
        String mapaSeleccionado = cmbMapaDefecto.getValue();
        boolean usarColores = chkVelocidadColores.isSelected();

        if (mapaSeleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Campos incompletos", "Por favor, selecciona un mapa por defecto antes de guardar.");
            return;
        }

        try {
            // Guardar permanentemente las preferencias
            prefs.put(KEY_MAPA_DEFECTO, mapaSeleccionado);
            prefs.putBoolean(KEY_VELOCIDAD_COLORES, usarColores);

            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Preferencias guardadas correctamente.");
            
            // Volver a la pantalla principal
            SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
            
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron salvar los datos de configuración.");
        }
    }

    @FXML
    private void handleCancelar(ActionEvent event) {
        // Descartar cambios y regresar al FXML principal sin modificar nada
        SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
