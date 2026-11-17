package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.core.infrastructure.security.EmpresaAtual;
import br.edu.securedesk.core.usecase.boundary.input.UsuarioInputBoundary;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Tela de consentimento (RN05): o usuário autenticado que ainda não aceitou a versão vigente dos Termos de Uso
 * e da Política de Privacidade — conta criada pelo administrador, pelo login com Google ou anterior a uma nova
 * versão dos documentos — é trazido para cá pelo {@code ConsentimentoInterceptor} antes de usar a plataforma.
 */
@Controller
public class ConsentimentoController {

    public static final String ROTA = "/consentimento-lgpd";

    private final UsuarioInputBoundary usuarioInputBoundary;
    private final EmpresaAtual empresaAtual;
    private final String versaoTermos;

    public ConsentimentoController(UsuarioInputBoundary usuarioInputBoundary, EmpresaAtual empresaAtual,
                                   @Value("${securedesk.legal.versao:0.1}") String versaoTermos) {
        this.usuarioInputBoundary = usuarioInputBoundary;
        this.empresaAtual = empresaAtual;
        this.versaoTermos = versaoTermos;
    }

    @GetMapping(ROTA)
    public String exibir(Model model) {
        if (!empresaAtual.autenticado()) {
            return "redirect:/login";
        }
        model.addAttribute("legalVersao", versaoTermos);
        return "core/consentimento";
    }

    @PostMapping(ROTA)
    public String aceitar(@RequestParam(defaultValue = "false") boolean aceito,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes) {
        if (!empresaAtual.autenticado()) {
            return "redirect:/login";
        }
        if (!aceito) {
            redirectAttributes.addFlashAttribute("erro",
                    "Para usar a plataforma é necessário aceitar os Termos de Uso e a Política de Privacidade.");
            return "redirect:" + ROTA;
        }
        usuarioInputBoundary.registrarAceiteTermos(empresaAtual.emailDaSessao(), versaoTermos, request.getRemoteAddr());
        empresaAtual.recarregar();
        return "redirect:/dashboard";
    }
}
