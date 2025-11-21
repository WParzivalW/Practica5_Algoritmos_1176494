package eightoff;

/**
 *
 * @author Deniz
 */
public class Nodo<T> {
    private T info;
    private Nodo sig;
    
    public Nodo(T info)
    {
        this.info = info;
        sig = null;
    }
    
    public Nodo()
    {
        info = null;
        
        sig = null;
    }

    public T getInfo() {
        return info;
    }

    public void setInfo(T info) {
        this.info = info;
    }

    public Nodo getSig() {
        return sig;
    }

    public void setSig(Nodo sig) {
        this.sig = sig;
    }

    @Override
    public String toString() {
        return "Nodo" +info ;
    }
}
