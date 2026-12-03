package ypfb.servicio;

import java.io.Serializable;
import ypfb.estructuras.Cola;
import ypfb.estructuras.ListaDoble;
import ypfb.estructuras.NodoD;
import ypfb.estructuras.Pila;
import ypfb.estructuras.VerticeN;
import ypfb.grafo.Grafo;
import ypfb.grafo.Mapa;
import ypfb.grafo.ResultadoRuta;
import ypfb.jerarquia.ArbolCastigos;
import ypfb.jerarquia.ArbolEmpleados;
import ypfb.modelo.Apelacion;
import ypfb.modelo.Castigo;
import ypfb.modelo.Conductor;
import ypfb.modelo.EstadoPenalizacion;
import ypfb.modelo.Evidencia;
import ypfb.modelo.Gravedad;
import ypfb.modelo.Incidencia;
import ypfb.modelo.Merito;
import ypfb.modelo.Notificacion;
import ypfb.modelo.Penalizacion;
import ypfb.modelo.RegistroAuditoria;
import ypfb.modelo.Rol;
import ypfb.modelo.TipoIncidencia;
import ypfb.modelo.UsuarioSistema;
import ypfb.modelo.ViajeResultado;

public class Servicios implements Serializable {
    private static final long serialVersionUID = 1L;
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
    private ListaDoble historialRutas = new ListaDoble();

    private final Cola revisionPenalizaciones = new Cola();
    private final Cola notificacionesPendientes = new Cola();
    private final Pila operaciones = new Pila();

    private int secIncidencia = 1, secPenalizacion = 1, secApelacion = 1;
    private int secEvidencia = 1, secNotificacion = 1, secMerito = 1;
    private int secViaje = 201;
    private int toleranciaRetrasoMin = 10;
    private double toleranciaDesvioKm = 0.5;

    public Servicios(Mapa mapa, ArbolEmpleados arbolEmpleados, ArbolCastigos arbolCastigos) {
        this.mapa = mapa;
        this.arbolEmpleados = arbolEmpleados;
        this.arbolCastigos = arbolCastigos;
    }

    public String siguienteIdViaje() {
        if (secViaje < 201) secViaje = 201;
        return "VIAJE-" + secViaje;
    }

    private void avanzarSecuenciaViaje(String idViaje) {
        if (secViaje < 201) secViaje = 201;
        if (idViaje != null && idViaje.toUpperCase().startsWith("VIAJE-")) {
            try {
                int num = Integer.parseInt(idViaje.substring(6).trim());
                if (num >= secViaje) {
                    secViaje = num + 1;
                    return;
                }
            } catch (NumberFormatException ignored) {
                // Si el ID no es numerico, se mantiene el contador secuencial
            }
        }
        secViaje++;
    }

    // ---------------- GESTION DE CONDUCTORES Y AUDITORIA ----------------
    public boolean registrarConductor(Conductor c) {
        if (c == null || buscarConductor(c.getId()) != null) return false;
        conductores.adiFin(c);
        return true;
    }

    /** Registra un nuevo conductor en la jerarquia de empleados, en el listado y en auditoria. */
    public boolean registrarConductorConJefe(Conductor nuevo, String idJefeInmediato) {
        if (nuevo == null || nuevo.getId() == null || nuevo.getId().isBlank()) return false;
        if (buscarConductor(nuevo.getId()) != null || arbolEmpleados.buscarEmpleado(nuevo.getId()) != null) {
            return false;
        }
        if (idJefeInmediato != null && !idJefeInmediato.isBlank()) {
            UsuarioSistema jefe = arbolEmpleados.buscarEmpleado(idJefeInmediato);
            if (jefe == null || jefe.getRol() == Rol.CONDUCTOR) {
                return false;
            }
            if (!arbolEmpleados.adicionarHijo(jefe, nuevo)) {
                return false;
            }
        }
        conductores.adiFin(nuevo);
        registrarAuditoria("SISTEMA", "REGISTRAR_CONDUCTOR", nuevo.resumen());
        return true;
    }

