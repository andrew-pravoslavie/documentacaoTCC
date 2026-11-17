package br.edu.securedesk.diagnostico.usecase.model;

import br.edu.securedesk.diagnostico.domain.CustoMitigacao;
import br.edu.securedesk.diagnostico.domain.NivelImpacto;
import br.edu.securedesk.diagnostico.domain.PrioridadeGap;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Record de saída de um diagnóstico concluído: scores por função, indicadores globais e Gaps priorizados.
 */
public record DiagnosticoResponseModel(
        Long id,
        LocalDateTime dataConclusao,
        double scoreGlobal,
        double milGlobal,
        List<ScoreFuncaoModel> scores,
        List<GapModel> gaps,
        int gapsCriticos,
        int tarefasGeradas
) {
    public record ScoreFuncaoModel(String sigla, String nome, int milAlcancado, double scorePercentual) {
    }

    public record GapModel(String codigoQuestao, String titulo, String funcaoSigla, int milAtual,
                           NivelImpacto impacto, CustoMitigacao custo, PrioridadeGap prioridade,
                           String recomendacao) {
    }

    public int totalGaps() {
        return gaps.size();
    }
}
