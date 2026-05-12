/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package mapademo;

/**
 *
 * @author luisa
 */

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import upv.ipc.sportlib.SportActivityApp;


public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {

    SportActivityApp app = SportActivityApp.getInstance();
    int totalMapas = app.getMapRegions().size();

    System.out.println("Accediendo a la base de datos...");
    System.out.println("Se han encontrado " + totalMapas + " mapas predefinidos.");

    scene = new Scene(loadFXML("Registro"), 1100, 700);
    stage.setScene(scene);
    stage.setTitle("Running la Safor");
    stage.setResizable(false);
    stage.show();
}


    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return loader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
