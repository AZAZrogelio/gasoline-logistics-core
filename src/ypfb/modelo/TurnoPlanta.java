package ypfb.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Turno operativo de empleado en planta gestionado en Cola FIFO (Objetivo 5 / Seccion 1.7.4).
 */
public class TurnoPlanta implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idTurno;
    private final String empleadoId;
    private final String nombreEmpleado;
    private final Rol rol;
    private final String planta;
    private final String tarea;
    private final String horaIngreso;

    public TurnoPlanta(String idTurno, String empleadoId, String nombreEmpleado,
                       Rol rol, String planta, String tarea) {
        this.idTurno = idTurno;
        this.empleadoId = empleadoId;
        this.nombreEmpleado = nombreEmpleado;
        this.rol = rol;
        this.planta = planta;
        this.tarea = tarea;
        this.horaIngreso = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public String getIdTurno() { return idTurno; }
    public String getEmpleadoId() { return empleadoId; }
    public String getNombreEmpleado() { return nombreEmpleado; }
    public Rol getRol() { return rol; }
    public String getPlanta() { return planta; }
    public String getTarea() { return tarea; }
    public String getHoraIngreso() { return horaIngreso; }

    @Override
    public String toString() {
        return idTurno + " | " + empleadoId + " - " + nombreEmpleado
                + " (" + rol + ") | Planta=" + planta + " | " + tarea + " [" + horaIngreso + "]";
    }
}
