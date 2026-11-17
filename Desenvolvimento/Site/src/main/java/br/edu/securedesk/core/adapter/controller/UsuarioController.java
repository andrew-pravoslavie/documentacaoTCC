package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.infrastructure.security.EmpresaAtual;
import br.edu.securedesk.core.usecase.boundary.input.UsuarioInputBoundary;
import br.edu.securedesk.core.usecase.model.UsuarioRequestModel;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * Controller especializado da camada de Interface Adapters para o gerenciamento
 * de Usuários e Configurações da PME (/configuracoes), respeitando a Clean Architecture (CRUD 2).
 */
@Controller
@RequestMapping("/configuracoes")
public class UsuarioController {

    private final UsuarioInputBoundary usuarioInputBoundary;
    private final EmpresaAtual empresaAtual;

    public UsuarioController(UsuarioInputBoundary usuarioInputBoundary, EmpresaAtual empresaAtual) {
        this.usuarioInputBoundary = usuarioInputBoundary;
        this.empresaAtual = empresaAtual;
    }

    /** Isolamento multiempresa (RN04): toda rota com {id} só alcança usuários da empresa da sessão. */
    @ModelAttribute
    public void exigirUsuarioDaEmpresa(@PathVariable(name = "id", required = false) Long id) {
        if (id == null) {
            return;
        }
        try {
            empresaAtual.exigir(usuarioInputBoundary.buscarPorId(id).empresaId());
        } catch (NoSuchElementException ex) {
            // Inexistente: o próprio handler devolve a mensagem de "não encontrado".
        }
    }

    /** Evita que o administrador se tranque para fora inativando ou removendo a própria conta. */
    private boolean ehAPropriaConta(Long id) {
        return empresaAtual.usuario().map(u -> u.getId().equals(id)).orElse(false);
    }

    @GetMapping
    public String configuracoes(Model model) {
        if (!model.containsAttribute("usuarioForm")) {
            model.addAttribute("usuarioForm", UsuarioRequestModel.padrao(empresaAtual.id()));
        }
        popularModelConfiguracoes(model, null);
        return "core/configuracoes";
    }

    @GetMapping("/usuarios/{id}/editar")
    public String exibirFormularioEdicao(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            UsuarioResponseModel usuario = usuarioInputBoundary.buscarPorId(id);
            model.addAttribute("usuarioForm", UsuarioRequestModel.fromResponse(usuario));
            popularModelConfiguracoes(model, id);
            return "core/configuracoes";
        } catch (NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            return "redirect:/configuracoes";
        }
    }

    @PostMapping("/usuarios")
    public String salvar(@Valid @ModelAttribute("usuarioForm") UsuarioRequestModel usuarioForm,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            popularModelConfiguracoes(model, null);
            return "core/configuracoes";
        }

        try {
            UsuarioResponseModel salvo = usuarioInputBoundary.cadastrar(usuarioForm.comEmpresa(empresaAtual.id()));
            redirectAttributes.addFlashAttribute("sucesso",
                    String.format("Colaborador '%s' cadastrado com sucesso!", salvo.nomeCompleto()));
            return "redirect:/configuracoes";
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            redirectAttributes.addFlashAttribute("usuarioForm", usuarioForm);
            return "redirect:/configuracoes";
        }
    }

    @PostMapping("/usuarios/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("usuarioForm") UsuarioRequestModel usuarioForm,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            popularModelConfiguracoes(model, id);
            return "core/configuracoes";
        }

        try {
            UsuarioResponseModel atualizado = usuarioInputBoundary.atualizar(id, usuarioForm.comEmpresa(empresaAtual.id()));
            redirectAttributes.addFlashAttribute("sucesso",
                    String.format("Colaborador '%s' atualizado com sucesso!", atualizado.nomeCompleto()));
            return "redirect:/configuracoes";
        } catch (IllegalArgumentException | NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
            redirectAttributes.addFlashAttribute("usuarioForm", usuarioForm);
            return "redirect:/configuracoes";
        }
    }

    @PostMapping("/usuarios/{id}/status")
    public String alternarStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (ehAPropriaConta(id)) {
            redirectAttributes.addFlashAttribute("erro", "Você não pode inativar a própria conta.");
            return "redirect:/configuracoes";
        }
        try {
            UsuarioResponseModel atualizado = usuarioInputBoundary.alternarStatusAtivo(id);
            String statusTexto = atualizado.ativo() ? "ativado" : "inativado";
            redirectAttributes.addFlashAttribute("sucesso",
                    String.format("Usuário '%s' %s com sucesso!", atualizado.nomeCompleto(), statusTexto));
        } catch (NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/configuracoes";
    }

    @PostMapping("/usuarios/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (ehAPropriaConta(id)) {
            redirectAttributes.addFlashAttribute("erro", "Você não pode remover a própria conta.");
            return "redirect:/configuracoes";
        }
        try {
            usuarioInputBoundary.excluir(id);
            redirectAttributes.addFlashAttribute("sucesso", "Usuário removido com sucesso!");
        } catch (NoSuchElementException ex) {
            redirectAttributes.addFlashAttribute("erro", ex.getMessage());
        }
        return "redirect:/configuracoes";
    }

    private void popularModelConfiguracoes(Model model, Long usuarioEmEdicaoId) {
        List<UsuarioResponseModel> usuarios = usuarioInputBoundary.listarPorEmpresa(empresaAtual.id());
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("perfisUsuario", PerfilUsuario.values());
        model.addAttribute("usuarioEmEdicaoId", usuarioEmEdicaoId);
    }
}
