package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.core.infrastructure.security.EmpresaAtual;
import br.edu.securedesk.core.usecase.boundary.input.EmpresaInputBoundary;
import br.edu.securedesk.core.usecase.model.EmpresaRequestModel;
import br.edu.securedesk.core.usecase.model.EmpresaResponseModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller da camada de Interface Adapters para a persistência do Perfil da Empresa
 * (seção "Perfil da Empresa" de /configuracoes).
 */
@Controller
public class EmpresaConfigController {

    private final EmpresaInputBoundary empresaInputBoundary;
    private final EmpresaAtual empresaAtual;

    public EmpresaConfigController(EmpresaInputBoundary empresaInputBoundary, EmpresaAtual empresaAtual) {
        this.empresaInputBoundary = empresaInputBoundary;
        this.empresaAtual = empresaAtual;
    }

    @PostMapping("/configuracoes/empresa")
    public String atualizarEmpresa(@Valid @ModelAttribute("empresaForm") EmpresaRequestModel empresaForm,
                                   BindingResult bindingResult,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("empresaErro",
                    bindingResult.getAllErrors().getFirst().getDefaultMessage());
            return "redirect:/configuracoes";
        }
        try {
            EmpresaResponseModel salva = empresaInputBoundary.atualizarPerfil(empresaAtual.id(), empresaForm);
            redirectAttributes.addFlashAttribute("empresaSucesso",
                    String.format("Perfil da empresa '%s' atualizado com sucesso!", salva.nome()));
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("empresaErro", ex.getMessage());
        }
        return "redirect:/configuracoes";
    }
}
