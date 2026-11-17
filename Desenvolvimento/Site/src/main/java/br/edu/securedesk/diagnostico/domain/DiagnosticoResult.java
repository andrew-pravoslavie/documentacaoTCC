package br.edu.securedesk.diagnostico.domain;

import java.util.List;

/**
 * Resultado consolidado do diagnóstico: scores das 6 funções, indicadores globais e Gaps priorizados.
 */
public record DiagnosticoResult(
        List<ScoreFuncaoResult> scoresPorFuncao,
        double scoreGlobal,
        double milGlobal,
        List<Gap> gaps
) {
    public DiagnosticoResult {
        scoresPorFuncao = List.copyOf(scoresPorFuncao);
        gaps = List.copyOf(gaps);
    }

    public ScoreFuncaoResult score(FuncaoNist funcao) {
        return scoresPorFuncao.stream()
                .filter(s -> s.funcao() == funcao)
                .findFirst()
                .orElseThrow();
    }

    /** MIL global pelo critério do mínimo estrito (a função mais fraca define o nível da empresa). */
    public int milMinimo() {
        return scoresPorFuncao.stream().mapToInt(ScoreFuncaoResult::milAlcancado).min().orElse(0);
    }

    public long totalGapsCriticos() {
        return gaps.stream().filter(g -> g.prioridade() == PrioridadeGap.CRITICA).count();
    }
}
