package ypfb.modelo;

public class Supervisor extends UsuarioSistema {
    private static final long serialVersionUID = 1L;
    private String area;

    public Supervisor(String id, String n, String t, String c, String area) {
        super(id, n, t, c, Rol.SUPERVISOR);
        this.area = area;
    }

    public String getArea() { return area; }
    public boolean puedeRevisar() { return isActivo(); }
}
