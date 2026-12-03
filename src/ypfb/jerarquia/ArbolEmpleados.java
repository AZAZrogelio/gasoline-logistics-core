package ypfb.jerarquia;

import ypfb.estructuras.ArbolJerarquia;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.Nodo;
import ypfb.estructuras.Pila;
import ypfb.estructuras.VerticeN;
import ypfb.modelo.Rol;
import ypfb.modelo.UsuarioSistema;

/**
 * ArbolEmpleados: arbol N-ario unilateral de la estructura organizacional
 * (Jefe General -> Gerentes -> Supervisores -> Conductores).
 * Al ser unilateral (sin referencia de hijo a padre), la busqueda de jefes
 * recorre desde la raiz hacia los subordinados.
 */
public class ArbolEmpleados extends ArbolJerarquia {
    private static final long serialVersionUID = 1L;

    public ArbolEmpleados() {
        super();
    }

    public VerticeN buscarVerticeEmpleado(String idEmpleado) {
        return buscarPorIdR(p, idEmpleado);
    }

    public UsuarioSistema buscarEmpleado(String idEmpleado) {
        VerticeN v = buscarVerticeEmpleado(idEmpleado);
        return v == null ? null : (UsuarioSistema) v.getDato();
    }

    private VerticeN buscarPorIdR(VerticeN q, String idEmpleado) {
        if (q == null || idEmpleado == null) return null;
        if (q.getDato() instanceof UsuarioSistema) {
            UsuarioSistema u = (UsuarioSistema) q.getDato();
            if (u.getId().equalsIgnoreCase(idEmpleado)) return q;
        }
        Nodo h = q.getHijos().getP();
        while (h != null) {
            VerticeN r = buscarPorIdR((VerticeN) h.getDato(), idEmpleado);
            if (r != null) return r;
            h = h.getSig();
        }
        return null;
    }

    /**
     * Halla el jefe inmediato de un empleado recorriendo desde la raiz
     * (porque los hijos no conocen a su padre).
     */
    public UsuarioSistema buscarJefeInmediato(String idEmpleado) {
        if (esVacio()) return null;
        VerticeN padre = buscarPadreEmpleadoR(p, idEmpleado);
        return (padre != null && padre.getDato() instanceof UsuarioSistema)
                ? (UsuarioSistema) padre.getDato() : null;
    }

    private VerticeN buscarPadreEmpleadoR(VerticeN q, String idEmpleado) {
        if (q == null) return null;
        Nodo h = q.getHijos().getP();
        while (h != null) {
            VerticeN hijo = (VerticeN) h.getDato();
            if (hijo.getDato() instanceof UsuarioSistema) {
                UsuarioSistema u = (UsuarioSistema) hijo.getDato();
                if (u.getId().equalsIgnoreCase(idEmpleado)) {
                    return q;
                }
            }
            VerticeN r = buscarPadreEmpleadoR(hijo, idEmpleado);
            if (r != null) return r;
            h = h.getSig();
        }
        return null;
    }

    /**
     * Halla el jefe superior (jefe del jefe inmediato, ej. Gerente de Operaciones)
     * para escalar castigos demasiado graves.
     */
    public UsuarioSistema buscarJefeSuperior(String idEmpleado) {
        UsuarioSistema jefeInmediato = buscarJefeInmediato(idEmpleado);
        if (jefeInmediato == null) return null;
        UsuarioSistema superior = buscarJefeInmediato(jefeInmediato.getId());
        return superior != null ? superior : jefeInmediato;
    }

    /** Verifica si idJefe tiene autoridad jerarquica (directa o indirecta) sobre idEmpleado. */
    public boolean tieneAutoridadSobre(String idJefe, String idEmpleado) {
        VerticeN nodoJefe = buscarVerticeEmpleado(idJefe);
        if (nodoJefe == null) return false;
        return buscarPorIdR(nodoJefe, idEmpleado) != null && !idJefe.equalsIgnoreCase(idEmpleado);
    }

    /** Devuelve todos los empleados con cargo de jefatura (no conductores) usando ListaDoble propia. */
    public ListaDoble obtenerJefes() {
        ListaDoble jefes = new ListaDoble();
        recolectarJefesR(p, jefes);
        return jefes;
    }

    private void recolectarJefesR(VerticeN q, ListaDoble jefes) {
        if (q == null) return;
        if (q.getDato() instanceof UsuarioSistema) {
            UsuarioSistema u = (UsuarioSistema) q.getDato();
            if (u.getRol() != Rol.CONDUCTOR) {
                jefes.adiFin(u);
            }
        }
        Nodo h = q.getHijos().getP();
        while (h != null) {
            recolectarJefesR((VerticeN) h.getDato(), jefes);
            h = h.getSig();
        }
    }

    /** Devuelve la cadena de mando desde la raiz hasta el empleado indicado. */
    public ListaDoble obtenerCadenaMando(String idEmpleado) {
        ListaDoble cadena = new ListaDoble();
        VerticeN v = buscarVerticeEmpleado(idEmpleado);
        if (v == null) return cadena;
        Pila ruta = obtenerCaminoDesdeRaiz(v.getDato());
        if (ruta == null) return cadena;
        while (!ruta.esVacia()) {
            VerticeN nodo = (VerticeN) ruta.eliminar();
            cadena.adiFin(nodo.getDato());
        }
        return cadena;
    }

    public void mostrarCadenaMando(String idEmpleado) {
        VerticeN v = buscarVerticeEmpleado(idEmpleado);
        if (v == null) {
            System.out.println("   Empleado no encontrado en la jerarquia: " + idEmpleado);
            return;
        }
        mostrarCamino(v.getDato());
    }
}
