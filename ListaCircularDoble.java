package eightoff;

/**
 *
 * @author Deniz
 */
public class ListaCircularDoble <T>{
    private NodoDoble inicio;
    private NodoDoble fin;
    
    public ListaCircularDoble()
    {
        inicio = null;
        fin = null;
    }
    
    public NodoDoble getInicio()
    {
        return inicio;
    }
    
    public NodoDoble getFin()
    {
        return fin;
    }
    
    public void insertarInicio(T dato)
    {
        NodoDoble n = new NodoDoble();
        n.setInfo(dato);
        if(inicio == null)
        {
            inicio = fin = n;
            n.setSig(inicio);
            n.setAnt(inicio);
        } else{
            n.setSig(inicio);
            inicio.setAnt(n);
            inicio = n;
            fin.setSig(inicio);
            n.setAnt(fin);
        }
    }
    
    public void insertarFin(T dato)
    {
        NodoDoble n = new NodoDoble();
        n.setInfo(dato);
        if(inicio == null)
        {
            inicio = fin = n;
            n.setSig(inicio);
            n.setAnt(inicio);
        } else{
            n.setSig(inicio);
            inicio.setAnt(n);
            fin.setSig(n);
            n.setAnt(fin);
            fin = n;
        }
        
    }
    
    public T eliminarInicio()
    {
        T dato = null;
        if(inicio == null)
        {
            System.out.println("Lista vacia");
            return dato;
        }
        
        dato = (T) inicio.getInfo();
        if(inicio == fin)
        {
            inicio = fin = null;
            
        } else {
            fin.setSig(inicio.getSig());
            inicio = inicio.getSig();
            inicio.setAnt(fin);
        }
        
        return dato;
    }
    
    public T eliminarFin()
    {
        T dato = null;
        if(inicio == null)
        {
            System.out.println("Lista vacia");
            
        }
        
        if(inicio == fin)
        {
            dato = (T) inicio.getInfo();
            inicio = fin = null;
        } else {
            dato = (T) fin.getInfo();
            
            NodoDoble r = fin.getAnt();
            r.setSig(inicio);
            inicio.setAnt(r);
            fin = r;
            
        }
        return dato;
    }
    
    public String mostrarContenido() 
    {
        if (inicio == null) {
            System.out.println("Lista vacia");
            return "";
        }

        NodoDoble actual = inicio;
        StringBuilder contenido = new StringBuilder();
        do {
            contenido.append(actual.getInfo()).append(" ");
            actual = actual.getSig();
        } while (actual != inicio);
        return contenido.toString();
    }
    
    public String recursivo() {
        if (inicio == null) {
            return "!";
        }
        return mostrarRecursivo(inicio, inicio);
    }

    private String mostrarRecursivo(NodoDoble x, NodoDoble referencia) {
        if (x.getSig() == referencia) { // Si ya dimos una vuelta completa
            return x.getInfo() + " !";  
        }
        return x.getInfo() + " " + mostrarRecursivo(x.getSig(), referencia);
    }




    public T eliminarX(T x) {
        T dato;
        if (inicio == null) {
            System.out.println("Lista Vacia");
            return null;
        } else if (inicio.getInfo().equals(x)) {
            return eliminarInicio();
        } else if (x == fin.getInfo()) {
            dato = (T) fin.getInfo();
            fin = fin.getAnt();
            fin.setSig(inicio);
            inicio.setAnt(fin);
            return dato;
        } else {
            NodoDoble<T> a = inicio;
            while (!a.getSig().getInfo().equals(x) && a != fin) {
                a = a.getSig();
            }
            if (a == fin) {
                System.out.println("No se encontró el elemento");
                return null;
            } else {
                dato = (T) a.getSig().getInfo();
                a.setSig(a.getSig().getSig());
                a.getSig().setAnt(a);
                return dato;
            }
        }
    }

    public T eliminarPosicion(int p) {
        T dato;
        int posicion = 1;
        if (inicio == null) {
            System.out.println("Lista vacía");
            return null;
        } else if (posicion == p) {
            return eliminarInicio();
        } else {
            NodoDoble<T> a = inicio;
            while (posicion < p - 1) {
                posicion++;
                a = a.getSig();
            }
            if (a == fin) {
                return eliminarFin();
            } else {
                NodoDoble<T> r = a;
                dato = (T) a.getSig().getInfo();
                r.setSig(a.getSig().getSig());
                a.getSig().getSig().setAnt(r);
                return dato;
            }
        }
    }

    public void insertarPosicion(int p, T dato) {
        int posicion = 1;
        if (inicio == null) {
            System.out.println("Lista vacía");
        } else {
            NodoDoble<T> n = new NodoDoble<>();
            n.setInfo(dato);
            if (posicion == p) {
                insertarInicio(dato);
            } else {
                NodoDoble<T> r = inicio;
                while (posicion < p - 1) {
                    posicion++;
                    r = r.getSig();
                }
                if (r == null) {
                    System.out.println("El elemento se excede de la lista");
                } else {
                    n.setSig(r.getSig());
                    r.getSig().setAnt(n);
                    r.setSig(n);
                    n.setAnt(r);
                }
            }
        }
    }

    public void ordenarLista() {
        if (inicio == null || inicio.getSig() == inicio) {
            return;
        }

        boolean cambiado;
        NodoDoble<T> actual;
        NodoDoble<T> siguiente;

        do {
            cambiado = false;
            actual = inicio;

            do {
                siguiente = actual.getSig();
                if (((Comparable<T>) actual.getInfo()).compareTo(siguiente.getInfo()) > 0) {
                    T temp = actual.getInfo();
                    actual.setInfo(siguiente.getInfo());
                    siguiente.setInfo(temp);
                    cambiado = true;
                }
                actual = siguiente;
            } while (actual.getSig() != inicio);

        } while (cambiado);
    }
    
    public int buscarX(T x)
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
}
