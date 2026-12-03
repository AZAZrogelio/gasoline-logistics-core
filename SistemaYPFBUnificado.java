import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Scanner;
import java.util.function.Predicate;

/**
 * SISTEMA INTEGRADO DE DISTRIBUCION DE COMBUSTIBLE Y CONTROL DE PENALIZACIONES - YPFB
 * Universidad Mayor de San Andres - INF131 - Estructura de Datos / Programacion III
 *
 * Unificacion en un solo archivo .java:
 *  - Estructuras lineales propias: Pila, Cola, ListaSimple (unilateral), ListaDoble (bilateral)
 *  - Arbol N-ario unilateral propio (VerticeN / ArbolJerarquia: padre -> hijos sin enlace inverso)
 *    especializado en ArbolCastigos y ArbolEmpleados
 *  - Red vial ponderada (Grafo + Mapa) con BFS, DFS, Dijkstra, A*, Floyd-Warshall, Prim y cortes
 *  - Gestion de viajes, incidencias, castigos escalonados por cadena de mando,
 *    justificaciones, apelaciones, meritos, notificaciones y auditoria.
 */
public class SistemaYPFBUnificado {

    // =========================================================================
    // 1. ESTRUCTURAS DE DATOS LINEALES UNIFICADAS
    // =========================================================================

    /** Nodo unilateral para ListaSimple (usado por el Arbol N-ario). */
    static class Nodo {
        private Object dato;
        private Nodo sig;

        public Nodo() {
            this.dato = null;
            this.sig = null;
        }

        public Nodo(Object dato) {
            this.dato = dato;
            this.sig = null;
        }

        public Object getDato() { return dato; }
        public void setDato(Object dato) { this.dato = dato; }
        public Nodo getSig() { return sig; }
        public void setSig(Nodo sig) { this.sig = sig; }
    }

    /** Lista enlazada simple unilateral (el hijo no apunta al padre). */
    static class ListaSimple {
        private Nodo p;
        private int n;

        public ListaSimple() {
            p = null;
            n = 0;
        }

        public Nodo getP() { return p; }
        public boolean esVacia() { return p == null; }
        public int nroElem() { return n; }

        public void adicionar(Object elem) {
            Nodo nuevo = new Nodo(elem);
            if (esVacia()) {
                p = nuevo;
            } else {
                Nodo q = p;
                while (q.getSig() != null) {
                    q = q.getSig();
                }
                q.setSig(nuevo);
            }
            n++;
        }

        public boolean eliminar(Object elem) {
            Nodo ant = null;
            Nodo q = p;
            while (q != null && !q.getDato().equals(elem)) {
                ant = q;
                q = q.getSig();
            }
            if (q == null) return false;
            if (ant == null) {
                p = q.getSig();
            } else {
                ant.setSig(q.getSig());
            }
            n--;
            return true;
        }

        public void mostrar() {
            Nodo q = p;
            while (q != null) {
                System.out.println(q.getDato());
                q = q.getSig();
            }
        }
    }

    /** Nodo bilateral para ListaDoble (usado por Grafo, Pila, Cola y registros). */
    static class NodoD {
        private Object dato;
        private NodoD ant;
        private NodoD sig;

        public NodoD() {
            this.dato = null;
            this.ant = null;
            this.sig = null;
        }

        public NodoD(Object dato) {
            this.dato = dato;
            this.ant = null;
            this.sig = null;
        }

        public Object getDato() { return dato; }
        public void setDato(Object dato) { this.dato = dato; }
        public NodoD getAnt() { return ant; }
        public void setAnt(NodoD ant) { this.ant = ant; }
        public NodoD getSig() { return sig; }
        public void setSig(NodoD sig) { this.sig = sig; }

        public String toString() { return String.valueOf(dato); }
    }

    /** Lista doblemente enlazada unificada (reemplaza ListaDoble + LDoble + LDNormal). */
    static class ListaDoble {
        private NodoD p; // primero (cabecera)
        private NodoD u; // ultimo (fin)
        private int n;

        public ListaDoble() {
            p = null;
            u = null;
            n = 0;
        }

        public NodoD getP() { return p; }
        public NodoD getCabecera() { return p; }
        public NodoD getFin() { return u; }
        public boolean esVacia() { return p == null; }
        public int nroElem() { return n; }

        public void adiPrimero(Object elem) {
            NodoD nuevo = new NodoD(elem);
            if (esVacia()) {
                p = u = nuevo;
            } else {
                nuevo.setSig(p);
                p.setAnt(nuevo);
                p = nuevo;
            }
            n++;
        }

        public void adiFin(Object elem) {
            NodoD nuevo = new NodoD(elem);
            if (esVacia()) {
                p = u = nuevo;
            } else {
                nuevo.setAnt(u);
                u.setSig(nuevo);
                u = nuevo;
            }
            n++;
        }

        public void adicionar(Object elem) {
            adiFin(elem);
        }

        public Object eliPrimero() {
            if (esVacia()) return null;
            Object d = p.getDato();
            if (p == u) {
                p = u = null;
            } else {
                p = p.getSig();
                p.setAnt(null);
            }
            n--;
            return d;
        }

        public Object eliFin() {
            if (esVacia()) return null;
            Object d = u.getDato();
            if (p == u) {
                p = u = null;
            } else {
                u = u.getAnt();
                u.setSig(null);
            }
            n--;
            return d;
        }

        public boolean eliminar(Object elem) {
            NodoD q = p;
            while (q != null && !q.getDato().equals(elem)) {
                q = q.getSig();
            }
            if (q == null) return false;
            if (q.getAnt() == null) {
                p = q.getSig();
            } else {
                q.getAnt().setSig(q.getSig());
            }
            if (q.getSig() == null) {
                u = q.getAnt();
            } else {
                q.getSig().setAnt(q.getAnt());
            }
            n--;
            return true;
        }

        public Object eliminarEnPosicion(int pos1Based) {
            if (pos1Based < 1 || pos1Based > n) return null;
            if (pos1Based == 1) return eliPrimero();
            if (pos1Based == n) return eliFin();
            NodoD q = p;
            for (int i = 1; i < pos1Based; i++) q = q.getSig();
            Object d = q.getDato();
            q.getAnt().setSig(q.getSig());
            q.getSig().setAnt(q.getAnt());
            n--;
            return d;
        }

        // Devuelve el elemento en indice 0..n-1
        public Object get(int i) {
            if (i < 0 || i >= n) return null;
            NodoD q = p;
            int k = 0;
            while (q != null && k < i) {
                q = q.getSig();
                k++;
            }
            return q == null ? null : q.getDato();
        }

        public Object primero() { return esVacia() ? null : p.getDato(); }
        public Object ultimo() { return esVacia() ? null : u.getDato(); }

        public int contarSi(Predicate<Object> filtro) {
            int c = 0;
            for (NodoD q = p; q != null; q = q.getSig()) {
                if (filtro.test(q.getDato())) c++;
            }
            return c;
        }

        public void vaciar() {
            p = u = null;
            n = 0;
        }

        public void mostrar() {
            for (NodoD q = p; q != null; q = q.getSig()) {
                System.out.println("   " + q.getDato());
            }
        }

        public void mostrarInverso() {
            for (NodoD q = u; q != null; q = q.getAnt()) {
                System.out.println("   " + q.getDato());
            }
        }
    }

    /** Pila LIFO dinamica (compatible con apilar/desapilar y adicionar/eliminar). */
    static class Pila {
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

    /** Cola FIFO dinamica (compatible con encolar/desencolar y adicionar/eliminar). */
    static class Cola {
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

    // =========================================================================
    // 2. ARBOL N-ARIO UNILATERAL PROPIO Y SUS ESPECIALIZACIONES
    //    (Cada vertice guarda sus hijos en ListaSimple; el hijo NO apunta al padre)
    // =========================================================================

    static class VerticeN {
        private Object dato;
        private ListaSimple hijos;

        public VerticeN() {
            this.dato = null;
            this.hijos = new ListaSimple();
        }

        public VerticeN(Object dato) {
            this.dato = dato;
            this.hijos = new ListaSimple();
        }

        public Object getDato() { return dato; }
        public void setDato(Object dato) { this.dato = dato; }
        public ListaSimple getHijos() { return hijos; }
        public int grado() { return hijos.nroElem(); }
        public boolean esHoja() { return hijos.esVacia(); }
    }

    /** Arbol N-ario unilateral base (jefe -> subordinados / categoria -> castigos). */
    static class ArbolJerarquia {
        protected VerticeN p; // raiz

        public ArbolJerarquia() {
            p = null;
        }

        public VerticeN getP() { return p; }
        public void setP(VerticeN p) { this.p = p; }
        public boolean esVacio() { return p == null; }

        public void crearRaiz(Object dato) {
            p = new VerticeN(dato);
        }

        public boolean adicionarHijo(Object padre, Object dato) {
            if (esVacio()) {
                System.out.println("Primero cree la raiz");
                return false;
            }
            if (buscar(dato) != null) {
                System.out.println("Ya existe " + dato + " en el arbol");
                return false;
            }
            VerticeN vp = buscar(padre);
            if (vp == null) {
                System.out.println("No existe el padre " + padre);
                return false;
            }
            vp.getHijos().adicionar(new VerticeN(dato));
            return true;
        }

        public boolean eliminar(Object dato) {
            if (esVacio()) return false;
            if (p.getDato().equals(dato)) {
                p = null;
                return true;
            }
            VerticeN padre = buscarPadreR(p, dato);
            if (padre == null) return false;
            Nodo h = padre.getHijos().getP();
            while (h != null) {
                VerticeN x = (VerticeN) h.getDato();
                if (x.getDato().equals(dato)) {
                    padre.getHijos().eliminar(x);
                    return true;
                }
                h = h.getSig();
            }
            return false;
        }

        public VerticeN buscar(Object dato) {
            return buscarR(p, dato);
        }

        protected VerticeN buscarR(VerticeN q, Object dato) {
            if (q == null || dato == null) return null;
            if (q.getDato().equals(dato)) return q;
            Nodo h = q.getHijos().getP();
            while (h != null) {
                VerticeN r = buscarR((VerticeN) h.getDato(), dato);
                if (r != null) return r;
                h = h.getSig();
            }
            return null;
        }

        // Como no hay enlace de hijo a padre, se busca bajando desde la raiz
        public VerticeN buscarPadre(Object datoHijo) {
            if (esVacio() || p.getDato().equals(datoHijo)) return null;
            return buscarPadreR(p, datoHijo);
        }

        protected VerticeN buscarPadreR(VerticeN q, Object dato) {
            if (q == null) return null;
            Nodo h = q.getHijos().getP();
            while (h != null) {
                VerticeN x = (VerticeN) h.getDato();
                if (x.getDato().equals(dato)) {
                    return q;
                }
                VerticeN r = buscarPadreR(x, dato);
                if (r != null) return r;
                h = h.getSig();
            }
            return null;
        }

        public int nelement() { return nelementR(p); }
        private int nelementR(VerticeN q) {
            if (q == null) return 0;
            int n = 1;
            Nodo h = q.getHijos().getP();
            while (h != null) {
                n += nelementR((VerticeN) h.getDato());
                h = h.getSig();
            }
            return n;
        }

        public int nroHojas() { return nroHojasR(p); }
        private int nroHojasR(VerticeN q) {
            if (q == null) return 0;
            if (q.esHoja()) return 1;
            int n = 0;
            Nodo h = q.getHijos().getP();
            while (h != null) {
                n += nroHojasR((VerticeN) h.getDato());
                h = h.getSig();
            }
            return n;
        }

        public int altura() { return alturaR(p); }
        private int alturaR(VerticeN q) {
            if (q == null) return 0;
            int max = 0;
            Nodo h = q.getHijos().getP();
            while (h != null) {
                int a = alturaR((VerticeN) h.getDato());
                if (a > max) max = a;
                h = h.getSig();
            }
            return max + 1;
        }

        public int nivel(Object dato) { return nivelR(p, dato, 1); }
        private int nivelR(VerticeN q, Object dato, int nv) {
            if (q == null) return -1;
            if (q.getDato().equals(dato)) return nv;
            Nodo h = q.getHijos().getP();
            while (h != null) {
                int r = nivelR((VerticeN) h.getDato(), dato, nv + 1);
                if (r != -1) return r;
                h = h.getSig();
            }
            return -1;
        }

        // Construye una Pila con el camino desde la raiz (tope) hasta el dato
        public Pila obtenerCaminoDesdeRaiz(Object dato) {
            Pila ruta = new Pila();
            if (!caminoR(p, dato, ruta)) return null;
            return ruta;
        }

