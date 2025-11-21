package eightoff;

/**
 *
 * @author Deniz
 */
public class Carta implements Comparable<Carta> {
    private String palo; 
    private String valor; 
    private int rango; 
    
    public Carta(String palo, String valor, int rango) {
        this.palo = palo;
        this.valor = valor;
        this.rango = rango;
    }
    
    public String getPalo() {
        return palo;
    }
    
    public String getValor() {
        return valor;
    }
    
    public int getRango() {
        return rango;
    }
    
    public boolean esRoja() {
        return palo.equals("♥") || palo.equals("♦");
    }
    
    public boolean esNegra() {
        return palo.equals("♠") || palo.equals("♣");
    }
    
    @Override
    public int compareTo(Carta otra) {
        int comparacionPalo = this.palo.compareTo(otra.palo);
        if (comparacionPalo != 0) {
            return comparacionPalo;
        }
        return Integer.compare(this.rango, otra.rango);
    }
    
    @Override
    public String toString() {
        return valor + palo;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Carta carta = (Carta) obj;
        return rango == carta.rango && palo.equals(carta.palo);
    }
}
