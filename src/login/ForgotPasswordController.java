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
import java.time.LocalDate;
import javafx.scene.control.DatePicker;
import upv.ipc.sportlib.SportActivityApp;

public class ForgotPasswordController implements Initializable {

    @FXML
    private TextField txtNick;
    
    @FXML 
    private TextField txtEmail;
    
    @FXML 
    private DatePicker dpFecha;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private PasswordField txtConfirmPassword;
    
    @FXML
    private Label lblErrorNick;
    
    @FXML 
    private Label lblErrorEmail;
    
    @FXML 
    private Label lblErrorFecha;

    @FXML
    private Label lblErrorCont;

    @FXML
    private Label lblErrorConf;
    
    @FXML
    private Label lblError;
    
    private SportActivityApp app;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        app = SportActivityApp.getInstance();
        limpiarErrores();
        
        txtNick.textProperty().addListener((obs, oldValue, newValue) -> {
            lblErrorNick.setText("");
            lblError.setText("");
        });
        
        txtEmail.textProperty().addListener((obs, oldValue, newValue) -> {
            lblErrorEmail.setText("");
            lblError.setText("");
        });
        
        dpFecha.valueProperty().addListener((obs, oldValue, newValue) -> {
            lblErrorFecha.setText("");
            lblError.setText("");
        });
          
        txtPassword.textProperty().addListener((obs, oldValue, newValue) -> {
            lblErrorCont.setText(
                "Mínimo 8 y máximo 20 caracteres: mayúscula, minúscula, número y símbolo."
            );
            lblErrorCont.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");
            lblErrorConf.setText("");
            lblError.setText("");
        });

