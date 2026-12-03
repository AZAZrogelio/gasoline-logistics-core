package ypfb.estructuras;

import java.io.Serializable;

/** Pila LIFO dinamica (compatible con apilar/desapilar y adicionar/eliminar). */
public class Pila implements Serializable {
    private static final long serialVersionUID = 1L;
    private final ListaDoble datos = new ListaDoble();

    public Pila() {}
    public Pila(int capacidadReferencia) {}

    public boolean esVacia() { return datos.esVacia(); }
    public int nroElem() { return datos.nroElem(); }

    public void apilar(Object elem) { datos.adiFin(elem); }
    public void adicionar(Object elem) { apilar(elem); }

    public Object desapilar() { return datos.eliFin(); }
    public Object eliminar() { return desapilar(); }

    public Object cima() { return datos.ultimo(); }

    public void vaciar(Pila z) {
        while (!z.esVacia()) {
            adicionar(z.eliminar());
        }
    }

    public void mostrar() { datos.mostrarInverso(); }
}
