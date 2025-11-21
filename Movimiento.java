package eightoff;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Deniz
 */
public class Movimiento {
    private String origen; 
    private String destino;
    private Carta carta;
    private List<Carta> cartas; 
    private int numCartas; 
    
    public Movimiento(String origen, String destino, Carta carta) {
        this.origen = origen;
        this.destino = destino;
        this.carta = carta;
        this.cartas = new ArrayList<>();
        this.cartas.add(carta);
        this.numCartas = 1;
    }
    
    public Movimiento(String origen, String destino, List<Carta> cartas) {
        this.origen = origen;
        this.destino = destino;
        this.cartas = new ArrayList<>(cartas);
        this.carta = cartas.isEmpty() ? null : cartas.get(cartas.size() - 1);
        this.numCartas = cartas.size();
    }
    
    public String getOrigen() {
        return origen;
    }
    
    public String getDestino() {
        return destino;
    }
    
    public Carta getCarta() {
        return carta;
    }
    
    public List<Carta> getCartas() {
        return cartas;
    }
    
    public int getNumCartas() {
        return numCartas;
    }
    
    public boolean esMovimientoMultiple() {
        return numCartas > 1;
    }
}
