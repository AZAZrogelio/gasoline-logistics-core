package ypfb.estructuras;

import java.io.Serializable;

/** Cola FIFO dinamica (compatible con encolar/desencolar y adicionar/eliminar). */
public class Cola implements Serializable {
    private static final long serialVersionUID = 1L;
    private final ListaDoble datos = new ListaDoble();

    public Cola() {}
    public Cola(int capacidadReferencia) {}

    public boolean esVacia() { return datos.esVacia(); }
    public int nroElem() { return datos.nroElem(); }

    public void encolar(Object elem) { datos.adiFin(elem); }
    public void adicionar(Object elem) { encolar(elem); }

    public Object desencolar() { return datos.eliPrimero(); }
    public Object eliminar() { return desencolar(); }

    public Object frente() { return datos.primero(); }

    public void vaciar(Cola z) {
        while (!z.esVacia()) {
            adicionar(z.eliminar());
        }
    }

    public void mostrar() { datos.mostrar(); }
}
