package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import upv.ipc.sportlib.Activity;

public class EstadisticasController implements Initializable {

    
    @FXML private Label lblNombreRuta;
    @FXML private Label lblDistancia;
    @FXML private Label lblDuracion;
    @FXML private Label lblVelocidad;
    @FXML private Label lblRitmo;

    
    @FXML private Label lblDesnivelPositivo;
    @FXML private Label lblDesnivelNegativo;
    @FXML private Label lblAltitudMinima;
    @FXML private Label lblAltitudMaxima;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        lblNombreRuta.setText("Cargando...");
        lblDistancia.setText("-- km");
        lblDuracion.setText("--:--:--");
        lblVelocidad.setText("-- km/h");
        lblRitmo.setText("-- min/km");
        
        
        lblDesnivelPositivo.setText("-- m");
        lblDesnivelNegativo.setText("-- m");
        lblAltitudMinima.setText("-- m");
        lblAltitudMaxima.setText("-- m");
    }

    /**
     * Recibe la actividad y rellena todos los campos de la pantalla.
     */
    public void setActividad(Activity actividad) {
        if (actividad == null) {
            lblNombreRuta.setText("Error: Actividad nula");
            return;
        }

        
        String nombre = actividad.getName();
        lblNombreRuta.setText((nombre != null && !nombre.isEmpty()) ? nombre : "Ruta sin nombre");

       
        double metros = actividad.getTotalDistance();
        double km = metros / 1000.0;
        lblDistancia.setText(String.format("%.2f km", km));

        
        long totalSegundos = actividad.getDuration().getSeconds();
        long horas = totalSegundos / 3600;
        long minutos = (totalSegundos % 3600) / 60;
        long segundos = totalSegundos % 60;
        lblDuracion.setText(String.format("%02d:%02d:%02d", horas, minutos, segundos));

       
        if (totalSegundos > 0 && km > 0) {
            double horasTotales = totalSegundos / 3600.0;
            double velocidad = km / horasTotales;
            lblVelocidad.setText(String.format("%.1f km/h", velocidad));
            
            double minutosPorKm = (totalSegundos / 60.0) / km;
            int minRitmo = (int) minutosPorKm;
            int segRitmo = (int) ((minutosPorKm - minRitmo) * 60);
            lblRitmo.setText(String.format("%02d:%02d min/km", minRitmo, segRitmo));
        } else {
            lblVelocidad.setText("0.0 km/h");
            lblRitmo.setText("00:00 min/km");
        }

      
        double gain = actividad.getElevationGain();
        double loss = actividad.getElevationLoss();
        
        
        lblDesnivelPositivo.setText(String.format("+%.0f m", gain));
        lblDesnivelNegativo.setText(String.format("-%.0f m", loss));
        
        double minElevation = actividad.getMinElevation();
        double maxElevation = actividad.getMaxElevation();
        
        lblAltitudMinima.setText(String.format("%.0f m", minElevation));
        lblAltitudMaxima.setText(String.format("%.0f m", maxElevation));

    }
}