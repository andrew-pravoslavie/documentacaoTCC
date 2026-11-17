package br.edu.securedesk.diagnostico.adapter.gateway;

import br.edu.securedesk.diagnostico.domain.Gap;
import br.edu.securedesk.diagnostico.usecase.boundary.output.TarefaRemediacaoGateway;
import br.edu.securedesk.governanca.domain.Prioridade;
import br.edu.securedesk.governanca.domain.StatusTarefa;
import br.edu.securedesk.governanca.usecase.boundary.input.TarefaInputBoundary;
import br.edu.securedesk.governanca.usecase.model.TarefaRequestModel;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Ponte entre o módulo de Diagnóstico e o Kanban de Governança: cada Gap vira uma tarefa de remediação
 * no backlog, com prioridade herdada da matriz Impacto × Custo e prazo proporcional à urgência.
 */
@Component
public class TarefaRemediacaoGatewayImpl implements TarefaRemediacaoGateway {

    private static final int TITULO_MAX = 180;

    private final TarefaInputBoundary tarefaInputBoundary;

    public TarefaRemediacaoGatewayImpl(TarefaInputBoundary tarefaInputBoundary) {
        this.tarefaInputBoundary = tarefaInputBoundary;
    }

    @Override
    public boolean criarTarefaParaGap(Long empresaId, Gap gap) {
        String prefixo = "[" + gap.questao().codigo() + "] ";
        boolean jaExisteEmAberto = tarefaInputBoundary.listarPorEmpresa(empresaId).stream()
                .anyMatch(t -> t.titulo() != null && t.titulo().startsWith(prefixo)
                        && !t.status().isConcluido() && t.status() != StatusTarefa.CANCELADA);
        if (jaExisteEmAberto) {
            return false;
        }

        String titulo = prefixo + gap.questao().titulo();
        if (titulo.length() > TITULO_MAX) {
            titulo = titulo.substring(0, TITULO_MAX);
        }
        String descricao = String.format("Gap identificado no diagnóstico (resposta em MIL %d, alvo MIL 2). %s",
                gap.milAtual(), gap.questao().recomendacao() != null ? gap.questao().recomendacao() : "");
        Prioridade prioridade = Prioridade.valueOf(gap.prioridade().name());

        tarefaInputBoundary.criar(new TarefaRequestModel(titulo, descricao.trim(), gap.funcao().name(), null,
                StatusTarefa.BACKLOG, prioridade, LocalDate.now().plusDays(prazoEmDias(prioridade)), null, empresaId));
        return true;
    }

    private static int prazoEmDias(Prioridade prioridade) {
        return switch (prioridade) {
            case CRITICA -> 15;
            case ALTA -> 30;
            case MEDIA -> 60;
            case BAIXA -> 90;
        };
    }
}
