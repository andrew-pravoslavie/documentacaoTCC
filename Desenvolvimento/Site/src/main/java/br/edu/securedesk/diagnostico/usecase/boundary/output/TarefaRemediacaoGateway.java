package br.edu.securedesk.diagnostico.usecase.boundary.output;

import br.edu.securedesk.diagnostico.domain.Gap;

/**
 * Output Boundary que converte Gaps do diagnóstico em tarefas do Kanban de Governança.
 */
public interface TarefaRemediacaoGateway {

    /**
     * Cria a tarefa de remediação do Gap, a menos que já exista uma tarefa em aberto para a mesma questão.
     *
     * @return true se uma nova tarefa foi criada
     */
    boolean criarTarefaParaGap(Long empresaId, Gap gap);
}
