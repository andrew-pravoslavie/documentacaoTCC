package br.edu.securedesk.diagnostico.usecase.boundary.input;

import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel;
import br.edu.securedesk.diagnostico.usecase.model.QuestionarioResponseModel;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Input Boundary do Diagnóstico de Maturidade (NIST CSF 2.0 × C2M2).
 */
public interface DiagnosticoInputBoundary {

    /** Questionário das 6 funções NIST com as respostas do rascunho em andamento (se houver). */
    QuestionarioResponseModel carregarQuestionario(Long empresaId);

    /** Grava as respostas (código da questão → nível MIL 0–3) no rascunho da empresa. */
    QuestionarioResponseModel salvarRascunho(Long empresaId, Map<String, Integer> respostas);

    /**
     * Conclui o rascunho da empresa calculando os scores cumulativos.
     *
     * @param gerarTarefas se true, converte os Gaps em tarefas no Kanban de Governança
     * @throws QuestionarioIncompletoException se ainda houver questões sem resposta
     */
    DiagnosticoResponseModel finalizar(Long empresaId, boolean gerarTarefas);

    Optional<DiagnosticoResponseModel> buscarUltimoConcluido(Long empresaId);

    /** Últimos diagnósticos concluídos, em ordem cronológica (do mais antigo para o mais recente). */
    List<DiagnosticoResponseModel> listarHistorico(Long empresaId, int limite);
}
