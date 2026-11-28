package br.edu.securedesk.diagnostico.usecase.boundary.output;

import br.edu.securedesk.diagnostico.domain.Gap;

import java.util.List;

/**
 * Output Boundary que converte Gaps do diagnóstico em tarefas do Kanban de Governança.
 */
public interface TarefaRemediacaoGateway {

    /**
     * Cria tarefas de remediação em lote para os Gaps informados, ignorando os que já possuem
     * tarefa em aberto para a mesma questão.
     *
     * @return quantidade de novas tarefas criadas
     */
    int criarTarefasParaGaps(Long empresaId, List<Gap> gaps);
}
