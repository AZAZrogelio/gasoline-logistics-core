package ypfb.modelo;

public enum Gravedad {
    LEVE(1), MODERADA(2), GRAVE(3), CRITICA(4);

    private final int nivelSeveridad;

    Gravedad(int nivelSeveridad) {
        this.nivelSeveridad = nivelSeveridad;
    }

    public int getNivelSeveridad() {
        return nivelSeveridad;
    }
}
