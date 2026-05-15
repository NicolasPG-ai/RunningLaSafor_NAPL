package mapademo;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import upv.ipc.sportlib.Activity;

public class EstadisticasController implements Initializable {

    // Las etiquetas (Labels) que tendrás que poner en tu Scene Builder
    @FXML private Label lblNombreRuta;
    @FXML private Label lblDistancia;
    @FXML private Label lblDuracion;
    @FXML private Label lblVelocidad;
    @FXML private Label lblRitmo;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Al principio, dejamos todo con guiones por si tarda en cargar
        lblNombreRuta.setText("Cargando...");
        lblDistancia.setText("-- km");
        lblDuracion.setText("--:--:--");
        lblVelocidad.setText("-- km/h");
        lblRitmo.setText("-- min/km");
    }

    /**
     * Este es el método que recibe la ruta (Activity) desde fuera
     * y hace todas las matemáticas para rellenar la pantalla.
     */
    public void setActividad(Activity actividad) {
        if (actividad == null) {
            lblNombreRuta.setText("Error: Actividad nula");
            return;
        }

        // 1. Mostrar el Nombre
        String nombre = actividad.getName();
        lblNombreRuta.setText((nombre != null && !nombre.isEmpty()) ? nombre : "Ruta sin nombre");

        // 2. Calcular Distancia (Pasar de metros a kilómetros)
        double metros = actividad.getTotalDistance();
        double km = metros / 1000.0;
        lblDistancia.setText(String.format("%.2f km", km));

        // 3. Calcular Duración (Pasar de segundos a HH:mm:ss)
        long totalSegundos = actividad.getDuration().getSeconds();
        long horas = totalSegundos / 3600;
        long minutos = (totalSegundos % 3600) / 60;
        long segundos = totalSegundos % 60;
        lblDuracion.setText(String.format("%02d:%02d:%02d", horas, minutos, segundos));

        // 4. Calcular Velocidad y Ritmo (Solo si hay tiempo y distancia válidos)
        if (totalSegundos > 0 && km > 0) {
            // Velocidad = km / horas totales
            double horasTotales = totalSegundos / 3600.0;
            double velocidad = km / horasTotales;
            lblVelocidad.setText(String.format("%.1f km/h", velocidad));
            
            // Ritmo = minutos totales / km
            double minutosPorKm = (totalSegundos / 60.0) / km;
            int minRitmo = (int) minutosPorKm;
            int segRitmo = (int) ((minutosPorKm - minRitmo) * 60);
            lblRitmo.setText(String.format("%02d:%02d min/km", minRitmo, segRitmo));
        } else {
            lblVelocidad.setText("0.0 km/h");
            lblRitmo.setText("00:00 min/km");
        }
    }
}