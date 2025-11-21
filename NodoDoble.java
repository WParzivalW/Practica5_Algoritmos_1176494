package eightoff;

/**
 *
 * @author Deniz
 */
public class NodoDoble<T> {
    private T info;
    private NodoDoble sig;
    private NodoDoble ant;
    
    public NodoDoble()
    {
        info = null;
        sig = null;
        ant = null;
    }
    
    public NodoDoble(T info, NodoDoble sig, NodoDoble ant)
    {
        this.info = info;
        this.sig = sig;
        this.ant = ant;
    }

    public T getInfo() {
        return info;
    }

    public void setInfo(T info) {
        this.info = info;
    }

    public NodoDoble getSig() {
        return sig;
    }

    public void setSig(NodoDoble sig) {
        this.sig = sig;
    }

    public NodoDoble getAnt() {
        return ant;
    }

    public void setAnt(NodoDoble ant) {
        this.ant = ant;
    }
}
