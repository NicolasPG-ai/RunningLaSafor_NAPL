/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package login;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import upv.ipc.sportlib.User;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import upv.ipc.sportlib.SportActivityApp;

public class ForgotPasswordController implements Initializable {

    @FXML
    private TextField txtNick;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private PasswordField txtConfirmPassword;
    
    @FXML
    private Label lblErrorNick;

    @FXML
    private Label lblErrorCont;

    @FXML
    private Label lblErrorConf;
    
    private SportActivityApp app;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        app = SportActivityApp.getInstance();
        limpiarErrores();
        
        txtPassword.textProperty().addListener((obs, oldValue, newValue) -> {
            lblErrorCont.setText(
                "Mínimo 8 y máximo 20 caracteres: mayúscula, minúscula, número y símbolo."
            );
            lblErrorCont.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");
            lblErrorConf.setText("");
        });

        txtConfirmPassword.textProperty().addListener((obs, oldValue, newValue) -> {
            lblErrorConf.setText("");
        });
    }

    @FXML
    private void handleChangePassword(ActionEvent event) {
        limpiarErrores();

        boolean nickOk = checkNickName();
        boolean passOk = checkPassword();
        boolean confirmOk = checkPasswordsMatch();

        if (!nickOk || !passOk || !confirmOk) {
            return;
        }
        
        String nick = txtNick.getText().trim();
        String nuevaPassword = txtPassword.getText();
        String passwordActual = obtenerPasswordActual(nick);

        if (passwordActual == null) {
            lblErrorNick.setText("No existe ningún usuario con ese nickname.");
            lblErrorNick.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return;
        }

        if (passwordActual.equals(nuevaPassword)) {
            lblErrorCont.setText("La nueva contraseña no puede ser igual a la anterior.");
            lblErrorCont.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return;
        }
        boolean actualizado = actualizarPassword(nick, nuevaPassword);

        if (actualizado) {
            Stage stage = (Stage) txtNick.getScene().getWindow();
            stage.close();
        } else {
            lblErrorConf.setText("No se ha podido guardar la nueva contraseña.");
            lblErrorConf.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        Stage stage = (Stage) txtNick.getScene().getWindow();
        stage.close();
    }
    
    private void limpiarErrores() {
        lblErrorNick.setText("");
        lblErrorCont.setText(
            "Mínimo 8 y máximo 20 caracteres: mayúscula, minúscula, número y símbolo."
        );
        lblErrorCont.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

        lblErrorConf.setText("");
    }
    
    private boolean checkPassword() {
        String password = txtPassword.getText();

        boolean isValid = User.checkPassword(password);

        if (isValid) {
            lblErrorCont.setText(
            "Mínimo 8 y máximo 20 caracteres: mayúscula, minúscula, número y símbolo."
            );
            lblErrorCont.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");
        } else {
            lblErrorCont.setText("La contraseña no cumple los requisitos.");
            lblErrorCont.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        }

        return isValid;
    }
    
    private boolean checkPasswordsMatch() {
        boolean iguales =
            txtPassword.getText().equals(txtConfirmPassword.getText());

        if (iguales) {
            lblErrorConf.setText("");
        } else {
            lblErrorConf.setText("Las contraseñas no coinciden.");
            lblErrorConf.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        }

        return iguales;
    }
    
    private boolean checkNickName() {
        String nick = txtNick.getText().trim();

        if (nick.isEmpty()) {
            lblErrorNick.setText("Introduce el nickname.");
            lblErrorNick.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }

        if (!User.checkNickName(nick)) {
            lblErrorNick.setText("El nickname debe tener entre 6 y 15 caracteres, solo letras, números, guion o subguion.");
            lblErrorNick.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }

        lblErrorNick.setText("");
        return true;
    }
    
    private String obtenerPasswordActual(String nick) {
        String sql = "SELECT password FROM users WHERE nickname = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + app.getDatabasePath().toString());
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nick);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
    
    private boolean actualizarPassword(String nick, String nuevaPassword) {
        String sql = "UPDATE users SET password = ? WHERE nickname = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + app.getDatabasePath().toString());
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevaPassword);
            ps.setString(2, nick);

            int filas = ps.executeUpdate();
            return filas == 1;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
