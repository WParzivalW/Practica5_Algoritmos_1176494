package eightoff;

import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;


/**
 *
 * @author Deniz
 */
public class EightOffApp extends Application {
    private JuegoEightOff juego;
    private VBox[] columnasUI;
    private StackPane[] reservasUI;
    private StackPane[] fundacionesUI;
    private String cartaSeleccionada = null;
    private StackPane seleccionadaPane = null;
    private int numCartasSeleccionadas = 1; 
    private int posicionCartaSeleccionada = -1;
    private VisorHistorial visorHistorial;
    private boolean modoVisorActivo = false;
    private JuegoEightOff.EstadoJuego estadoTemporal = null;
    private Button btnAbrirHistorial;
    private BorderPane root;
    
    @Override
    public void start(Stage primaryStage) {
        juego = new JuegoEightOff();
        
        root = new BorderPane();
        root.setStyle("-fx-background-color: #2d5016;");
        root.setPadding(new Insets(10));
        
        HBox topArea = crearAreaSuperior();
        root.setTop(topArea);
        
        HBox centerArea = crearAreaColumnas();
        root.setCenter(centerArea);
        
        HBox bottomArea = crearAreaBotones();
        root.setBottom(bottomArea);
        
        // Crear visor de historial (inicialmente oculto)
        crearVisorHistorial();
        
        Scene scene = new Scene(root, 1500, 700); // Aumentado el ancho para el visor
        primaryStage.setTitle("Eight Off - Solitario");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        actualizarUI();
    }
    
    private void crearVisorHistorial() {
        visorHistorial = new VisorHistorial();
        
        visorHistorial.setListener(new VisorHistorial.VisorHistorialListener() {
            @Override
            public void onMovimientoSeleccionado(int posicion) {
                visualizarEstadoEnPosicion(posicion);
            }
            
            @Override
            public void onAplicarEstado(int posicion) {
                aplicarEstadoDelHistorial(posicion);
            }
            
            @Override
            public void onCerrarVisor() {
                cerrarVisorHistorial();
            }
        });
    }
    
    private void abrirVisorHistorial() {
        if (modoVisorActivo) return;
        
        estadoTemporal = juego.capturarEstado();
        modoVisorActivo = true;
        
        visorHistorial.actualizarHistorial(juego.getHistorialMovimientos());
        visorHistorial.resetearPosicion();
        
        root.setRight(visorHistorial);
        
        btnAbrirHistorial.setDisable(true);
        deshabilitarInteraccionTablero(true);
        
        actualizarUI();
    }
    
    private void cerrarVisorHistorial() {
        if (!modoVisorActivo) return;
        
        if (estadoTemporal != null) {
            juego.restaurarEstado(estadoTemporal);
            estadoTemporal = null;
        }
        
        modoVisorActivo = false;
        
        root.setRight(null);
        
        btnAbrirHistorial.setDisable(false);
        deshabilitarInteraccionTablero(false);
        
        actualizarUI();
    }
    
    private void visualizarEstadoEnPosicion(int posicion) {
        if (!modoVisorActivo) return;

        JuegoEightOff juegoTemp = new JuegoEightOff();

        juegoTemp.restaurarEstado(juego.getEstadoInicial());

        NodoDoble<Movimiento> actual = juego.getHistorialMovimientos().getInicio();
        int contador = 0;

        while (actual != null && contador <= posicion) {
            Movimiento mov = actual.getInfo();
            if (mov.esMovimientoMultiple()) {
                juegoTemp.moverMultiplesCartas(mov.getOrigen(), mov.getDestino(), mov.getNumCartas());
            } else {
                juegoTemp.moverCarta(mov.getOrigen(), mov.getDestino());
            }
            actual = actual.getSig();
            contador++;
        }

        visualizarTableroTemporal(juegoTemp);

        if (posicion >= 0) {
            resaltarMovimiento(posicion);
        }
    }
    
