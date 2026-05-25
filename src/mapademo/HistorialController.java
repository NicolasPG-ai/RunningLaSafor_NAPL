package mapademo;

import app.SceneManager;
import java.net.URL;
import java.time.Duration;
import java.util.List;
import java.util.ResourceBundle;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import upv.ipc.sportlib.Session;
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;
import java.time.format.DateTimeFormatter;



public class HistorialController implements Initializable {

    @FXML
    private TableView<Session> tablaSesiones;

    @FXML
    private TableColumn<Session, String> colInicio;

    @FXML
    private TableColumn<Session, String> colFin;

    @FXML
    private TableColumn<Session, String> colDuracion;

    @FXML
    private TableColumn<Session, Integer> colImportadas;

    @FXML
    private TableColumn<Session, Integer> colVistas;

    @FXML
    private TableColumn<Session, Integer> colAnotaciones;

    @FXML
    private Label lblTotalSesiones;

    @FXML
    private Label lblTotalImportadas;

    @FXML
    private Label lblTotalVistas;

    @FXML
    private Label lblTotalAnotaciones;

    @FXML
    private Label lblTiempoTotal;
    
    
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    
    
    //IA: Configuración de tabla de historial de sesiones 
    //y cálculo de totales acumulados.
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        SportActivityApp app = SportActivityApp.getInstance();
        User u = app.getCurrentUser();

        if (u == null) {
            System.out.println(" No hay usuario logueado.");
            return;
        }

        List<Session> sesiones = app.getSessionsByUser(u);
        ObservableList<Session> datos = FXCollections.observableArrayList(sesiones);
        tablaSesiones.setItems(datos);


        colInicio.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getStartTime().format(FORMATO_FECHA_HORA)
            ));

        colFin.setCellValueFactory(c ->
            new SimpleStringProperty(
                c.getValue().getEndTime().format(FORMATO_FECHA_HORA)
            ));

        colDuracion.setCellValueFactory(c -> {
            Duration d = c.getValue().getDuration();
            long h = d.toHours();
            long m = d.toMinutesPart();
            long s = d.toSecondsPart();
            return new SimpleStringProperty(String.format("%02d:%02d:%02d", h, m, s));
        });


        colImportadas.setCellValueFactory(c ->
            new SimpleIntegerProperty(c.getValue().getImportedActivities()).asObject());

        colVistas.setCellValueFactory(c ->
            new SimpleIntegerProperty(c.getValue().getViewedActivities()).asObject());

        colAnotaciones.setCellValueFactory(c ->
            new SimpleIntegerProperty(c.getValue().getAnnotationsCreated()).asObject());

        
        lblTotalSesiones.setText("" + sesiones.size());
        lblTotalImportadas.setText("" + sesiones.stream().mapToInt(Session::getImportedActivities).sum());
        lblTotalVistas.setText("" + sesiones.stream().mapToInt(Session::getViewedActivities).sum());
        lblTotalAnotaciones.setText("" + sesiones.stream().mapToInt(Session::getAnnotationsCreated).sum());

        Duration total = sesiones.stream()
                .map(Session::getDuration)
                .reduce(Duration.ZERO, Duration::plus);

        long horas = total.toHours();
        long minutos = total.toMinutesPart();
        long segundos = total.toSecondsPart();

        lblTiempoTotal.setText(String.format("%02d:%02d:%02d", horas, minutos, segundos));
    }
    @FXML
    private void volver() {
        SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
}

}
