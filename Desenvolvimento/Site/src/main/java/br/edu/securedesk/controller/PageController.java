package br.edu.securedesk.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller das páginas gerais do SecureDesk: landing page e dashboard.
 * Os atributos de layout (empresa, usuário logado, cota de ativos) vêm do GlobalLayoutModelAdvice e os
 * indicadores de maturidade NIST CSF 2.0 × C2M2 do MaturidadeModelAdvice; login/registro ficam no
 * AuthController e diagnóstico/acompanhamento no DiagnosticoController.
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String index() {
        return "core/index";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Contadores do Kanban ainda demonstrativos no dashboard.
        model.addAttribute("tarefasPendentes", 5);
        model.addAttribute("tarefasEmAndamento", 4);
        model.addAttribute("tarefasConcluidas", 7);
        model.addAttribute("tarefasAtrasadas", 2);
        return "core/dashboard";
    }
}