        public void mostrarCamino(Object dato) {
            Pila ruta = obtenerCaminoDesdeRaiz(dato);
            if (ruta == null) {
                System.out.println("No existe " + dato);
                return;
            }
            StringBuilder sb = new StringBuilder();
            while (!ruta.esVacia()) {
                VerticeN v = (VerticeN) ruta.eliminar();
                sb.append(v.getDato());
                if (!ruta.esVacia()) sb.append(" > ");
            }
            System.out.println(sb);
        }

        protected boolean caminoR(VerticeN q, Object dato, Pila ruta) {
            if (q == null) return false;
            if (q.getDato().equals(dato)) {
                ruta.adicionar(q);
                return true;
            }
            Nodo h = q.getHijos().getP();
            while (h != null) {
                if (caminoR((VerticeN) h.getDato(), dato, ruta)) {
                    ruta.adicionar(q);
                    return true;
                }
                h = h.getSig();
            }
            return false;
        }

        public void DFSenPreordenR(VerticeN q) {
            if (q != null) {
                System.out.println("   " + q.getDato());
                Nodo h = q.getHijos().getP();
                while (h != null) {
                    DFSenPreordenR((VerticeN) h.getDato());
                    h = h.getSig();
                }
            }
        }

        public void DFSenPosordenR(VerticeN q) {
            if (q != null) {
                Nodo h = q.getHijos().getP();
                while (h != null) {
                    DFSenPosordenR((VerticeN) h.getDato());
                    h = h.getSig();
                }
                System.out.println("   " + q.getDato());
            }
        }

        public void mostrarNivelBFSCola() {
            if (esVacio()) return;
            Cola c = new Cola();
            c.adicionar(p);
            while (!c.esVacia()) {
                VerticeN v = (VerticeN) c.eliminar();
                System.out.println("   " + v.getDato());
                Nodo h = v.getHijos().getP();
                while (h != null) {
                    c.adicionar(h.getDato());
                    h = h.getSig();
                }
            }
        }

        public void mostrarIndentado(VerticeN q, int nv) {
            if (q != null) {
                StringBuilder sb = new StringBuilder("   ");
                for (int i = 1; i < nv; i++) sb.append("    ");
                if (nv > 1) sb.append("+-- ");
                System.out.println(sb + "" + q.getDato());
                Nodo h = q.getHijos().getP();
                while (h != null) {
                    mostrarIndentado((VerticeN) h.getDato(), nv + 1);
                    h = h.getSig();
                }
            }
        }
    }

    // =========================================================================
    // 3. ENUMS Y ENTIDADES DE DOMINIO (EMPLEADOS, CASTIGOS, INCIDENCIAS)
    // =========================================================================

    enum Rol {
        CONDUCTOR, SUPERVISOR, GERENTE_OPERACIONES, GERENTE_GENERAL, ADMINISTRADOR
    }

    enum Gravedad {
        LEVE(1), MODERADA(2), GRAVE(3), CRITICA(4);

        private final int nivelSeveridad;
        Gravedad(int nivelSeveridad) { this.nivelSeveridad = nivelSeveridad; }
        public int getNivelSeveridad() { return nivelSeveridad; }
    }

    enum TipoIncidencia {
        RETRASO, DESVIO, VIAJE_INCOMPLETO, PARADA_NO_AUTORIZADA, FALTA_COMUNICACION, OTRO
    }

    enum EstadoPenalizacion {
        PROPUESTA, APROBADA, RECHAZADA, APELADA, SUSPENDIDA, ANULADA, CERRADA
    }

    /** Clase base de empleado/usuario en la jerarquia institucional. */
    static class UsuarioSistema {
        private String id, nombre, telefono, correo;
        private Rol rol;
        private boolean activo = true;

        public UsuarioSistema(String id, String nombre, String telefono, String correo, Rol rol) {
            this.id = id;
            this.nombre = nombre;
            this.telefono = telefono;
            this.correo = correo;
            this.rol = rol;
        }

        public String getId() { return id; }
        public String getNombre() { return nombre; }
        public String getTelefono() { return telefono; }
        public String getCorreo() { return correo; }
        public Rol getRol() { return rol; }
        public boolean isActivo() { return activo; }
        public void setActivo(boolean activo) { this.activo = activo; }

        public String resumen() { return id + " - " + nombre + " (" + rol + ")"; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o instanceof String) return id.equalsIgnoreCase((String) o);
            if (!(o instanceof UsuarioSistema)) return false;
            return id.equalsIgnoreCase(((UsuarioSistema) o).id);
        }

        @Override
        public String toString() { return resumen(); }
    }

    static class Gerente extends UsuarioSistema {
        private String departamento;

        public Gerente(String id, String n, String t, String c, Rol rol, String departamento) {
            super(id, n, t, c, rol);
            if (rol != Rol.GERENTE_OPERACIONES && rol != Rol.GERENTE_GENERAL) {
                throw new IllegalArgumentException("Rol de gerente invalido");
            }
            this.departamento = departamento;
        }

        public String getDepartamento() { return departamento; }
        public boolean puedeAutorizar() { return isActivo(); }
    }

    static class Supervisor extends UsuarioSistema {
        private String area;

        public Supervisor(String id, String n, String t, String c, String area) {
            super(id, n, t, c, Rol.SUPERVISOR);
            this.area = area;
        }

        public String getArea() { return area; }
        public boolean puedeRevisar() { return isActivo(); }
    }

    static class Conductor extends UsuarioSistema {
        private String licencia, placa;
        private int racha, desempeno = 100, totalViajes, incidencias;

        public Conductor(String id, String n, String t, String c, String licencia, String placa) {
            super(id, n, t, c, Rol.CONDUCTOR);
            this.licencia = licencia;
            this.placa = placa;
        }

        public String getLicencia() { return licencia; }
        public String getPlaca() { return placa; }
        public int getRacha() { return racha; }
        public int getDesempeno() { return desempeno; }
        public int getTotalViajes() { return totalViajes; }
        public int getIncidencias() { return incidencias; }

        public void viajeCorrecto() {
            totalViajes++;
            racha++;
            desempeno = Math.min(100, desempeno + 2);
        }

        public void viajeConIncidencia() {
            totalViajes++;
            racha = 0;
        }

        public void aplicarCastigo(int puntosDescuento) {
            incidencias++;
            desempeno = Math.max(0, desempeno - Math.max(0, puntosDescuento));
        }

        public void restaurarPorLiberacion(int puntosRestaurar) {
            desempeno = Math.min(100, desempeno + Math.max(0, puntosRestaurar));
        }

        public void ajustarDesempeno(int puntos) {
            desempeno = Math.max(0, Math.min(100, desempeno + puntos));
        }

        public String nivel() {
            if (desempeno >= 90) return "EXCELENTE";
            if (desempeno >= 75) return "BUENO";
            if (desempeno >= 50) return "OBSERVACION";
            return "SEGUIMIENTO";
        }

        @Override
        public String toString() {
            return resumen() + " | Lic=" + licencia + " | Placa=" + placa
                    + " | Desempeno=" + desempeno + "/100 (" + nivel() + ") | Racha=" + racha;
        }
    }

    /** Clase Castigo: representa la sancion tipificada dentro del ArbolCastigos. */
    static class Castigo {
        private String codigo;
        private String nombre;
        private String descripcion;
        private Gravedad gravedad;
        private int severidad;        // 1=Leve, 2=Moderada, 3=Grave, 4=Critica
        private int puntosDescuento;
        private boolean requiereGerencia; // true si es demasiado grave

        public Castigo(String codigo, String nombre, Gravedad gravedad, int severidad,
                       int puntosDescuento, String descripcion) {
            this.codigo = codigo;
            this.nombre = nombre;
            this.gravedad = gravedad;
            this.severidad = severidad;
            this.puntosDescuento = Math.max(0, puntosDescuento);
            this.descripcion = descripcion;
            this.requiereGerencia = (gravedad == Gravedad.GRAVE || gravedad == Gravedad.CRITICA || severidad >= 3);
        }

        public String getCodigo() { return codigo; }
        public String getNombre() { return nombre; }
        public String getDescripcion() { return descripcion; }
        public Gravedad getGravedad() { return gravedad; }
        public int getSeveridad() { return severidad; }
        public int getPuntosDescuento() { return puntosDescuento; }
        public boolean isRequiereGerencia() { return requiereGerencia; }

        /** Indica si el castigo es demasiado grave y debe escalar al jefe superior (Gerencia). */
        public boolean esDemasiadoGrave() {
            return requiereGerencia;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o instanceof String) {
                String s = (String) o;
                return codigo.equalsIgnoreCase(s) || nombre.equalsIgnoreCase(s);
            }
            if (!(o instanceof Castigo)) return false;
            return codigo.equalsIgnoreCase(((Castigo) o).codigo);
        }

        @Override
        public String toString() {
            return "[" + codigo + "] " + nombre + " (Gravedad=" + gravedad
                    + ", Sev=" + severidad + ", -" + puntosDescuento + " pts"
                    + (requiereGerencia ? ", ESCALA A GERENCIA" : ", Jefe Inmediato") + ")";
        }
    }

    /**
     * ArbolCastigos: especializacion del Arbol N-ario unilateral para tipificar castigos.
     * Raiz ("Castigos") -> Categorias por gravedad -> Vertices hoja con objetos Castigo.
     */
    static class ArbolCastigos extends ArbolJerarquia {

        public ArbolCastigos() {
            super();
        }

        public void cargarJerarquiaPorDefecto() {
            crearRaiz("Castigos");
            adicionarHijo("Castigos", "Falta leve");
            adicionarHijo("Castigos", "Falta moderada");
            adicionarHijo("Castigos", "Falta grave");
            adicionarHijo("Castigos", "Falta muy grave");

            // Nivel 1: Leves (los aplica directamente el jefe inmediato)
            adicionarHijo("Falta leve", new Castigo("CAS-01", "Llamada de atencion verbal",
                    Gravedad.LEVE, 1, 2, "Retraso menor o desvio minimo sin riesgo operativo"));
            adicionarHijo("Falta leve", new Castigo("CAS-02", "Amonestacion escrita",
                    Gravedad.LEVE, 1, 3, "Reiteracion de retraso leve o falta de reporte oportuno"));

            // Nivel 2: Moderadas (los aplica el jefe inmediato con registro formal)
            adicionarHijo("Falta moderada", new Castigo("CAS-03", "Suspension 1 dia",
                    Gravedad.MODERADA, 2, 5, "Desvio injustificado o retraso superior a 45 minutos"));
            adicionarHijo("Falta moderada", new Castigo("CAS-04", "Reasignacion temporal de ruta",
                    Gravedad.MODERADA, 2, 6, "Incumplimiento de protocolo de parada segura"));

            // Nivel 3: Graves (demasiado graves -> escalan al jefe superior / Gerencia)
            adicionarHijo("Falta grave", new Castigo("CAS-05", "Suspension 3 dias",
                    Gravedad.GRAVE, 3, 10, "Retraso mayor a 2 horas o desvio critico de ruta"));
            adicionarHijo("Falta grave", new Castigo("CAS-06", "Descuento salarial y auditoria",
                    Gravedad.GRAVE, 3, 12, "Viaje incompleto injustificado en transporte de combustible"));

            // Nivel 4: Criticas / Muy graves (escalan hasta Gerencia General)
            adicionarHijo("Falta muy grave", new Castigo("CAS-07", "Despido",
                    Gravedad.CRITICA, 4, 25, "Abandono de cisterna o manipulacion dolosa de ruta"));
            adicionarHijo("Falta muy grave", new Castigo("CAS-08", "Denuncia legal",
                    Gravedad.CRITICA, 4, 30, "Sustraccion o perdida grave de hidrocarburos"));
        }

        /**
         * Halla el vertice del arbol de castigos correspondiente a la gravedad/severidad.
         * Como el arbol es unilateral, recorre desde la raiz hacia abajo.
         */
        public VerticeN hallarVerticeCastigo(Gravedad gravedad, int severidadPreferida) {
            return hallarVerticeCastigoR(p, gravedad, severidadPreferida);
        }

        public VerticeN hallarVerticeCastigo(Gravedad gravedad) {
            return hallarVerticeCastigo(gravedad, gravedad.getNivelSeveridad());
        }

        private VerticeN hallarVerticeCastigoR(VerticeN q, Gravedad gravedad, int severidad) {
            if (q == null) return null;
            if (q.getDato() instanceof Castigo) {
                Castigo c = (Castigo) q.getDato();
                if (c.getGravedad() == gravedad && c.getSeveridad() >= severidad) {
                    return q;
                }
            }
            Nodo h = q.getHijos().getP();
            VerticeN coincidenciaParcial = null;
            while (h != null) {
                VerticeN hijo = (VerticeN) h.getDato();
                if (hijo.getDato() instanceof Castigo) {
                    Castigo c = (Castigo) hijo.getDato();
                    if (c.getGravedad() == gravedad) {
                        if (c.getSeveridad() == severidad) return hijo;
                        if (coincidenciaParcial == null) coincidenciaParcial = hijo;
                    }
                } else {
                    VerticeN r = hallarVerticeCastigoR(hijo, gravedad, severidad);
                    if (r != null) return r;
                }
                h = h.getSig();
            }
            return coincidenciaParcial;
        }
    }

