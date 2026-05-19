package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import java.time.LocalDate;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.Cursor;
import app.SceneManager;

// Imports de la librería proporcionada
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;

public class EditarPerfilController implements Initializable {

    @FXML private TextField nombre; // Nickname (No editable)
    @FXML private TextField correo; // Email
    @FXML private PasswordField contraseña; // Password
    @FXML private DatePicker fecha; // BirthDate
    
    @FXML private Label lblErrorCorreo;
    @FXML private Label lblErrorPass;
    @FXML private Label lblErrorFecha;

    @FXML private ImageView avatar; // Avatar actual
    @FXML private Button cambiarAvatar;
    @FXML private Button cancelar;
    @FXML private Button guardar;
    
    // Panel de selección de avatares
    @FXML private VBox panelSeleccionAvatar;
    @FXML private FlowPane flowAvatares;

    // Guardaremos la ruta si el usuario selecciona una nueva imagen
    private String avatarPathSeleccionado = null; 

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        SportActivityApp app = SportActivityApp.getInstance(); 
        User user = app.getCurrentUser(); 

        if (user != null) {
            nombre.setText(user.getNickName()); 
            nombre.setEditable(false);
            nombre.setStyle("-fx-text-fill: gray; -fx-background-color: #e0e0e0;");

            correo.setText(user.getEmail());
            contraseña.setText(""); 
            fecha.setValue(user.getBirthDate());
            
            if (user.getAvatar() != null) {
                avatar.setImage(user.getAvatar());
                avatarPathSeleccionado = user.getAvatarPath(); 
            }
        }

        // Configuración de cursores interactivos
        guardar.setCursor(Cursor.HAND);
        cancelar.setCursor(Cursor.HAND);
        cambiarAvatar.setCursor(Cursor.HAND);

        cargarAvataresDesplegable();
        configurarValidacionFoco();
    } 

    private void configurarValidacionFoco() {
        correo.focusedProperty().addListener((obs, old, isFocused) -> {
            if (!isFocused && !correo.getText().isEmpty() && !User.checkEmail(correo.getText())) {
                lblErrorCorreo.setText("Formato de email incorrecto.");
            } else if (isFocused) {
                lblErrorCorreo.setText("");
            }
        });

        contraseña.focusedProperty().addListener((obs, old, isFocused) -> {
            if (isFocused) {
                lblErrorPass.setText("");
            } else if (!contraseña.getText().isEmpty()) {
                SportActivityApp app = SportActivityApp.getInstance();
                User user = app.getCurrentUser();
                
                // Validación proactiva al perder el foco si escribe su contraseña vieja
                if (user != null && contraseña.getText().trim().equals(user.getPassword())) {
                    lblErrorPass.setStyle("-fx-text-fill: #D32F2F;"); // Forzar color rojo
                    lblErrorPass.setText("Estás introduciendo la misma contraseña actual.");
                } else if (!User.checkPassword(contraseña.getText())) {
                    lblErrorPass.setStyle("-fx-text-fill: #D32F2F;");
                    lblErrorPass.setText("Contraseña débil (Mayús, minús, num, símbolo).");
                }
            }
        });

        fecha.focusedProperty().addListener((obs, old, isFocused) -> {
            if (!isFocused && fecha.getValue() != null && !User.isOlderThan(fecha.getValue(), 12)) {
                lblErrorFecha.setText("Debes ser mayor de 12 años.");
            } else if (isFocused) {
                lblErrorFecha.setText("");
            }
        });
    }

    private void cargarAvataresDesplegable() {
        flowAvatares.getChildren().clear();

        for (int i = 0; i <= 9; i++) {
            String nombreImagen = i + "" + i + ".png"; 

            try {
                String rutaRecurso = "/resources/avatars/" + nombreImagen;
                URL urlImg = getClass().getResource(rutaRecurso);

                if (urlImg != null) {
                    ImageView iv = new ImageView(new Image(urlImg.toString()));
                    iv.setFitHeight(55);
                    iv.setFitWidth(55);
                    iv.setPreserveRatio(true);
                    iv.setCursor(Cursor.HAND);

                    iv.setOnMouseClicked(e -> {
                        avatar.setImage(iv.getImage());
                        avatarPathSeleccionado = "src/resources/avatars/" + nombreImagen;
                        handleToggleAvatarPanel(); 
                    });

                    flowAvatares.getChildren().add(iv);
                }
            } catch (Exception e) {
                System.err.println("Error cargando avatar: " + nombreImagen);
            }
        }
    }

    @FXML
    private void handleToggleAvatarPanel() {
        boolean visible = !panelSeleccionAvatar.isVisible();
        panelSeleccionAvatar.setVisible(visible);
        panelSeleccionAvatar.setManaged(visible);
    }

    @FXML
    private void handleGuardar(ActionEvent event) {
        SportActivityApp app = SportActivityApp.getInstance();
        User user = app.getCurrentUser();
        
        lblErrorCorreo.setText("");
        lblErrorPass.setText("");
        lblErrorFecha.setText("");

        String nuevoEmail = correo.getText().trim();
        String nuevaPass = contraseña.getText().trim();
        LocalDate nuevaFecha = fecha.getValue();
        
        boolean hayErrores = false;

        // Validar Email
        if (nuevoEmail.isEmpty() || !User.checkEmail(nuevoEmail)) {
            lblErrorCorreo.setText("Email no válido.");
            hayErrores = true;
        }

        // NUEVA LÓGICA DE CONTROL DE CONTRASEÑA REPETIDA
        String passFinal = user.getPassword(); 
        if (!nuevaPass.isEmpty()) {
            if (nuevaPass.equals(user.getPassword())) { // <--- COMPROBACIÓN AQUÍ
                lblErrorPass.setStyle("-fx-text-fill: #D32F2F;"); // Nos aseguramos de que pinte en rojo
                lblErrorPass.setText("No puedes usar la misma contraseña que ya tienes.");
                hayErrores = true;
            } else if (!User.checkPassword(nuevaPass)) {
                lblErrorPass.setStyle("-fx-text-fill: #D32F2F;");
                lblErrorPass.setText("No cumple requisitos de seguridad.");
                hayErrores = true;
            } else {
                passFinal = nuevaPass; 
            }
        }

        // Validar Fecha de Nacimiento
        if (nuevaFecha == null || !User.isOlderThan(nuevaFecha, 12)) {
            lblErrorFecha.setText("Debes ser mayor de 12 años.");
            hayErrores = true;
        }

        if (!hayErrores) {
            try {
                boolean ok = app.updateCurrentUser(nuevoEmail, passFinal, nuevaFecha, avatarPathSeleccionado);
                
                if (ok) {
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "¡Perfil actualizado correctamente!");
                    SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
                } else {
                    mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error interno al actualizar el perfil.");
                }
            } catch (Exception e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de BD", "Error al conectar con la base de datos.");
            }
        }
    }

    @FXML
    private void handleCancelar(ActionEvent event) {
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