package br.edu.securedesk.diagnostico.domain;

/**
 * Alternativa graduada de uma questão, associada a um nível de maturidade C2M2 (MIL 0 a MIL 3).
 */
public record OpcaoResposta(int nivelMil, String texto) {

    public OpcaoResposta {
        NivelMil.validar(nivelMil);
    }
}
