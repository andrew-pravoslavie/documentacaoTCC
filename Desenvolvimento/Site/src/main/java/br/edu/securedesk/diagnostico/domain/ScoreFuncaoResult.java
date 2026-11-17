package br.edu.securedesk.diagnostico.domain;

/**
 * Resultado de uma função NIST: nível MIL formal (regra cumulativa estrita) e progresso percentual.
 */
public record ScoreFuncaoResult(
        FuncaoNist funcao,
        int milAlcancado,
        double scorePercentual,
        int totalQuestoes
) {
}
