package eightoff;

import java.util.ArrayList;
import java.util.List;

/**
 * @author Deniz
 */
public class JuegoEightOff {
    private ListaSimple<Carta>[] columnas; 
    private ListaSimple<Carta>[] reservas; 
    private ListaSimple<Carta>[] fundaciones; 
    private ListaCircularDoble<Carta> baraja;
    private ListaDoble<Movimiento> historialMovimientos;
    private EstadoJuego estadoInicial; 
    private String[] palos = {"♠", "♥", "♦", "♣"};
    
    public JuegoEightOff() {
        columnas = new ListaSimple[8];
        reservas = new ListaSimple[8];
        fundaciones = new ListaSimple[4];
        historialMovimientos = new ListaDoble<>();
        
        for (int i = 0; i < 8; i++) {
            columnas[i] = new ListaSimple<>();
            reservas[i] = new ListaSimple<>();
        }
        
        for (int i = 0; i < 4; i++) {
            fundaciones[i] = new ListaSimple<>();
        }
        
        inicializarBaraja();
        repartirCartas();
        estadoInicial = capturarEstado();
    }
    
    private void inicializarBaraja() {
        baraja = new ListaCircularDoble<>();
        String[] valores = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        
        for (String palo : palos) {
            for (int i = 0; i < valores.length; i++) {
                baraja.insertarFin(new Carta(palo, valores[i], i + 1));
            }
        }
        
        mezclarBaraja();
    }
    
    private void mezclarBaraja() {
        Carta[] cartas = new Carta[52];
        for (int i = 0; i < 52; i++) {
            cartas[i] = baraja.eliminarInicio();
        }
        
        for (int i = cartas.length - 1; i > 0; i--) {
            int j = (int) (Math.random() * (i + 1));
            Carta temp = cartas[i];
            cartas[i] = cartas[j];
            cartas[j] = temp;
        }
        
        for (Carta carta : cartas) {
            baraja.insertarFin(carta);
        }
    }
    
    private void repartirCartas() {
        for (int col = 0; col < 8; col++) {
            int cartasPorColumna = (col < 4) ? 6 : 7;
            for (int i = 0; i < cartasPorColumna; i++) {
                Carta carta = baraja.eliminarInicio();
                if (carta != null) {
                    columnas[col].insertarFinal(carta);
                }
            }
        }
    }
    
    public ListaSimple<Carta>[] getColumnas() {
        return columnas;
    }
    
    public ListaDoble<Movimiento> getHistorialMovimientos() {
        return historialMovimientos;
    }
    
    public EstadoJuego getEstadoInicial() {
        return estadoInicial;
    }
    
    public ListaSimple<Carta>[] getReservas() {
        return reservas;
    }
    
    public ListaSimple<Carta>[] getFundaciones() {
        return fundaciones;
    }

    public boolean moverCarta(String origen, String destino) {
        Carta carta = obtenerCartaDeOrigen(origen);
        if (carta == null) return false;
        
        if (!esMovimientoValido(carta, destino)) {
            return false;
        }
        
        carta = eliminarCartaDeOrigen(origen);
        agregarCartaADestino(carta, destino);
        
        historialMovimientos.insertarFin(new Movimiento(origen, destino, carta));
        
        return true;
    }
    
