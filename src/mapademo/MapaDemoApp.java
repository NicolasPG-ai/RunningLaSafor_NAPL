/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mapademo;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import upv.ipc.sportlib.SportActivityApp;
import app.SceneManager;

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
        

        SceneManager.init(stage);

        stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        stage.setTitle("Running La Safor");
        stage.setResizable(false);

        SceneManager.loadScene(SceneManager.INITIAL_SCENE);
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
    
}
