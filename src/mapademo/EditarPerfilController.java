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
import java.io.File;


import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;

public class EditarPerfilController implements Initializable {

    @FXML private TextField nombre; 
    @FXML private TextField correo; 
    @FXML private PasswordField contraseña; 
    @FXML private DatePicker fecha; 
    
    @FXML private Label lblErrorCorreo;
    @FXML private ResourceBundle resources;
    @FXML private Label lblErrorPass;
    @FXML private Label lblErrorFecha;

    @FXML private ImageView avatar; 
    @FXML private Button cambiarAvatar;
    @FXML private Button cancelar;
    @FXML private Button guardar;
    
    
    @FXML private VBox panelSeleccionAvatar;
    @FXML private FlowPane flowAvatares;

    
    private String avatarPathSeleccionado = null; 

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        this.resources = rb;

        try {
            SportActivityApp app = SportActivityApp.getInstance();
            User usuarioActual = app.getCurrentUser();

            if (usuarioActual != null) {
                
                nombre.setText(usuarioActual.getNickName());
                nombre.setEditable(false); 
                nombre.setDisable(true); 
                nombre.setStyle("-fx-background-color: #EAEAEA; -fx-text-fill: #666666; -fx-opacity: 0.9;");

               
                correo.setText(usuarioActual.getEmail());
                fecha.setValue(usuarioActual.getBirthDate());

                
                String pathAvatarActual = usuarioActual.getAvatarPath();
                if (pathAvatarActual != null && !pathAvatarActual.isEmpty()) {
                    try {
                        File file = new File(pathAvatarActual);
                        if (file.exists()) {
                            avatar.setImage(new Image(file.toURI().toString()));
                        }
                    } catch (Exception e) {
                        System.err.println("No se pudo cargar el archivo de avatar actual: " + pathAvatarActual);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        
        configurarValidacionFoco();
        cargarAvataresDesplegable();
        
        guardar.setCursor(Cursor.HAND);
        cancelar.setCursor(Cursor.HAND);
        cambiarAvatar.setCursor(Cursor.HAND);
    }

    private void validarFormulario() {
        boolean correoValido = correo.getText().contains("@"); 
        
        if (!correoValido) {
            if (resources != null && resources.containsKey("perfil.err.correo")) {
                lblErrorCorreo.setText(resources.getString("perfil.err.correo"));
            } else {
                lblErrorCorreo.setText("Formato de email incorrecto.");
            }
        } else {
            lblErrorCorreo.setText("");
        }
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
                
                
                String passIntroducida = contraseña.getText().trim();

                if (!passIntroducida.isEmpty()) {
                    if (user != null && passIntroducida.equals(user.getPassword())) {
                        lblErrorPass.setStyle("-fx-text-fill: #D32F2F;");
                        lblErrorPass.setText("No puede coincidir con la contraseña actual.");
                    } else if (!User.checkPassword(passIntroducida)) {
                        lblErrorPass.setStyle("-fx-text-fill: #D32F2F;");
                        lblErrorPass.setText("Debe tener 8-20 caracteres, mayúscula, minúscula, número y símbolo.");
                    }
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

        lblErrorCorreo.setText("");
        lblErrorPass.setText("");
        lblErrorFecha.setText("");

        SportActivityApp app = SportActivityApp.getInstance();
        User usuarioActual = app.getCurrentUser();

        if (usuarioActual == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No hay ningún usuario activo.");
            return;
        }

        String nuevoEmail = correo.getText().trim();
        LocalDate nuevaFecha = fecha.getValue();
        String nuevaPass = contraseña.getText();

        boolean hayErrores = false;

        if (nuevoEmail.isEmpty() || !User.checkEmail(nuevoEmail)) {
            lblErrorCorreo.setText("Formato de correo inválido.");
            hayErrores = true;
        }

        if (nuevaFecha == null || !User.isOlderThan(nuevaFecha, 12)) {
            lblErrorFecha.setText("Debes ser mayor de 12 años.");
            hayErrores = true;
        }

        boolean cambiaPassword = nuevaPass != null && !nuevaPass.trim().isEmpty();

        if (cambiaPassword) {
            String nuevaPassLimpia = nuevaPass.trim();

            if (nuevaPassLimpia.equals(usuarioActual.getPassword())) {
                lblErrorPass.setText("No puede coincidir con la contraseña actual.");
                hayErrores = true;
            } else if (!User.checkPassword(nuevaPassLimpia)) {
                lblErrorPass.setText("Debe tener 8-20 caracteres, mayúscula, minúscula, número y símbolo.");
                hayErrores = true;
            }
        }

        if (hayErrores) {
            return;
        }

        String avatarFinalPath = usuarioActual.getAvatarPath();

        if (avatarPathSeleccionado != null && !avatarPathSeleccionado.isEmpty()) {
            avatarFinalPath = avatarPathSeleccionado;
        }

        boolean ok;

        try {
            if (cambiaPassword) {
                ok = app.updateCurrentUser(
                    nuevoEmail,
                    nuevaPass.trim(),
                    nuevaFecha,
                    avatarFinalPath
                );
            } else {
                usuarioActual.setEmail(nuevoEmail);
                usuarioActual.setBirthDate(nuevaFecha);
                usuarioActual.setAvatarPath(avatarFinalPath);

                ok = app.saveUser(usuarioActual);
            }

            if (ok) {
                DatosCompartidos.nombreUsuario = usuarioActual.getNickName();

                if (avatarFinalPath != null && !avatarFinalPath.isEmpty()) {
                    File file = new File(avatarFinalPath);
                    if (file.exists()) {
                        DatosCompartidos.avatarElegido = new Image(file.toURI().toString());
                    }
                }

                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Perfil actualizado correctamente.");
                SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudo actualizar el perfil. Revisa los datos introducidos.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al guardar los cambios del perfil.");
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