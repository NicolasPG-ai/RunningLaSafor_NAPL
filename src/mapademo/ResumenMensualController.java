package mapademo;

import app.SceneManager;
import java.net.URL;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import upv.ipc.sportlib.Activity;
import upv.ipc.sportlib.SportActivityApp;
import upv.ipc.sportlib.User;
import java.util.TreeSet;

public class ResumenMensualController implements Initializable {

    @FXML private ComboBox<String> cbMes;
    @FXML private ComboBox<Integer> cbAnio;
    
    @FXML private Label lblDistanciaTotal;
    @FXML private Label lblTiempoTotal;
    @FXML private Label lblNumActividades;
    @FXML private Label lblRitmoMedio;
    @FXML private Label lblDesnivelPositivo;
    @FXML private Label lblDesnivelNegativo;

    private SportActivityApp app;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        app = SportActivityApp.getInstance();

        
        for (Month m : Month.values()) {
            cbMes.getItems().add(m.getDisplayName(TextStyle.FULL, new Locale("es", "ES")));
        }
        
        
        poblarAnios();

       
        List<Activity> actividades = app.getUserActivities();

        if (actividades != null && !actividades.isEmpty()) {
            LocalDate fechaPrimeraActividad = actividades.get(0).getStartTime().toLocalDate();
            cbMes.getSelectionModel().select(fechaPrimeraActividad.getMonthValue() - 1);
            cbAnio.getSelectionModel().select(Integer.valueOf(fechaPrimeraActividad.getYear()));
        } else {
            LocalDate hoy = LocalDate.now();
            cbMes.getSelectionModel().select(hoy.getMonthValue() - 1);
            cbAnio.getSelectionModel().select(Integer.valueOf(hoy.getYear()));
        }

        
        actualizarResumen();
    }

    /**
     * Este método hace el filtrado y las matemáticas. 
     * Debes conectarlo al evento "On Action" de los dos ComboBox en Scene Builder.
     */
    @FXML
    private void actualizarResumen() {
        User usuario = app.getCurrentUser();
        if (usuario == null) return;

        
        int mesBusqueda = cbMes.getSelectionModel().getSelectedIndex() + 1;
        Integer anioSeleccionado = cbAnio.getValue();

        if (anioSeleccionado == null) {
            return;
        }

        int anioBusqueda = anioSeleccionado;

        
        double sumaMetros = 0;
        long sumaSegundos = 0;
        double sumaDesnivelPositivo = 0;
        double sumaDesnivelNegativo = 0;
        int contador = 0;

       
        List<Activity> actividades = app.getUserActivities();
        
        if (actividades == null) {
            return;
        }

        for (Activity a : actividades) {
            LocalDate fechaActividad = a.getStartTime().toLocalDate();

           
            if (fechaActividad.getMonthValue() == mesBusqueda && fechaActividad.getYear() == anioBusqueda) {
                sumaMetros += a.getTotalDistance();
                sumaSegundos += a.getDuration().getSeconds();
                sumaDesnivelPositivo += a.getElevationGain();
                sumaDesnivelNegativo += a.getElevationLoss();
                contador++;
            }
        }

       
        lblNumActividades.setText(String.valueOf(contador));

       
        double totalKm = sumaMetros / 1000.0;
        lblDistanciaTotal.setText(String.format("%.2f km", totalKm));

       
        long h = sumaSegundos / 3600;
        long m = (sumaSegundos % 3600) / 60;
        long s = sumaSegundos % 60;
        lblTiempoTotal.setText(String.format("%02d:%02d:%02d", h, m, s));
        lblDesnivelPositivo.setText(String.format("%.0f m", sumaDesnivelPositivo));
        lblDesnivelNegativo.setText(String.format("%.0f m", sumaDesnivelNegativo));

        
        if (contador > 0 && totalKm > 0) {
            double ritmoMinutosTotal = (sumaSegundos / 60.0) / totalKm;
            int rMin = (int) ritmoMinutosTotal;
            int rSeg = (int) ((ritmoMinutosTotal - rMin) * 60);
            lblRitmoMedio.setText(String.format("%02d:%02d min/km", rMin, rSeg));
        } else {
            lblRitmoMedio.setText("--:-- min/km");
        }
    }
    
    @FXML
    private void volverAlMapa(ActionEvent event) {
        try {
            SceneManager.loadScene("/mapademo/FXMLDocument.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void poblarAnios() {
        List<Activity> actividades = app.getUserActivities();
        TreeSet<Integer> anios = new TreeSet<>();

        if (actividades != null) {
            for (Activity actividad : actividades) {
                if (actividad.getStartTime() != null) {
                    anios.add(actividad.getStartTime().toLocalDate().getYear());
                }
            }
        }

        int anioActual = LocalDate.now().getYear();
        for (int anio = anioActual - 3; anio <= anioActual + 1; anio++) {
            anios.add(anio);
        }


        cbAnio.setItems(FXCollections.observableArrayList(anios));
    }
}