package app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;
import mapademo.ConfiguracionController;

public class SceneManager {

    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static void loadScene(String fxmlPath) {
    try {
        
        Preferences prefs = Preferences.userNodeForPackage(ConfiguracionController.class);
        String idioma = prefs.get(ConfiguracionController.KEY_IDIOMA, "Español");
        boolean modoOscuro = prefs.getBoolean(ConfiguracionController.KEY_MODO_OSCURO, false);

        
        Locale locale = idioma.equals("English") ? new Locale("en") : new Locale("es");
        ResourceBundle bundle = ResourceBundle.getBundle("mapademo.mensajes", locale);

        
        FXMLLoader loader = new FXMLLoader();
        loader.setResources(bundle);
        
        
        String rutaLimpia = fxmlPath.startsWith("/") ? fxmlPath.substring(1) : fxmlPath;
        java.net.URL fxmlUrl = ClassLoader.getSystemResource(rutaLimpia);
        if (fxmlUrl == null) {
            fxmlUrl = SceneManager.class.getResource(fxmlPath);
        }
        loader.setLocation(fxmlUrl);

        Parent root = loader.load();

       
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
        }

       
        scene.getStylesheets().clear(); 
        java.net.URL cssUrl = modoOscuro ? 
            ClassLoader.getSystemResource("mapademo/modo_oscuro.css") : 
            ClassLoader.getSystemResource("mapademo/modo_claro.css");
            
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.show();
        primaryStage.setMaximized(true);

    } catch (Exception e) {
        e.printStackTrace();
        System.err.println("Error crítico al inicializar la escena: " + fxmlPath);
    }
}
}
