/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import java.time.LocalDate; // Necesario para la fecha de nacimiento 
import javafx.event.ActionEvent; // Para los métodos de los botones
import javafx.fxml.FXML; // Fundamental para vincular con el FXML
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image; // Para manejar el avatar 

// Imports de la librería proporcionada
import upv.ipc.sportlib.SportActivityApp; // Instancia de la app [cite: 261]
import upv.ipc.sportlib.User; // Clase de usuario [cite: 182]

/**
 * FXML Controller class
 *
 * @author PJORBEL
 */
public class EditarPerfilController implements Initializable {

    @FXML
    private TextField nombre; // Nickname
    @FXML
    private TextField correo; // Email
    @FXML
    private PasswordField contraseña; // Password
    @FXML
    private DatePicker fecha; // BirthDate
    @FXML
    private ImageView avatar; // Avatar
    @FXML
    private Button cambiarAvatar;
    @FXML
    private Button cancelar;
    @FXML
    private Button guardar;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        SportActivityApp app = SportActivityApp.getInstance(); 
        User user = app.getCurrentUser(); 

        if (user != null) {
            nombre.setText(user.getNickName()); 
            nombre.setEditable(false);


            correo.setText(user.getEmail());

            contraseña.setText(user.getPassword());

            fecha.setValue(user.getBirthDate());
 
            if (user.getAvatar() != null) {
                avatar.setImage(user.getAvatar());
            }
        }
    } 
    
}
