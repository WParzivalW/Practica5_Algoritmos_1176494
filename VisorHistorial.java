package eightoff;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.ListCell;

/**
 * @author Deniz
 */
public class VisorHistorial extends VBox {
    private ListView<String> listaMovimientos;
    private Button btnAnterior;
    private Button btnSiguiente;
    private Button btnAplicarEstado;
    private Button btnCerrarVisor;
    private Label lblEstado;
    private int posicionActual = -1; 
    private int totalMovimientos = 0;
    
    private VisorHistorialListener listener;
    
    public interface VisorHistorialListener {
        void onMovimientoSeleccionado(int posicion);
        void onAplicarEstado(int posicion);
        void onCerrarVisor();
    }
    
    public VisorHistorial() {
        inicializarComponentes();
        configurarEstilos();
    }
    
    private void inicializarComponentes() {
        this.setSpacing(10);
        this.setPadding(new Insets(15));
        this.setPrefWidth(280);
        this.setMinWidth(280);
        this.setMaxWidth(280);
        
        Label titulo = new Label("HISTORIAL DE MOVIMIENTOS");
        titulo.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        titulo.setTextFill(Color.WHITE);
        titulo.setAlignment(Pos.CENTER);
        titulo.setMaxWidth(Double.MAX_VALUE);
        
        lblEstado = new Label("Estado: Modo Juego");
        lblEstado.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        lblEstado.setTextFill(Color.LIGHTGREEN);
        lblEstado.setWrapText(true);
        
        listaMovimientos = new ListView<>();
        listaMovimientos.setPrefHeight(350);
        listaMovimientos.setStyle("-fx-background-color: rgba(255,255,255,0.9); -fx-border-color: white; -fx-border-width: 2;");
        
        listaMovimientos.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-padding: 8; -fx-font-size: 11;");
                    
                    if (getIndex() == posicionActual) {
                        setStyle("-fx-padding: 8; -fx-font-size: 11; -fx-background-color: #ffd700; -fx-font-weight: bold;");
                    }
                }
            }
        });
        
        listaMovimientos.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.intValue() >= 0) {
                seleccionarMovimiento(newVal.intValue());
            }
        });
        
        HBox botonesNavegacion = new HBox(5);
        botonesNavegacion.setAlignment(Pos.CENTER);
        
        btnAnterior = new Button("◀ Anterior");
        btnAnterior.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        btnAnterior.setPrefWidth(130);
        btnAnterior.setOnAction(e -> navegarAnterior());
        
        btnSiguiente = new Button("Siguiente ▶");
        btnSiguiente.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        btnSiguiente.setPrefWidth(130);
        btnSiguiente.setOnAction(e -> navegarSiguiente());
        
        botonesNavegacion.getChildren().addAll(btnAnterior, btnSiguiente);
        
        btnAplicarEstado = new Button("Continuar desde aquí");
        btnAplicarEstado.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        btnAplicarEstado.setMaxWidth(Double.MAX_VALUE);
        btnAplicarEstado.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnAplicarEstado.setOnAction(e -> aplicarEstado());
        
        btnCerrarVisor = new Button("Volver a Modo Juego");
        btnCerrarVisor.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        btnCerrarVisor.setMaxWidth(Double.MAX_VALUE);
        btnCerrarVisor.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        btnCerrarVisor.setOnAction(e -> cerrarVisor());
        
        this.getChildren().addAll(
            titulo,
            lblEstado,
            new Label("Movimientos realizados:") {{
                setTextFill(Color.WHITE);
                setFont(Font.font("Arial", FontWeight.NORMAL, 11));
            }},
            listaMovimientos,
            botonesNavegacion,
            btnAplicarEstado,
            btnCerrarVisor
        );
        
        actualizarBotones();
    }
    
    private void configurarEstilos() {
        this.setStyle("-fx-background-color: rgba(45, 80, 22, 0.95); " +
                     "-fx-border-color: white; -fx-border-width: 3; " +
                     "-fx-border-radius: 5; -fx-background-radius: 5;");
    }
    
    public void setListener(VisorHistorialListener listener) {
        this.listener = listener;
    }
    
    public void actualizarHistorial(ListaDoble<Movimiento> historial) {
        listaMovimientos.getItems().clear();
        totalMovimientos = 0;
        
        if (historial.getInicio() == null) {
            lblEstado.setText("Estado: Sin movimientos");
            actualizarBotones();
            return;
        }
        
        NodoDoble<Movimiento> actual = historial.getInicio();
        int contador = 1;
        
        while (actual != null) {
            Movimiento mov = actual.getInfo();
            String descripcion = construirDescripcionMovimiento(contador, mov);
            listaMovimientos.getItems().add(descripcion);
            totalMovimientos++;
            contador++;
            actual = actual.getSig();
        }
        
        actualizarBotones();
    }
    
    private String construirDescripcionMovimiento(int numero, Movimiento mov) {
        String origen = formatearUbicacion(mov.getOrigen());
        String destino = formatearUbicacion(mov.getDestino());
        
        if (mov.esMovimientoMultiple()) {
            return String.format("%d. %d cartas: %s → %s", 
                numero, mov.getNumCartas(), origen, destino);
        } else {
            return String.format("%d. %s: %s → %s", 
                numero, mov.getCarta().toString(), origen, destino);
        }
    }
    
    private String formatearUbicacion(String ubicacion) {
        String[] partes = ubicacion.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]) + 1;
        
        switch (tipo) {
            case "columna": return "Col " + index;
            case "reserva": return "Res " + index;
            case "fundacion": return "Fund " + index;
            default: return ubicacion;
        }
    }
    
    private void navegarAnterior() {
        if (posicionActual > -1) {
            posicionActual--;
            actualizarVisualizacion();
        }
    }
    
    private void navegarSiguiente() {
        if (posicionActual < totalMovimientos - 1) {
            posicionActual++;
            actualizarVisualizacion();
        }
    }
    
    private void seleccionarMovimiento(int posicion) {
        posicionActual = posicion;
        actualizarVisualizacion();
    }
    
    private void actualizarVisualizacion() {
        listaMovimientos.refresh();
        
        if (posicionActual == -1) {
            lblEstado.setText("Estado: Inicio del juego");
        } else if (posicionActual == totalMovimientos - 1) {
            lblEstado.setText("Estado: Última jugada (actual)");
        } else {
            lblEstado.setText(String.format("Estado: Movimiento %d de %d", 
                posicionActual + 1, totalMovimientos));
        }
        
        actualizarBotones();
        
        if (listener != null) {
            listener.onMovimientoSeleccionado(posicionActual);
        }
    }
    
    private void actualizarBotones() {
        btnAnterior.setDisable(posicionActual <= -1);
        btnSiguiente.setDisable(posicionActual >= totalMovimientos - 1);
        btnAplicarEstado.setDisable(posicionActual == totalMovimientos - 1);
    }
    
    private void aplicarEstado() {
        if (listener != null) {
            listener.onAplicarEstado(posicionActual);
        }
    }
    
    private void cerrarVisor() {
        if (listener != null) {
            listener.onCerrarVisor();
        }
    }
    
    public void setPosicionActual(int posicion) {
        this.posicionActual = posicion;
        if (posicion >= 0 && posicion < totalMovimientos) {
            listaMovimientos.getSelectionModel().select(posicion);
        }
        actualizarVisualizacion();
    }
    
    public int getPosicionActual() {
        return posicionActual;
    }
    
    public void resetearPosicion() {
        posicionActual = totalMovimientos - 1;
        actualizarVisualizacion();
    }
}