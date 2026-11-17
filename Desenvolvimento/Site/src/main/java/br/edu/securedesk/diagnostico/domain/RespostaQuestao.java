package br.edu.securedesk.diagnostico.domain;

/**
 * Resposta dada a uma questão: o nível MIL (0 a 3) da alternativa selecionada.
 */
public record RespostaQuestao(QuestaoDiagnostico questao, int nivelRespondido) {

    public RespostaQuestao {
        if (questao == null) {
            throw new IllegalArgumentException("A questão respondida é obrigatória.");
        }
        NivelMil.validar(nivelRespondido);
    }

    public boolean abaixoDoAlvo() {
        return nivelRespondido < NivelMil.ALVO;
    }
}