    public Conductor buscarConductor(String id) {
        if (id == null) return null;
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
        if (idViaje == null || idViaje.isBlank()) {
            System.out.println("   El ID de viaje no puede estar vacio.");
            return null;
        }
        if (origen == null || destino == null || origen.equalsIgnoreCase(destino)) {
            System.out.println("   El origen y el destino deben ser distintos.");
            return null;
        }
        if (litros < 0 || distanciaRealKm < 0 || tiempoRealHoras < 0) {
            System.out.println("   Litros, distancia y tiempo no pueden ser negativos.");
            return null;
        }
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
        boolean huboAnomalia = !completado || !rutaCumplida || retrasoMin > toleranciaRetrasoMin;

        ViajeResultado vr = new ViajeResultado(idViaje.trim(), conductorId, rutaCumplida, retrasoMin, desvioKm, completado);
        vr.setTramo(origen, destino, litros);
        vr.setObservacion(observacionExtra);

        // Solo si hubo anomalia y existe bloqueo vial activo se registra excepcion por corte de carretera
        String bloqueos = mapa.getGrafo().obtenerResumenBloqueos();
        if (huboAnomalia && !bloqueos.isEmpty()) {
            vr.setCorteCarretera(true);
            String obs = "Desvio/retraso justificado por corte vial en red: " + bloqueos;
            vr.setObservacion(observacionExtra == null || observacionExtra.isBlank()
                    ? obs : observacionExtra + " | " + obs);
        }

        if (completado && litros > 0) {
            boolean transferido = mapa.transferirCombustible(origen, destino, litros);
            if (!transferido) {
                System.out.println("   Aviso: stock insuficiente en " + origen + " para transferir " + litros + " L.");
            }
        }

        avanzarSecuenciaViaje(idViaje);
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

    /**
     * Asigna directamente un Castigo elegido del ArbolCastigos a un conductor,
     * creando su incidencia y penalizacion con cadena de mando (y escalamiento si es grave).
     */
    public Penalizacion asignarCastigoManual(String conductorId, String viajeId, TipoIncidencia tipo,
                                             Castigo castigo, String descripcion,
                                             boolean implementarDeInmediato, String idJefeEjecutor) {
        Conductor c = buscarConductor(conductorId);
        if (c == null || castigo == null) return null;

        TipoIncidencia tipoFinal = (tipo != null) ? tipo : TipoIncidencia.OTRO;
        String viajeRef = (viajeId == null || viajeId.isBlank()) ? "MANUAL" : viajeId.trim();
        String detalle = (descripcion == null || descripcion.isBlank())
                ? castigo.getDescripcion() : descripcion.trim();

        Incidencia incidencia = new Incidencia("INC-" + secIncidencia++,
                conductorId, viajeRef, tipoFinal, castigo.getGravedad(), detalle);
        incidencias.adiFin(incidencia);
        c.viajeConIncidencia();

        UsuarioSistema jefeInmediato = arbolEmpleados.buscarJefeInmediato(conductorId);
        String idJefeInmediato = jefeInmediato != null ? jefeInmediato.getId() : "S001";

        Penalizacion penalizacion = new Penalizacion("PEN-" + secPenalizacion++,
                incidencia, castigo, idJefeInmediato);

        if (castigo.esDemasiadoGrave()) {
            UsuarioSistema jefeSuperior = arbolEmpleados.buscarJefeSuperior(conductorId);
            if (jefeSuperior != null) {
                penalizacion.setJefeEscaladoId(jefeSuperior.getId());
                enviarNotificacion(jefeSuperior.getId(), "ESCALAMIENTO POR CASTIGO GRAVE",
                        "El castigo " + castigo.getNombre() + " (" + penalizacion.getId()
                        + ") requiere intervencion de Gerencia.", "ESCALAMIENTO");
            }
        }

        penalizaciones.adiFin(penalizacion);
        revisionPenalizaciones.encolar(penalizacion);
        operaciones.apilar("ASIGNACION " + penalizacion.getId() + " -> " + castigo.getNombre());

        registrarAuditoria("SISTEMA", "ASIGNAR_CASTIGO",
                penalizacion.getId() + " | Cond=" + conductorId + " | Castigo=" + castigo.getCodigo()
                + " | JefeInm=" + idJefeInmediato
                + (penalizacion.getJefeEscaladoId().isEmpty() ? "" : " | Escalado=" + penalizacion.getJefeEscaladoId()));

        enviarNotificacion(conductorId, "Castigo asignado",
                "Se registro " + penalizacion.getId() + " (" + castigo.getNombre() + ").", "INCIDENCIA");
        enviarNotificacion(idJefeInmediato, "Revisar castigo",
                "Revisar " + penalizacion.getId() + " para " + conductorId, "REVISION");

        if (implementarDeInmediato && idJefeEjecutor != null && !idJefeEjecutor.isBlank()) {
            implementarCastigo(penalizacion.getId(), idJefeEjecutor, detalle);
        }

        return penalizacion;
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
        if (idPenalizacion == null || idJefeEjecutor == null) return false;
        Penalizacion p = buscarPenalizacion(idPenalizacion);
        if (p == null) {
            System.out.println("   No existe la penalizacion " + idPenalizacion);
            return false;
        }
        if (p.getEstado() != EstadoPenalizacion.PROPUESTA && p.getEstado() != EstadoPenalizacion.SUSPENDIDA) {
            System.out.println("   La penalizacion " + idPenalizacion + " no puede implementarse en estado " + p.getEstado() + ".");
            return false;
        }
        UsuarioSistema ejecutor = arbolEmpleados.buscarEmpleado(idJefeEjecutor);
        if (ejecutor == null || !ejecutor.isActivo() || ejecutor.getRol() == Rol.CONDUCTOR) {
            System.out.println("   El usuario " + idJefeEjecutor + " no es un jefe activo autorizado.");
            return false;
        }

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
        return liberarCastigoInterno(idPenalizacion, idAutorizador, motivoJustificacion, referenciaEvidencia, true);
    }

    private boolean liberarCastigoInterno(String idPenalizacion, String idAutorizador,
                                          String motivoJustificacion, String referenciaEvidencia,
                                          boolean cerrarApelacionPendiente) {
        Penalizacion p = buscarPenalizacion(idPenalizacion);
        if (p == null) {
            System.out.println("   No existe la penalizacion " + idPenalizacion);
            return false;
        }
        if (p.getEstado() == EstadoPenalizacion.ANULADA
                || p.getEstado() == EstadoPenalizacion.CERRADA
                || p.getEstado() == EstadoPenalizacion.RECHAZADA) {
            System.out.println("   La penalizacion " + idPenalizacion + " no puede liberarse en estado " + p.getEstado() + ".");
            return false;
        }
        if (motivoJustificacion == null || motivoJustificacion.isBlank()) {
            System.out.println("   Debe indicar un motivo de justificacion valido.");
            return false;
        }

        UsuarioSistema autorizador = arbolEmpleados.buscarEmpleado(idAutorizador);
        if (autorizador == null || !autorizador.isActivo() || autorizador.getRol() == Rol.CONDUCTOR) {
            System.out.println("   El usuario " + idAutorizador + " no es un jefe activo autorizado.");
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

        if (cerrarApelacionPendiente) {
            Apelacion apPend = buscarApelacionPendientePorPenalizacion(idPenalizacion);
            if (apPend != null) {
                apPend.aceptar(idAutorizador, "Exonerado directamente: " + motivoJustificacion);
            }
        }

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
        if (conductorId == null || !p.getIncidencia().getConductorId().equalsIgnoreCase(conductorId)) {
            System.out.println("   Solo el conductor sancionado puede apelar " + idPenalizacion);
            return null;
        }
        if (motivo == null || motivo.isBlank()) {
            System.out.println("   Debe ingresar el motivo de la apelacion.");
            return null;
        }
        p.apelar();
        String evTexto = (evidencia == null || evidencia.isBlank()) ? "SIN-REFERENCIA" : evidencia.trim();
        Apelacion a = new Apelacion("APE-" + secApelacion++, idPenalizacion, conductorId, motivo.trim(), evTexto);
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

        UsuarioSistema revisor = arbolEmpleados.buscarEmpleado(idRevisor);
        if (revisor == null || !revisor.isActivo() || revisor.getRol() == Rol.CONDUCTOR) return false;
        if (!arbolEmpleados.tieneAutoridadSobre(idRevisor, a.getConductorId())) {
            System.out.println("   " + idRevisor + " no tiene autoridad jerarquica sobre " + a.getConductorId());
            return false;
        }

        String respFinal = (respuesta == null || respuesta.isBlank())
                ? (aceptar ? "Apelacion aceptada" : "Apelacion rechazada") : respuesta.trim();

        if (aceptar) {
            boolean liberado = liberarCastigoInterno(p.getId(), idRevisor,
                    "Apelacion " + idApelacion + " aceptada: " + respFinal, a.getEvidencia(), false);
            if (!liberado) return false;
            a.aceptar(idRevisor, respFinal);
            return true;
        } else {
            if (p.getCastigoAsignado().esDemasiadoGrave() && revisor.getRol() == Rol.SUPERVISOR) {
                System.out.println("   Castigo grave: solo Gerencia puede resolver la apelacion " + idApelacion);
                return false;
            }
            a.rechazar(idRevisor, respFinal);
            p.cerrar(idRevisor);
            registrarAuditoria(idRevisor, "RECHAZAR_APELACION", idApelacion);
            enviarNotificacion(a.getConductorId(), "Apelacion rechazada", respFinal, "APELACION");
            return true;
        }
    }

    public boolean registrarMeritoPorViaje(Conductor conductor, ViajeResultado viaje) {
        if (viaje.esCorrecto(toleranciaRetrasoMin, toleranciaDesvioKm)) {
            conductor.viajeCorrecto();
            if (conductor.getRacha() > 0 && conductor.getRacha() % 3 == 0) {
                Merito merito = new Merito("MER-" + secMerito++, conductor.getId(),
                        "Racha de " + conductor.getRacha() + " viajes correctos consecutivos", 10);
                meritos.adiFin(merito);
                conductor.ajustarDesempeno(5);
                enviarNotificacion(conductor.getId(), "Merito generado",
                        "Reconocimiento por " + conductor.getRacha() + " viajes impecables.", "MERITO");
                registrarAuditoria("SISTEMA", "GENERAR_MERITO", merito.toString());
                return true;
            }
        } else if (viaje.tieneExcepcion()) {
            conductor.viajeJustificado();
        } else {
            conductor.viajeConIncidencia();
        }
        return false;
    }

    public boolean liberarCastigoLevePorMerito(String idPenalizacion, String idConductor, String idGerente) {
        Conductor c = buscarConductor(idConductor);
        Penalizacion p = buscarPenalizacion(idPenalizacion);
        if (c == null || p == null || c.getRacha() < 3) return false;
        if (!p.getIncidencia().getConductorId().equalsIgnoreCase(idConductor)) return false;
        if (p.getIncidencia().getGravedad() != Gravedad.LEVE) return false;
        boolean ok = liberarCastigoPorJustificacion(idPenalizacion, idGerente,
                "Condonacion de falta leve por merito (racha de 3 viajes correctos)", "MERITO-RACHA-3");
        if (ok) {
            c.consumirRachaMerito();
        }
        return ok;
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
        if (id == null) return null;
        for (NodoD n = penalizaciones.getCabecera(); n != null; n = n.getSig()) {
            Penalizacion p = (Penalizacion) n.getDato();
            if (p.getId().equalsIgnoreCase(id)) return p;
        }
        return null;
    }

    public Penalizacion buscarPenalizacionPorIncidencia(String idIncidencia) {
        if (idIncidencia == null) return null;
        for (NodoD n = penalizaciones.getCabecera(); n != null; n = n.getSig()) {
            Penalizacion p = (Penalizacion) n.getDato();
            if (p.getIncidencia() != null && p.getIncidencia().getId().equalsIgnoreCase(idIncidencia)) {
                return p;
            }
        }
        return null;
    }

    public Apelacion buscarApelacion(String id) {
        if (id == null) return null;
        for (NodoD n = apelaciones.getCabecera(); n != null; n = n.getSig()) {
            Apelacion a = (Apelacion) n.getDato();
            if (a.getId().equalsIgnoreCase(id)) return a;
        }
        return null;
    }

    public Apelacion buscarApelacionPendientePorPenalizacion(String idPenalizacion) {
        if (idPenalizacion == null) return null;
        for (NodoD n = apelaciones.getCabecera(); n != null; n = n.getSig()) {
            Apelacion a = (Apelacion) n.getDato();
            if (a.getPenalizacionId().equalsIgnoreCase(idPenalizacion) && "PENDIENTE".equals(a.getEstado())) {
                return a;
            }
        }
        return null;
    }

    /** Devuelve una copia en ListaDoble de las notificaciones pendientes sin vaciar la Cola. */
    public ListaDoble obtenerNotificacionesPendientes() {
        ListaDoble copia = new ListaDoble();
        Cola aux = new Cola();
        while (!notificacionesPendientes.esVacia()) {
            Notificacion n = (Notificacion) notificacionesPendientes.desencolar();
            copia.adiFin(n);
            aux.encolar(n);
        }
        notificacionesPendientes.vaciar(aux);
        return copia;
    }

    public ListaDoble getConductores() { return conductores; }
    public ListaDoble getIncidencias() { return incidencias; }
    public ListaDoble getPenalizaciones() { return penalizaciones; }
    public ListaDoble getApelaciones() { return apelaciones; }
    public ListaDoble getEvidencias() { return evidencias; }
    public ListaDoble getAuditoria() { return auditoria; }
    public ListaDoble getHistorialNotificaciones() { return historialNotificaciones; }
    public ListaDoble getMeritos() { return meritos; }
    public Cola getNotificacionesPendientes() { return notificacionesPendientes; }

    public ListaDoble getHistorialRutas() {
        if (historialRutas == null) {
            historialRutas = new ListaDoble();
        }
        return historialRutas;
    }

    public void guardarResultadoRuta(ResultadoRuta r) {
        if (r != null && r.getRuta() != null) {
            getHistorialRutas().adiFin(r);
        }
    }

    public int procesarYContarNotificaciones() {
        int count = 0;
        while (!notificacionesPendientes.esVacia()) {
            Notificacion n = (Notificacion) notificacionesPendientes.desencolar();
            n.marcarLeida();
            historialNotificaciones.adiFin(n);
            count++;
        }
        return count;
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
        System.out.println("   Rutas calculadas     : " + getHistorialRutas().nroElem());
        System.out.println("   Notif. pendientes    : " + notificacionesPendientes.nroElem());
        System.out.println("\n   --- Desempeno de Conductores ---");
        conductores.mostrar();
    }
}
