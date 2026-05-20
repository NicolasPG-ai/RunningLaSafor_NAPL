/*
 * ============================================================
 * PROYECTO EJEMPLO – IPC 2026
 * Asignatura: Interfaces Persona-Computador
 * Universitat Politècnica de València
 * ============================================================
 */
package mapademo;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.control.Label;
import app.SceneManager;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.shape.Polyline;
import upv.ipc.sportlib.*;
import javafx.scene.shape.StrokeLineJoin;
import java.util.Arrays;
import upv.ipc.sportlib.Annotation;
import upv.ipc.sportlib.AnnotationType;
import upv.ipc.sportlib.GeoPoint;
import javafx.scene.shape.Line;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import upv.ipc.sportlib.MapRegion;
import javafx.scene.control.ColorPicker;

// --- NUEVOS IMPORTS PARA LA GRÁFICA (TAREA 8) ---
import javafx.scene.chart.AreaChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;

public class FXMLDocumentController implements Initializable {

    private Group zoomGroup;
    private Pane mapPane;
    private ContextMenu mapContextMenu;
    private boolean insertionMode = false;
    private Activity actividadSeleccionada;
    private MapProjection proyeccionActual;
    
    @FXML private Label welcomeLabel;
    private SportActivityApp app;

    @FXML private ListView<Activity> map_listview;
    @FXML private ScrollPane map_scrollpane;
    @FXML private Slider zoom_slider;
    private MenuButton map_pin;

    @FXML private Label mousePosition;
    @FXML private SplitPane splitPane;
    @FXML private MenuButton menuPerfil;
    
    // --- NUEVAS VARIABLES DEL FXML (TAREA 8) ---
    @FXML private AreaChart<Number, Number> graficaElevacion;
    @FXML private NumberAxis ejeXDistancia;
    @FXML private NumberAxis ejeYAltitud;
    @FXML
    private Button btnImportarGPX;
    @FXML
    private Button btnVerEstadisticas;

    @FXML
    void zoomIn(ActionEvent event) {
        double sliderVal = zoom_slider.getValue();
        zoom_slider.setValue(sliderVal + 0.1);
    }

    @FXML
    void zoomOut(ActionEvent event) {
        double sliderVal = zoom_slider.getValue();
        zoom_slider.setValue(sliderVal - 0.1);
    }

    private void zoom(double scaleValue) {
        double scrollH = map_scrollpane.getHvalue();
        double scrollV = map_scrollpane.getVvalue();
        zoomGroup.setScaleX(scaleValue);
        zoomGroup.setScaleY(scaleValue);
        map_scrollpane.setHvalue(scrollH);
        map_scrollpane.setVvalue(scrollV);
    }

    @FXML
    void listClicked(MouseEvent event) {
        Activity itemSelected = map_listview.getSelectionModel().getSelectedItem();
        if (itemSelected == null) return;
        dibujarActividad(itemSelected);
    }

