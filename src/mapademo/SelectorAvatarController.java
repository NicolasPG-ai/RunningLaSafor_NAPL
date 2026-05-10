package mapademo;

import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

public class SelectorAvatarController {

    @FXML
    private void seleccionarAvatar(MouseEvent event) {
        // 1. Detectamos cuál de las 10 imágenes ha recibido el clic
        ImageView imgClicada = (ImageView) event.getSource();
        
        // 2. Guardamos la imagen de ese ImageView en nuestra clase puente
        DatosCompartidos.avatarElegido = imgClicada.getImage();
        
        // 3. Cerramos la ventanita automáticamente
        Stage stageActual = (Stage) imgClicada.getScene().getWindow();
        stageActual.close();
    }
}

