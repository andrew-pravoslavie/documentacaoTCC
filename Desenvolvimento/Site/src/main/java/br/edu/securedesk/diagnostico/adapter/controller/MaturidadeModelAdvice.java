package br.edu.securedesk.diagnostico.adapter.controller;

import br.edu.securedesk.diagnostico.adapter.controller.PainelMaturidadeViewModel.FuncaoView;
import br.edu.securedesk.diagnostico.usecase.boundary.input.DiagnosticoInputBoundary;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Popula globalmente os indicadores de maturidade (NIST CSF 2.0 × C2M2) em todas as páginas Thymeleaf:
 * scores reais do último diagnóstico concluído da empresa ou, enquanto não houver um, os valores demonstrativos.
 */
@ControllerAdvice
public class MaturidadeModelAdvice {

    private static final Long EMPRESA_PADRAO_ID = 1L;

    private final DiagnosticoInputBoundary diagnosticoInputBoundary;

    public MaturidadeModelAdvice(DiagnosticoInputBoundary diagnosticoInputBoundary) {
        this.diagnosticoInputBoundary = diagnosticoInputBoundary;
    }

    @ModelAttribute
    public void popularIndicadoresMaturidade(Model model) {
        PainelMaturidadeViewModel painel = diagnosticoInputBoundary.buscarUltimoConcluido(EMPRESA_PADRAO_ID)
                .map(PainelMaturidadeViewModel::de)
                .orElseGet(PainelMaturidadeViewModel::demonstrativo);

        model.addAttribute("painel", painel);
        model.addAttribute("diagnosticoReal", painel.diagnosticoReal());
        model.addAttribute("scoreGlobal", painel.scoreGlobal());
        model.addAttribute("scoreGlobalFormatado", painel.scoreGlobalFormatado());
        model.addAttribute("milMedio", painel.milMedio());
        model.addAttribute("milAlvo", 2.0);
        model.addAttribute("funcoesAvaliadas", "6/6");
        model.addAttribute("totalGaps", painel.totalGaps());
        model.addAttribute("gapsCriticos", painel.gapsCriticos());

        // Atributos por função (scoreGvPercent, scoreGvMil, ...) consumidos pelas barras do dashboard.
        for (FuncaoView funcao : painel.funcoes()) {
            String sufixo = funcao.sigla().charAt(0) + funcao.siglaMinuscula().substring(1);
            model.addAttribute("score" + sufixo + "Percent", funcao.percentual());
            model.addAttribute("score" + sufixo + "Mil", funcao.mil());
        }
    }
}
