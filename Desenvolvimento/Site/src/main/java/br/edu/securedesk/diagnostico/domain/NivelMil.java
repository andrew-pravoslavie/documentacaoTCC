package br.edu.securedesk.diagnostico.domain;

/**
 * Constantes da escala de maturidade C2M2 (Maturity Indicator Level).
 */
public final class NivelMil {

    public static final int MINIMO = 0;
    public static final int MAXIMO = 3;
    /** Patamar alvo recomendado para PMEs: respostas abaixo dele geram Gap. */
    public static final int ALVO = 2;

    private NivelMil() {
    }

    public static void validar(int nivel) {
        if (nivel < MINIMO || nivel > MAXIMO) {
            throw new IllegalArgumentException("Nível MIL inválido: " + nivel + " (esperado de 0 a 3).");
        }
    }
}