    private void visualizarTableroTemporal(JuegoEightOff juegoTemp) {
        for (int i = 0; i < 8; i++) {
            columnasUI[i].getChildren().clear();

            StackPane columnaStack = new StackPane();
            columnaStack.setAlignment(Pos.TOP_CENTER);
            columnaStack.setMinHeight(450);
            columnaStack.setMouseTransparent(true); // Desactivar interacción

            StackPane fondo = crearEspacioCarta("columna_" + i);
            fondo.setOpacity(0.3);
            columnaStack.getChildren().add(fondo);
            StackPane.setAlignment(fondo, Pos.TOP_CENTER);

            Nodo<Carta> nodo = juegoTemp.getColumnas()[i].getInicio();
            int cartaIndex = 0;
            while (nodo != null) {
                StackPane cartaUI = crearCartaUI(nodo.getInfo(), "columna_" + i);
                cartaUI.setMouseTransparent(true); // Desactivar interacción
                columnaStack.getChildren().add(cartaUI);

                StackPane.setAlignment(cartaUI, Pos.TOP_CENTER);
                StackPane.setMargin(cartaUI, new Insets(cartaIndex * 25, 0, 0, 0));

                nodo = nodo.getSig();
                cartaIndex++;
            }

            columnasUI[i].getChildren().add(columnaStack);
        }

        for (int i = 0; i < 8; i++) {
            reservasUI[i].getChildren().clear();
            Carta carta = obtenerUltimaCarta(juegoTemp.getReservas()[i]);
            if (carta != null) {
                StackPane cartaUI = crearCartaUI(carta, "reserva_" + i);
                cartaUI.setMouseTransparent(true);
                reservasUI[i].getChildren().add(cartaUI.getChildren().get(0));
                reservasUI[i].setStyle("-fx-border-color: #333; -fx-border-width: 2; " +
                                      "-fx-background-color: white; " +
                                      "-fx-background-radius: 5; -fx-border-radius: 5;");
            } else {
                reservasUI[i].setStyle("-fx-border-color: white; -fx-border-width: 2; " +
                                      "-fx-background-color: rgba(255,255,255,0.2); " +
                                      "-fx-background-radius: 5; -fx-border-radius: 5;");
            }
        }

        String[] palos = {"♠", "♥", "♦", "♣"};
        for (int i = 0; i < 4; i++) {
            fundacionesUI[i].getChildren().clear();
            Carta carta = obtenerUltimaCarta(juegoTemp.getFundaciones()[i]);
            if (carta != null) {
                StackPane cartaUI = crearCartaUI(carta, "fundacion_" + i);
                cartaUI.setMouseTransparent(true);
                fundacionesUI[i].getChildren().add(cartaUI.getChildren().get(0));
                fundacionesUI[i].setStyle("-fx-border-color: #333; -fx-border-width: 2; " +
                                         "-fx-background-color: white; " +
                                         "-fx-background-radius: 5; -fx-border-radius: 5;");
            } else {
                Label paloLabel = new Label(palos[i]);
                paloLabel.setFont(Font.font("Arial", FontWeight.BOLD, 30));
                paloLabel.setTextFill(Color.web("#2d5016"));
                paloLabel.setMouseTransparent(true);
                fundacionesUI[i].getChildren().add(paloLabel);
                fundacionesUI[i].setStyle("-fx-border-color: white; -fx-border-width: 2; " +
                                         "-fx-background-color: rgba(255,255,255,0.2); " +
                                         "-fx-background-radius: 5; -fx-border-radius: 5;");
            }
        }
    }
    
    private void resaltarMovimiento(int posicion) {
        NodoDoble<Movimiento> actual = juego.getHistorialMovimientos().getInicio();
        int contador = 0;
        
        while (actual != null && contador < posicion) {
            actual = actual.getSig();
            contador++;
        }
        
        if (actual == null) return;
        
        Movimiento mov = actual.getInfo();
        
        resaltarUbicacion(mov.getDestino(), Color.LIME); 
        resaltarUbicacion(mov.getOrigen(), Color.ORANGE); 
    }
    
