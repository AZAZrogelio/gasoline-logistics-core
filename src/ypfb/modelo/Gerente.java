package ypfb.modelo;

public class Gerente extends UsuarioSistema {
    private static final long serialVersionUID = 1L;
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
