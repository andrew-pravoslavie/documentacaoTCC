package br.edu.securedesk.diagnostico.usecase.boundary.input;

/**
 * Lançada ao tentar concluir um diagnóstico que ainda tem questões sem resposta.
 */
public class QuestionarioIncompletoException extends RuntimeException {

    private final int questoesPendentes;

    public QuestionarioIncompletoException(int questoesPendentes) {
        super("Responda todas as questões antes de finalizar o diagnóstico (faltam " + questoesPendentes + ").");
        this.questoesPendentes = questoesPendentes;
    }

    public int getQuestoesPendentes() {
        return questoesPendentes;
    }
}
