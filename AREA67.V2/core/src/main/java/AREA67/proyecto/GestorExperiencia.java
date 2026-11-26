package AREA67.proyecto;

public class GestorExperiencia {
    private int nivelActual;
    private int xpActual;
    private int xpRequeridaActual;
    private int nivelesPendientes;

    public GestorExperiencia() {
        this.nivelActual = 1;
        this.xpActual = 0;
        this.nivelesPendientes = 0;
        this.xpRequeridaActual = calcularXpParaNivel(this.nivelActual);
    }

    /**
     * Fórmula escalonada y determinista por nivel.
     * Ajusta los valores base o el multiplicador si quieres progresión más lenta o rápida.
     */
    private int calcularXpParaNivel(int nivel) {
        if (nivel <= 1) {
            return 10;
        }
        return (int) Math.round(10 * Math.pow(1.25, nivel - 1));
    }

    public void sumarExperiencia(int cantidad) {
        if (cantidad <= 0) {
            return;
        }

        xpActual += cantidad;

        while (xpActual >= xpRequeridaActual) {
            procesarSubidaDeNivel();
        }
    }

    private void procesarSubidaDeNivel() {
        xpActual -= xpRequeridaActual;

        nivelActual++;
        nivelesPendientes++;

        actualizarXpRequerida();

        System.out.println("¡Nivel " + nivelActual + " alcanzado!");
    }

    private void actualizarXpRequerida() {
        xpRequeridaActual = calcularXpParaNivel(nivelActual);
    }

    public boolean tieneNivelesPendientes() {
        return nivelesPendientes > 0;
    }

    public void consumirNivelPendiente() {
        if (nivelesPendientes > 0) {
            nivelesPendientes--;
        }
    }

    public int getNivelActual() {
        return nivelActual;
    }

    public int getXpActual() {
        return xpActual;
    }

    public int getXpRequeridaActual() {
        return xpRequeridaActual;
    }

    public void setNivel(int nivel) {
        this.nivelActual = Math.max(1, nivel);
        actualizarXpRequerida();
    }

    public void setExperienciaActual(float experiencia) {
        this.xpActual = Math.max(0, Math.round(experiencia));
        while (xpActual >= xpRequeridaActual) {
            procesarSubidaDeNivel();
        }
    }

    public void setNivelesPendientes(int nivelesPendientes) {
        this.nivelesPendientes = Math.max(0, nivelesPendientes);
    }

    public int getNivelesPendientes() {
        return nivelesPendientes;
    }
}