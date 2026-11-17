package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.usecase.boundary.input.RegistroInputBoundary;
import br.edu.securedesk.core.usecase.model.RegistroRequestModel;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller da camada de Interface Adapters para a tela de login e o auto-cadastro.
 * O POST /login (e-mail/senha), o fluxo /oauth2/authorization/google e o /logout são
 * processados pelos filtros do Spring Security, não por este controller.
 */
@Controller
public class AuthController {

    /** Valor placeholder de client-id usado quando GOOGLE_CLIENT_ID não foi definido no ambiente. */
    private static final String CLIENT_ID_PLACEHOLDER = "google-client-id-dev";

    private final RegistroInputBoundary registroInputBoundary;
    private final boolean googleConfigurado;
    private final boolean permitirEmpresaDemo;
    private final String versaoTermos;

    public AuthController(RegistroInputBoundary registroInputBoundary,
                          @Value("${spring.security.oauth2.client.registration.google.client-id:}") String googleClientId,
                          @Value("${securedesk.registro.permitir-empresa-demo:true}") boolean permitirEmpresaDemo,
                          @Value("${securedesk.legal.versao:0.1}") String versaoTermos) {
        this.registroInputBoundary = registroInputBoundary;
        this.permitirEmpresaDemo = permitirEmpresaDemo;
        this.versaoTermos = versaoTermos;
        this.googleConfigurado = googleClientId != null && !googleClientId.isBlank()
                && !CLIENT_ID_PLACEHOLDER.equals(googleClientId);
    }

    @GetMapping("/login")
    public String login(Model model) {
        if (!model.containsAttribute("registroForm")) {
            model.addAttribute("registroForm",
                    new RegistroRequestModel("", "", "", "", null, null, PerfilUsuario.ADMINISTRADOR, false));
        }
        model.addAttribute("perfisUsuario", PerfilUsuario.values());
        model.addAttribute("permitirEmpresaDemo", permitirEmpresaDemo);
        // Sem credenciais reais do Google Cloud o botão leva a um aviso amigável em vez de um erro do Google.
        model.addAttribute("googleLoginUrl",
                googleConfigurado ? "/oauth2/authorization/google" : "/login?google=indisponivel");
        return "core/login";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("registroForm") RegistroRequestModel registroForm,
                            BindingResult bindingResult,
                            HttpServletRequest request,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return voltarComErro(redirectAttributes, registroForm,
                    bindingResult.getAllErrors().getFirst().getDefaultMessage());
        }
        try {
            // O IP de origem compõe a prova do aceite dos termos (LGPD art. 8º, § 2º).
            registroInputBoundary.registrar(registroForm, versaoTermos, request.getRemoteAddr());
        } catch (IllegalArgumentException ex) {
            return voltarComErro(redirectAttributes, registroForm, ex.getMessage());
        }
        redirectAttributes.addFlashAttribute("sucesso",
                "Conta criada com sucesso! Entre com o e-mail " + registroForm.email().trim().toLowerCase() + ".");
        return "redirect:/login?registrado=true";
    }

    private static String voltarComErro(RedirectAttributes redirectAttributes, RegistroRequestModel form, String erro) {
        redirectAttributes.addFlashAttribute("erro", erro);
        redirectAttributes.addFlashAttribute("registroForm", form.semSenhas());
        return "redirect:/login?registro=erro";
    }
}
