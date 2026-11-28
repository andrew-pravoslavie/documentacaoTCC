package br.edu.securedesk.controller;

import br.edu.securedesk.core.infrastructure.security.EmpresaAtual;
import br.edu.securedesk.diagnostico.usecase.boundary.input.DiagnosticoInputBoundary;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel;
import br.edu.securedesk.governanca.usecase.boundary.input.TarefaInputBoundary;
import br.edu.securedesk.governanca.usecase.model.TarefaResponseModel;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Controller das páginas gerais do SecureDesk: landing page e dashboard.
 * Os atributos de layout (empresa, usuário logado, cota de ativos) vêm do GlobalLayoutModelAdvice e os
 * indicadores de maturidade NIST CSF 2.0 × C2M2 do MaturidadeModelAdvice; aqui o dashboard recebe os
 * contadores reais do Kanban e a atividade recente da empresa.
 */
@Controller
public class PageController {

    private static final int ATIVIDADES_MAX = 6;
    private static final int DIAGNOSTICOS_NA_ATIVIDADE = 3;
    private static final ZoneId FUSO_BRASIL = ZoneId.of("America/Sao_Paulo");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private final TarefaInputBoundary tarefaInputBoundary;
    private final DiagnosticoInputBoundary diagnosticoInputBoundary;
    private final EmpresaAtual empresaAtual;

    public PageController(TarefaInputBoundary tarefaInputBoundary,
                          DiagnosticoInputBoundary diagnosticoInputBoundary,
                          EmpresaAtual empresaAtual) {
        this.tarefaInputBoundary = tarefaInputBoundary;
        this.diagnosticoInputBoundary = diagnosticoInputBoundary;
        this.empresaAtual = empresaAtual;
    }

    /** Item da "Atividade Recente" do dashboard. */
    public record Atividade(LocalDateTime momento, String texto, String cor) {
        public String quando() {
            return momento.format(DATA_HORA);
        }
    }

    @GetMapping("/")
    public String index() {
        return "core/index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Long empresaId = empresaAtual.id();
        List<TarefaResponseModel> tarefas = tarefaInputBoundary.listarPorEmpresa(empresaId);

        model.addAttribute("tarefasPendentes", tarefas.stream().filter(t -> t.status().isPendenteOuBacklog()).count());
        model.addAttribute("tarefasEmAndamento", tarefas.stream()
                .filter(t -> !t.status().isPendenteOuBacklog() && !t.status().isConcluido()
                        && !"CANCELADA".equals(t.status().name())).count());
        model.addAttribute("tarefasConcluidas", tarefas.stream().filter(t -> t.status().isConcluido()).count());
        model.addAttribute("tarefasAtrasadas", tarefas.stream().filter(TarefaResponseModel::atrasada).count());
        model.addAttribute("saudacao", saudacaoPorHora(ZonedDateTime.now(FUSO_BRASIL).getHour()));
        model.addAttribute("atividades", montarAtividades(empresaId, tarefas));
        return "core/dashboard";
    }

    static String saudacaoPorHora(int hora) {
        if (hora >= 5 && hora < 12) {
            return "Bom dia";
        }
        if (hora >= 12 && hora < 18) {
            return "Boa tarde";
        }
        return "Boa noite";
    }

    private List<Atividade> montarAtividades(Long empresaId, List<TarefaResponseModel> tarefas) {
        List<Atividade> atividades = new ArrayList<>();
        for (TarefaResponseModel tarefa : tarefas) {
            if (tarefa.dataCriacao() != null) {
                atividades.add(new Atividade(tarefa.dataCriacao(),
                        "Tarefa \"" + tarefa.titulo() + "\" criada no Kanban", "var(--primary-500)"));
            }
            if (tarefa.dataConclusao() != null) {
                atividades.add(new Atividade(tarefa.dataConclusao(),
                        "Tarefa \"" + tarefa.titulo() + "\" concluída", "var(--success)"));
            }
        }
        for (DiagnosticoResponseModel d : diagnosticoInputBoundary.listarHistorico(empresaId, DIAGNOSTICOS_NA_ATIVIDADE)) {
            if (d.dataConclusao() != null) {
                atividades.add(new Atividade(d.dataConclusao(), String.format(Locale.ROOT,
                        "Diagnóstico concluído: score global de %.1f%% e %d gap(s)", d.scoreGlobal(), d.totalGaps()),
                        "var(--accent)"));
            }
        }
        return atividades.stream()
                .sorted(Comparator.comparing(Atividade::momento).reversed())
                .limit(ATIVIDADES_MAX)
                .toList();
    }
}
