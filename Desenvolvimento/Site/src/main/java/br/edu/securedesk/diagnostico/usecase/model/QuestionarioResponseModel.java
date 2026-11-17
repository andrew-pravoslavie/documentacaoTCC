package br.edu.securedesk.diagnostico.usecase.model;

import java.util.List;

/**
 * Record de saída do questionário de diagnóstico, agrupado pelas 6 funções do NIST CSF 2.0.
 */
public record QuestionarioResponseModel(
        List<SecaoModel> secoes,
        int totalQuestoes,
        int totalRespondidas,
        int percentualConcluido
) {
    public record SecaoModel(String sigla, String nome, List<QuestaoModel> questoes, int respondidas) {
    }

    public record QuestaoModel(String codigo, String titulo, String enunciado, String explicacaoAjuda,
                               String referenciaNormativa, List<OpcaoModel> opcoes, Integer nivelSelecionado) {
    }

    public record OpcaoModel(int nivelMil, String texto) {
    }

    public boolean completo() {
        return totalQuestoes > 0 && totalRespondidas == totalQuestoes;
    }
}