        txtConfirmPassword.textProperty().addListener((obs, oldValue, newValue) -> {
            lblErrorConf.setText("");
            lblError.setText("");
        });
    }
    
    

    @FXML
    private void handleChangePassword(ActionEvent event) {
        limpiarErrores();

        boolean nickOk = checkNickName();
        boolean emailOk = checkEmail();
        boolean fechaOk = checkFecha();
        boolean passOk = checkPassword();
        boolean confirmOk = checkPasswordsMatch();

        if (!nickOk || !emailOk || !fechaOk || !passOk || !confirmOk) {
            return;
        }
        
        String nick = txtNick.getText().trim();
        String email = txtEmail.getText().trim();
        LocalDate fecha = dpFecha.getValue();
        String nuevaPassword = txtPassword.getText();
        String passwordActual = obtenerPasswordActual(nick,email,fecha);
        
        if (passwordActual == null) {
            lblError.setText("No se ha podido verificar la cuenta.");
            lblError.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return;
        }

        if (passwordActual.equals(nuevaPassword)) {
            lblErrorCont.setText("La nueva contraseña no puede ser igual a la anterior.");
            lblErrorCont.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return;
        }
        boolean actualizado = actualizarPassword(nick, email, fecha, nuevaPassword);

        if (actualizado) {
            Stage stage = (Stage) txtNick.getScene().getWindow();
            stage.close();
        } else {
            lblError.setText("No se ha podido guardar la nueva contraseña.");
            lblError.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        Stage stage = (Stage) txtNick.getScene().getWindow();
        stage.close();
    }
    
    private void limpiarErrores() {
        lblErrorNick.setText("");
        lblErrorEmail.setText("");
        lblErrorFecha.setText("");
        lblErrorCont.setText(
            "Mínimo 8 y máximo 20 caracteres: mayúscula, minúscula, número y símbolo."
        );
        lblErrorCont.setStyle("-fx-text-fill: gray; -fx-font-size: 11px;");

        lblErrorConf.setText("");
        lblError.setText("");
    }
    
    //IA: Consulta directa a SQLite para validar datos 
    //del usuario y actualizar la contraseña.
    private boolean checkNickName() {
        String nick = txtNick.getText().trim();

        if (nick.isEmpty()) {
            lblErrorNick.setText("Introduce el nickname.");
            lblErrorNick.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }

        if (!User.checkNickName(nick)) {
            lblErrorNick.setText("El nickname debe tener entre 6 y 15 caracteres.");
            lblErrorNick.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }

        return true;
    }
    
    private boolean checkEmail() {
        String nick = txtNick.getText().trim();
        String email = txtEmail.getText().trim();

        if (email.isEmpty()) {
            lblErrorEmail.setText("Introduce el email asociado.");
            lblErrorEmail.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }

        if (!User.checkEmail(email)) {
            lblErrorEmail.setText("Formato de email incorrecto.");
            lblErrorEmail.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }
        
        if (nick.isEmpty() || !User.checkNickName(nick)) {
            return true;
        }

        String sql = "SELECT 1 FROM users " +
                     "WHERE LOWER(TRIM(nickname)) = LOWER(TRIM(?)) " +
                     "AND LOWER(TRIM(email)) = LOWER(TRIM(?))";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + app.getDatabasePath().toString());
         PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nick);
            ps.setString(2, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    lblErrorEmail.setText("El email no coincide con ese usuario.");
                    lblErrorEmail.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
                    return false;
                }
            }

        } catch (Exception e) {
            System.err.println("Error comprobando email: " + e.getMessage());
            lblErrorEmail.setText("No se pudo comprobar el email.");
            lblErrorEmail.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }
    
        return true;
    }

        
    
    
     private boolean checkFecha() {
        String nick = txtNick.getText().trim();
        String email = txtEmail.getText().trim();
        LocalDate fecha = dpFecha.getValue();

        if (fecha == null) {
            lblErrorFecha.setText("Introduce la fecha de nacimiento.");
            lblErrorFecha.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }

        if (!User.isOlderThan(fecha, 12)) {
            lblErrorFecha.setText("La fecha introducida no es válida.");
            lblErrorFecha.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }
        
         if (nick.isEmpty() || !User.checkNickName(nick)) {
            return true;
        }

        String sql = "SELECT 1 FROM users " +
                     "WHERE LOWER(TRIM(nickname)) = LOWER(TRIM(?)) " +
                     "AND LOWER(TRIM(email)) = LOWER(TRIM(?)) " +
                     "AND birth_date = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + app.getDatabasePath().toString());
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nick);
            ps.setString(2, email);
            ps.setString(3, fecha.toString());

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    lblErrorFecha.setText("La fecha no coincide con ese usuario.");
                    lblErrorFecha.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
                    return false;
                }
            }

        } catch (Exception e) {
            System.err.println("Error comprobando fecha: " + e.getMessage());
            lblErrorFecha.setText("No se pudo comprobar la fecha.");
            lblErrorFecha.setStyle("-fx-text-fill: red; -fx-font-size: 11px;");
            return false;
        }
        return true;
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
    
    private String obtenerPasswordActual(String nick, String email, LocalDate fecha) {
        String sql = "SELECT password " +
            "FROM users " +
            "WHERE LOWER(TRIM(nickname)) = LOWER(TRIM(?)) " +
            "AND LOWER(TRIM(email)) = LOWER(TRIM(?)) " +
            "AND birth_date = ?";
        

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + app.getDatabasePath().toString());
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nick);
            ps.setString(2, email);
            ps.setString(3, fecha.toString());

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
    
    private boolean actualizarPassword(String nick, String email, LocalDate fecha, String nuevaPassword) {
        String sql =  "UPDATE users " +
            "SET password = ? " +
            "WHERE LOWER(TRIM(nickname)) = LOWER(TRIM(?)) " +
            "AND LOWER(TRIM(email)) = LOWER(TRIM(?)) " +
            "AND birth_date = ?";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + app.getDatabasePath().toString());
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevaPassword);
            ps.setString(2, nick);
            ps.setString(3, email);
            ps.setString(4, fecha.toString());
            
            int filas = ps.executeUpdate();
            return filas == 1;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}
