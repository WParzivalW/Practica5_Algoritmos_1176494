package eightoff;

/**
 *
 * @author Deniz
 */
public class ListaDoble<T> {
    private NodoDoble inicio;
    
    public ListaDoble()
    {
        inicio = null;
    }
    
    public NodoDoble getInicio()
    {
        return inicio;
    }
    
    public void insertarInicio(T dato)
    {
        NodoDoble n = new NodoDoble();
        n.setInfo(dato);
        n.setSig(inicio);
        n.setAnt(null);
        if(inicio != null)
        {
            inicio.setAnt(n);
        } 
        inicio = n;
    }
    
    public void insertarFin(T dato)
    {
        NodoDoble n = new NodoDoble();
        n.setInfo(dato);
        n.setSig(null);
        if(inicio == null)
        {
            n.setAnt(inicio);
            inicio = n;
        } else{
            NodoDoble r = inicio;
            while(r.getSig() != null)
            {
                r = r.getSig();
            }
            r.setSig(n);
            n.setAnt(r);
        }
    }
    
    public T eliminarInicio()
    {
        T info = null;
        if(inicio == null)
        {
            System.out.println("Lista vacia");
            return info;
        } else {
            if(inicio.getSig() == null)
            {
                info = (T)inicio.getInfo();
                inicio = null;
                return info;
                
            } else {
                info = (T)inicio.getInfo();
                inicio = inicio.getSig();
                inicio.setAnt(null);
                return info;
            }
        } 
    }
    
    public T eliminarFinal()
    {
        T info = null;
        if(inicio == null)
        {
            System.out.println("Lista vacia");
        } else {
            if(inicio.getSig() == null)
            {
                info = (T)inicio.getInfo();
                inicio = null;
            } else{
                NodoDoble r = inicio;
                while(r.getSig() != null)
                {
                    r = r.getSig();
                }
                info = (T)r.getInfo();
                r.getAnt().setSig(null);
            }
        }
        return info;
    }
    
    public String mostrarContenido() 
    {
        if (inicio == null) {
            System.out.println("Lista vacia");
            return "";
        }

        NodoDoble actual = inicio;
        StringBuilder contenido = new StringBuilder();
        while (actual != null) {
            contenido.append(actual.getInfo()).append(" ");
            actual = actual.getSig();
        }
        String cadena = contenido.toString();
        return cadena;
    }
    
    public String recursivo()
    {
        String cadena = mostrarRecursivo(inicio);
        return cadena;
    }
    
    
    private String mostrarRecursivo(NodoDoble x)
    {
        if(x == null)
        {
            return "!";
        }
        return x.getInfo()+ " " +mostrarRecursivo(x.getSig());
    }
     
    public int buscar(T x)
    {
        int posicion = 1;
        NodoDoble actual = inicio;
        while(actual != null && !actual.getInfo().equals(x))
        {
            actual = actual.getSig();
            posicion++;
        }
        
        if(actual == null)
        {
            return -1;
        }  
        return posicion;
    }
    
    public T eliminarX(T x) {
        if (inicio == null) {
            System.out.println("La lista está vacía");
            return null;
        }
        if (inicio.getSig() == null) {
            return eliminarInicio();
        }
        NodoDoble r = inicio;

        while (r != null && !r.getInfo().equals(x)) {
            r = r.getSig();
        }

        if (r == null) {
            System.out.println("No se encontró el elemento");
            return null;
        }

        T dato = (T) r.getInfo();

        if (r == inicio) {
            return eliminarInicio();
        } else if (r.getSig() == null) {
            return eliminarFinal();
        } else {  // Nodo intermedio
            NodoDoble a = r.getAnt();
            NodoDoble s = r.getSig();

            a.setSig(s);
            s.setAnt(a);
        }

        return dato;
    }

    
    public void insertarPosicion(int p, T dato){
       int posicion = 1;
       NodoDoble n = new NodoDoble();
       n.setInfo(dato);
       if(inicio == null)
           System.out.println("Lista Vacia");
       else if(p == posicion){
           insertarInicio(dato);
       }
       else{
           NodoDoble r = inicio;
           while(posicion < p && r.getSig() != null){
               posicion++;
               r = r.getSig();
            }
            if(posicion < p){
                insertarFin(dato);
                
            }else{
               r.getAnt().setSig(n);
               n.setAnt(r.getAnt());
               r.setAnt(n);
               n.setSig(r);
            }
        }
    }
   
    public void ordenarLista(){
        T aux;
        boolean cambiado;
        if(inicio == null || inicio.getSig() == null){
            System.out.println("La lista nomas cuenta con 1 o menos elementos");
        }
        else{
            do {
            cambiado = false;
            NodoDoble a = inicio;
            while (a.getSig() != null) {
                NodoDoble r = a.getSig();
                if (((Comparable<T>) a.getInfo()).compareTo((T)r.getInfo()) > 0) {
                    aux = (T)a.getInfo();
                    a.setInfo(r.getInfo());
                    r.setInfo(aux);
                    cambiado = true;
                }
                a = a.getSig();
                }
            } while (cambiado);
        }
    }
    
    public T eliminarPosicion(int p){
        T dato;
        int posicion = 1;
        if(inicio == null){
            System.out.println("Lista vacia ");
            return null;
        }
        else if(posicion == p){
            return eliminarInicio();
        }
        else{
            NodoDoble r = inicio;
            while( posicion < p && r.getSig()!= null){
                posicion++;
                r = r.getSig();
            
            }
            
            if(r.getSig() == null){
                return eliminarFinal();
            }
            else{
                dato = (T)r.getInfo();
                NodoDoble a = r.getAnt();
                a.setSig(r.getSig());
                r.getSig().setAnt(a);
                return dato;
            }
        }      
    }
}
