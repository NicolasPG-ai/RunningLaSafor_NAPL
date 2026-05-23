package mapademo;

import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import upv.ipc.sportlib.SportActivityApp;
import app.SceneManager;
import java.util.prefs.Preferences;

/**
 * Clase principal de arranque de la aplicación.
 * @author jose
 */
public class MapaDemoApp extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {

        SportActivityApp app = SportActivityApp.getInstance();

       
        int totalMapas = app.getMapRegions().size();
    
        System.out.println("✅ Accediendo a la base de datos...");
        System.out.println("✅ Se han encontrado " + totalMapas + " mapas predefinidos.");
        
        
        SceneManager.setPrimaryStage(stage);

        try {
            stage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));
        } catch (Exception e) {
            System.out.println("⚠️ No se pudo cargar el icono de la aplicación (revisa la ruta).");
        }
        
        stage.setTitle("Running La Safor");
        stage.setResizable(true);
        stage.setOnCloseRequest(event -> {
            try {
                if (SportActivityApp.getInstance().getCurrentUser() != null) {
                    SportActivityApp.getInstance().logout();
            }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        SceneManager.loadScene("/login/Login.fxml");
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}