    private void resaltarUbicacion(String ubicacion, Color color) {
        String[] partes = ubicacion.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]);
        
        String colorHex = String.format("#%02X%02X%02X",
            (int)(color.getRed() * 255),
            (int)(color.getGreen() * 255),
            (int)(color.getBlue() * 255));
        
        if (tipo.equals("columna")) {
            StackPane columnaStack = (StackPane) columnasUI[index].getChildren().get(0);
            int numCartas = columnaStack.getChildren().size();
            if (numCartas > 1) {
                StackPane ultimaCarta = (StackPane) columnaStack.getChildren().get(numCartas - 1);
                ultimaCarta.setStyle(ultimaCarta.getStyle() + 
                    "-fx-effect: dropshadow(gaussian, " + colorHex + ", 20, 0.9, 0, 0);");
            }
        } else if (tipo.equals("reserva")) {
            reservasUI[index].setStyle(reservasUI[index].getStyle() + 
                "-fx-effect: dropshadow(gaussian, " + colorHex + ", 20, 0.9, 0, 0);");
        } else if (tipo.equals("fundacion")) {
            fundacionesUI[index].setStyle(fundacionesUI[index].getStyle() + 
                "-fx-effect: dropshadow(gaussian, " + colorHex + ", 20, 0.9, 0, 0);");
        }
    }
    
    private void aplicarEstadoDelHistorial(int posicion) {
        if (!modoVisorActivo) return;
        
        juego.aplicarEstadoHasta(posicion);
        
        estadoTemporal = null;
        modoVisorActivo = false;
        root.setRight(null);
        btnAbrirHistorial.setDisable(false);
        deshabilitarInteraccionTablero(false);
        
        // Actualizar UI
        actualizarUI();
        
        mostrarMensaje("Estado Aplicado", 
            "El juego continúa desde el movimiento " + (posicion + 1), 
            Alert.AlertType.INFORMATION);
    }
    
    private void deshabilitarInteraccionTablero(boolean deshabilitar) {
        // Esta función controla si el tablero acepta clicks
        // Ya está manejado con setMouseTransparent en visualizarTableroTemporal
    }
    
    private HBox crearAreaSuperior() {
        HBox topArea = new HBox(20);
        topArea.setPadding(new Insets(10));
        topArea.setAlignment(Pos.CENTER);
        
        HBox reservasBox = new HBox(5);
        reservasBox.setAlignment(Pos.CENTER_LEFT);
        Label reservasLabel = new Label("Reservas:");
        reservasLabel.setTextFill(Color.WHITE);
        reservasLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        reservasBox.getChildren().add(reservasLabel);
        
        reservasUI = new StackPane[8];
        for (int i = 0; i < 8; i++) {
            reservasUI[i] = crearEspacioCarta("reserva_" + i);
            reservasBox.getChildren().add(reservasUI[i]);
        }
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        HBox fundacionesBox = new HBox(5);
        fundacionesBox.setAlignment(Pos.CENTER_RIGHT);
        Label fundacionesLabel = new Label("Fundaciones:");
        fundacionesLabel.setTextFill(Color.WHITE);
        fundacionesLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        fundacionesBox.getChildren().add(fundacionesLabel);
        
        fundacionesUI = new StackPane[4];
        String[] palos = {"♠", "♥", "♦", "♣"};
        for (int i = 0; i < 4; i++) {
            fundacionesUI[i] = crearEspacioCarta("fundacion_" + i);
            Label paloLabel = new Label(palos[i]);
            paloLabel.setFont(Font.font("Arial", FontWeight.BOLD, 30));
            paloLabel.setTextFill(Color.web("#2d5016"));
            paloLabel.setMouseTransparent(true);
            fundacionesUI[i].getChildren().add(paloLabel);
            fundacionesBox.getChildren().add(fundacionesUI[i]);
        }
        
        topArea.getChildren().addAll(reservasBox, spacer, fundacionesBox);
        return topArea;
    }
    
    private HBox crearAreaColumnas() {
        HBox centerArea = new HBox(5);
        centerArea.setPadding(new Insets(10));
        centerArea.setAlignment(Pos.CENTER);
        
        columnasUI = new VBox[8];
        for (int i = 0; i < 8; i++) {
            columnasUI[i] = new VBox(3);
            columnasUI[i].setAlignment(Pos.TOP_CENTER);
            columnasUI[i].setMinHeight(450);
            columnasUI[i].setPrefWidth(110);
            
            StackPane fondo = crearEspacioCarta("columna_" + i);
            fondo.setOpacity(0.3);
            columnasUI[i].getChildren().add(fondo);
            
            centerArea.getChildren().add(columnasUI[i]);
        }
        
        return centerArea;
    }
    
    private HBox crearAreaBotones() {
        HBox bottomArea = new HBox(15);
        bottomArea.setPadding(new Insets(10));
        bottomArea.setAlignment(Pos.CENTER);
        
        Button btnNuevoJuego = new Button("Nuevo Juego");
        btnNuevoJuego.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btnNuevoJuego.setOnAction(e -> nuevoJuego());
        
        
        Button btnPista = new Button("Pista");
        btnPista.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btnPista.setOnAction(e -> mostrarPista());
        
        btnAbrirHistorial = new Button("Ver Historial");
        btnAbrirHistorial.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btnAbrirHistorial.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
        btnAbrirHistorial.setOnAction(e -> abrirVisorHistorial());
        
        bottomArea.getChildren().addAll(btnNuevoJuego, btnPista, btnAbrirHistorial);
        return bottomArea;
    }
    
    private StackPane crearEspacioCarta(String id) {
        StackPane pane = new StackPane();
        pane.setMinSize(100, 140);
        pane.setPrefSize(100, 140);
        pane.setMaxSize(100, 140);
        pane.setStyle("-fx-border-color: white; -fx-border-width: 2; " +
                     "-fx-background-color: rgba(255,255,255,0.2); " +
                     "-fx-background-radius: 5; -fx-border-radius: 5;");
        pane.setUserData(id);
        
        pane.setOnMouseClicked(e -> {
            if (modoVisorActivo) return; // No permitir interacción en modo visor
            
            if (cartaSeleccionada == null) {
                seleccionarCarta(pane);
            } else {
                moverCartaA(pane);
            }
        });
        
        return pane;
    }
    
    private StackPane crearCartaUI(Carta carta, String id) {
        StackPane pane = new StackPane();
        pane.setMinSize(100, 140);
        pane.setPrefSize(100, 140);
        pane.setMaxSize(100, 140);
        pane.setUserData(id);
        
        pane.setOnMouseClicked(e -> {
            if (modoVisorActivo) return; 
            
            e.consume(); 
            if (cartaSeleccionada == null) {
                seleccionarCarta(pane);
            } else {
                moverCartaA(pane);
            }
        });
    
        Image imagenCarta = CartaImageLoader.obtenerImagenCarta(carta);

        if (imagenCarta != null) {
            ImageView imageView = new ImageView(imagenCarta);
            imageView.setFitWidth(100);
            imageView.setFitHeight(140);
            imageView.setPreserveRatio(false);
            imageView.setMouseTransparent(true); 

            pane.getChildren().add(imageView);
            pane.setStyle("-fx-border-color: #333; -fx-border-width: 2; " +
                         "-fx-background-color: white; " +
                         "-fx-background-radius: 5; -fx-border-radius: 5;");
        } else {
            VBox content = new VBox(5);
            content.setAlignment(Pos.CENTER);
            content.setMouseTransparent(true); 

            Label valorLabel = new Label(carta.getValor());
            valorLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
            valorLabel.setMouseTransparent(true);

            Label paloLabel = new Label(carta.getPalo());
            paloLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
            paloLabel.setMouseTransparent(true);

            Color colorCarta = carta.esRoja() ? Color.RED : Color.BLACK;
            valorLabel.setTextFill(colorCarta);
            paloLabel.setTextFill(colorCarta);

            content.getChildren().addAll(valorLabel, paloLabel);
            pane.getChildren().add(content);
            pane.setStyle("-fx-border-color: #333; -fx-border-width: 2; " +
                         "-fx-background-color: white; " +
                         "-fx-background-radius: 5; -fx-border-radius: 5;");
        }

        return pane;
    }
    
    private void seleccionarCarta(StackPane pane) {
        if (modoVisorActivo) return;
        
        String id = (String) pane.getUserData();
        if (id == null) return;
        
        String[] partes = id.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]);

        Carta carta = null;
        if (tipo.equals("columna")) {
            
            StackPane columnaStack = null;
            for (int i = 0; i < columnasUI[index].getChildren().size(); i++) {
                if (columnasUI[index].getChildren().get(i) instanceof StackPane) {
                    columnaStack = (StackPane) columnasUI[index].getChildren().get(i);
                    break;
                }
            }
            
            if (columnaStack != null) {
                int posicionClick = columnaStack.getChildren().indexOf(pane) - 1; 

                if (posicionClick >= 0) {
                    List<Carta> cartasColumna = obtenerTodasLasCartasColumna(index);
                    if (posicionClick < cartasColumna.size()) {
                        carta = cartasColumna.get(posicionClick);

                        numCartasSeleccionadas = calcularSecuenciaDesde(index, posicionClick);
                        posicionCartaSeleccionada = posicionClick;

                        cartaSeleccionada = id;
                        seleccionadaPane = pane;

                        resaltarSecuencia(index, posicionClick, numCartasSeleccionadas);
                    }
                }
            }
        } else if (tipo.equals("reserva")) {
            carta = obtenerUltimaCarta(juego.getReservas()[index]);
            if (carta != null) {
                cartaSeleccionada = id;
                seleccionadaPane = pane;
                numCartasSeleccionadas = 1;
                posicionCartaSeleccionada = -1;
                pane.setStyle(pane.getStyle() + "-fx-effect: dropshadow(gaussian, yellow, 15, 0.7, 0, 0);");
            }
        }
    }
    
    private void moverCartaA(StackPane pane) {
        if (modoVisorActivo) return;
        
        String destino = (String) pane.getUserData();
        boolean exito = false;

        if (numCartasSeleccionadas > 1) {
            exito = juego.moverMultiplesCartas(cartaSeleccionada, destino, numCartasSeleccionadas);
        } else {
            exito = juego.moverCarta(cartaSeleccionada, destino);
        }

        if (exito) {
            actualizarUI();

            if (juego.juegoGanado()) {
                mostrarMensaje("¡Felicidades!", "¡Has ganado el juego!", Alert.AlertType.INFORMATION);
            } else if (!juego.hayMovimientosDisponibles()) {
                mostrarMensaje("Juego Terminado", "No hay más movimientos disponibles.", Alert.AlertType.WARNING);
            }
        }

        cartaSeleccionada = null;
        seleccionadaPane = null;
        numCartasSeleccionadas = 1;
        posicionCartaSeleccionada = -1;
        actualizarUI(); 
    }
    
    private void actualizarUI() {
        if (modoVisorActivo) return;
        
        for (int i = 0; i < 8; i++) {
            columnasUI[i].getChildren().clear();

            StackPane columnaStack = new StackPane();
            columnaStack.setAlignment(Pos.TOP_CENTER);
            columnaStack.setMinHeight(450);
            columnaStack.setMouseTransparent(false); 

            StackPane fondo = crearEspacioCarta("columna_" + i);
            fondo.setOpacity(0.3);
            columnaStack.getChildren().add(fondo);
            StackPane.setAlignment(fondo, Pos.TOP_CENTER);

            Nodo<Carta> nodo = juego.getColumnas()[i].getInicio();
            int cartaIndex = 0;
            while (nodo != null) {
                StackPane cartaUI = crearCartaUI(nodo.getInfo(), "columna_" + i);
                columnaStack.getChildren().add(cartaUI);

                StackPane.setAlignment(cartaUI, Pos.TOP_CENTER);
                StackPane.setMargin(cartaUI, new Insets(cartaIndex * 25, 0, 0, 0));

                nodo = nodo.getSig();
                cartaIndex++;
            }

            columnasUI[i].getChildren().add(columnaStack);
        }

        for (int i = 0; i < 8; i++) {
            reservasUI[i].getChildren().clear();
            Carta carta = obtenerUltimaCarta(juego.getReservas()[i]);
            if (carta != null) {
                StackPane cartaUI = crearCartaUI(carta, "reserva_" + i);
                reservasUI[i].getChildren().add(cartaUI.getChildren().get(0));
                reservasUI[i].setStyle("-fx-border-color: #333; -fx-border-width: 2; " +
                                      "-fx-background-color: white; " +
                                      "-fx-background-radius: 5; -fx-border-radius: 5;");
            } else {
                reservasUI[i].setStyle("-fx-border-color: white; -fx-border-width: 2; " +
                                      "-fx-background-color: rgba(255,255,255,0.2); " +
                                      "-fx-background-radius: 5; -fx-border-radius: 5;");
            }
        }

        String[] palos = {"♠", "♥", "♦", "♣"};
        for (int i = 0; i < 4; i++) {
            fundacionesUI[i].getChildren().clear();
            Carta carta = obtenerUltimaCarta(juego.getFundaciones()[i]);
            if (carta != null) {
                StackPane cartaUI = crearCartaUI(carta, "fundacion_" + i);
                fundacionesUI[i].getChildren().add(cartaUI.getChildren().get(0));
                fundacionesUI[i].setStyle("-fx-border-color: #333; -fx-border-width: 2; " +
                                         "-fx-background-color: white; " +
                                         "-fx-background-radius: 5; -fx-border-radius: 5;");
            } else {
                Label paloLabel = new Label(palos[i]);
                paloLabel.setFont(Font.font("Arial", FontWeight.BOLD, 30));
                paloLabel.setTextFill(Color.web("#2d5016"));
                paloLabel.setMouseTransparent(true);
                fundacionesUI[i].getChildren().add(paloLabel);
                fundacionesUI[i].setStyle("-fx-border-color: white; -fx-border-width: 2; " +
                                         "-fx-background-color: rgba(255,255,255,0.2); " +
                                         "-fx-background-radius: 5; -fx-border-radius: 5;");
            }
        }
    }
    
    private Carta obtenerUltimaCarta(ListaSimple<Carta> lista) {
        if (lista.getInicio() == null) return null;
        
        Nodo<Carta> actual = lista.getInicio();
        while (actual.getSig() != null) {
            actual = actual.getSig();
        }
        return actual.getInfo();
    }
    
    private void nuevoJuego() {
        if (modoVisorActivo) {
            cerrarVisorHistorial();
        }
        juego = new JuegoEightOff();
        cartaSeleccionada = null;
        seleccionadaPane = null;
        actualizarUI();
    }
    
    private void mostrarPista() {
        if (modoVisorActivo) return;
        
        Movimiento pista = juego.obtenerPista();
        if (pista == null) {
            mostrarMensaje("Pista", "No hay movimientos disponibles.", Alert.AlertType.WARNING);
        } else {
            String mensaje = "Mueve " + pista.getCarta() + " de " + 
                           formatearOrigen(pista.getOrigen()) + " a " + 
                           formatearDestino(pista.getDestino());
            mostrarMensaje("Pista", mensaje, Alert.AlertType.INFORMATION);
            
            String[] partes = pista.getOrigen().split("_");
            String tipo = partes[0];
            int index = Integer.parseInt(partes[1]);
            
            StackPane paneAResaltar = null;
            if (tipo.equals("columna")) {
                StackPane columnaStack = (StackPane) columnasUI[index].getChildren().get(0);
                int numCartas = columnaStack.getChildren().size();
                if (numCartas > 1) {
                    paneAResaltar = (StackPane) columnaStack.getChildren().get(numCartas - 1);
                }
            } else if (tipo.equals("reserva")) {
                paneAResaltar = reservasUI[index];
            }
            
            if (paneAResaltar != null) {
                final StackPane pane = paneAResaltar;
                String originalStyle = pane.getStyle();
                pane.setStyle(originalStyle + "-fx-effect: dropshadow(gaussian, lime, 20, 0.9, 0, 0);");
                
                new Thread(() -> {
                    try {
                        Thread.sleep(3000);
                        javafx.application.Platform.runLater(() -> {
                            pane.setStyle(originalStyle);
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();
            }
        }
    }
    
    private String formatearOrigen(String origen) {
        String[] partes = origen.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]) + 1;
        
        switch (tipo) {
            case "columna": return "Columna " + index;
            case "reserva": return "Reserva " + index;
            case "fundacion": return "Fundación " + index;
            default: return origen;
        }
    }
    
    private List<Carta> obtenerTodasLasCartasColumna(int columna) {
        List<Carta> cartas = new ArrayList<>();
        Nodo<Carta> actual = juego.getColumnas()[columna].getInicio();
        while (actual != null) {
            cartas.add(actual.getInfo());
            actual = actual.getSig();
        }
        return cartas;
    }
    
    private int calcularSecuenciaDesde(int columna, int posicion) {
        List<Carta> cartas = obtenerTodasLasCartasColumna(columna);

        if (posicion >= cartas.size()) return 0;

        int count = 1;
        for (int i = posicion + 1; i < cartas.size(); i++) {
            Carta actual = cartas.get(i - 1);
            Carta siguiente = cartas.get(i);

            if (siguiente.getPalo().equals(actual.getPalo()) && 
                siguiente.getRango() == actual.getRango() - 1) {
                count++;
            } else {
                break;
            }
        }

        return count;
    }
    
    private void resaltarSecuencia(int columna, int posicionInicio, int numCartas) {
        StackPane columnaStack = (StackPane) columnasUI[columna].getChildren().get(0);
        
        for (int i = 0; i < numCartas; i++) {
            int posicionUI = posicionInicio + i + 1; 
            if (posicionUI < columnaStack.getChildren().size()) {
                StackPane cartaPane = (StackPane) columnaStack.getChildren().get(posicionUI);
                cartaPane.setStyle(cartaPane.getStyle() + "-fx-effect: dropshadow(gaussian, yellow, 15, 0.7, 0, 0);");
            }
        }
    }
    
    private String formatearDestino(String destino) {
        return formatearOrigen(destino);
    }
    
    private void mostrarMensaje(String titulo, String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}