package br.edu.securedesk.diagnostico.adapter.controller;

import br.edu.securedesk.core.infrastructure.security.EmpresaAtual;
import br.edu.securedesk.diagnostico.domain.CustoMitigacao;
import br.edu.securedesk.diagnostico.domain.NivelImpacto;
import br.edu.securedesk.diagnostico.usecase.boundary.input.DiagnosticoInputBoundary;
import br.edu.securedesk.diagnostico.usecase.boundary.input.QuestionarioIncompletoException;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel.GapModel;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Controller da camada de Interface Adapters para o Diagnóstico de Maturidade (/diagnostico)
 * e para o painel de Acompanhamento (/acompanhamento), respeitando a Clean Architecture.
 */
@Controller
public class DiagnosticoController {

    /** Prefixo dos campos de resposta no formulário: q_GV-01=2, q_ID-03=0, ... */
    private static final String PREFIXO_RESPOSTA = "q_";
    private static final int HISTORICO_MAX = 4;
    private static final int ITENS_POR_CELULA = 3;
    private static final DateTimeFormatter DATA_CURTA = DateTimeFormatter.ofPattern("dd/MM/yy");

    private static final Map<String, String> ICONES = Map.of(
            "GV", "🏛️", "ID", "🔍", "PR", "🛡️", "DE", "🔔", "RS", "🚨", "RC", "♻️");
    private static final Map<String, String> FUNDOS = Map.of(
            "GV", "#F3E8FF", "ID", "#DBEAFE", "PR", "#D1FAE5", "DE", "#FEF3C7", "RS", "#FEE2E2", "RC", "#CFFAFE");

    private final DiagnosticoInputBoundary diagnosticoInputBoundary;
    private final EmpresaAtual empresaAtual;

    public DiagnosticoController(DiagnosticoInputBoundary diagnosticoInputBoundary, EmpresaAtual empresaAtual) {
        this.diagnosticoInputBoundary = diagnosticoInputBoundary;
        this.empresaAtual = empresaAtual;
    }

    /** Célula da Matriz de Prioridade (Impacto × Custo) com os Gaps que caem nela. */
    public record CelulaMatriz(String classe, int quantidade, List<String> codigos, int excedentes) {
    }

    public record LinhaMatriz(String impacto, List<CelulaMatriz> celulas) {
    }

    public record PontoHistorico(String rotulo, String percentual, int largura, boolean atual) {
    }

    @GetMapping("/diagnostico")
    public String diagnostico(Model model) {
        model.addAttribute("questionario", diagnosticoInputBoundary.carregarQuestionario(empresaAtual.id()));
        model.addAttribute("iconesFuncao", ICONES);
        model.addAttribute("fundosFuncao", FUNDOS);
        return "diagnostico/diagnostico";
    }

    @PostMapping("/diagnostico/rascunho")
    public String salvarRascunho(@RequestParam Map<String, String> parametros, RedirectAttributes redirectAttributes) {
        var questionario = diagnosticoInputBoundary.salvarRascunho(empresaAtual.id(), extrairRespostas(parametros));
        redirectAttributes.addFlashAttribute("sucesso", String.format(
                "Rascunho salvo: %d de %d questões respondidas.",
                questionario.totalRespondidas(), questionario.totalQuestoes()));
        return "redirect:/diagnostico";
    }