    /**
     * ArbolEmpleados: arbol N-ario unilateral de la estructura organizacional
     * (Jefe General -> Gerentes -> Supervisores -> Conductores).
     * Al ser unilateral (sin referencia de hijo a padre), la busqueda de jefes
     * recorre desde la raiz hacia los subordinados.
     */
    static class ArbolEmpleados extends ArbolJerarquia {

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

        public void mostrarCadenaMando(String idEmpleado) {
            VerticeN v = buscarVerticeEmpleado(idEmpleado);
            if (v == null) {
                System.out.println("   Empleado no encontrado en la jerarquia: " + idEmpleado);
                return;
            }
            mostrarCamino(v.getDato());
        }
    }

    // =========================================================================
    // 4. GRAFO PONDERADO Y MAPA DE DISTRIBUCION YPFB (DIJKSTRA, A*, FLOYD, PRIM)
    // =========================================================================

    static class Arista {
        private VerticeG destino;
        private double distancia; // km
        private double tiempo;    // horas
        private double costo;     // Bs
        private boolean habilitada;

        public Arista() {
            this.habilitada = true;
        }

        public VerticeG getDestino() { return destino; }
        public void setDestino(VerticeG destino) { this.destino = destino; }
        public double getDistancia() { return distancia; }
        public void setDistancia(double distancia) { this.distancia = distancia; }
        public double getTiempo() { return tiempo; }
        public void setTiempo(double tiempo) { this.tiempo = tiempo; }
        public double getCosto() { return costo; }
        public void setCosto(double costo) { this.costo = costo; }
        public boolean isHabilitada() { return habilitada; }
        public void setHabilitada(boolean habilitada) { this.habilitada = habilitada; }

        public double getPeso(int criterio) {
            if (criterio == Grafo.TIEMPO) return tiempo;
            if (criterio == Grafo.COSTO) return costo;
            return distancia;
        }
    }

    static class VerticeG {
        private int id;
        private String nombre;
        private String tipo; // PLANTA, CIUDAD o ESTACION
        private double capacidad;
        private double stock;
        private ListaDoble ady;
        private double latitud;
        private double longitud;
        private boolean ubicado;

        public VerticeG() {
            this.ady = new ListaDoble();
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public String getTipo() { return tipo; }
        public void setTipo(String tipo) { this.tipo = tipo; }
        public double getCapacidad() { return capacidad; }
        public void setCapacidad(double capacidad) { this.capacidad = capacidad; }
        public double getStock() { return stock; }
        public void setStock(double stock) { this.stock = stock; }
        public ListaDoble getAdy() { return ady; }
        public double getLatitud() { return latitud; }
        public double getLongitud() { return longitud; }
        public boolean isUbicado() { return ubicado; }

        public void setCoordenadas(double latitud, double longitud) {
            this.latitud = latitud;
            this.longitud = longitud;
            this.ubicado = true;
        }

        @Override
        public String toString() {
            return nombre + " (" + tipo + ")";
        }
    }

    static class ResultadoRuta {
        private String algoritmo;
        private Pila ruta;
        private double total;
        private double distanciaKm;
        private double tiempoHoras;
        private double costoBs;
        private int expandidos;
        private long nanos;

        public String getAlgoritmo() { return algoritmo; }
        public void setAlgoritmo(String algoritmo) { this.algoritmo = algoritmo; }
        public Pila getRuta() { return ruta; }
        public void setRuta(Pila ruta) { this.ruta = ruta; }
        public double getTotal() { return total; }
        public void setTotal(double total) { this.total = total; }
        public double getDistanciaKm() { return distanciaKm; }
        public void setDistanciaKm(double distanciaKm) { this.distanciaKm = distanciaKm; }
        public double getTiempoHoras() { return tiempoHoras; }
        public void setTiempoHoras(double tiempoHoras) { this.tiempoHoras = tiempoHoras; }
        public double getCostoBs() { return costoBs; }
        public void setCostoBs(double costoBs) { this.costoBs = costoBs; }
        public int getExpandidos() { return expandidos; }
        public void setExpandidos(int expandidos) { this.expandidos = expandidos; }
        public long getNanos() { return nanos; }
        public void setNanos(long nanos) { this.nanos = nanos; }
    }

    static class Grafo {
        public static final int DISTANCIA = 1;
        public static final int TIEMPO = 2;
        public static final int COSTO = 3;
        public static final double INF = Double.MAX_VALUE;

        private final ListaDoble vertices = new ListaDoble();

        public boolean esVacio() { return vertices.esVacia(); }
        public int nroVertices() { return vertices.nroElem(); }

        public int nroAristas() {
            int s = 0;
            NodoD q = vertices.getP();
            while (q != null) {
                s += ((VerticeG) q.getDato()).getAdy().nroElem();
                q = q.getSig();
            }
            return s / 2;
        }

        public VerticeG getVertice(int id) { return (VerticeG) vertices.get(id); }

        public VerticeG buscar(String nombre) {
            NodoD q = vertices.getP();
            while (q != null) {
                VerticeG v = (VerticeG) q.getDato();
                if (v.getNombre().equalsIgnoreCase(nombre)) return v;
                q = q.getSig();
            }
            return null;
        }

        public static String nombreCriterio(int criterio) {
            if (criterio == TIEMPO) return "tiempo";
            if (criterio == COSTO) return "costo";
            return "distancia";
        }

        public static String unidad(int criterio) {
            if (criterio == TIEMPO) return "h";
            if (criterio == COSTO) return "Bs";
            return "km";
        }

        public VerticeG adicionarVertice(String nombre, String tipo, double capacidad, double stock) {
            if (buscar(nombre) != null) return null;
            VerticeG v = new VerticeG();
            v.setId(vertices.nroElem());
            v.setNombre(nombre);
            v.setTipo(tipo);
            v.setCapacidad(capacidad);
            v.setStock(stock);
            vertices.adicionar(v);
            return v;
        }

        public Arista buscarArista(VerticeG a, VerticeG b) {
            NodoD q = a.getAdy().getP();
            while (q != null) {
                Arista x = (Arista) q.getDato();
                if (x.getDestino() == b) return x;
                q = q.getSig();
            }
            return null;
        }

        private Arista crearArista(VerticeG destino, double dist, double tiempo, double costo) {
            Arista x = new Arista();
            x.setDestino(destino);
            x.setDistancia(dist);
            x.setTiempo(tiempo);
            x.setCosto(costo);
            return x;
        }

        public boolean adicionarArista(String a, String b, double dist, double tiempo, double costo) {
            VerticeG va = buscar(a);
            VerticeG vb = buscar(b);
            if (va == null || vb == null || va == vb || buscarArista(va, vb) != null) return false;
            va.getAdy().adicionar(crearArista(vb, dist, tiempo, costo));
            vb.getAdy().adicionar(crearArista(va, dist, tiempo, costo));
            return true;
        }

        public boolean cambiarEstado(String a, String b, boolean habilitada) {
            VerticeG va = buscar(a);
            VerticeG vb = buscar(b);
            if (va == null || vb == null) return false;
            Arista x = buscarArista(va, vb);
            Arista y = buscarArista(vb, va);
            if (x == null || y == null) return false;
            x.setHabilitada(habilitada);
            y.setHabilitada(habilitada);
            return true;
        }

        /** Verifica si existe alguna carretera bloqueada en la red. */
        public String obtenerResumenBloqueos() {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < nroVertices(); i++) {
                VerticeG v = getVertice(i);
                NodoD q = v.getAdy().getP();
                while (q != null) {
                    Arista a = (Arista) q.getDato();
                    if (!a.isHabilitada() && v.getId() < a.getDestino().getId()) {
                        if (sb.length() > 0) sb.append("; ");
                        sb.append(v.getNombre()).append("-").append(a.getDestino().getNombre());
                    }
                    q = q.getSig();
                }
            }
            return sb.toString();
        }

        public void mostrar() {
            for (int i = 0; i < nroVertices(); i++) {
                VerticeG v = getVertice(i);
                System.out.println("   " + v + "  [capacidad=" + v.getCapacidad() + ", stock=" + v.getStock() + "]");
                NodoD q = v.getAdy().getP();
                while (q != null) {
                    Arista a = (Arista) q.getDato();
                    System.out.println(String.format("     <-> %-14s %6.0f km  %5.1f h  Bs %6.0f  %s",
                            a.getDestino().getNombre(), a.getDistancia(), a.getTiempo(), a.getCosto(),
                            a.isHabilitada() ? "habilitada" : "BLOQUEADA"));
                    q = q.getSig();
                }
            }
        }

        public void BFS(String origen) {
            VerticeG o = buscar(origen);
            if (o == null) return;
            boolean[] vis = new boolean[nroVertices()];
            Cola c = new Cola();
            vis[o.getId()] = true;
            c.adicionar(o);
            while (!c.esVacia()) {
                VerticeG v = (VerticeG) c.eliminar();
                System.out.print(v.getNombre() + "  ");
                NodoD q = v.getAdy().getP();
                while (q != null) {
                    Arista a = (Arista) q.getDato();
                    VerticeG w = a.getDestino();
                    if (a.isHabilitada() && !vis[w.getId()]) {
                        vis[w.getId()] = true;
                        c.adicionar(w);
                    }
                    q = q.getSig();
                }
            }
            System.out.println();
        }

        public void DFS(String origen) {
            VerticeG o = buscar(origen);
            if (o == null) return;
            boolean[] vis = new boolean[nroVertices()];
            DFSR(o, vis);
            System.out.println();
        }

        private void DFSR(VerticeG v, boolean[] vis) {
            vis[v.getId()] = true;
            System.out.print(v.getNombre() + "  ");
            NodoD q = v.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                VerticeG w = a.getDestino();
                if (a.isHabilitada() && !vis[w.getId()]) {
                    DFSR(w, vis);
                }
                q = q.getSig();
            }
        }

        private void marcarR(VerticeG v, int[] comp, int c) {
            comp[v.getId()] = c;
            NodoD q = v.getAdy().getP();
            while (q != null) {
                Arista a = (Arista) q.getDato();
                VerticeG w = a.getDestino();
                if (a.isHabilitada() && comp[w.getId()] == -1) {
                    marcarR(w, comp, c);
                }
                q = q.getSig();
            }
        }

        private int etiquetar(int[] comp) {
            int c = 0;
            for (int i = 0; i < comp.length; i++) {
                if (comp[i] == -1) {
                    marcarR(getVertice(i), comp, c);
                    c++;
                }
            }
            return c;
        }

        public int nroComponentes() {
            int[] comp = new int[nroVertices()];
            Arrays.fill(comp, -1);
            return etiquetar(comp);
        }

