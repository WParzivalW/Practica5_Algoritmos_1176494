package eightoff;

/**
 *
 * @author Deniz
 */
public class ListaSimple<T> {
    private Nodo inicio;
    
    public ListaSimple() {
        inicio = null;
        
    }
    
    public void insertarInicio(T dato) {
        Nodo n = new Nodo();
        n.setInfo(dato);
        n.setSig(inicio);
        inicio = n;
    }
    
    public Nodo getInicio() {
        return inicio;
    }
    
    public void insertarFinal(T dato) {
        Nodo n = new Nodo();
        n.setInfo(dato);
        if(inicio == null){
            n.setSig(inicio);
            inicio = n;
        } else{
            Nodo r = inicio;
            while(r.getSig() != null)
            {
                r = r.getSig();
            }
            
            r.setSig(n);
            n.setSig(null);
        }
    }
    
    public T eliminarInicio() {
        T datoReturn = null;
        if(inicio == null){
            System.out.println("Lista vacia");
        } else{
            datoReturn = (T) inicio.getInfo();
            inicio = inicio.getSig();
        }
        return datoReturn;
    }
    
    public T eliminarFinal() {
        T dato = null;
        if(inicio == null){
            System.out.println("Lista vacia");
            return dato;
        }
        
        if(inicio.getSig() == null){
            dato = (T) inicio.getInfo();
            inicio = null;          
        } else{
           Nodo r = inicio;    
           Nodo a = r;
           while(r.getSig() != null){
                    a = r;
                    r = r.getSig();
            }
           dato = (T) r.getInfo();
           a.setSig(null);
        }
        return dato;
    }
    
    public String mostrarContenido() {
        if (inicio == null) {
            System.out.println("Lista vacia");
            return "";
        }

        Nodo actual = inicio;
        StringBuilder contenido = new StringBuilder();
        while (actual != null){
            contenido.append(actual.getInfo()).append(" ");
            actual = actual.getSig();
        }
        String cadena = contenido.toString();
        return cadena;
    }
 
    public int buscar(T x) {
        int posicion = 1;
        Nodo actual = inicio;
        while(actual != null && !actual.getInfo().equals(x)){
            actual = actual.getSig();
            posicion++;
        }
        
        if(actual == null){
            return -1; 
        }
        
        return posicion;
    }
    
    public String recursivo() {
        String cadena = mostrarRecursivo(inicio);
        return cadena;
    }
    
    private String mostrarRecursivo(Nodo x) {
        if (x == null) {
            return "!";
        }
        return x.getInfo() + " " + mostrarRecursivo(x.getSig());
    }
    
    public T eliminarX(T x){
        T dato;
        if( inicio == null){
            System.out.println("Lista Vacia");
            return null;
        }
        else if (x == inicio.getInfo()){
            dato = (T)inicio.getInfo();
            inicio = inicio.getSig();
            return dato;
        }
        else {
          Nodo  a = inicio;
          Nodo  n = inicio.getSig();
          while(n != null && n.getInfo() != x ){
              a = n;
              n = n.getSig();
          }
            if(n != null){
            dato = (T) n.getInfo();
            a.setSig(n.getSig());
            return dato;
        }   
            else{
                System.out.println("Este elemento no existe");
                return null;
            }   
        }
        
    }
    
    public T eliminarPosicion(int p){
        T dato;
        int posicion = 1;
           if( inicio == null){
            System.out.println("Lista Vacia");
            return null;
        }
        else if (p == 1){
            dato = (T)inicio.getInfo();
            inicio = inicio.getSig();
            return dato;
        }
        else {
            
            Nodo  a = inicio;
            Nodo  n = inicio.getSig();
            while(posicion < p - 1 && n != null){
             a = n;
             n = n.getSig();
             posicion++;
            }
            
            dato = (T) n.getInfo();
            a.setSig(n.getSig());
            return dato;
        }
           
    }
    
    public void ordenarLista() {
        if (inicio == null || inicio.getSig() == null) {
            return;
        }
        boolean cambiado;
        do {
            cambiado = false;
            Nodo ac = inicio;
            Nodo an = null;
            while (ac.getSig() != null) {
                Nodo siguiente = ac.getSig();
                if (((Comparable<T>) ac.getInfo()).compareTo((T)siguiente.getInfo()) > 0) {
                    if (an != null) {
                        an.setSig(siguiente);
                    } else {
                        inicio = siguiente;
                    }
                    ac.setSig(siguiente.getSig());
                    siguiente.setSig(ac);
                    cambiado = true;
                }

                an = ac;
                ac = siguiente;
            }
        } while (cambiado);
    }
    
    public void insertarPosicion(T dato, int posicion) {
        if (posicion < 1) {
            System.out.println("Posición no válida");
            return;
        }

        Nodo nuevoNodo = new Nodo<T>();
        nuevoNodo.setInfo(dato);

        if (posicion == 1) {
            nuevoNodo.setSig(inicio);
            inicio = nuevoNodo;
        } else {
            Nodo anterior = inicio;
            int indice = 1;
            
            while (anterior != null && indice < posicion - 1) {
                anterior = anterior.getSig();
                indice++;
            }

            if (anterior == null) {
                System.out.println("La posición excede la longitud de la lista");
            } else {
                nuevoNodo.setSig(anterior.getSig());
                anterior.setSig(nuevoNodo);
            }
        }
    }
}