    private void buildMap(File imgFile) {
        if (!imgFile.exists()) {
            map_scrollpane.setContent(new Label("Imagen no encontrada: " + imgFile.getPath()));
            return;
        }

        Image img = new Image(imgFile.toURI().toString());
        double W = img.getWidth();
        double H = img.getHeight();

        mapPane = new Pane();
        mapPane.setPrefSize(W, H); 
        mapPane.setMinSize(W, H);  
        mapPane.setMaxSize(W, H);  

        ImageView iv = new ImageView(img);
        iv.setFitWidth(W);
        iv.setFitHeight(H);
        mapPane.getChildren().add(iv);

        mapPane.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                onMapRightClick(e.getX(), e.getY());
            } else if (e.getButton() == MouseButton.PRIMARY && insertionMode) {
                insertionMode = false;
                mapPane.setStyle(""); 
                addPoi(e.getX(), e.getY());
            }
        });

        zoomGroup = new Group();
        Group contentGroup = new Group();
        zoomGroup.getChildren().add(mapPane);
        contentGroup.getChildren().add(zoomGroup);

        double zoom = zoom_slider.getValue();
        zoomGroup.setScaleX(zoom);
        zoomGroup.setScaleY(zoom);

        map_scrollpane.setContent(contentGroup);
    }

    private void onMapRightClick(double x, double y) {
        if (actividadSeleccionada == null || proyeccionActual == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Sin actividad seleccionada");
            alert.setHeaderText("Selecciona una actividad");
            alert.setContentText("Primero selecciona una actividad para poder añadir anotaciones.");
            alert.showAndWait();
            return;
        }

        mapContextMenu.hide();

        final double clickX = x;
        final double clickY = y;

        mapContextMenu.getItems().get(0).setOnAction(e -> addAnnotationPoint(clickX, clickY));
        mapContextMenu.getItems().get(1).setOnAction(e -> addAnnotationText(clickX, clickY));
        mapContextMenu.getItems().get(2).setOnAction(e -> addAnnotationCircle(clickX, clickY));
        mapContextMenu.getItems().get(3).setOnAction(e -> addAnnotationLine(clickX, clickY));

        mapContextMenu.show(
            mapPane.getScene().getWindow(),
            mapPane.localToScreen(x, y).getX(),
            mapPane.localToScreen(x, y).getY()
        );
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        zoom_slider.setMin(0.5);   
        zoom_slider.setMax(1.5);   
        zoom_slider.setValue(1.0); 

        zoom_slider.valueProperty().addListener(
            (observable, oldVal, newVal) -> zoom((Double) newVal)
        );

        MenuItem miPoint  = new MenuItem("📍 Añadir punto");
        MenuItem miText   = new MenuItem("📝 Añadir texto");
        MenuItem miCircle = new MenuItem("⭕ Añadir círculo");
        MenuItem miLine   = new MenuItem("📏 Añadir línea");

        mapContextMenu = new ContextMenu(miPoint, miText, miCircle, miLine);    

        map_listview.setCellFactory(listView -> new ListCell<Activity>() {
            @Override
            protected void updateItem(Activity activity, boolean empty) {
                super.updateItem(activity, empty);
                if (empty || activity == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(activity.getName() + "\n"
                    + String.format("%.2f km", activity.getTotalDistance() / 1000.0)
                    + " · " + activity.getDuration());
                }
            }
        });

        buildMap(new File("maps/upv.jpg"));
        
        app = SportActivityApp.getInstance();
        cargarActividadesUsuario();

        User user = app.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Bienvenido, " + user.getNickName());
            cargarAvatarUsuario();
        } else {
            welcomeLabel.setText("Bienvenido");
            cargarAvatarUsuario();
        }
    }

    @FXML
    private void showPosition(MouseEvent event) {
        mousePosition.setText(
            "sceneX: " + (int) event.getSceneX() +
            ", sceneY: " + (int) event.getSceneY() + "\n" +
            "         X: " + (int) event.getX() +
            ",          Y: " + (int) event.getY()
        );
    }

    @FXML
    private void about(ActionEvent event) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Ayuda - Running La Safor");
        alert.setHeaderText("Proyecto IPC 2026 — Running La Safor");

        alert.setContentText(
            "Running La Safor es una aplicación para registrar, visualizar y analizar actividades deportivas al aire libre.\n\n"
            + "Funciones principales:\n"
            + "• Importar actividades desde ficheros GPX.\n"
            + "• Visualizar el trazado de la actividad sobre un mapa.\n"
            + "• Cambiar el mapa de visualización.\n"
            + "• Añadir nuevos mapas al sistema.\n"
            + "• Consultar el resumen mensual de actividades.\n"
            + "• Ver el historial de sesiones.\n"
            + "• Añadir anotaciones sobre el mapa: punto, texto, línea o círculo.\n\n"
            + "Consejos de uso:\n"
            + "• Utiliza ficheros GPX válidos.\n"
            + "• Al añadir un mapa, introduce exactamente las coordenadas que imprime el script Python.\n"
            + "• Las estadísticas de distancia, duración, desnivel y velocidad son calculadas por la librería IPC2026.\n\n"
            + "Proyecto IPC 2026 — Running La Safor"
        );

        alert.showAndWait();
    }

    private void addPoi(double x, double y) {
        Dialog<Poi> poiDialog = new Dialog<>();
        poiDialog.setTitle("Nuevo POI");
        poiDialog.setHeaderText("Introduce un nuevo POI");

        Stage dialogStage = (Stage) poiDialog.getDialogPane().getScene().getWindow();
        dialogStage.getIcons().add(new Image(getClass().getResourceAsStream("/resources/logo.png")));

        ButtonType okButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        poiDialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Nombre del POI");

        VBox vbox = new VBox(10, new Label("Nombre:"), nameField);
        poiDialog.getDialogPane().setContent(vbox);

        poiDialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButton) {
                return new Poi(nameField.getText().trim(), x, y);
            }
            return null;
        });

        Optional<Poi> result = poiDialog.showAndWait();
        if (result.isPresent()) {
            Poi poi = result.get();
            poi.setPosition(new Point2D(x, y));
            Text text = new Text(poi.getCode());
            text.setX(x);
            text.setY(y);
            mapPane.getChildren().add(text);
        }
    }

    @FXML
    private void cambiarMapa(ActionEvent event) {
        try {
            List<MapRegion> mapas = app.getMapRegions();

            if (mapas == null || mapas.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Sin mapas");
                alert.setHeaderText("No hay mapas registrados");
                alert.setContentText("Primero añade un mapa desde Mapas > Añadir mapa.");
                alert.showAndWait();
                return;
            }

            List<String> nombresMapas = new ArrayList<>();

            for (MapRegion mapa : mapas) {
                nombresMapas.add(mapa.getName());
            }

            ChoiceDialog<String> dialog = new ChoiceDialog<>(nombresMapas.get(0), nombresMapas);
            dialog.setTitle("Cambiar mapa");
            dialog.setHeaderText("Selecciona un mapa registrado");
            dialog.setContentText("Mapa:");

            Optional<String> resultado = dialog.showAndWait();

            if (resultado.isPresent()) {
                String nombreSeleccionado = resultado.get();

                MapRegion mapaSeleccionado = null;

                for (MapRegion mapa : mapas) {
                    if (mapa.getName().equals(nombreSeleccionado)) {
                        mapaSeleccionado = mapa;
                        break;
                    }
                }

                if (mapaSeleccionado == null) {
                    mostrarError("No se ha encontrado el mapa seleccionado.");
                    return;
                }

                File imgFile = new File(mapaSeleccionado.getImagePath());

                if (!imgFile.exists()) {
                    mostrarError("No se encuentra la imagen del mapa:\n" + mapaSeleccionado.getImagePath());
                    return;
                }

                buildMap(imgFile);

                actividadSeleccionada = null;
                proyeccionActual = null;

                if (map_listview != null) {
                    map_listview.getSelectionModel().clearSelection();
                }

                if (graficaElevacion != null) {
                    graficaElevacion.getData().clear();
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Mapa cargado");
                alert.setHeaderText("Mapa cargado correctamente");
                alert.setContentText("Se ha cargado el mapa: " + mapaSeleccionado.getName());
                alert.showAndWait();
            }

        } catch (Exception e) {
            e.printStackTrace();
            mostrarError("No se pudo cambiar el mapa:\n" + e.getMessage());
        }
    }

    private void addCircle(double x, double y) {
        Circle circle = new Circle(10, Color.RED); 
        circle.setCenterX(x);
        circle.setCenterY(y);
        mapPane.getChildren().add(circle); 
    }

    @FXML
    private void abrirPerfil(ActionEvent event) {
        try {
            SceneManager.loadScene("/mapademo/EditarPerfil.fxml");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error al cargar la pantalla de perfil.");
        }
    }

    @FXML
    private void abrirConfiguracion(ActionEvent event) {
        System.out.println("Abrir configuración");
    }

    @FXML
    private void logout(ActionEvent event) {
        try {
            SportActivityApp.getInstance().logout();
            SceneManager.loadScene("/login/Login.fxml");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void cargarAvatarUsuario() {
        User user = app.getCurrentUser();
        if (user == null) {
            menuPerfil.setText("Perfil");
            menuPerfil.setGraphic(null);
            return;
        }
        
        Image image = user.getAvatar();
        if (image == null) {
            image = DatosCompartidos.avatarElegido;
        }
        if (image == null) {
            menuPerfil.setText("Perfil");
            menuPerfil.setGraphic(null);
            return;
        }

        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(32);
        imageView.setFitHeight(32);
        imageView.setPreserveRatio(false);

        Circle clip = new Circle(16, 16, 16);
        imageView.setClip(clip);

        menuPerfil.setText("");
        menuPerfil.setGraphic(imageView);
    }
    
    @FXML
    private void importarGPX(ActionEvent event) {
        try {
            FileChooser fc = new FileChooser();
            fc.setTitle("Seleccionar fichero GPX");
            fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Ficheros GPX", "*.gpx"));

            File gpxFile = fc.showOpenDialog(map_scrollpane.getScene().getWindow());
            if (gpxFile == null) return;

            Activity activity = app.importActivity(gpxFile);
            map_listview.getItems().add(activity);
            map_listview.getSelectionModel().select(activity);
            
            dibujarActividad(activity);
            
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudo importar o leer el GPX");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
    
    private void dibujarActividad(Activity activity) {
        // ==========================================
        // 1. DIBUJAR LA GRÁFICA DE ELEVACIÓN PRIMERO
        // ==========================================
        graficaElevacion.getData().clear(); 
        
        actividadSeleccionada = activity;
        
        // ¡CORRECCIÓN! Forzamos a recalcular los ejes para que la montaña cambie de forma
        ejeXDistancia.setAutoRanging(true);
        ejeYAltitud.setAutoRanging(true);
        
        // ¡TRUCO DE ORO! Le decimos a JavaFX que NO fuerce el eje Y a empezar en 0.
        // Así las montañas se verán con mucho más detalle y contraste.
        ejeYAltitud.setForceZeroInRange(false);
        
        XYChart.Series<Number, Number> series = new XYChart.Series<>();

        double distanciaAcumuladaMetros = 0.0;
        List<TrackPoint> puntos = activity.getTrackPoints();
        
        // Lista para guardar los kilómetros de cada punto (necesaria para Tarea 11)
        java.util.List<Double> distanciasKm = new java.util.ArrayList<>();

        if (puntos != null && !puntos.isEmpty()) {
            TrackPoint puntoAnterior = puntos.get(0);
            
            for (TrackPoint puntoActual : puntos) {
                distanciaAcumuladaMetros += puntoAnterior.distanceTo(puntoActual);
                double kmActuales = distanciaAcumuladaMetros / 1000.0;
                
                series.getData().add(new XYChart.Data<>(kmActuales, puntoActual.getElevation()));
                distanciasKm.add(kmActuales); // Guardamos la correspondencia de km
                
                puntoAnterior = puntoActual;
            }
        }
        graficaElevacion.getData().add(series);

        // ==========================================
        // 2. DIBUJAR LA RUTA EN EL MAPA VISUAL (TAREA 12 - Mapa de calor)
        // ==========================================
        MapRegion region = activity.getSuggestedMap();

        if (region == null) {
            System.out.println("No hay mapa sugerido para esta actividad.");
            return;
        }

        // Carga el mapa
        buildMap(new File(region.getImagePath()));
        Image imagenMapa = new Image(new File(region.getImagePath()).toURI().toString());

        // Limpieza de líneas anteriores (Polyline del código viejo, Circle, y Line del nuevo mapa de calor)
        mapPane.getChildren().removeIf(node -> node instanceof Text || node instanceof Circle || node instanceof javafx.scene.shape.Line);

        // Proyección
        MapProjection projection = new MapProjection(region, imagenMapa.getWidth(), imagenMapa.getHeight());
        proyeccionActual = projection;
        // --- INICIO CÓDIGO MAPA DE CALOR ---
        
        // 1. Buscamos la velocidad máxima y mínima para crear nuestra escala
        double minSpeed = Double.MAX_VALUE;
        double maxSpeed = Double.MIN_VALUE;

        // Necesitamos al menos 2 puntos para poder calcular velocidades
        if (puntos != null && puntos.size() > 1) {
            for (int i = 0; i < puntos.size() - 1; i++) {
                double velocidadSegmento = puntos.get(i).speedTo(puntos.get(i+1));
                if (velocidadSegmento < minSpeed) minSpeed = velocidadSegmento;
                if (velocidadSegmento > maxSpeed) maxSpeed = velocidadSegmento;
            }

            // Evitamos división por cero si la ruta es totalmente plana o velocidad constante
            if (maxSpeed == minSpeed) maxSpeed = minSpeed + 1.0;

            // 2. Dibujamos cada pequeño segmento con su color
            for (int i = 0; i < puntos.size() - 1; i++) {
                TrackPoint tp1 = puntos.get(i);
                TrackPoint tp2 = puntos.get(i+1);

                Point2D p1 = projection.project(tp1);
                Point2D p2 = projection.project(tp2);

                javafx.scene.shape.Line segmento = new javafx.scene.shape.Line(p1.getX(), p1.getY(), p2.getX(), p2.getY());
                segmento.setStrokeWidth(4); // Un poco más grueso para que se vea bien el color
                segmento.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

                double velocidad = tp1.speedTo(tp2);
                
                // Calculamos en qué punto de la escala (de 0.0 a 1.0) está esta velocidad
                double normalizado = (velocidad - minSpeed) / (maxSpeed - minSpeed);

                // Interpolamos: 0.0 (lento) será ROJO, 1.0 (rápido) será VERDE
                Color colorTramo = Color.RED.interpolate(Color.GREEN, normalizado);
                segmento.setStroke(colorTramo);

                mapPane.getChildren().add(segmento);
            }
        }
        // --- FIN CÓDIGO MAPA DE CALOR ---

        Point2D pInicio = projection.project(activity.getStartPoint());
        Point2D pFin = projection.project(activity.getEndPoint());

        Circle cInicio = new Circle(pInicio.getX(), pInicio.getY(), 7, Color.GREEN);
        Circle cFin = new Circle(pFin.getX(), pFin.getY(), 7, Color.RED);
        
        // ==========================================
        // 3. TAREA 11: INTERACTIVIDAD GRÁFICA -> MAPA
        // ==========================================
        // Creamos el "puntero" que se moverá por la ruta persiguiendo al ratón
        Circle marcadorInteractivo = new Circle(0, 0, 8, Color.ORANGE);
        marcadorInteractivo.setStroke(Color.WHITE);
        marcadorInteractivo.setStrokeWidth(2);
        marcadorInteractivo.setVisible(false); // Oculto hasta que el ratón entre en la gráfica

        // Añadimos las chinchetas y el marcador al mapa (las líneas ya se añadieron en el bucle)
        mapPane.getChildren().addAll(cInicio, cFin, marcadorInteractivo);
        pintarAnotaciones(activity, projection);
        
        // Evento: Mover el ratón por la gráfica
        graficaElevacion.setOnMouseMoved(event -> {
            // Convertimos la posición del ratón en la pantalla a Kilómetros (Eje X)
            double ratonX = event.getX();
            double xEnEjeLocal = ejeXDistancia.sceneToLocal(graficaElevacion.localToScene(ratonX, 0)).getX();
            Number kmSeleccionado = ejeXDistancia.getValueForDisplay(xEnEjeLocal);

            if (kmSeleccionado != null && !puntos.isEmpty()) {
                double targetKm = kmSeleccionado.doubleValue();
                
                // Buscamos cuál es el TrackPoint más cercano a los kilómetros apuntados por el ratón
                int indiceMasCercano = 0;
                double diferenciaMinima = Double.MAX_VALUE;
                
                for (int i = 0; i < distanciasKm.size(); i++) {
                    double diferencia = Math.abs(distanciasKm.get(i) - targetKm);
                    if (diferencia < diferenciaMinima) {
                        diferenciaMinima = diferencia;
                        indiceMasCercano = i;
                    }
                }
                
                // Traducimos el punto GPS exacto a píxeles y movemos nuestro círculo naranja ahí
                TrackPoint tpCercano = puntos.get(indiceMasCercano);
                Point2D pixel = projection.project(tpCercano);
                marcadorInteractivo.setCenterX(pixel.getX());
                marcadorInteractivo.setCenterY(pixel.getY());
                marcadorInteractivo.setVisible(true);
            }
        });

        // Evento: Cuando sacas el ratón de la gráfica, el círculo naranja desaparece
        graficaElevacion.setOnMouseExited(event -> {
            marcadorInteractivo.setVisible(false);
        });

        // ==========================================
        // 4. CENTRAR LA VISTA DEL SCROLLPANE
        // ==========================================
        double centroX = (pInicio.getX() + pFin.getX()) / 2;
        double centroY = (pInicio.getY() + pFin.getY()) / 2;
        map_scrollpane.setHvalue(centroX / imagenMapa.getWidth());
        map_scrollpane.setVvalue(centroY / imagenMapa.getHeight());
    }
    
    @FXML
    private void abrirResumenMensual(ActionEvent event) {
        try {
            SceneManager.loadScene("/mapademo/ResumenMensual.fxml");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error al cargar la pantalla de resumen mensual.");
        }
    }
    
    private void cargarActividadesUsuario() {
        try {
            map_listview.getItems().clear();
            for (Activity activity : app.getUserActivities()) {
                map_listview.getItems().add(activity);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void verEstadisticasActividad(ActionEvent event) {
        Activity activity = map_listview.getSelectionModel().getSelectedItem();
        if (activity == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Sin actividad seleccionada");
            alert.setHeaderText("Selecciona una actividad");
            alert.setContentText("Primero selecciona una actividad de la lista.");
            alert.showAndWait();
            return;
        }
        abrirVentanaEstadisticas(activity);
    }
    
    private void abrirVentanaEstadisticas(Activity activity) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/mapademo/Estadisticas.fxml"));
            Parent root = loader.load();
            EstadisticasController controller = loader.getController();
            controller.setActividad(activity);

            Stage stage = new Stage();
            stage.setTitle("Estadísticas del Entrenamiento");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("No se pudieron abrir las estadísticas");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }
    
    private void addAnnotationPoint(double x, double y) {
        try {
            String color = seleccionarColor("Nueva anotación de punto", Color.DODGERBLUE);

            if (color == null) {
                return;
            }

            GeoPoint punto = proyeccionActual.unproject(x, y);

            Annotation annotation = new Annotation(
                AnnotationType.POINT,
                "",
                color,
                2.0,
                Arrays.asList(punto)
            );

            app.addAnnotation(actividadSeleccionada, annotation);
            dibujarActividad(actividadSeleccionada);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private String seleccionarColor(String titulo, Color colorInicial) {
        Dialog<Color> dialog = new Dialog<>();
        dialog.setTitle(titulo);
        dialog.setHeaderText("Elige el color de la anotación");

        ButtonType okButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

        ColorPicker colorPicker = new ColorPicker(colorInicial);
        VBox vbox = new VBox(10, new Label("Color:"), colorPicker);
        dialog.getDialogPane().setContent(vbox);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButton) {
                return colorPicker.getValue();
            }
            return null;
        });

        Optional<Color> result = dialog.showAndWait();

        if (result.isPresent()) {
            return colorToHex(result.get());
        }

        return null;
    }

    private String colorToHex(Color color) {
        int r = (int) Math.round(color.getRed() * 255);
        int g = (int) Math.round(color.getGreen() * 255);
        int b = (int) Math.round(color.getBlue() * 255);

        return String.format("#%02X%02X%02X", r, g, b);
    }

    private Color colorDesdeTexto(String colorTexto, Color colorDefecto) {
        try {
            if (colorTexto != null && !colorTexto.isEmpty()) {
                return Color.web(colorTexto);
            }
        } catch (Exception e) {
            // Si el color guardado no es válido, usamos el color por defecto
        }

        return colorDefecto;
    }

    private void addAnnotationText(double x, double y) {
        try {
            Dialog<Annotation> dialog = new Dialog<>();
            dialog.setTitle("Nueva anotación de texto");
            dialog.setHeaderText("Introduce el texto de la anotación");

            ButtonType okButton = new ButtonType("Aceptar", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(okButton, ButtonType.CANCEL);

            TextField textField = new TextField();
            textField.setPromptText("Texto de la anotación");

            ColorPicker colorPicker = new ColorPicker(Color.BLACK);

            VBox vbox = new VBox(
                10,
                new Label("Texto:"),
                textField,
                new Label("Color:"),
                colorPicker
            );
            dialog.getDialogPane().setContent(vbox);

            dialog.setResultConverter(dialogButton -> {
                 if (dialogButton == okButton) {
                    String texto = textField.getText().trim();

                    if (texto.isEmpty()) {
                        return null;
                    }

                    try {
                        GeoPoint punto = proyeccionActual.unproject(x, y);

                        return new Annotation(
                            AnnotationType.TEXT,
                            texto,
                            colorToHex(colorPicker.getValue()),
                            2.0,
                            Arrays.asList(punto)
                        );

                    } catch (Exception e) {
                        e.printStackTrace();
                        return null;
                    }
                }
                return null;
            });

            Optional<Annotation> result = dialog.showAndWait();

            if (result.isPresent()) {
                app.addAnnotation(actividadSeleccionada, result.get());
                dibujarActividad(actividadSeleccionada);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addAnnotationCircle(double xCentro, double yCentro) {
        String color = seleccionarColor("Nueva anotación de círculo", Color.RED);

        if (color == null) {
            return;
        }

        mousePosition.setText("Haz clic en el borde del círculo");
        mapPane.setCursor(javafx.scene.Cursor.CROSSHAIR);

        mapPane.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                double xBorde = event.getX();
                double yBorde = event.getY();

                try {
                    GeoPoint centro = proyeccionActual.unproject(xCentro, yCentro);
                    GeoPoint borde = proyeccionActual.unproject(xBorde, yBorde);

                    Annotation annotation = new Annotation(
                        AnnotationType.CIRCLE,
                        "",
                        color,
                        3.0,
                        Arrays.asList(centro, borde)
                    );

                    app.addAnnotation(actividadSeleccionada, annotation);
                    dibujarActividad(actividadSeleccionada);

                } catch (Exception e) {
                    e.printStackTrace();
                    mostrarError("No se pudo crear el círculo.");
                }

                mousePosition.setText("");
                mapPane.setCursor(javafx.scene.Cursor.DEFAULT);
                restaurarEventosMapa();
            }
        });
    }
    
    private void pintarAnotaciones(Activity activity, MapProjection projection) {
        if (activity == null || activity.getAnnotations() == null) {
            return;
        }

        for (Annotation annotation : activity.getAnnotations()) {
            if (annotation.getGeoPoints() == null || annotation.getGeoPoints().isEmpty()) {
                continue;
            }

            GeoPoint geo = annotation.getGeoPoints().get(0);
            Point2D pixel = projection.project(geo);

            Color color = colorDesdeTexto(annotation.getColor(), Color.DODGERBLUE);

            double grosor = annotation.getStrokeWidth();
            if (grosor <= 0) {
                grosor = 2.0;
            }

            if (annotation.getType() == AnnotationType.POINT) {
                Circle punto = new Circle(pixel.getX(), pixel.getY(), 6);
                punto.setFill(color);
                punto.setStroke(Color.WHITE);
                punto.setStrokeWidth(2);
                mapPane.getChildren().add(punto);
            }

            if (annotation.getType() == AnnotationType.TEXT) {
                Text texto = new Text(pixel.getX(), pixel.getY(), annotation.getText());
                texto.setFill(color);
                texto.setStroke(Color.WHITE);
                texto.setStrokeWidth(0.4);
                mapPane.getChildren().add(texto);
            }

            if (annotation.getType() == AnnotationType.LINE && annotation.getGeoPoints().size() >= 2) {
                GeoPoint geo2 = annotation.getGeoPoints().get(1);
                Point2D pixel2 = projection.project(geo2);

                Line linea = new Line(
                    pixel.getX(),
                    pixel.getY(),
                    pixel2.getX(),
                    pixel2.getY()
                );

                linea.setStroke(color);
                linea.setStrokeWidth(grosor);
                mapPane.getChildren().add(linea);
            }

            if (annotation.getType() == AnnotationType.CIRCLE) {
                double radio = 25;

                if (annotation.getGeoPoints().size() >= 2) {
                    GeoPoint geoBorde = annotation.getGeoPoints().get(1);
                    Point2D pixelBorde = projection.project(geoBorde);
                    radio = pixel.distance(pixelBorde);
                }

                Circle circulo = new Circle(pixel.getX(), pixel.getY(), radio);
                circulo.setFill(Color.TRANSPARENT);
                circulo.setStroke(color);
                circulo.setStrokeWidth(grosor);
                mapPane.getChildren().add(circulo);
            }
        }
    }
    
    private void addAnnotationLine(double x1, double y1) {
         String color = seleccionarColor("Nueva anotación de línea", Color.BLUE);

        if (color == null) {
            return;
        }

        mousePosition.setText("Haz clic en el punto final de la línea");
        mapPane.setCursor(javafx.scene.Cursor.CROSSHAIR);

        mapPane.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                double x2 = event.getX();
                double y2 = event.getY();

                try {
                    GeoPoint inicio = proyeccionActual.unproject(x1, y1);
                    GeoPoint fin = proyeccionActual.unproject(x2, y2);

                    Annotation annotation = new Annotation(
                        AnnotationType.LINE,
                        "",
                        color,
                        3.0,
                        Arrays.asList(inicio, fin)
                    );

                    app.addAnnotation(actividadSeleccionada, annotation);
                    dibujarActividad(actividadSeleccionada);

                } catch (Exception e) {
                    e.printStackTrace();
                }
                mousePosition.setText("");
                mapPane.setCursor(javafx.scene.Cursor.DEFAULT);
                restaurarEventosMapa();
            }
        });
    }
    
    private void restaurarEventosMapa() {
        mapPane.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.SECONDARY) {
                onMapRightClick(e.getX(), e.getY());
            } else if (e.getButton() == MouseButton.PRIMARY && insertionMode) {
                insertionMode = false;
                mapPane.setStyle("");
                addPoi(e.getX(), e.getY());
            }
        });
    }
    @FXML
    private void abrirHistorialSesiones(ActionEvent event) {
        SceneManager.loadScene("/mapademo/Historial.fxml");
    }
    
    @FXML
    private void abrirAddMap(ActionEvent event) {
        SceneManager.loadScene("/mapademo/AddMap.fxml");
    }
    
    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

}