    @PostMapping("/diagnostico/finalizar")
    public String finalizar(@RequestParam Map<String, String> parametros,
                            @RequestParam(defaultValue = "false") boolean gerarTarefas,
                            RedirectAttributes redirectAttributes) {
        // As respostas são sempre gravadas antes, para que nada se perca se o questionário estiver incompleto.
        diagnosticoInputBoundary.salvarRascunho(empresaAtual.id(), extrairRespostas(parametros));
        try {
            DiagnosticoResponseModel resultado = diagnosticoInputBoundary.finalizar(empresaAtual.id(), gerarTarefas);
            String mensagem = String.format(Locale.ROOT,
                    "Diagnóstico concluído! Score global de %.1f%% e %d gap(s) abaixo do MIL 2.",
                    resultado.scoreGlobal(), resultado.totalGaps());
            if (gerarTarefas) {
                mensagem += String.format(" %d tarefa(s) de remediação criada(s) no Kanban de Governança.",
                        resultado.tarefasGeradas());
            }
            redirectAttributes.addFlashAttribute("sucesso", mensagem);
            return "redirect:/acompanhamento";
        } catch (QuestionarioIncompletoException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage() + " Suas respostas foram salvas como rascunho.");
            return "redirect:/diagnostico";
        }
    }

    @GetMapping("/acompanhamento")
    public String acompanhamento(Model model) {
        Optional<DiagnosticoResponseModel> ultimo = diagnosticoInputBoundary.buscarUltimoConcluido(empresaAtual.id());
        ultimo.ifPresent(diagnostico -> {
            model.addAttribute("matrizPrioridade", montarMatriz(diagnostico.gaps()));
            model.addAttribute("historicoScores", montarHistorico());
        });
        return "diagnostico/acompanhamento";
    }

    private static Map<String, Integer> extrairRespostas(Map<String, String> parametros) {
        Map<String, Integer> respostas = new HashMap<>();
        parametros.forEach((nome, valor) -> {
            if (nome.startsWith(PREFIXO_RESPOSTA) && valor != null && valor.matches("[0-3]")) {
                respostas.put(nome.substring(PREFIXO_RESPOSTA.length()), Integer.valueOf(valor));
            }
        });
        return respostas;
    }

    private static List<LinhaMatriz> montarMatriz(List<GapModel> gaps) {
        NivelImpacto[] impactos = {NivelImpacto.ALTO, NivelImpacto.MEDIO, NivelImpacto.BAIXO};
        List<LinhaMatriz> linhas = new ArrayList<>();
        for (NivelImpacto impacto : impactos) {
            List<CelulaMatriz> celulas = new ArrayList<>();
            for (CustoMitigacao custo : CustoMitigacao.values()) {
                List<String> codigos = gaps.stream()
                        .filter(g -> g.impacto() == impacto && g.custo() == custo)
                        .map(GapModel::codigoQuestao)
                        .toList();
                celulas.add(new CelulaMatriz(classeCelula(impacto, custo), codigos.size(),
                        codigos.stream().limit(ITENS_POR_CELULA).toList(),
                        Math.max(0, codigos.size() - ITENS_POR_CELULA)));
            }
            linhas.add(new LinhaMatriz(impacto.getDescricao(), celulas));
        }
        return linhas;
    }

    /** Cor da célula por [impacto ALTO, MEDIO, BAIXO] × [custo BAIXO, MEDIO, ALTO]: impacto alto e custo baixo é o mais urgente. */
    private static final String[][] CLASSES_MATRIZ = {
            {"critical", "critical", "high"},
            {"high", "medium", "medium"},
            {"low", "low", "medium"}
    };

    private static String classeCelula(NivelImpacto impacto, CustoMitigacao custo) {
        return CLASSES_MATRIZ[NivelImpacto.ALTO.getPeso() - impacto.getPeso()][custo.getPeso() - 1];
    }

    private List<PontoHistorico> montarHistorico() {
        List<DiagnosticoResponseModel> historico = diagnosticoInputBoundary.listarHistorico(empresaAtual.id(), HISTORICO_MAX);
        List<PontoHistorico> pontos = new ArrayList<>();
        for (int i = 0; i < historico.size(); i++) {
            DiagnosticoResponseModel d = historico.get(i);
            boolean atual = i == historico.size() - 1;
            String rotulo = atual ? "Atual" : (d.dataConclusao() != null ? d.dataConclusao().format(DATA_CURTA) : "-");
            pontos.add(new PontoHistorico(rotulo, String.format(Locale.ROOT, "%.1f%%", d.scoreGlobal()),
                    (int) Math.round(d.scoreGlobal()), atual));
        }
        return pontos;
    }
}