    private Carta obtenerCartaDeOrigen(String origen) {
        String[] partes = origen.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]);
        
        if (tipo.equals("columna")) {
            return obtenerUltimaCarta(columnas[index]);
        } else if (tipo.equals("reserva")) {
            return obtenerUltimaCarta(reservas[index]);
        }
        return null;
    }
    
    private Carta eliminarCartaDeOrigen(String origen) {
        String[] partes = origen.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]);
        
        if (tipo.equals("columna")) {
            return columnas[index].eliminarFinal();
        } else if (tipo.equals("reserva")) {
            return reservas[index].eliminarFinal();
        }
        return null;
    }
    
    private void agregarCartaADestino(Carta carta, String destino) {
        String[] partes = destino.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]);
        
        if (tipo.equals("columna")) {
            columnas[index].insertarFinal(carta);
        } else if (tipo.equals("reserva")) {
            reservas[index].insertarFinal(carta);
        } else if (tipo.equals("fundacion")) {
            fundaciones[index].insertarFinal(carta);
        }
    }
    
    private boolean esMovimientoValido(Carta carta, String destino) {
        String[] partes = destino.split("_");
        String tipo = partes[0];
        int index = Integer.parseInt(partes[1]);

        if (tipo.equals("columna")) {
            Carta cartaDestino = obtenerUltimaCarta(columnas[index]);
            if (cartaDestino == null) return true; 
            return cartaDestino.getRango() == carta.getRango() + 1 &&
                   cartaDestino.getPalo().equals(carta.getPalo());
        } else if (tipo.equals("reserva")) {
            return reservas[index].getInicio() == null;
        } else if (tipo.equals("fundacion")) {
            return esMovimientoValidoAFundacion(carta, index);
        }

        return false;
    }
    
    private boolean esMovimientoValidoAFundacion(Carta carta, int indexFundacion) {
        Carta cartaTop = obtenerUltimaCarta(fundaciones[indexFundacion]);
        
        if (cartaTop == null) {
            return carta.getRango() == 1; 
        }
        
        return cartaTop.getPalo().equals(carta.getPalo()) &&
               cartaTop.getRango() == carta.getRango() - 1;
    }
    
    private Carta obtenerUltimaCarta(ListaSimple<Carta> lista) {
        if (lista.getInicio() == null) return null;
        
        Nodo<Carta> actual = lista.getInicio();
        while (actual.getSig() != null) {
            actual = actual.getSig();
        }
        return actual.getInfo();
    }
   
    public boolean deshacerMovimiento() {
        if (historialMovimientos.getInicio() == null) return false;

        Movimiento mov = historialMovimientos.eliminarFinal();

        if (mov.esMovimientoMultiple()) {
            for (int i = 0; i < mov.getNumCartas(); i++) {
                Carta carta = eliminarCartaDeOrigen(mov.getDestino());
                agregarCartaADestino(carta, mov.getOrigen());
            }
        } else {
            Carta carta = eliminarCartaDeOrigen(mov.getDestino());
            agregarCartaADestino(carta, mov.getOrigen());
        }

        return true;
    }
    
    public Movimiento obtenerPista() {
        // Prioridad 1: Mover a fundaciones desde columnas
        for (int i = 0; i < 8; i++) {
            Carta carta = obtenerUltimaCarta(columnas[i]);
            if (carta != null) {
                for (int f = 0; f < 4; f++) {
                    if (esMovimientoValidoAFundacion(carta, f)) {
                        return new Movimiento("columna_" + i, "fundacion_" + f, carta);
                    }
                }
            }
        }
        
        // Prioridad 2: Mover a fundaciones desde reservas
        for (int i = 0; i < 8; i++) {
            Carta carta = obtenerUltimaCarta(reservas[i]);
            if (carta != null) {
                for (int f = 0; f < 4; f++) {
                    if (esMovimientoValidoAFundacion(carta, f)) {
                        return new Movimiento("reserva_" + i, "fundacion_" + f, carta);
                    }
                }
            }
        }
        
        // Prioridad 3: Mover entre columnas
        for (int i = 0; i < 8; i++) {
            Carta carta = obtenerUltimaCarta(columnas[i]);
            if (carta != null) {
                for (int j = 0; j < 8; j++) {
                    if (i != j && esMovimientoValido(carta, "columna_" + j)) {
                        return new Movimiento("columna_" + i, "columna_" + j, carta);
                    }
                }
            }
        }
        
        // Prioridad 4: Mover de reservas a columnas
        for (int i = 0; i < 8; i++) {
            Carta carta = obtenerUltimaCarta(reservas[i]);
            if (carta != null) {
                for (int j = 0; j < 8; j++) {
                    if (esMovimientoValido(carta, "columna_" + j)) {
                        return new Movimiento("reserva_" + i, "columna_" + j, carta);
                    }
                }
            }
        }
        
        // Prioridad 5: Mover a reservas
        for (int i = 0; i < 8; i++) {
            Carta carta = obtenerUltimaCarta(columnas[i]);
            if (carta != null) {
                for (int r = 0; r < 8; r++) {
                    if (reservas[r].getInicio() == null) {
                        return new Movimiento("columna_" + i, "reserva_" + r, carta);
                    }
                }
            }
        }
        
        return null; 
    }
    
    public boolean hayMovimientosDisponibles() {
        return obtenerPista() != null;
    }
    
    public boolean juegoGanado() {
        for (int i = 0; i < 4; i++) {
            Carta carta = obtenerUltimaCarta(fundaciones[i]);
            if (carta == null || carta.getRango() != 13) {
                return false;
            }
        }
        return true;
    }
    
    private List<Carta> obtenerSecuenciaValida(int columna, int posicionInicio) {
        List<Carta> secuencia = new ArrayList<>();
        List<Carta> todasLasCartas = obtenerTodasLasCartas(columnas[columna]);

        if (posicionInicio >= todasLasCartas.size()) {
            return secuencia;
        }

        Carta cartaActual = todasLasCartas.get(posicionInicio);
        secuencia.add(cartaActual);

        for (int i = posicionInicio + 1; i < todasLasCartas.size(); i++) {
            Carta siguiente = todasLasCartas.get(i);
            Carta anterior = todasLasCartas.get(i - 1);

            if (siguiente.getPalo().equals(anterior.getPalo()) && 
                siguiente.getRango() == anterior.getRango() - 1) {
                secuencia.add(siguiente);
            } else {
                break; 
            }
        }

        return secuencia;
    }

    private List<Carta> obtenerTodasLasCartas(ListaSimple<Carta> lista) {
        List<Carta> cartas = new ArrayList<>();
        Nodo<Carta> actual = lista.getInicio();
        while (actual != null) {
            cartas.add(actual.getInfo());
            actual = actual.getSig();
        }
        return cartas;
    }

    private int calcularMaximoCartasMovibles() {
        int celdasLibres = contarReservasLibres();
        int columnasVacias = contarColumnasVacias();

        return (celdasLibres + 1) * (int)Math.pow(2, columnasVacias);
    }

    private int contarReservasLibres() {
        int libres = 0;
        for (int i = 0; i < 8; i++) {
            if (reservas[i].getInicio() == null) {
                libres++;
            }
        }
        return libres;
    }

    private int contarColumnasVacias() {
        int vacias = 0;
        for (int i = 0; i < 8; i++) {
            if (columnas[i].getInicio() == null) {
                vacias++;
            }
        }
        return vacias;
    }

    public boolean moverMultiplesCartas(String origen, String destino, int numCartas) {
        String[] partesOrigen = origen.split("_");
        String tipoOrigen = partesOrigen[0];
        int indexOrigen = Integer.parseInt(partesOrigen[1]);

        if (!tipoOrigen.equals("columna")) {
            return false;
        }

        List<Carta> todasLasCartas = obtenerTodasLasCartas(columnas[indexOrigen]);
        if (todasLasCartas.size() < numCartas) {
            return false;
        }

        int posicionInicio = todasLasCartas.size() - numCartas;
        List<Carta> cartasAMover = obtenerSecuenciaValida(indexOrigen, posicionInicio);

        if (cartasAMover.size() != numCartas) {
            return false; 
        }

        int maxMovibles = calcularMaximoCartasMovibles();
        if (numCartas > maxMovibles) {
            return false; 
        }

        Carta cartaSuperior = cartasAMover.get(0); 
        if (!esMovimientoValido(cartaSuperior, destino)) {
            return false;
        }

        List<Carta> cartasMovidas = new ArrayList<>();
        for (int i = 0; i < numCartas; i++) {
            Carta carta = columnas[indexOrigen].eliminarFinal();
            cartasMovidas.add(0, carta);
        }
        
        for (Carta carta : cartasMovidas) {
            agregarCartaADestino(carta, destino);
        }

        historialMovimientos.insertarFin(new Movimiento(origen, destino, cartasMovidas));

        return true;
    }
    
    public EstadoJuego capturarEstado() {
        return new EstadoJuego(columnas, reservas, fundaciones);
    }

    public void restaurarEstado(EstadoJuego estado) {
        columnas = estado.clonarColumnas();
        reservas = estado.clonarReservas();
        fundaciones = estado.clonarFundaciones();
    }

    public void aplicarEstadoHasta(int posicion) {
        // Restaurar al estado inicial
        this.columnas = estadoInicial.clonarColumnas();
        this.reservas = estadoInicial.clonarReservas();
        this.fundaciones = estadoInicial.clonarFundaciones();
        
        ListaDoble<Movimiento> nuevoHistorial = new ListaDoble<>();

        NodoDoble<Movimiento> actual = historialMovimientos.getInicio();
        int contador = 0;

        while (actual != null && contador <= posicion) {
            Movimiento mov = actual.getInfo();

            if (mov.esMovimientoMultiple()) {
                List<Carta> cartasAMover = new ArrayList<>();
                String[] partes = mov.getOrigen().split("_");
                int indexOrigen = Integer.parseInt(partes[1]);

                for (int i = 0; i < mov.getNumCartas(); i++) {
                    cartasAMover.add(0, columnas[indexOrigen].eliminarFinal());
                }

                for (Carta carta : cartasAMover) {
                    agregarCartaADestino(carta, mov.getDestino());
                }
            } else {
                Carta carta = eliminarCartaDeOrigen(mov.getOrigen());
                agregarCartaADestino(carta, mov.getDestino());
            }

            nuevoHistorial.insertarFin(mov);
            
            actual = actual.getSig();
            contador++;
        }
        
        this.historialMovimientos = nuevoHistorial;
    }

    // Clase interna para guardar estados
    public static class EstadoJuego {
        private ListaSimple<Carta>[] columnas;
        private ListaSimple<Carta>[] reservas;
        private ListaSimple<Carta>[] fundaciones;

        public EstadoJuego(ListaSimple<Carta>[] columnas, 
                           ListaSimple<Carta>[] reservas, 
                           ListaSimple<Carta>[] fundaciones) {
            this.columnas = clonarArregloListas(columnas);
            this.reservas = clonarArregloListas(reservas);
            this.fundaciones = clonarArregloListas(fundaciones);
        }

        private ListaSimple<Carta>[] clonarArregloListas(ListaSimple<Carta>[] original) {
            ListaSimple<Carta>[] clon = new ListaSimple[original.length];
            for (int i = 0; i < original.length; i++) {
                clon[i] = clonarLista(original[i]);
            }
            return clon;
        }

        private ListaSimple<Carta> clonarLista(ListaSimple<Carta> original) {
            ListaSimple<Carta> clon = new ListaSimple<>();
            Nodo<Carta> actual = original.getInicio();
            while (actual != null) {
                clon.insertarFinal(actual.getInfo());
                actual = actual.getSig();
            }
            return clon;
        }

        public ListaSimple<Carta>[] clonarColumnas() {
            return clonarArregloListas(columnas);
        }

        public ListaSimple<Carta>[] clonarReservas() {
            return clonarArregloListas(reservas);
        }

        public ListaSimple<Carta>[] clonarFundaciones() {
            return clonarArregloListas(fundaciones);
        }
    }
}