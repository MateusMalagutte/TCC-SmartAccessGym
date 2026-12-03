package com.mycompany.smartaccessgym.Model;

/**
 * Resumo de presença do dia, exibido no Dashboard.
 * Presentes + Faltosos = total de matrículas ativas.
 */
public class ResumoPresenca {

    private final int presentes;
    private final int faltosos;

    public ResumoPresenca(int presentes, int faltosos) {
        this.presentes = Math.max(0, presentes);
        this.faltosos = Math.max(0, faltosos);
    }

    public int getPresentes() {
        return presentes;
    }

    public int getFaltosos() {
        return faltosos;
    }

    public int getTotal() {
        return presentes + faltosos;
    }
}
