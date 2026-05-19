package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.Cursor;
import upv.ipc.sportlib.User;
import upv.ipc.sportlib.SportActivityApp;
import java.time.LocalDate;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import app.SceneManager;

public class RegistroController implements Initializable {

    // Etiquetas descriptoras añadidas para los campos del formulario
    @FXML private Label lblFieldNickname, lblFieldEmail, lblFieldPassword, lblFieldConfirmPassword, lblFieldFecha;

    @FXML private TextField txtNickname, txtEmail;
    @FXML private PasswordField txtPassword, txtConfirmPassword;
    @FXML private DatePicker dpFecha;
    @FXML private Label lblErrorNick, lblErrorEmail, lblErrorPas, lblErrorConfirm, lblErrorFn;
    @FXML private Button btnRegistrar, btnAbrirAvatar;
    @FXML private Hyperlink linkLogin;
    @FXML private ImageView imgPerfil;
    @FXML private VBox panelSeleccionAvatar;
    @FXML private FlowPane flowAvatares;

    private String avatarPathSeleccionado;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarValidacionFoco();
        cargarAvataresDesplegable();
        
        // Carga la foto por defecto adjunta para que el ImageView no aparezca vacío al inicio
        try {
            URL urlDefault = getClass().getResource("/resources/avatars/default_avatar.png");
            if (urlDefault != null) {
                imgPerfil.setImage(new Image(urlDefault.toString()));
            }
        } catch (Exception e) {
            System.err.println("No se pudo cargar la imagen de perfil por defecto: " + e.getMessage());
        }
        
        panelSeleccionAvatar.setVisible(false);
        panelSeleccionAvatar.setManaged(false);

        btnRegistrar.setCursor(Cursor.HAND);
        btnAbrirAvatar.setCursor(Cursor.HAND);
        linkLogin.setCursor(Cursor.HAND);

        // Se ha modificado el BooleanBinding para quitar la validación obligatoria del avatar (avatarOk)
        BooleanBinding formularioInvalido = Bindings.createBooleanBinding(() -> {
            boolean nickOk = User.checkNickName(txtNickname.getText());
            boolean emailOk = User.checkEmail(txtEmail.getText());
            boolean passOk = User.checkPassword(txtPassword.getText());
            boolean confirmOk = txtPassword.getText().equals(txtConfirmPassword.getText())
                    && !txtConfirmPassword.getText().isEmpty();
            boolean fechaOk = dpFecha.getValue() != null
                    && User.isOlderThan(dpFecha.getValue(), 12);

            return !(nickOk && emailOk && passOk && confirmOk && fechaOk);
        }, txtNickname.textProperty(), txtEmail.textProperty(), txtPassword.textProperty(),
           txtConfirmPassword.textProperty(), dpFecha.valueProperty());

        btnRegistrar.disableProperty().bind(formularioInvalido);
    }

    private void configurarValidacionFoco() {
        txtNickname.focusedProperty().addListener((obs, old, isFocused) -> {
            if (!isFocused && !User.checkNickName(txtNickname.getText())) {
                lblErrorNick.setText("Nickname no válido (6-15 caracteres).");
            } else if (isFocused) {
                lblErrorNick.setText("");
            }
        });
        txtNickname.textProperty().addListener((o) -> lblErrorNick.setText(""));

        txtEmail.focusedProperty().addListener((obs, old, isFocused) -> {
            if (!isFocused && !User.checkEmail(txtEmail.getText())) {
                lblErrorEmail.setText("Formato de email incorrecto.");
            } else if (isFocused) {
                lblErrorEmail.setText("");
            }
        });
        txtEmail.textProperty().addListener((o) -> lblErrorEmail.setText(""));

        txtPassword.focusedProperty().addListener((obs, old, isFocused) -> {
            if (!isFocused && !User.checkPassword(txtPassword.getText())) {
                lblErrorPas.setText("Contraseña débil.");
            } else if (isFocused) {
                lblErrorPas.setText("");
            }
        });
        txtPassword.textProperty().addListener((o) -> lblErrorPas.setText(""));

        txtConfirmPassword.focusedProperty().addListener((obs, old, isFocused) -> {
            if (!isFocused && !txtConfirmPassword.getText().equals(txtPassword.getText())) {
                lblErrorConfirm.setText("Las contraseñas no coinciden.");
            } else if (isFocused) {
                lblErrorConfirm.setText("");
            }
        });
        txtConfirmPassword.textProperty().addListener((o) -> lblErrorConfirm.setText(""));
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
                        imgPerfil.setImage(iv.getImage());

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
    private void handleRegistrar() {
        try {
            SportActivityApp app = SportActivityApp.getInstance();

            String nick = txtNickname.getText();

            if (app.nickNameExists(nick)) {
                lblErrorNick.setText("El nickname ya existe.");
                return;
            }

            // Si el usuario no seleccionó ningún avatar, se le asigna la ruta de la nueva imagen por defecto
            if (avatarPathSeleccionado == null || avatarPathSeleccionado.isEmpty()) {
                avatarPathSeleccionado = "src/resources/avatars/default_avatar.png";
            }

            boolean exito = app.registerUser(
                txtNickname.getText(),
                txtEmail.getText(),
                txtPassword.getText(),
                dpFecha.getValue(),
                avatarPathSeleccionado
            );
            if (exito) {
                app.login(txtNickname.getText(), txtPassword.getText());
                SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
            } else {
                lblErrorNick.setText("El nickname ya existe.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            lblErrorFn.setText("Error al registrar usuario.");
        }
    }

    @FXML
    private void handleVolverLogin() {
        SceneManager.loadScene("/login/Login.fxml");
    }
}