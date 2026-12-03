package ypfb.modelo;

public class Conductor extends UsuarioSistema {
    private static final long serialVersionUID = 1L;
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

    public void viajeJustificado() {
        totalViajes++;
    }

    public void consumirRachaMerito() {
        racha = Math.max(0, racha - 3);
    }

    public void aplicarCastigo(int puntosDescuento) {
        incidencias++;
        desempeno = Math.max(0, desempeno - Math.max(0, puntosDescuento));
    }

    public void restaurarPorLiberacion(int puntosRestaurar) {
        if (incidencias > 0) {
            incidencias--;
        }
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