        public void mostrarComponentes() {
            int n = nroVertices();
            int[] comp = new int[n];
            Arrays.fill(comp, -1);
            int c = etiquetar(comp);
            System.out.println("   Componentes conexas: " + c);
            for (int k = 0; k < c; k++) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < n; i++) {
                    if (comp[i] == k) sb.append(getVertice(i).getNombre()).append("  ");
                }
                System.out.println("      Zona " + (k + 1) + ": " + sb);
            }
        }

        public int grado(VerticeG v) {
            int g = 0;
            NodoD q = v.getAdy().getP();
            while (q != null) {
                if (((Arista) q.getDato()).isHabilitada()) g++;
                q = q.getSig();
            }
            return g;
        }

        public void mostrarGrados() {
            int n = nroVertices();
            System.out.println("   Grado y centralidad de grado:");
            for (int i = 0; i < n; i++) {
                VerticeG v = getVertice(i);
                int g = grado(v);
                double cen = n > 1 ? (double) g / (n - 1) : 0;
                System.out.println(String.format("      %-14s grado=%d  centralidad=%.2f", v.getNombre(), g, cen));
            }
        }

        public void mostrarNodosCriticos() {
            int n = nroVertices();
            int base = nroComponentes();
            boolean hay = false;
            System.out.println("   Nodos criticos (puntos de articulacion):");
            for (int x = 0; x < n; x++) {
                int[] comp = new int[n];
                Arrays.fill(comp, -1);
                comp[x] = -2;
                if (etiquetar(comp) > base) {
                    System.out.println("      " + getVertice(x));
                    hay = true;
                }
            }
            if (!hay) System.out.println("      (ninguno)");
        }

        private int dijkstra(VerticeG origen, VerticeG destino, int criterio, double[] dist, int[] ant) {
            int n = nroVertices();
            int expandidos = 0;
            boolean[] fijo = new boolean[n];
            for (int i = 0; i < n; i++) {
                dist[i] = INF;
                ant[i] = -1;
            }
            dist[origen.getId()] = 0;
            for (int k = 0; k < n; k++) {
                int u = -1;
                for (int i = 0; i < n; i++) {
                    if (!fijo[i] && dist[i] < INF && (u == -1 || dist[i] < dist[u])) u = i;
                }
                if (u == -1) break;
                fijo[u] = true;
                expandidos++;
                if (destino != null && u == destino.getId()) break;
                NodoD q = getVertice(u).getAdy().getP();
                while (q != null) {
                    Arista a = (Arista) q.getDato();
                    int w = a.getDestino().getId();
                    if (a.isHabilitada() && !fijo[w]) {
                        double nd = dist[u] + a.getPeso(criterio);
                        if (nd < dist[w]) {
                            dist[w] = nd;
                            ant[w] = u;
                        }
                    }
                    q = q.getSig();
                }
            }
            return expandidos;
        }

        public double distanciaMinima(String o, String d, int criterio) {
            VerticeG vo = buscar(o);
            VerticeG vd = buscar(d);
            if (vo == null || vd == null) return INF;
            double[] dist = new double[nroVertices()];
            int[] ant = new int[nroVertices()];
            dijkstra(vo, null, criterio, dist, ant);
            return dist[vd.getId()];
        }

        public static double distanciaRecta(VerticeG a, VerticeG b) {
            double R = 6371.0;
            double f1 = Math.toRadians(a.getLatitud());
            double f2 = Math.toRadians(b.getLatitud());
            double df = f2 - f1;
            double dl = Math.toRadians(b.getLongitud() - a.getLongitud());
            double h = Math.sin(df / 2) * Math.sin(df / 2)
                    + Math.cos(f1) * Math.cos(f2) * Math.sin(dl / 2) * Math.sin(dl / 2);
            return 2 * R * Math.asin(Math.sqrt(h));
        }

        private boolean todosUbicados() {
            NodoD q = vertices.getP();
            while (q != null) {
                if (!((VerticeG) q.getDato()).isUbicado()) return false;
                q = q.getSig();
            }
            return true;
        }

        private double factorHeuristica(int criterio) {
            double f = 1;
            double r = INF;
            NodoD q = vertices.getP();
            while (q != null) {
                VerticeG u = (VerticeG) q.getDato();
                NodoD z = u.getAdy().getP();
                while (z != null) {
                    Arista a = (Arista) z.getDato();
                    double recta = distanciaRecta(u, a.getDestino());
                    if (a.getDistancia() > 0) {
                        if (recta > 0 && a.getDistancia() / recta < f) f = a.getDistancia() / recta;
                        double ratio = a.getPeso(criterio) / a.getDistancia();
                        if (ratio < r) r = ratio;
                    }
                    z = z.getSig();
                }
                q = q.getSig();
            }
            if (criterio == DISTANCIA) return f;
            return r == INF ? 0 : f * r;
        }

        private int aEstrella(VerticeG origen, VerticeG destino, int criterio, double[] g, int[] ant) {
            int n = nroVertices();
            boolean[] cerrado = new boolean[n];
            double[] f = new double[n];
            double k = todosUbicados() ? factorHeuristica(criterio) : 0;
            for (int i = 0; i < n; i++) {
                g[i] = INF;
                f[i] = INF;
                ant[i] = -1;
            }
            g[origen.getId()] = 0;
            f[origen.getId()] = k * distanciaRecta(origen, destino);
            int expandidos = 0;
            for (int it = 0; it < n; it++) {
                int u = -1;
                for (int i = 0; i < n; i++) {
                    if (!cerrado[i] && g[i] < INF && (u == -1 || f[i] < f[u])) u = i;
                }
                if (u == -1) break;
                cerrado[u] = true;
                expandidos++;
                if (u == destino.getId()) break;
                NodoD q = getVertice(u).getAdy().getP();
                while (q != null) {
                    Arista a = (Arista) q.getDato();
                    VerticeG wv = a.getDestino();
                    int w = wv.getId();
                    if (a.isHabilitada() && !cerrado[w]) {
                        double ng = g[u] + a.getPeso(criterio);
                        if (ng < g[w]) {
                            g[w] = ng;
                            ant[w] = u;
                            f[w] = ng + k * distanciaRecta(wv, destino);
                        }
                    }
                    q = q.getSig();
                }
            }
            return expandidos;
        }

        public ResultadoRuta buscarRuta(String o, String d, int criterio, boolean usarAEstrella) {
            VerticeG vo = buscar(o);
            VerticeG vd = buscar(d);
            if (vo == null || vd == null) return null;
            int n = nroVertices();
            double[] dist = new double[n];
            int[] ant = new int[n];
            ResultadoRuta r = new ResultadoRuta();
            if (usarAEstrella) {
                r.setAlgoritmo("A*");
                r.setExpandidos(aEstrella(vo, vd, criterio, dist, ant));
            } else {
                r.setAlgoritmo("Dijkstra");
                r.setExpandidos(dijkstra(vo, vd, criterio, dist, ant));
            }
            r.setTotal(dist[vd.getId()]);
            if (dist[vd.getId()] != INF) {
                Pila ruta = new Pila();
                double sumKm = 0, sumH = 0, sumBs = 0;
                int k = vd.getId();
                while (k != -1) {
                    ruta.adicionar(getVertice(k));
                    int prev = ant[k];
                    if (prev != -1) {
                        Arista ar = buscarArista(getVertice(prev), getVertice(k));
                        if (ar != null) {
                            sumKm += ar.getDistancia();
                            sumH += ar.getTiempo();
                            sumBs += ar.getCosto();
                        }
                    }
                    k = prev;
                }
                r.setRuta(ruta);
                r.setDistanciaKm(sumKm);
                r.setTiempoHoras(sumH);
                r.setCostoBs(sumBs);
            }
            return r;
        }

        public double[][] floyd(int criterio) {
            int n = nroVertices();
            double[][] m = new double[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) m[i][j] = (i == j) ? 0 : INF;
            }
            for (int i = 0; i < n; i++) {
                NodoD q = getVertice(i).getAdy().getP();
                while (q != null) {
                    Arista a = (Arista) q.getDato();
                    int j = a.getDestino().getId();
                    if (a.isHabilitada() && a.getPeso(criterio) < m[i][j]) m[i][j] = a.getPeso(criterio);
                    q = q.getSig();
                }
            }
            for (int k = 0; k < n; k++) {
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        if (m[i][k] < INF && m[k][j] < INF && m[i][k] + m[k][j] < m[i][j]) {
                            m[i][j] = m[i][k] + m[k][j];
                        }
                    }
                }
            }
            return m;
        }

        public void mostrarFloyd(int criterio) {
            int n = nroVertices();
            double[][] m = floyd(criterio);
            System.out.println("   Matriz de caminos minimos (Floyd-Warshall) por " + nombreCriterio(criterio) + ":");
            System.out.print(String.format("   %-8s", ""));
            for (int j = 0; j < n; j++) {
                String nom = getVertice(j).getNombre();
                System.out.print(String.format("%8s", nom.length() > 7 ? nom.substring(0, 7) : nom));
            }
            System.out.println();
            for (int i = 0; i < n; i++) {
                String nom = getVertice(i).getNombre();
                System.out.print(String.format("   %-8s", nom.length() > 7 ? nom.substring(0, 7) : nom));
                for (int j = 0; j < n; j++) {
                    System.out.print(m[i][j] == INF ? String.format("%8s", "--") : String.format("%8.1f", m[i][j]));
                }
                System.out.println();
            }
        }

        public void mostrarPrim(String inicio, int criterio) {
            VerticeG vi = buscar(inicio);
            if (vi == null) return;
            int n = nroVertices();
            boolean[] en = new boolean[n];
            double[] key = new double[n];
            int[] padre = new int[n];
            for (int i = 0; i < n; i++) { key[i] = INF; padre[i] = -1; }
            key[vi.getId()] = 0;
            double total = 0;
            System.out.println("   Arbol de expansion minima (Prim) desde " + inicio + ":");
            for (int k = 0; k < n; k++) {
                int u = -1;
                for (int i = 0; i < n; i++) {
                    if (!en[i] && key[i] < INF && (u == -1 || key[i] < key[u])) u = i;
                }
                if (u == -1) break;
                en[u] = true;
                if (padre[u] != -1) {
                    System.out.println(String.format("      %-14s - %-14s %8.1f %s",
                            getVertice(padre[u]).getNombre(), getVertice(u).getNombre(), key[u], unidad(criterio)));
                    total += key[u];
                }
                NodoD q = getVertice(u).getAdy().getP();
                while (q != null) {
                    Arista a = (Arista) q.getDato();
                    int w = a.getDestino().getId();
                    if (a.isHabilitada() && !en[w] && a.getPeso(criterio) < key[w]) {
                        key[w] = a.getPeso(criterio);
                        padre[w] = u;
                    }
                    q = q.getSig();
                }
            }
            System.out.println(String.format("      Total red base: %.1f %s", total, unidad(criterio)));
        }
    }

    static class Mapa {
        private final String nombre;
        private final Grafo grafo;

        public Mapa(String nombre) {
            this.nombre = nombre;
            this.grafo = new Grafo();
        }

        public String getNombre() { return nombre; }
        public Grafo getGrafo() { return grafo; }

        private void agregarVertice(String nombre, String tipo, double cap, double stock, double lat, double lon) {
            VerticeG v = grafo.adicionarVertice(nombre, tipo, cap, stock);
            if (v != null) v.setCoordenadas(lat, lon);
        }

        public void agregarPlanta(String nombre, double cap, double stock, double lat, double lon) {
            agregarVertice(nombre, "PLANTA", cap, stock, lat, lon);
        }

        public void agregarCiudad(String nombre, double cap, double stock, double lat, double lon) {
            agregarVertice(nombre, "CIUDAD", cap, stock, lat, lon);
        }

        public void agregarEstacion(String nombre, double cap, double stock, double lat, double lon) {
            agregarVertice(nombre, "ESTACION", cap, stock, lat, lon);
        }

        public void conectar(String a, String b, double dist, double tiempo, double costo) {
            grafo.adicionarArista(a, b, dist, tiempo, costo);
        }

        public void mostrarRed() {
            System.out.println("=== " + nombre + " === (" + grafo.nroVertices() + " vertices, " + grafo.nroAristas() + " carreteras)");
            grafo.mostrar();
        }

        public String formatearRuta(Pila ruta) {
            if (ruta == null) return "(sin ruta)";
            StringBuilder sb = new StringBuilder();
            while (!ruta.esVacia()) {
                VerticeG v = (VerticeG) ruta.eliminar();
                sb.append(v.getNombre());
                if (!ruta.esVacia()) sb.append(" -> ");
            }
            return sb.toString();
        }

        public void consultarRuta(String o, String d, int criterio, boolean usarAEstrella) {
            ResultadoRuta r = grafo.buscarRuta(o, d, criterio, usarAEstrella);
            if (r == null || r.getRuta() == null) {
                System.out.println("   No hay ruta disponible de " + o + " a " + d);
                return;
            }
            System.out.println(String.format("   [%s] Ruta optima (%s -> %s, por %s): %s | total=%.1f %s (expandidos=%d)",
                    r.getAlgoritmo(), o, d, Grafo.nombreCriterio(criterio),
                    formatearRuta(r.getRuta()), r.getTotal(), Grafo.unidad(criterio), r.getExpandidos()));
        }

        public void simularCorte(String a, String b) {
            if (grafo.cambiarEstado(a, b, false)) {
                System.out.println("   >> Carretera BLOQUEADA: " + a + " - " + b);
                grafo.mostrarComponentes();
            } else {
                System.out.println("   No existe la carretera " + a + " - " + b);
            }
        }

        public void restaurarCarretera(String a, String b) {
            if (grafo.cambiarEstado(a, b, true)) {
                System.out.println("   >> Carretera HABILITADA: " + a + " - " + b);
            }
        }

        /** Actualiza el stock de combustible en planta origen y destino tras una entrega. */
        public boolean transferirCombustible(String origen, String destino, double litros) {
            VerticeG vo = grafo.buscar(origen);
            VerticeG vd = grafo.buscar(destino);
            if (vo == null || vd == null || litros <= 0) return false;
            if (vo.getStock() < litros) return false;
            vo.setStock(vo.getStock() - litros);
            vd.setStock(Math.min(vd.getCapacidad(), vd.getStock() + litros));
            return true;
        }
    }

    // =========================================================================
    // 5. CONTRATO DE VIAJE, INCIDENCIAS, PENALIZACIONES Y APELACIONES
    // =========================================================================

    static class ViajeResultado {
        private final String idViaje, conductorId;
        private String origen = "", destino = "", observacion = "";
        private final boolean rutaCumplida, completado;
        private boolean cambioAutorizado, emergencia, errorGps, trafico, corteCarretera;
        private final int retraso; // minutos
        private final double desvio; // km
        private double litrosTransportados;

        public ViajeResultado(String id, String conductor, boolean ruta, int retraso, double desvio, boolean completo) {
            this.idViaje = id;
            this.conductorId = conductor;
            this.rutaCumplida = ruta;
            this.retraso = Math.max(0, retraso);
            this.desvio = Math.max(0, desvio);
            this.completado = completo;
        }

        public String getIdViaje() { return idViaje; }
        public String getConductorId() { return conductorId; }
        public String getOrigen() { return origen; }
        public String getDestino() { return destino; }
        public boolean isRutaCumplida() { return rutaCumplida; }
        public int getRetraso() { return retraso; }
        public double getDesvio() { return desvio; }
        public boolean isCompletado() { return completado; }
        public boolean isCambioAutorizado() { return cambioAutorizado; }
        public boolean isEmergencia() { return emergencia; }
        public boolean isErrorGps() { return errorGps; }
        public boolean isTrafico() { return trafico; }
        public boolean isCorteCarretera() { return corteCarretera; }
        public String getObservacion() { return observacion; }
        public double getLitrosTransportados() { return litrosTransportados; }

        public void setTramo(String origen, String destino, double litros) {
            this.origen = origen;
            this.destino = destino;
            this.litrosTransportados = litros;
        }

        public void setCambioAutorizado(boolean v) { cambioAutorizado = v; }
        public void setEmergencia(boolean v) { emergencia = v; }
        public void setErrorGps(boolean v) { errorGps = v; }
        public void setTrafico(boolean v) { trafico = v; }
        public void setCorteCarretera(boolean v) { corteCarretera = v; }
        public void setObservacion(String v) { observacion = v == null ? "" : v; }

        public boolean tieneExcepcion() {
            return cambioAutorizado || emergencia || errorGps || trafico || corteCarretera;
        }

        public boolean esCorrecto() {
            return rutaCumplida && retraso <= 10 && desvio <= 0.5 && completado && !tieneExcepcion();
        }
    }

    static class Evidencia {
        private final String id, tipo, referencia, descripcion, autor;
        private final LocalDateTime fecha = LocalDateTime.now();

        public Evidencia(String id, String tipo, String referencia, String descripcion, String autor) {
            this.id = id;
            this.tipo = tipo;
            this.referencia = referencia;
            this.descripcion = descripcion;
            this.autor = autor;
        }

        public String getId() { return id; }
        public String getReferencia() { return referencia; }
        public boolean esValida() { return referencia != null && !referencia.isBlank(); }

        @Override
        public String toString() {
            return id + " [" + tipo + "] ref=" + referencia + " (" + descripcion + ") por " + autor;
        }
    }

    static class Incidencia {
        private final String id, conductorId, viajeId, descripcion;
        private String justificacion = "", estado = "PENDIENTE";
        private Evidencia evidenciaRespaldo;
        private final TipoIncidencia tipo;
        private final Gravedad gravedad;
        private final LocalDateTime fecha = LocalDateTime.now();

        public Incidencia(String id, String conductorId, String viajeId,
                          TipoIncidencia tipo, Gravedad gravedad, String descripcion) {
            this.id = id;
            this.conductorId = conductorId;
            this.viajeId = viajeId;
            this.tipo = tipo;
            this.gravedad = gravedad;
            this.descripcion = descripcion;
        }

        public String getId() { return id; }
        public String getConductorId() { return conductorId; }
        public String getViajeId() { return viajeId; }
        public String getDescripcion() { return descripcion; }
        public TipoIncidencia getTipo() { return tipo; }
        public Gravedad getGravedad() { return gravedad; }
        public String getEstado() { return estado; }
        public String getJustificacion() { return justificacion; }
        public Evidencia getEvidenciaRespaldo() { return evidenciaRespaldo; }

        /** Registra una justificacion valida y cambia el estado de la incidencia a OBSERVADA/JUSTIFICADA. */
        public void justificar(String texto) {
            this.justificacion = texto == null ? "" : texto;
            if (!this.justificacion.isBlank()) {
                this.estado = "OBSERVADA";
            }
        }

        public void adjuntarEvidenciaJustificacion(String texto, Evidencia ev) {
            justificar(texto);
            this.evidenciaRespaldo = ev;
            if (ev != null && ev.esValida()) {
                this.estado = "JUSTIFICADA";
            }
        }

        public void cambiarEstado(String nuevoEstado) { this.estado = nuevoEstado; }

        public boolean requiereEscalamiento() {
            return gravedad == Gravedad.GRAVE || gravedad == Gravedad.CRITICA;
        }

        @Override
        public String toString() {
            return id + " | Cond=" + conductorId + " | " + tipo + " | " + gravedad
                    + " | Est=" + estado + " | " + descripcion
                    + (justificacion.isBlank() ? "" : " | Justif: " + justificacion);
        }
    }

    static class Penalizacion {
        private final String id;
        private final Incidencia incidencia;
        private final Castigo castigoAsignado; // vertice hallado en ArbolCastigos
        private final String jefeInmediatoId;  // hallado en ArbolEmpleados
        private String jefeEscaladoId = "";    // si es demasiado grave
        private String responsable = "", observacion = "";
        private EstadoPenalizacion estado = EstadoPenalizacion.PROPUESTA;
        private final int puntos;
        private boolean puntosDescontados = false;
        private final LocalDateTime fecha = LocalDateTime.now();

        public Penalizacion(String id, Incidencia incidencia, Castigo castigoAsignado, String jefeInmediatoId) {
            this.id = id;
            this.incidencia = incidencia;
            this.castigoAsignado = castigoAsignado;
            this.jefeInmediatoId = jefeInmediatoId;
            this.puntos = castigoAsignado != null ? castigoAsignado.getPuntosDescuento() : 0;
        }

        public String getId() { return id; }
        public Incidencia getIncidencia() { return incidencia; }
        public Castigo getCastigoAsignado() { return castigoAsignado; }
        public String getJefeInmediatoId() { return jefeInmediatoId; }
        public String getJefeEscaladoId() { return jefeEscaladoId; }
        public void setJefeEscaladoId(String id) { this.jefeEscaladoId = id; }
        public EstadoPenalizacion getEstado() { return estado; }
        public int getPuntos() { return puntos; }
        public String getResponsable() { return responsable; }
        public String getObservacion() { return observacion; }
        public boolean isPuntosDescontados() { return puntosDescontados; }
        public void setPuntosDescontados(boolean v) { this.puntosDescontados = v; }

        public void aprobar(String u, String d) {
            if (estado != EstadoPenalizacion.PROPUESTA && estado != EstadoPenalizacion.SUSPENDIDA) {
                throw new IllegalStateException("La propuesta ya fue procesada");
            }
            estado = EstadoPenalizacion.APROBADA;
            responsable = u;
            observacion = d;
        }

        public void rechazar(String u, String d) {
            if (estado != EstadoPenalizacion.PROPUESTA) {
                throw new IllegalStateException("La propuesta ya fue procesada");
            }
            estado = EstadoPenalizacion.RECHAZADA;
            responsable = u;
            observacion = d;
        }

        public void apelar() {
            if (estado != EstadoPenalizacion.APROBADA) {
                throw new IllegalStateException("Solo se apela una penalizacion aprobada");
            }
            estado = EstadoPenalizacion.APELADA;
        }

        public void suspender(String u, String d) {
            if (estado == EstadoPenalizacion.ANULADA || estado == EstadoPenalizacion.CERRADA) {
                throw new IllegalStateException("Tramite cerrado");
            }
            estado = EstadoPenalizacion.SUSPENDIDA;
            responsable = u;
            observacion = d;
        }

        /** Libera/anula el castigo por justificacion, apelacion aceptada o merito. */
        public void anular(String u, String d) {
            estado = EstadoPenalizacion.ANULADA;
            responsable = u;
            observacion = d;
        }

        public void cerrar(String u) {
            estado = EstadoPenalizacion.CERRADA;
            responsable = u;
        }

        @Override
        public String toString() {
            String castigoTxt = castigoAsignado != null ? castigoAsignado.getNombre() : "Sin castigo";
            String escalaTxt = jefeEscaladoId.isBlank() ? "" : " | EscaladoA=" + jefeEscaladoId;
            return id + " | Cond=" + incidencia.getConductorId() + " | Castigo=" + castigoTxt
                    + " | Estado=" + estado + " | JefeInm=" + jefeInmediatoId + escalaTxt
                    + " | -" + puntos + " pts" + (observacion.isBlank() ? "" : " | Obs: " + observacion);
        }
    }

    static class Apelacion {
        private final String id, penalizacionId, conductorId, motivo, evidencia;
        private String estado = "PENDIENTE", revisor = "", respuesta = "";
        private final LocalDateTime fecha = LocalDateTime.now();

        public Apelacion(String id, String p, String c, String m, String e) {
            this.id = id;
            this.penalizacionId = p;
            this.conductorId = c;
            this.motivo = m;
            this.evidencia = e;
        }

        public String getId() { return id; }
        public String getPenalizacionId() { return penalizacionId; }
        public String getConductorId() { return conductorId; }
        public String getMotivo() { return motivo; }
        public String getEvidencia() { return evidencia; }
        public String getEstado() { return estado; }

        public void aceptar(String u, String r) { resolver("ACEPTADA", u, r); }
        public void rechazar(String u, String r) { resolver("RECHAZADA", u, r); }

        private void resolver(String e, String u, String r) {
            if (!estado.equals("PENDIENTE")) throw new IllegalStateException("Apelacion ya resuelta");
            estado = e;
            revisor = u;
            respuesta = r;
        }

        @Override
        public String toString() {
            return id + " | Pen=" + penalizacionId + " | Cond=" + conductorId
                    + " | " + estado + " | Motivo=" + motivo + " | Evid=" + evidencia;
        }
    }

    static class Merito {
        private final String id, conductorId, descripcion;
        private final int puntos;
        private final LocalDateTime fecha = LocalDateTime.now();

        public Merito(String id, String c, String d, int p) {
            this.id = id;
            this.conductorId = c;
            this.descripcion = d;
            this.puntos = p;
        }

        public String getId() { return id; }
        public String getConductorId() { return conductorId; }

        @Override
        public String toString() {
            return id + " | Cond=" + conductorId + " | " + descripcion + " | +" + puntos + " pts";
        }
    }

    static class Notificacion {
        private final String id, destinatario, titulo, mensaje, categoria;
        private boolean leida;

        public Notificacion(String id, String d, String t, String m, String c) {
            this.id = id;
            this.destinatario = d;
            this.titulo = t;
            this.mensaje = m;
            this.categoria = c;
        }

        public void marcarLeida() { leida = true; }

        @Override
        public String toString() {
            return "[" + (leida ? "LEIDA" : "NUEVA") + "] (" + categoria + ") "
                    + titulo + " -> " + destinatario + ": " + mensaje;
        }
    }

    static class RegistroAuditoria {
        private final String usuario, accion, detalle;
        private final String fecha;

        public RegistroAuditoria(String u, String a, String d) {
            this.usuario = u;
            this.accion = a;
            this.detalle = d;
            this.fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        }

        @Override
        public String toString() {
            return fecha + " | " + usuario + " | " + accion + " | " + detalle;
        }
    }

    // =========================================================================
    // 6. CAPA DE SERVICIOS UNIFICADA (UNE MAPA + ARBOL EMPLEADOS + ARBOL CASTIGOS)
    // =========================================================================

    static class Servicios {
        private final Mapa mapa;
        private final ArbolEmpleados arbolEmpleados;
        private final ArbolCastigos arbolCastigos;

        private final ListaDoble conductores = new ListaDoble();
        private final ListaDoble incidencias = new ListaDoble();
        private final ListaDoble penalizaciones = new ListaDoble();
        private final ListaDoble apelaciones = new ListaDoble();
        private final ListaDoble evidencias = new ListaDoble();
        private final ListaDoble auditoria = new ListaDoble();
        private final ListaDoble historialNotificaciones = new ListaDoble();
        private final ListaDoble meritos = new ListaDoble();

        private final Cola revisionPenalizaciones = new Cola();
        private final Cola notificacionesPendientes = new Cola();
        private final Pila operaciones = new Pila();

        private int secIncidencia = 1, secPenalizacion = 1, secApelacion = 1;
        private int secEvidencia = 1, secNotificacion = 1, secMerito = 1;
        private int toleranciaRetrasoMin = 10;
        private double toleranciaDesvioKm = 0.5;

        public Servicios(Mapa mapa, ArbolEmpleados arbolEmpleados, ArbolCastigos arbolCastigos) {
            this.mapa = mapa;
            this.arbolEmpleados = arbolEmpleados;
            this.arbolCastigos = arbolCastigos;
        }

        // ---------------- GESTION DE CONDUCTORES Y AUDITORIA ----------------
        public boolean registrarConductor(Conductor c) {
            if (c == null || buscarConductor(c.getId()) != null) return false;
            conductores.adiFin(c);
            return true;
        }

        public Conductor buscarConductor(String id) {
            for (NodoD n = conductores.getCabecera(); n != null; n = n.getSig()) {
                Conductor c = (Conductor) n.getDato();
                if (c.getId().equalsIgnoreCase(id)) return c;
            }
            return null;
        }

        public void registrarAuditoria(String usuario, String accion, String detalle) {
            auditoria.adiFin(new RegistroAuditoria(usuario, accion, detalle));
        }

        public void enviarNotificacion(String destino, String titulo, String mensaje, String categoria) {
            notificacionesPendientes.encolar(new Notificacion(
                    "NOT-" + secNotificacion++, destino, titulo, mensaje, categoria));
        }

        public void procesarNotificaciones() {
            if (notificacionesPendientes.esVacia()) {
                System.out.println("   No hay notificaciones pendientes.");
                return;
            }
            while (!notificacionesPendientes.esVacia()) {
                Notificacion n = (Notificacion) notificacionesPendientes.desencolar();
                n.marcarLeida();
                historialNotificaciones.adiFin(n);
                System.out.println("   " + n);
            }
        }

        // ---------------- PUENTE MAPA -> EVALUACION DE VIAJE ----------------
        /**
         * Ejecuta un viaje planificado sobre el Mapa (usando A*), verifica cortes de carretera
         * en el Grafo, actualiza stock de combustible y evalua si hubo incidencia.
         */
        public Incidencia registrarViajeDesdeMapa(String idViaje, String conductorId,
                                                  String origen, String destino,
                                                  double litros, double distanciaRealKm,
                                                  double tiempoRealHoras, boolean completado,
                                                  String observacionExtra) {
            Conductor c = buscarConductor(conductorId);
            if (c == null) {
                System.out.println("   No existe el conductor " + conductorId);
                return null;
            }

            ResultadoRuta plan = mapa.getGrafo().buscarRuta(origen, destino, Grafo.DISTANCIA, true);
            if (plan == null || plan.getRuta() == null) {
                System.out.println("   No existe ruta habilitada en el mapa entre " + origen + " y " + destino);
                return null;
            }

            double desvioKm = Math.max(0, distanciaRealKm - plan.getDistanciaKm());
            int retrasoMin = (int) Math.round(Math.max(0, (tiempoRealHoras - plan.getTiempoHoras()) * 60.0));
            boolean rutaCumplida = desvioKm <= toleranciaDesvioKm;

            ViajeResultado vr = new ViajeResultado(idViaje, conductorId, rutaCumplida, retrasoMin, desvioKm, completado);
            vr.setTramo(origen, destino, litros);
            vr.setObservacion(observacionExtra);

            // Si hay carreteras bloqueadas en el mapa (simularCorte), se considera excepcion objetiva
            String bloqueos = mapa.getGrafo().obtenerResumenBloqueos();
            if (!bloqueos.isEmpty()) {
                vr.setCorteCarretera(true);
                String obs = "Desvio/retraso justificado por corte vial en red: " + bloqueos;
                vr.setObservacion(observacionExtra == null || observacionExtra.isBlank()
                        ? obs : observacionExtra + " | " + obs);
            }

            if (completado && litros > 0) {
                mapa.transferirCombustible(origen, destino, litros);
            }

            registrarMeritoPorViaje(c, vr);
            return evaluarViaje(vr);
        }

        // ---------------- EVALUACION, ARBOL DE CASTIGOS Y CADENA DE MANDO ----------------
        public Incidencia evaluarViaje(ViajeResultado v) {
            TipoIncidencia tipo = detectarTipoIncidencia(v);
            if (tipo == null) {
                System.out.println("   Viaje " + v.getIdViaje() + " cumplido dentro de tolerancias.");
                return null;
            }

            Gravedad gravedad = calcularGravedad(v, tipo);
            String detalle = tipo + " | retraso=" + v.getRetraso() + " min | desvio="
                    + String.format("%.1f", v.getDesvio()) + " km"
                    + (v.getOrigen().isEmpty() ? "" : " | tramo=" + v.getOrigen() + "->" + v.getDestino());

            Incidencia incidencia = new Incidencia("INC-" + secIncidencia++,
                    v.getConductorId(), v.getIdViaje(), tipo, gravedad, detalle);

            // Si el viaje tiene excepcion (corte de carretera, GPS, emergencia), nace justificada/observada
            if (v.tieneExcepcion()) {
                String textoJustif = v.getObservacion().isBlank()
                        ? "Excepcion operativa detectada; pendiente de verificacion" : v.getObservacion();
                Evidencia evAuto = new Evidencia("EV-" + secEvidencia++, "SISTEMA_RUTA",
                        "LOG-" + v.getIdViaje(), textoJustif, "SISTEMA");
                evidencias.adiFin(evAuto);
                incidencia.adjuntarEvidenciaJustificacion(textoJustif, evAuto);
            }
            incidencias.adiFin(incidencia);

            // 1. Hallar el vertice correspondiente en el ArbolCastigos segun la gravedad
            VerticeN verticeCastigo = arbolCastigos.hallarVerticeCastigo(gravedad);
            Castigo castigo = (verticeCastigo != null && verticeCastigo.getDato() instanceof Castigo)
                    ? (Castigo) verticeCastigo.getDato()
                    : new Castigo("CAS-GEN", "Sancion estandar", gravedad, gravedad.getNivelSeveridad(), 5, detalle);

            // 2. Hallar al jefe inmediato en el ArbolEmpleados (recorriendo desde la raiz)
            UsuarioSistema jefeInmediato = arbolEmpleados.buscarJefeInmediato(v.getConductorId());
            String idJefeInmediato = jefeInmediato != null ? jefeInmediato.getId() : "S001";

            Penalizacion penalizacion = new Penalizacion("PEN-" + secPenalizacion++,
                    incidencia, castigo, idJefeInmediato);

            // 3. Si el castigo es DEMASIADO GRAVE, escalar tambien al jefe superior (Gerencia)
            if (castigo.esDemasiadoGrave()) {
                UsuarioSistema jefeSuperior = arbolEmpleados.buscarJefeSuperior(v.getConductorId());
                if (jefeSuperior != null) {
                    penalizacion.setJefeEscaladoId(jefeSuperior.getId());
                    enviarNotificacion(jefeSuperior.getId(), "ESCALAMIENTO POR CASTIGO GRAVE",
                            "El castigo " + castigo.getNombre() + " (" + penalizacion.getId()
                            + ") requiere intervencion de Gerencia.", "ESCALAMIENTO");
                }
            }

            // Si ya nacio justificada por corte vial/excepcion, queda SUSPENDIDA para no castigar injustamente
            if (v.tieneExcepcion()) {
                penalizacion.suspender("SISTEMA", "Suspendida automaticamente por justificacion de excepcion: "
                        + incidencia.getJustificacion());
            }

            penalizaciones.adiFin(penalizacion);
            revisionPenalizaciones.encolar(penalizacion);
            operaciones.apilar("PROPUESTA " + penalizacion.getId() + " -> " + castigo.getNombre());

            registrarAuditoria("SISTEMA", "PROPONER_CASTIGO",
                    penalizacion.getId() + " | VerticeCastigo=" + castigo.getCodigo()
                    + " | JefeInmediato=" + idJefeInmediato
                    + (penalizacion.getJefeEscaladoId().isEmpty() ? "" : " | Escalado=" + penalizacion.getJefeEscaladoId()));

            enviarNotificacion(v.getConductorId(), "Incidencia registrada",
                    "Se registro " + incidencia.getId() + " (" + castigo.getNombre() + ").", "INCIDENCIA");
            enviarNotificacion(idJefeInmediato, "Implementar castigo",
                    "Revisar e implementar " + penalizacion.getId() + " para " + v.getConductorId(), "REVISION");

            return incidencia;
        }

        private TipoIncidencia detectarTipoIncidencia(ViajeResultado v) {
            if (!v.isCompletado()) return TipoIncidencia.VIAJE_INCOMPLETO;
            if (!v.isRutaCumplida() || v.getDesvio() > toleranciaDesvioKm) return TipoIncidencia.DESVIO;
            if (v.getRetraso() > toleranciaRetrasoMin) return TipoIncidencia.RETRASO;
            return null;
        }

        private Gravedad calcularGravedad(ViajeResultado v, TipoIncidencia tipo) {
            if (tipo == TipoIncidencia.VIAJE_INCOMPLETO) return Gravedad.CRITICA;
            if (v.getDesvio() > 15 || v.getRetraso() > 120) return Gravedad.GRAVE;
            if (v.getDesvio() > 3 || v.getRetraso() > 45) return Gravedad.MODERADA;
            return Gravedad.LEVE;
        }

        /**
         * Implementacion oficial del castigo por el jefe inmediato (o jefe superior si es demasiado grave).
         */
        public boolean implementarCastigo(String idPenalizacion, String idJefeEjecutor, String observacion) {
            Penalizacion p = buscarPenalizacion(idPenalizacion);
            if (p == null) return false;
            UsuarioSistema ejecutor = arbolEmpleados.buscarEmpleado(idJefeEjecutor);
            if (ejecutor == null || !ejecutor.isActivo() || ejecutor.getRol() == Rol.CONDUCTOR) return false;

            String conductorId = p.getIncidencia().getConductorId();
            if (!arbolEmpleados.tieneAutoridadSobre(idJefeEjecutor, conductorId)) {
                System.out.println("   El usuario " + idJefeEjecutor + " no tiene autoridad jerarquica sobre " + conductorId);
                return false;
            }

            // Si el castigo es demasiado grave, el jefe inmediato solo puede proponer; Gerencia debe aprobar
            if (p.getCastigoAsignado().esDemasiadoGrave()
                    && ejecutor.getRol() == Rol.SUPERVISOR) {
                System.out.println("   Castigo demasiado grave (" + p.getCastigoAsignado().getNombre()
                        + "): requiere autorizacion de Gerencia (" + p.getJefeEscaladoId() + ").");
                return false;
            }

            p.aprobar(ejecutor.getId(), observacion);
            p.getIncidencia().cambiarEstado("CONFIRMADA");

            Conductor c = buscarConductor(conductorId);
            if (c != null && !p.isPuntosDescontados()) {
                c.aplicarCastigo(p.getPuntos());
                p.setPuntosDescontados(true);
            }

            registrarAuditoria(ejecutor.getId(), "IMPLEMENTAR_CASTIGO",
                    idPenalizacion + " (" + p.getCastigoAsignado().getNombre() + ")");
            enviarNotificacion(conductorId, "Castigo implementado",
                    "Se aplico " + p.getCastigoAsignado().getNombre() + " (" + idPenalizacion + ").", "PENALIZACION");
            return true;
        }

        // ---------------- JUSTIFICACION Y LIBERACION DEL CASTIGO ----------------

        /**
         * Registra una justificacion con evidencia sobre una incidencia.
         * Si existe una penalizacion en tramite (PROPUESTA), la suspende preventivamente.
         */
        public boolean justificarIncidencia(String idIncidencia, String textoJustificacion,
                                            String referenciaEvidencia, String autorId) {
            Incidencia inc = buscarIncidencia(idIncidencia);
            if (inc == null || textoJustificacion == null || textoJustificacion.isBlank()) return false;

            Evidencia ev = new Evidencia("EV-" + secEvidencia++, "JUSTIFICACION",
                    referenciaEvidencia == null || referenciaEvidencia.isBlank() ? "DOC-MANUAL" : referenciaEvidencia,
                    textoJustificacion, autorId);
            evidencias.adiFin(ev);
            inc.adjuntarEvidenciaJustificacion(textoJustificacion, ev);

            // Buscar penalizacion asociada y suspenderla si aun no fue cerrada
            for (NodoD n = penalizaciones.getCabecera(); n != null; n = n.getSig()) {
                Penalizacion p = (Penalizacion) n.getDato();
                if (p.getIncidencia().getId().equalsIgnoreCase(idIncidencia)
                        && p.getEstado() == EstadoPenalizacion.PROPUESTA) {
                    p.suspender(autorId, "Suspendida por justificacion: " + textoJustificacion);
                }
            }

            registrarAuditoria(autorId, "JUSTIFICAR_INCIDENCIA", idIncidencia + " | " + textoJustificacion);
            return true;
        }

        /**
         * Libera/exonera al conductor del castigo tras validar su justificacion.
         * Si el castigo era demasiado grave, exige autorizacion de Gerencia en ArbolEmpleados.
         */
        public boolean liberarCastigoPorJustificacion(String idPenalizacion, String idAutorizador,
                                                      String motivoJustificacion, String referenciaEvidencia) {
            Penalizacion p = buscarPenalizacion(idPenalizacion);
            if (p == null) return false;
            if (p.getEstado() == EstadoPenalizacion.ANULADA) return false;

            UsuarioSistema autorizador = arbolEmpleados.buscarEmpleado(idAutorizador);
            if (autorizador == null || !autorizador.isActivo() || autorizador.getRol() == Rol.CONDUCTOR) {
                return false;
            }

            String conductorId = p.getIncidencia().getConductorId();
            if (!arbolEmpleados.tieneAutoridadSobre(idAutorizador, conductorId)) {
                System.out.println("   " + idAutorizador + " no pertenece a la linea de mando de " + conductorId);
                return false;
            }

            // Si el castigo es demasiado grave, solo Gerencia puede liberar el castigo
            if (p.getCastigoAsignado().esDemasiadoGrave()
                    && autorizador.getRol() != Rol.GERENTE_OPERACIONES
                    && autorizador.getRol() != Rol.GERENTE_GENERAL
                    && autorizador.getRol() != Rol.ADMINISTRADOR) {
                System.out.println("   Castigo grave: solo Gerencia puede liberar " + idPenalizacion);
                return false;
            }

            justificarIncidencia(p.getIncidencia().getId(), motivoJustificacion, referenciaEvidencia, idAutorizador);
            p.getIncidencia().cambiarEstado("EXONERADA");
            p.anular(idAutorizador, "Liberado de castigo por justificacion valida: " + motivoJustificacion);

            // Si ya se habian descontado puntos al conductor, se le restituyen
            Conductor c = buscarConductor(conductorId);
            if (c != null && p.isPuntosDescontados()) {
                c.restaurarPorLiberacion(p.getPuntos());
                p.setPuntosDescontados(false);
            }

            registrarAuditoria(idAutorizador, "LIBERAR_CASTIGO",
                    idPenalizacion + " | Motivo: " + motivoJustificacion);
            enviarNotificacion(conductorId, "Castigo liberado / anulado",
                    "Quedo liberado del castigo " + idPenalizacion + " por justificacion aprobada.", "EXONERACION");
            return true;
        }

        public Apelacion presentarApelacion(String idPenalizacion, String conductorId,
                                            String motivo, String evidencia) {
            Penalizacion p = buscarPenalizacion(idPenalizacion);
            if (p == null || p.getEstado() != EstadoPenalizacion.APROBADA) return null;
            p.apelar();
            Apelacion a = new Apelacion("APE-" + secApelacion++, idPenalizacion, conductorId, motivo, evidencia);
            apelaciones.adiFin(a);
            String destinoNotif = p.getJefeEscaladoId().isEmpty() ? p.getJefeInmediatoId() : p.getJefeEscaladoId();
            enviarNotificacion(destinoNotif, "Nueva apelacion", "Revisar " + a.getId(), "APELACION");
            registrarAuditoria(conductorId, "PRESENTAR_APELACION", a.getId());
            return a;
        }

        public boolean resolverApelacion(String idApelacion, boolean aceptar, String idRevisor, String respuesta) {
            Apelacion a = buscarApelacion(idApelacion);
            if (a == null || !a.getEstado().equals("PENDIENTE")) return false;
            Penalizacion p = buscarPenalizacion(a.getPenalizacionId());
            if (p == null) return false;

            if (aceptar) {
                a.aceptar(idRevisor, respuesta);
                return liberarCastigoPorJustificacion(p.getId(), idRevisor,
                        "Apelacion " + idApelacion + " aceptada: " + respuesta, a.getEvidencia());
            } else {
                a.rechazar(idRevisor, respuesta);
                p.cerrar(idRevisor);
                registrarAuditoria(idRevisor, "RECHAZAR_APELACION", idApelacion);
                enviarNotificacion(a.getConductorId(), "Apelacion rechazada", respuesta, "APELACION");
                return true;
            }
        }

        public boolean registrarMeritoPorViaje(Conductor conductor, ViajeResultado viaje) {
            if (viaje.esCorrecto()) {
                conductor.viajeCorrecto();
                if (conductor.getRacha() == 3) {
                    Merito merito = new Merito("MER-" + secMerito++, conductor.getId(),
                            "Racha de tres viajes correctos consecutivos", 10);
                    meritos.adiFin(merito);
                    conductor.ajustarDesempeno(5);
                    enviarNotificacion(conductor.getId(), "Merito generado",
                            "Reconocimiento por 3 viajes impecables.", "MERITO");
                    registrarAuditoria("SISTEMA", "GENERAR_MERITO", merito.toString());
                    return true;
                }
            } else if (!viaje.tieneExcepcion()) {
                conductor.viajeConIncidencia();
            }
            return false;
        }

        public boolean liberarCastigoLevePorMerito(String idPenalizacion, String idConductor, String idGerente) {
            Conductor c = buscarConductor(idConductor);
            Penalizacion p = buscarPenalizacion(idPenalizacion);
            if (c == null || p == null || c.getRacha() < 3) return false;
            if (p.getIncidencia().getGravedad() != Gravedad.LEVE) return false;
            return liberarCastigoPorJustificacion(idPenalizacion, idGerente,
                    "Condonacion de falta leve por merito (racha de 3 viajes correctos)", "MERITO-RACHA-3");
        }

        // ---------------- BUSQUEDAS Y REPORTES ----------------
        public Incidencia buscarIncidencia(String id) {
            for (NodoD n = incidencias.getCabecera(); n != null; n = n.getSig()) {
                Incidencia i = (Incidencia) n.getDato();
                if (i.getId().equalsIgnoreCase(id)) return i;
            }
            return null;
        }

        public Penalizacion buscarPenalizacion(String id) {
            for (NodoD n = penalizaciones.getCabecera(); n != null; n = n.getSig()) {
                Penalizacion p = (Penalizacion) n.getDato();
                if (p.getId().equalsIgnoreCase(id)) return p;
            }
            return null;
        }

        public Apelacion buscarApelacion(String id) {
            for (NodoD n = apelaciones.getCabecera(); n != null; n = n.getSig()) {
                Apelacion a = (Apelacion) n.getDato();
                if (a.getId().equalsIgnoreCase(id)) return a;
            }
            return null;
        }

        public void mostrarConductores() { conductores.mostrar(); }
        public void mostrarIncidencias() { incidencias.mostrar(); }
        public void mostrarPenalizaciones() { penalizaciones.mostrar(); }
        public void mostrarApelaciones() { apelaciones.mostrar(); }
        public void mostrarMeritos() { meritos.mostrar(); }
        public void mostrarAuditoria() { auditoria.mostrar(); }

        public void generarReporteGeneral() {
            System.out.println("\n=== REPORTE GENERAL UNIFICADO YPFB ===");
            System.out.println("   Vertices en red vial : " + mapa.getGrafo().nroVertices()
                    + " | Carreteras: " + mapa.getGrafo().nroAristas());
            System.out.println("   Empleados en arbol   : " + arbolEmpleados.nelement()
                    + " | Tipos de castigo: " + arbolCastigos.nroHojas());
            System.out.println("   Conductores          : " + conductores.nroElem());
            System.out.println("   Incidencias          : " + incidencias.nroElem());
            System.out.println("   Penalizaciones       : " + penalizaciones.nroElem());
            System.out.println("   Apelaciones          : " + apelaciones.nroElem());
            System.out.println("   Meritos              : " + meritos.nroElem());
            System.out.println("   Notif. pendientes    : " + notificacionesPendientes.nroElem());
            System.out.println("\n   --- Desempeno de Conductores ---");
            conductores.mostrar();
        }
    }

    // =========================================================================
    // 7. COORDINADOR GENERAL DEL SISTEMA (FACHADA)
    // =========================================================================

    static class SistemaYPFB {
        private final Mapa mapa;
        private final ArbolEmpleados arbolEmpleados;
        private final ArbolCastigos arbolCastigos;
        private final Servicios servicios;

        public SistemaYPFB() {
            this.mapa = new Mapa("Red de Distribucion de Combustible YPFB - Bolivia");
            this.arbolEmpleados = new ArbolEmpleados();
            this.arbolCastigos = new ArbolCastigos();
            this.servicios = new Servicios(mapa, arbolEmpleados, arbolCastigos);
        }

        public Mapa mapa() { return mapa; }
        public ArbolEmpleados arbolEmpleados() { return arbolEmpleados; }
        public ArbolCastigos arbolCastigos() { return arbolCastigos; }
        public Servicios servicios() { return servicios; }

        public void cargarDatosIniciales() {
            // 1. Cargar red vial de plantas, ciudades y carreteras (Proyecto.java)
            mapa.agregarPlanta("Senkata",       50000, 40000, -16.54, -68.19);
            mapa.agregarPlanta("Valle Hermoso", 40000, 30000, -17.42, -66.15);
            mapa.agregarPlanta("Palmasola",     45000, 35000, -17.76, -63.12);

            mapa.agregarCiudad("La Paz",        20000,  5000, -16.50, -68.15);
            mapa.agregarCiudad("Oruro",         12000,  3000, -17.97, -67.11);
            mapa.agregarCiudad("Potosi",        12000,  2500, -19.58, -65.75);
            mapa.agregarCiudad("Sucre",         14000,  3500, -19.03, -65.26);
            mapa.agregarCiudad("Cochabamba",    25000,  6000, -17.39, -66.16);
            mapa.agregarCiudad("Santa Cruz",    40000,  9000, -17.78, -63.18);
            mapa.agregarCiudad("Tarija",        11000,  2000, -21.53, -64.73);

            mapa.conectar("Senkata",    "La Paz",         15,  0.4,   60);
            mapa.conectar("Senkata",    "Oruro",         225,  3.8,  880);
            mapa.conectar("La Paz",     "Oruro",         230,  4.0,  900);
            mapa.conectar("Oruro",      "Cochabamba",    210,  3.8,  820);
            mapa.conectar("Oruro",      "Potosi",        310,  5.5, 1250);
            mapa.conectar("Potosi",     "Sucre",         160,  3.0,  650);
            mapa.conectar("Sucre",      "Cochabamba",    360,  7.0, 1500);
            mapa.conectar("Sucre",      "Santa Cruz",    560, 10.0, 2300);
            mapa.conectar("Cochabamba", "Valle Hermoso",   6,  0.2,   30);
            mapa.conectar("Cochabamba", "Santa Cruz",    470,  7.5, 1900);
            mapa.conectar("Santa Cruz", "Palmasola",      20,  0.5,   80);
            mapa.conectar("Potosi",     "Tarija",        380,  7.0, 1550);

            // 2. Cargar arbol unilateral de castigos
            arbolCastigos.cargarJerarquiaPorDefecto();

            // 3. Cargar arbol unilateral de empleados (Jefe -> Subordinados)
            Gerente gGeneral = new Gerente("G001", "Carlos Mamani (Gerente General)",
                    "70000001", "gerencia@ypfb.bo", Rol.GERENTE_GENERAL, "Direccion Nacional");
            Gerente gOperaciones = new Gerente("G002", "Ana Quispe (Gerente Operaciones)",
                    "70000002", "operaciones@ypfb.bo", Rol.GERENTE_OPERACIONES, "Logistica y Transporte");
            Supervisor supAltiplano = new Supervisor("S001", "Luis Vargas (Supervisor Altiplano)",
                    "70000003", "sup.altiplano@ypfb.bo", "Altiplano");
            Supervisor supOriente = new Supervisor("S002", "Elena Rojas (Supervisor Oriente)",
                    "70000004", "sup.oriente@ypfb.bo", "Oriente");

            Conductor c1 = new Conductor("C001", "Juan Perez", "70000005", "c1@ypfb.bo", "LP-1023", "2450-YPF");
            Conductor c2 = new Conductor("C002", "Mario Condori", "70000006", "c2@ypfb.bo", "LP-4512", "3180-YPF");
            Conductor c3 = new Conductor("C003", "Pedro Flores", "70000007", "c3@ypfb.bo", "SC-8890", "4120-YPF");

            arbolEmpleados.crearRaiz(gGeneral);
            arbolEmpleados.adicionarHijo(gGeneral, gOperaciones);
            arbolEmpleados.adicionarHijo(gOperaciones, supAltiplano);
            arbolEmpleados.adicionarHijo(gOperaciones, supOriente);
            arbolEmpleados.adicionarHijo(supAltiplano, c1);
            arbolEmpleados.adicionarHijo(supAltiplano, c2);
            arbolEmpleados.adicionarHijo(supOriente, c3);

            servicios.registrarConductor(c1);
            servicios.registrarConductor(c2);
            servicios.registrarConductor(c3);
            servicios.registrarAuditoria("SISTEMA", "INICIO", "Red vial, arbol de empleados y arbol de castigos cargados");
        }
    }

    // =========================================================================
    // 8. DEMOSTRACION INTEGRADA Y MENU INTERACTIVO DE CONSOLA
    // =========================================================================

    private static final Scanner sc = new Scanner(System.in);

    static void titulo(String texto) {
        System.out.println("\n========================================================================");
        System.out.println("  " + texto);
        System.out.println("========================================================================");
    }

    public static void ejecutarDemostracionIntegrada(SistemaYPFB sys) {
        titulo("DEMOSTRACION INTEGRADA: MAPA + ARBOL EMPLEADOS + ARBOL CASTIGOS");

        System.out.println("\n1) ARBOL DE EMPLEADOS (Unilateral: Jefe -> Empleados):");
        sys.arbolEmpleados().mostrarIndentado(sys.arbolEmpleados().getP(), 1);

        System.out.println("\n2) ARBOL DE CASTIGOS (Unilateral: Castigos -> Gravedad -> Sancion):");
        sys.arbolCastigos().mostrarIndentado(sys.arbolCastigos().getP(), 1);

        System.out.println("\n3) CONSULTA DE RUTA OPTIMA EN MAPA (Dijkstra vs A*):");
        sys.mapa().consultarRuta("Senkata", "Santa Cruz", Grafo.DISTANCIA, false);
        sys.mapa().consultarRuta("Senkata", "Santa Cruz", Grafo.DISTANCIA, true);

        System.out.println("\n4) CASO A: Incidencia LEVE -> Jefe inmediato (S001) implementa el castigo:");
        // Ruta optima Senkata -> Oruro es 225 km y 3.8 h. El conductor llega en 4.3 h (30 min retraso = LEVE)
        Incidencia inc1 = sys.servicios().registrarViajeDesdeMapa(
                "VIAJE-101", "C001", "Senkata", "Oruro", 5000, 225.0, 4.3, true, "");
        System.out.println("   Incidencia detectada: " + inc1);
        System.out.println("   Jefe inmediato hallado en ArbolEmpleados para C001: "
                + sys.arbolEmpleados().buscarJefeInmediato("C001"));
        boolean okLeve = sys.servicios().implementarCastigo("PEN-1", "S001", "Confirmado por reporte de planta Oruro");
        System.out.println("   Implementacion por S001: " + (okLeve ? "APROBADA" : "RECHAZADA"));

        System.out.println("\n5) CASO B: Incidencia GRAVE -> Escala al jefe superior (Gerencia G002):");
        // Ruta optima Senkata -> Cochabamba es 435 km y 7.6 h. Desvio de 25 km y retraso de 2.5 h = GRAVE
        Incidencia inc2 = sys.servicios().registrarViajeDesdeMapa(
                "VIAJE-102", "C002", "Senkata", "Cochabamba", 6000, 460.0, 10.1, true, "");
        System.out.println("   Incidencia detectada: " + inc2);
        System.out.println("   Intentando implementar con supervisor S001 (debe bloquearse por gravedad):");
        sys.servicios().implementarCastigo("PEN-2", "S001", "Intento supervisor");
        System.out.println("   Implementando con Gerente Operaciones G002 (jefe superior):");
        boolean okGrave = sys.servicios().implementarCastigo("PEN-2", "G002", "Autorizado por Gerencia de Operaciones");
        System.out.println("   Implementacion por G002: " + (okGrave ? "APROBADA" : "RECHAZADA"));

        System.out.println("\n6) CASO C: JUSTIFICACION Y LIBERACION DE CASTIGO:");
        System.out.println("   C002 presenta evidencia de bloqueo social en carretera; G002 libera el castigo PEN-2:");
        boolean liberado = sys.servicios().liberarCastigoPorJustificacion(
                "PEN-2", "G002", "Bloqueo de carretera verificado por transito", "ACTA-POLICIAL-88");
        System.out.println("   Castigo liberado: " + liberado);

        System.out.println("\n7) CASO D: CORTE DE CARRETERA EN EL MAPA (simularCorte) JUSTIFICA DESVIO AUTOMATICO:");
        sys.mapa().simularCorte("Oruro", "Cochabamba");
        Incidencia inc3 = sys.servicios().registrarViajeDesdeMapa(
                "VIAJE-103", "C001", "Senkata", "Cochabamba", 4000, 745.0, 13.5, true, "Ruta alterna por Sucre");
        System.out.println("   Incidencia con corte vial activo: " + inc3);
        sys.mapa().restaurarCarretera("Oruro", "Cochabamba");

        System.out.println("\n8) ESTADO FINAL DE PENALIZACIONES Y CONDUCTORES:");
        sys.servicios().mostrarPenalizaciones();
        sys.servicios().generarReporteGeneral();
    }

    public static void main(String[] args) {
        SistemaYPFB sys = new SistemaYPFB();
        sys.cargarDatosIniciales();

        int op;
        do {
            System.out.println("\n================ YPFB UNIFICADO: RUTAS Y PENALIZACIONES ================");
            System.out.println("1. Ejecutar demostracion completa integrada");
            System.out.println("2. Ver red vial (Mapa/Grafo) y analisis (BFS, DFS, Prim, Floyd, Criticos)");
            System.out.println("3. Consultar ruta optima (Dijkstra vs A*)");
            System.out.println("4. Simular corte / restaurar carretera en el Mapa");
            System.out.println("5. Ver Arbol de Empleados (Jefe -> Empleados) y cadena de mando");
            System.out.println("6. Ver Arbol de Castigos");
            System.out.println("7. Registrar viaje desde el Mapa (evalua incidencia y asigna castigo)");
            System.out.println("8. Implementar castigo (valida jefe inmediato o escalamiento a Gerencia)");
            System.out.println("9. Justificar incidencia / Liberar del castigo");
            System.out.println("10. Presentar / Resolver apelacion");
            System.out.println("11. Ver incidencias, penalizaciones, notificaciones y auditoria");
            System.out.println("12. Reporte general");
            System.out.println("0. Salir");
            op = leerEntero("Opcion: ");

            try {
                switch (op) {
                    case 1:
                        ejecutarDemostracionIntegrada(sys);
                        break;
                    case 2:
                        sys.mapa().mostrarRed();
                        System.out.print("   BFS desde Senkata: ");
                        sys.mapa().getGrafo().BFS("Senkata");
                        System.out.print("   DFS desde Senkata: ");
                        sys.mapa().getGrafo().DFS("Senkata");
                        sys.mapa().getGrafo().mostrarGrados();
                        sys.mapa().getGrafo().mostrarNodosCriticos();
                        sys.mapa().getGrafo().mostrarPrim("Senkata", Grafo.DISTANCIA);
                        sys.mapa().getGrafo().mostrarFloyd(Grafo.DISTANCIA);
                        break;
                    case 3: {
                        String o = leerTexto("Origen (ej. Senkata): ");
                        String d = leerTexto("Destino (ej. Santa Cruz): ");
                        int crit = leerEntero("Criterio (1=Distancia, 2=Tiempo, 3=Costo): ");
                        sys.mapa().consultarRuta(o, d, crit, false);
                        sys.mapa().consultarRuta(o, d, crit, true);
                        break;
                    }
                    case 4: {
                        String a = leerTexto("Ciudad/Planta A: ");
                        String b = leerTexto("Ciudad/Planta B: ");
                        boolean bloquear = leerSi("¿Bloquear carretera? (s=bloquear / n=habilitar): ");
                        if (bloquear) sys.mapa().simularCorte(a, b);
                        else sys.mapa().restaurarCarretera(a, b);
                        break;
                    }
                    case 5:
                        sys.arbolEmpleados().mostrarIndentado(sys.arbolEmpleados().getP(), 1);
                        String idEmp = leerTexto("ID empleado para ver cadena de mando (Enter para omitir): ");
                        if (!idEmp.isEmpty()) sys.arbolEmpleados().mostrarCadenaMando(idEmp);
                        break;
                    case 6:
                        sys.arbolCastigos().mostrarIndentado(sys.arbolCastigos().getP(), 1);
                        break;
                    case 7: {
                        String idV = leerTexto("ID Viaje (ej. V-200): ");
                        String idC = leerTexto("ID Conductor (ej. C001): ");
                        String ori = leerTexto("Planta origen (ej. Senkata): ");
                        String des = leerTexto("Ciudad destino (ej. Oruro): ");
                        double lit = leerDecimal("Litros transportados: ");
                        double km = leerDecimal("Distancia real recorrida (km): ");
                        double hrs = leerDecimal("Tiempo real empleado (horas): ");
                        boolean comp = leerSi("¿Viaje completado? (s/n): ");
                        String obs = leerTexto("Observacion (opcional): ");
                        Incidencia inc = sys.servicios().registrarViajeDesdeMapa(idV, idC, ori, des, lit, km, hrs, comp, obs);
                        if (inc != null) System.out.println("   Incidencia generada: " + inc);
                        break;
                    }
                    case 8: {
                        sys.servicios().mostrarPenalizaciones();
                        String idP = leerTexto("ID Penalizacion (ej. PEN-1): ");
                        String idJ = leerTexto("ID Jefe que implementa (ej. S001 o G002): ");
                        String obs = leerTexto("Observacion: ");
                        System.out.println(sys.servicios().implementarCastigo(idP, idJ, obs)
                                ? "   Castigo implementado correctamente." : "   No se pudo implementar el castigo.");
                        break;
                    }
                    case 9: {
                        sys.servicios().mostrarPenalizaciones();
                        String idP = leerTexto("ID Penalizacion a liberar (ej. PEN-1): ");
                        String idAut = leerTexto("ID Jefe/Gerente que autoriza liberacion: ");
                        String mot = leerTexto("Motivo de justificacion: ");
                        String ev = leerTexto("Codigo/Referencia de evidencia: ");
                        System.out.println(sys.servicios().liberarCastigoPorJustificacion(idP, idAut, mot, ev)
                                ? "   Conductor liberado del castigo." : "   No se pudo liberar el castigo.");
                        break;
                    }
                    case 10: {
                        boolean esNueva = leerSi("¿Presentar nueva apelacion? (s=presentar / n=resolver): ");
                        if (esNueva) {
                            String idP = leerTexto("ID Penalizacion aprobada: ");
                            String idC = leerTexto("ID Conductor: ");
                            String mot = leerTexto("Motivo: ");
                            String ev = leerTexto("Evidencia: ");
                            Apelacion ap = sys.servicios().presentarApelacion(idP, idC, mot, ev);
                            System.out.println(ap != null ? "   Apelacion registrada: " + ap : "   No se pudo apelar.");
                        } else {
                            sys.servicios().mostrarApelaciones();
                            String idA = leerTexto("ID Apelacion: ");
                            boolean ac = leerSi("¿Aceptar y liberar castigo? (s/n): ");
                            String idRev = leerTexto("ID Revisor (ej. G002): ");
                            String resp = leerTexto("Respuesta: ");
                            System.out.println(sys.servicios().resolverApelacion(idA, ac, idRev, resp)
                                    ? "   Apelacion resuelta." : "   No se pudo resolver.");
                        }
                        break;
                    }
                    case 11:
                        System.out.println("\n--- Incidencias ---");
                        sys.servicios().mostrarIncidencias();
                        System.out.println("\n--- Penalizaciones ---");
                        sys.servicios().mostrarPenalizaciones();
                        System.out.println("\n--- Notificaciones pendientes ---");
                        sys.servicios().procesarNotificaciones();
                        System.out.println("\n--- Auditoria ---");
                        sys.servicios().mostrarAuditoria();
                        break;
                    case 12:
                        sys.servicios().generarReporteGeneral();
                        break;
                    case 0:
                        System.out.println("Saliendo del sistema...");
                        break;
                    default:
                        System.out.println("Opcion no valida.");
                }
            } catch (RuntimeException ex) {
                System.out.println("   Error operativo: " + ex.getMessage());
            }
        } while (op != 0);
    }

    private static String leerTexto(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int leerEntero(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(prompt));
            } catch (NumberFormatException e) {
                System.out.println("   Ingrese un numero entero valido.");
            }
        }
    }

    private static double leerDecimal(String prompt) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(prompt).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("   Ingrese un numero decimal valido.");
            }
        }
    }

    private static boolean leerSi(String prompt) {
        String r = leerTexto(prompt);
        return r.equalsIgnoreCase("s") || r.equalsIgnoreCase("si");
    }
}
