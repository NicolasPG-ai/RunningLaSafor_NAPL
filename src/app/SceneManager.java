package app;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;
import mapademo.ConfiguracionController;
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;


//IA: Clase auxiliar para centralizar el cambio de escenas 
//y aplicar idioma/tema de forma común.
public class SceneManager {

    private static Stage primaryStage;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static void loadScene(String fxmlPath) {
        try {
            
            Preferences prefs = Preferences.userNodeForPackage(ConfiguracionController.class);
            String idioma = prefs.get(getClaveIdiomaUsuario(), "Español");

            
            Locale locale = idioma.equals("English")
                    ? Locale.forLanguageTag("en")
                    : Locale.forLanguageTag("es");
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

            primaryStage.show();
            primaryStage.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error crítico al inicializar la escena: " + fxmlPath);
        }
    }
    
    /**
     * Devuelve el ResourceBundle actual basado en las preferencias guardadas del usuario.
     */
    public static ResourceBundle getBundle() {
        Preferences prefs = Preferences.userNodeForPackage(ConfiguracionController.class);
        String idioma = prefs.get(getClaveIdiomaUsuario(), "Español");

        Locale locale = idioma.equals("English")
                ? Locale.forLanguageTag("en")
                : Locale.forLanguageTag("es");

        return ResourceBundle.getBundle("mapademo.mensajes", locale);
    }
    
    private static String getNickUsuarioActual() {
        try {
            User user = SportActivityApp.getInstance().getCurrentUser();
            if (user == null) {
                return "default";
            }
            return user.getNickName();
        } catch (Exception e) {
            return "default";
        }
    }

    private static String getClaveIdiomaUsuario() {
        return ConfiguracionController.KEY_IDIOMA + "_" + getNickUsuarioActual();
    }
}