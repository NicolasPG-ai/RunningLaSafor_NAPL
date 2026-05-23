package login;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import app.SceneManager;
import upv.ipc.sportlib.SportActivityApp;
import javafx.beans.binding.BooleanBinding;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.event.ActionEvent;

/**
 * FXML Controller class
 *
 * @author marco
 */
public class LoginController implements Initializable {

    @FXML
    private TextField nicknameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Hyperlink forgotPasswordLink;
    @FXML
    private Button loginButton;
    @FXML
    private Label errorLabel;
    @FXML
    private Hyperlink registerLink;
    private SportActivityApp app;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        app = SportActivityApp.getInstance();
        errorLabel.setText("");
        
        BooleanBinding camposVacios = nicknameField.textProperty().isEmpty()
            .or(passwordField.textProperty().isEmpty());

        loginButton.disableProperty().bind(camposVacios);
        
        nicknameField.textProperty().addListener((obs, oldValue, newValue) -> {
            errorLabel.setText("");
        });

        passwordField.textProperty().addListener((obs, oldValue, newValue) -> {
            errorLabel.setText("");
        });
    }    
    
    @FXML
    private void handleLogin() {
        String nickname = nicknameField.getText().trim();
        String password = passwordField.getText().trim();

        if (nickname.isEmpty() || password.isEmpty()) {
            mostrarError("Debes rellenar todos los campos");
            return;
        }

        boolean loginCorrecto = app.login(nickname, password);

        if (loginCorrecto) {
            nicknameField.clear();
            passwordField.clear();
            errorLabel.setText("");
            SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
        } else {
            passwordField.clear();
            mostrarError("Nickname o contraseña incorrectos");
            passwordField.requestFocus();
        }
    }
    
    private void mostrarError(String mensaje) {
        errorLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-size: 12px;");
        errorLabel.setText(mensaje);
    }

    @FXML
    private void handleForgotPassword(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/view/ForgotPassword.fxml"));

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Recuperar contraseña");
            Scene scene = new Scene(root);
            
            // 🎨 Aplicamos el archivo CSS unificado para mantener la coherencia visual claro/deportiva
            java.net.URL cssUrl = getClass().getResource("/resources/estilos.css");
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }

            stage.setResizable(false);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        SceneManager.loadScene("/mapademo/Registro.fxml");
    } 
}