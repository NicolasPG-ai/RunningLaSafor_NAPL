/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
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

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @FXML
    private void handleLogin() {
        String nickname = nicknameField.getText().trim();
        String password = passwordField.getText().trim();

        if (nickname.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Debes rellenar todos los campos");
            return;
        }

        errorLabel.setText("Login correcto");
    }

    @FXML
    private void handleForgotPassword() {

    }

    @FXML
    private void handleRegister() {
        SceneManager.loadScene("/mapademo/Registro.fxml");
    }
    
    
}
