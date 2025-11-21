package eightoff;

import javafx.scene.image.Image;
import java.io.FileInputStream;
import java.io.FileNotFoundException;

/**
 *
 * @author Deniz
 */
public class CartaImageLoader {
    private static final String RUTA_CARTAS = "C:\\Users\\Deniz\\Documents\\Algoritmos\\EightOff\\src\\eightoff\\Cartas\\Cartas\\"; // Carpeta donde están las imágenes
    
    public static Image obtenerImagenCarta(Carta carta) {
        String nombreArchivo = construirNombreArchivo(carta);
        try {
            return new Image(new FileInputStream(RUTA_CARTAS + nombreArchivo));
        } catch (FileNotFoundException e) {
            System.err.println("No se encontró la imagen: " + RUTA_CARTAS + nombreArchivo);
            return null;
        }
    }
    
    private static String construirNombreArchivo(Carta carta) {
        String valor = carta.getValor();
        String palo = convertirPaloANombre(carta.getPalo());
        return valor + " de " + palo + ".png";
    }
    
    private static String convertirPaloANombre(String simboloPalo) {
        switch (simboloPalo) {
            case "♠":
                return "Espadas";
            case "♥":
                return "Corazones";
            case "♦":
                return "Diamantes";
            case "♣":
                return "Treboles";
            default:
                return "Desconocido";
        }
    }
}
