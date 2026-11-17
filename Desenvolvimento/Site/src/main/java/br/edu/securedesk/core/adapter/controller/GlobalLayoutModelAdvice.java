package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.ativo.domain.Ativo;
import br.edu.securedesk.ativo.usecase.boundary.input.AtivoInputBoundary;
import br.edu.securedesk.core.usecase.boundary.input.EmpresaInputBoundary;
import br.edu.securedesk.core.usecase.boundary.input.UsuarioInputBoundary;
import br.edu.securedesk.core.usecase.model.EmpresaResponseModel;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Optional;

/**
 * Popula globalmente, em todas as páginas Thymeleaf, os atributos do layout: cota real de ativos de TI,
 * perfil persistido da PME e o usuário autenticado (nome, e-mail, perfil e iniciais do avatar).
 */
@ControllerAdvice
public class GlobalLayoutModelAdvice {

    private static final Long EMPRESA_PADRAO_ID = 1L;

    private final AtivoInputBoundary ativoInputBoundary;
    private final UsuarioInputBoundary usuarioInputBoundary;
    private final EmpresaInputBoundary empresaInputBoundary;

    public GlobalLayoutModelAdvice(@Autowired(required = false) AtivoInputBoundary ativoInputBoundary,
                                   @Autowired(required = false) UsuarioInputBoundary usuarioInputBoundary,
                                   @Autowired(required = false) EmpresaInputBoundary empresaInputBoundary) {
        this.ativoInputBoundary = ativoInputBoundary;
        this.usuarioInputBoundary = usuarioInputBoundary;
        this.empresaInputBoundary = empresaInputBoundary;
    }

    @ModelAttribute
    public void popularCotaAtivosReal(Model model) {
        int totalAtivos = ativoInputBoundary != null
                ? ativoInputBoundary.consultarTotalAtivosPorEmpresa(EMPRESA_PADRAO_ID)
                : 0;
        int limiteAtivos = Ativo.LIMITE_MAXIMO_PARQUE;
        int cotaDisponivel = Math.max(0, limiteAtivos - totalAtivos);

        model.addAttribute("totalAtivos", totalAtivos);
        model.addAttribute("limiteAtivos", limiteAtivos);
        model.addAttribute("cotaDisponivel", cotaDisponivel);
        model.addAttribute("ativosTexto", totalAtivos + "/" + limiteAtivos);
        model.addAttribute("trava100Ativos",
                String.format("%d de %d ativos gerenciados (%d disponíveis na cota da PME)",
                        totalAtivos, limiteAtivos, cotaDisponivel));
    }

    @ModelAttribute
    public void popularPerfilEmpresa(Model model) {
        if (empresaInputBoundary == null) {
            return;
        }
        EmpresaResponseModel empresa = empresaInputBoundary.buscarPerfil(EMPRESA_PADRAO_ID);
        model.addAttribute("empresaNome", empresa.nome());
        model.addAttribute("empresaCnpj", empresa.cnpj());
        model.addAttribute("empresaSetor", empresa.setor());
        model.addAttribute("empresaPorte", empresa.porte());
        model.addAttribute("empresaFuncionarios", empresa.numeroFuncionarios());
        model.addAttribute("empresaEndereco", empresa.endereco());
    }

    @ModelAttribute
    public void popularUsuarioLogado(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean anonimo = authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken;
        model.addAttribute("usuarioAutenticado", !anonimo);

        if (anonimo) {
            // Sem sessão (páginas públicas e testes MockMvc sem usuário): identidade demonstrativa do protótipo.
            preencherUsuario(model, "Gabriel Andrew", "admin@innovatech.com.br", "Administrador", "GA");
            return;
        }

        String email = extrairEmail(authentication);
        Optional<UsuarioResponseModel> usuario = usuarioInputBoundary != null && email != null
                ? usuarioInputBoundary.buscarPorEmail(email)
                : Optional.empty();
        if (usuario.isPresent()) {
            UsuarioResponseModel u = usuario.get();
            preencherUsuario(model, u.nomeCompleto(), u.email(), u.perfil().getDescricao(), u.iniciais());
        } else {
            String nome = authentication.getName();
            preencherUsuario(model, nome, email, "Usuário", nome.isBlank() ? "U" : nome.substring(0, 1).toUpperCase());
        }
    }

    private static String extrairEmail(Authentication authentication) {
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        if (principal instanceof OAuth2User oauth2User && oauth2User.getAttribute("email") instanceof String email) {
            return email;
        }
        return authentication.getName();
    }

    private static void preencherUsuario(Model model, String nome, String email, String perfil, String avatar) {
        model.addAttribute("usuarioNome", nome);
        model.addAttribute("usuarioEmail", email);
        model.addAttribute("usuarioPerfil", perfil);
        model.addAttribute("usuarioAvatar", avatar);
    }
}
