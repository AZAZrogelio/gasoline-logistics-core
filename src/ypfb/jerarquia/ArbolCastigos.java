package ypfb.jerarquia;

import ypfb.estructuras.ArbolJerarquia;
import ypfb.estructuras.Nodo;
import ypfb.estructuras.VerticeN;
import ypfb.modelo.Castigo;
import ypfb.modelo.Gravedad;

/**
 * ArbolCastigos: especializacion del Arbol N-ario unilateral para tipificar castigos.
 * Raiz ("Castigos") -> Categorias por gravedad -> Vertices hoja con objetos Castigo.
 */
public class ArbolCastigos extends ArbolJerarquia {
    private static final long serialVersionUID = 1L;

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
