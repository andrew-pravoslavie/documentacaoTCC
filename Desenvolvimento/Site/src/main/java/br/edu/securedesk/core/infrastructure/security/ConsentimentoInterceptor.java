package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.core.domain.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

/**
 * Guarda de sessão aplicada às telas internas:
 * <ul>
 *   <li>sessão de usuário que foi removido, inativado ou teve o perfil alterado depois do login é encerrada na hora;</li>
 *   <li>usuário que ainda não aceitou a versão vigente dos documentos legais é levado à tela de
 *       consentimento antes de qualquer outra página (RN05).</li>
 * </ul>
 */
@Component
public class ConsentimentoInterceptor implements HandlerInterceptor {

    private static final String ROTA_CONSENTIMENTO = "/consentimento-lgpd";

    private final EmpresaAtual empresaAtual;
    private final String versaoTermos;

    public ConsentimentoInterceptor(EmpresaAtual empresaAtual,
                                    @Value("${securedesk.legal.versao:0.1}") String versaoTermos) {
        this.empresaAtual = empresaAtual;
        this.versaoTermos = versaoTermos;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!empresaAtual.autenticado()) {
            return true;
        }
        Optional<Usuario> usuario = empresaAtual.usuario();
        if (usuario.isEmpty() || !usuario.get().isAtivo()) {
            encerrarSessao(request);
            response.sendRedirect(request.getContextPath() + "/login?error=inativo");
            return false;
        }
        String roleEsperada = "ROLE_" + usuario.get().getPerfil().name();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean perfilCompativel = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> roleEsperada.equals(authority.getAuthority()));
        if (!perfilCompativel) {
            encerrarSessao(request);
            response.sendRedirect(request.getContextPath() + "/login?error=permissao");
            return false;
        }
        if (!usuario.get().aceitouTermos(versaoTermos)) {
            response.sendRedirect(request.getContextPath() + ROTA_CONSENTIMENTO);
            return false;
        }
        return true;
    }

    private void encerrarSessao(HttpServletRequest request) {
        HttpSession sessao = request.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
        SecurityContextHolder.clearContext();
    }
}
