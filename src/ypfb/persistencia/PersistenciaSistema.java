package ypfb.persistencia;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import ypfb.estructuras.NodoD;
import ypfb.grafo.Arista;
import ypfb.grafo.Grafo;
import ypfb.grafo.VerticeG;
import ypfb.modelo.Cisterna;
import ypfb.servicio.SistemaYPFB;

/**
 * Gestor de persistencia binaria mediante serializacion nativa de Java
 * (ObjectOutputStream / ObjectInputStream) con validacion estructural al cargar (Seccion 1.7.5).
 */
public class PersistenciaSistema {

    public static final String RUTA_POR_DEFECTO = "datos/sistema_ypfb.ser";

    private PersistenciaSistema() {
    }

    /** Guarda el estado completo del sistema en la ruta por defecto. */
    public static void guardar(SistemaYPFB sistema) throws IOException {
        guardar(sistema, RUTA_POR_DEFECTO);
    }

    /** Guarda el estado completo del sistema en un archivo .ser especificado. */
    public static void guardar(SistemaYPFB sistema, String rutaArchivo) throws IOException {
        if (sistema == null) {
            throw new IllegalArgumentException("El sistema no puede ser nulo.");
        }
        validarIntegridad(sistema);
        File archivo = new File(rutaArchivo);
        File padre = archivo.getParentFile();
        if (padre != null && !padre.exists()) {
            padre.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(archivo)))) {
            oos.writeObject(sistema);
            oos.flush();
        }
    }

    /** Carga y valida el estado del sistema desde la ruta por defecto. */
    public static SistemaYPFB cargar() throws IOException, ClassNotFoundException {
        return cargar(RUTA_POR_DEFECTO);
    }

    /** Carga y valida el estado del sistema desde un archivo .ser especificado. */
    public static SistemaYPFB cargar(String rutaArchivo) throws IOException, ClassNotFoundException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            throw new IOException("No existe el archivo de datos: " + archivo.getAbsolutePath());
        }
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(archivo)))) {
            Object obj = ois.readObject();
            if (!(obj instanceof SistemaYPFB)) {
                throw new IOException("El archivo no contiene un objeto SistemaYPFB valido.");
            }
            SistemaYPFB sistema = (SistemaYPFB) obj;
            // Garantizar inicializacion de estructuras agregadas en versiones previas
            sistema.planta();
            sistema.servicios().getHistorialRutas();
            validarIntegridad(sistema);
            return sistema;
        }
    }

    /**
     * Valida los datos del escenario, grafo, cisternas, empleados, colas y pilas al cargar/guardar (Seccion 1.7.5).
     */
    public static void validarIntegridad(SistemaYPFB sys) throws IOException {
        if (sys == null || sys.mapa() == null || sys.mapa().getGrafo() == null) {
            throw new IOException("Validacion fallida: mapa o grafo nulo.");
        }
        Grafo g = sys.mapa().getGrafo();
        if (g.nroVertices() <= 0) {
            throw new IOException("Validacion fallida: la red vial no contiene vertices.");
        }
        for (int i = 0; i < g.nroVertices(); i++) {
            VerticeG v = g.getVertice(i);
            if (v == null || v.getNombre() == null || v.getNombre().isBlank()) {
                throw new IOException("Validacion fallida: vertice invalido en posicion " + i);
            }
            if (v.getCapacidad() < 0 || v.getStock() < 0 || v.getStock() > v.getCapacidad()) {
                throw new IOException("Validacion fallida: stock o capacidad fuera de rango en " + v.getNombre());
            }
            for (NodoD q = v.getAdy().getP(); q != null; q = q.getSig()) {
                Arista a = (Arista) q.getDato();
                if (a == null || a.getDestino() == null
                        || a.getDistancia() <= 0 || a.getTiempo() <= 0 || a.getCosto() < 0) {
                    throw new IOException("Validacion fallida: carretera con pesos invalidos en " + v.getNombre());
                }
            }
        }
        if (sys.arbolEmpleados() == null || sys.arbolEmpleados().esVacio()) {
            throw new IOException("Validacion fallida: el arbol de empleados esta vacio.");
        }
        if (sys.arbolCastigos() == null || sys.arbolCastigos().esVacio()) {
            throw new IOException("Validacion fallida: el arbol de castigos esta vacio.");
        }
        if (sys.servicios() == null || sys.planta() == null) {
            throw new IOException("Validacion fallida: capa de servicios o planta inexistente.");
        }
        for (NodoD q = sys.planta().getCisternas().getP(); q != null; q = q.getSig()) {
            Cisterna c = (Cisterna) q.getDato();
            if (c == null || c.getCapacidadMaximaLitros() <= 0
                    || c.getLitrosCargados() > c.getCapacidadMaximaLitros() + 0.01) {
                throw new IOException("Validacion fallida: cisterna con carga inconsistente.");
            }
        }
    }

    public static boolean existeArchivo(String rutaArchivo) {
        return new File(rutaArchivo).isFile();
    }

    public static SistemaYPFB cargarOCrearPorDefecto() {
        return cargarOCrearPorDefecto(RUTA_POR_DEFECTO);
    }

    public static SistemaYPFB cargarOCrearPorDefecto(String rutaArchivo) {
        if (existeArchivo(rutaArchivo)) {
            try {
                return cargar(rutaArchivo);
            } catch (Exception ex) {
                System.err.println("Aviso: no se pudo leer " + rutaArchivo + " (" + ex.getMessage()
                        + "). Se cargaran datos iniciales.");
            }
        }
        SistemaYPFB nuevo = new SistemaYPFB();
        nuevo.cargarDatosIniciales();
        try {
            guardar(nuevo, rutaArchivo);
        } catch (IOException ex) {
            System.err.println("Aviso: no se pudo crear archivo inicial " + rutaArchivo + ": " + ex.getMessage());
        }
        return nuevo;
    }

    /** Reinicia el sistema a los datos iniciales y sobreescribe el archivo serializado. */
    public static SistemaYPFB reiniciarPorDefecto(String rutaArchivo) throws IOException {
        SistemaYPFB nuevo = new SistemaYPFB();
        nuevo.cargarDatosIniciales();
        guardar(nuevo, rutaArchivo);
        return nuevo;
    }
}
