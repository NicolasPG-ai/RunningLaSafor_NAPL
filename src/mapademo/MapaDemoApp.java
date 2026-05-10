/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mapademo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import upv.ipc.sportlib.SportActivityApp;

/**
 *
 * @author jose
 */
public class MapaDemoApp extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        SportActivityApp app = SportActivityApp.getInstance();
    
        // 2. Forzamos el acceso a los datos
        // Esto obliga a la librería a crear sportactivity.db si no existe
        int totalMapas = app.getMapRegions().size();
    
        System.out.println("✅ Accediendo a la base de datos...");
        System.out.println("✅ Se han encontrado " + totalMapas + " mapas predefinidos.");
        
        Parent root = FXMLLoader.load(getClass().getResource("Registro.fxml"));
        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        Scene scene = new Scene(root);
        stage.setTitle("Running la Safor - Registro de Usuario");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}
