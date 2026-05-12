package mapademo;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import upv.ipc.sportlib.User;
import upv.ipc.sportlib.SportActivityApp;
import java.time.LocalDate;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import app.SceneManager;

/**
 * FXML Controller class
 *
 * @author npere
 */
public class RegistroController implements Initializable {

    @FXML
    private TextField txtNickname;
    @FXML
    private TextField txtEmail;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private Label lblErrorNick;
    @FXML
    private Label lblErrorEmail;
    @FXML
    private Label lblErrorPas;
    @FXML
    private Label lblErrorFn;
    @FXML
    private Button btnRegistrar;
    @FXML 
    private ImageView imgPerfil;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Validación en tiempo real para el Nickname

        txtNickname.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!User.checkNickName(newValue)) {
                String msg = "El nickname debe tener entre 6 y 15 caracteres (sin espacios).";
                lblErrorNick.setText(msg);
                lblErrorNick.setTooltip(new Tooltip(msg)); // Aparece al pasar el ratón
             } else {
                lblErrorNick.setText("");
                lblErrorNick.setTooltip(null);
             }
        });
    // Validación en tiempo real para el Email

       txtEmail.textProperty().addListener((observable, oldValue, newValue) -> {

            if (!User.checkEmail(newValue)) {
                String msg = "Formato de email incorrecto (ej: usuario@correo.com).";
                lblErrorEmail.setText(msg);
                lblErrorEmail.setTooltip(new Tooltip(msg));
            } else {
                lblErrorEmail.setText("");
                lblErrorEmail.setTooltip(null);
            }
        });



    // Validación en tiempo real para el Password

        txtPassword.textProperty().addListener((observable, oldValue, newValue) -> {

            if (!User.checkPassword(newValue)) {
                String msg = "Minimo 8 caracteres: requiere mayuscula, minuscula, numero y simbolo.";
                lblErrorPas.setText(msg);
                lblErrorPas.setTooltip(new Tooltip(msg));
            } else {
                lblErrorPas.setText("");
                lblErrorPas.setTooltip(null);
            }
        });
    
    // Validación en tiempo real para el Email    
    
        dpFecha.valueProperty().addListener((observable, oldValue, newValue) -> {
        // newValue aquí es un objeto LocalDate
            if (newValue == null) {
                String msg = "Por favor, selecciona tu fecha de nacimiento.";
                lblErrorFn.setText(msg);
                lblErrorFn.setTooltip(new Tooltip(msg));
            } else if (!User.isOlderThan(newValue, 12)) {
                String msg = "Debes ser mayor de 12 años para registrarte.";
                lblErrorFn.setText(msg);
                lblErrorFn.setTooltip(new Tooltip(msg));
            } else {
                lblErrorFn.setText("");
                lblErrorFn.setTooltip(null);
            }
        });
        
    // Desabilitar el boton de registrar cuando algunno de los campos es incorrecto
    
    BooleanBinding formularioInvalido = Bindings.createBooleanBinding(
    () -> {
        // Aquí ponemos las mismas comprobaciones que en los listeners
        boolean nickOk = User.checkNickName(txtNickname.getText());
        boolean emailOk = User.checkEmail(txtEmail.getText());
        boolean passOk = User.checkPassword(txtPassword.getText());
        boolean fechaOk = dpFecha.getValue() != null && User.isOlderThan(dpFecha.getValue(), 12);
        // El botón debe estar DESACTIVADO si alguno de estos es falso
        return !(nickOk && emailOk && passOk && fechaOk);
        }, 
        // Estos son los "disparadores": si cualquiera de estos cambia, se vuelve a calcular la fórmula
        txtNickname.textProperty(), 
        txtEmail.textProperty(), 
        txtPassword.textProperty(), 
        dpFecha.valueProperty()
    );

    // Vinculamos la propiedad disable del botón a nuestro cálculo
    btnRegistrar.disableProperty().bind(formularioInvalido);
}    

    @FXML
    private void handleRegistrar(ActionEvent event) {
        
        // 1. Limpiar mensajes previos
        lblErrorNick.setText("");
        lblErrorEmail.setText("");
        lblErrorPas.setText("");
        lblErrorFn.setText("");

        // Resetear colores por si el último fue verde (éxito)
        String estiloError = "-fx-text-fill: red;";
        lblErrorNick.setStyle(estiloError);
        lblErrorEmail.setStyle(estiloError);
        lblErrorPas.setStyle(estiloError);
        lblErrorFn.setStyle(estiloError);

        boolean hayError = false;

        // 2. Obtener datos
        String nick = txtNickname.getText();
        String email = txtEmail.getText();
        String pass = txtPassword.getText(); 
        LocalDate fecha = dpFecha.getValue();

        // 3. Validar Nickname
        if (!User.checkNickName(nick)) {
            lblErrorNick.setText("El nickname debe tener entre 6 y 15 caracteres.");
            hayError = true;
        }

        // 4. Validar Email
        if (!User.checkEmail(email)) {
            lblErrorEmail.setText("El formato del email no es válido.");
            hayError = true;
        }

        // 5. Validar Password (el error más largo)
        if (!User.checkPassword(pass)) {
            lblErrorPas.setText("Minimo 8 caracteres: requiere mayuscula, minuscula, numero y simbolo.");
             hayError = true;
        }

        // 6. Validar Fecha
        if (fecha == null) {
            lblErrorFn.setText("Selecciona una fecha de nacimiento.");
            hayError = true;
        } else if (!User.isOlderThan(fecha, 12)) {
            lblErrorFn.setText("Debes ser mayor de 12 años.");
            hayError = true;
        }

        // 7. Registro si todo está OK
        if (!hayError) {
            try {
                SportActivityApp app = SportActivityApp.getInstance();

                // 1. Intentar el registro
                // Nota: Si usas un selector de avatar, deberías pasar la ruta (String) en lugar de null [cite: 185]
                boolean exitoRegistro = app.registerUser(nick, email, pass, fecha, (String)null);

                if (exitoRegistro) {
                    // 2. Iniciar sesión inmediatamente para activar el "CurrentUser" 
                    boolean loginOk = app.login(nick, pass);

                    if (loginOk) {
                        lblErrorFn.setStyle("-fx-text-fill: green;");
                        lblErrorFn.setText("¡Registro e inicio de sesión con éxito!");
                        SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
                        // 3. Cambiar a la pantalla principal
                       // Stage stage = (Stage) btnRegistrar.getScene().getWindow();
                      //  Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));
                       // stage.setScene(new Scene(root));
                     //   stage.setTitle("Running la Safor - Mi Perfil");
                      //  stage.show();
                    } else {
                        lblErrorFn.setText("Error al iniciar sesión tras el registro.");
                    }
                } else {
                    // El nickname es el identificador único y no puede repetirse [cite: 46, 183]
                    lblErrorNick.setText("Este nickname ya está en uso. Elige otro.");
                }
            } catch (Exception e) {
                lblErrorFn.setText("Error crítico de base de datos o de carga de vista.");
                e.printStackTrace();
                e.printStackTrace();
            }
        }
    
    }
    @FXML
    private void btnAbrirSelector(ActionEvent event) {
        try {
            // 1. Abrimos la ventana de los avatares
            FXMLLoader loader = new FXMLLoader(getClass().getResource("SelectorAvatar.fxml"));
            Parent root = loader.load();
            
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Elige tu avatar");
            
            // 2. Bloqueamos la ventana de atrás hasta que elija uno
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait(); 
            
            // 3. ¡ESTO ES LO IMPORTANTE! 
            // Cuando se cierra la ventana, miramos qué hay en DatosCompartidos
            if (DatosCompartidos.avatarElegido != null) {
                imgPerfil.setImage(DatosCompartidos.avatarElegido);
            }
            
        } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
