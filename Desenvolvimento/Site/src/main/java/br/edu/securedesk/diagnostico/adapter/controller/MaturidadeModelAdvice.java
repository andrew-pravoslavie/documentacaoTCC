package br.edu.securedesk.diagnostico.adapter.controller;

import br.edu.securedesk.controller.PageController;
import br.edu.securedesk.core.infrastructure.security.EmpresaAtual;
import br.edu.securedesk.diagnostico.adapter.controller.PainelMaturidadeViewModel.FuncaoView;
import br.edu.securedesk.diagnostico.usecase.boundary.input.DiagnosticoInputBoundary;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Popula os indicadores de maturidade (NIST CSF 2.0 × C2M2) nas páginas que exibem o painel
 * (GET /dashboard e GET /acompanhamento): scores reais do último diagnóstico concluído da empresa
 * ou, enquanto não houver um, os valores demonstrativos.
 */
@ControllerAdvice(assignableTypes = { PageController.class, DiagnosticoController.class })
public class MaturidadeModelAdvice {

    private final DiagnosticoInputBoundary diagnosticoInputBoundary;
    private final EmpresaAtual empresaAtual;

    public MaturidadeModelAdvice(DiagnosticoInputBoundary diagnosticoInputBoundary, EmpresaAtual empresaAtual) {
        this.diagnosticoInputBoundary = diagnosticoInputBoundary;
        this.empresaAtual = empresaAtual;
    }

    @ModelAttribute
    public void popularIndicadoresMaturidade(Model model, HttpServletRequest request) {
        if (!"GET".equalsIgnoreCase(request.getMethod())) {
            return;
        }
        String uri = request.getRequestURI();
        if (uri == null) {
            return;
        }
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        if (!"/dashboard".equals(uri) && !"/acompanhamento".equals(uri)) {
            return;
        }

        PainelMaturidadeViewModel painel = diagnosticoInputBoundary.buscarUltimoConcluido(empresaAtual.id())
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
