package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.core.domain.Usuario;
import br.edu.securedesk.core.usecase.boundary.output.UsuarioGateway;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * Resolve o usuário e a empresa (tenant) da sessão atual — base do isolamento multiempresa (RN04).
 * Todos os controllers consultam a empresa por aqui em vez de usar um identificador fixo.
 *
 * <p>Sem sessão (páginas públicas e testes de navegação com a autenticação desligada) vale a
 * empresa de demonstração.</p>
 */
@Component
public class EmpresaAtual {

    /** Empresa de demonstração: abriga os usuários semeados e o que é exibido sem sessão. */
    public static final Long EMPRESA_DEMONSTRACAO_ID = 1L;

    private static final String ATRIBUTO_CACHE = EmpresaAtual.class.getName() + ".usuario";

    private final UsuarioGateway usuarioGateway;

    public EmpresaAtual(UsuarioGateway usuarioGateway) {
        this.usuarioGateway = usuarioGateway;
    }

    /** Identificador da empresa do usuário autenticado. */
    public Long id() {
        if (!autenticado()) {
            return EMPRESA_DEMONSTRACAO_ID;
        }
        return usuario()
                .map(Usuario::getEmpresaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "A sessão não corresponde a um usuário cadastrado."));
    }

    /** Usuário autenticado, lido do banco uma única vez por requisição. */
    @SuppressWarnings("unchecked")
    public Optional<Usuario> usuario() {
        if (!autenticado()) {
            return Optional.empty();
        }
        RequestAttributes requisicao = RequestContextHolder.getRequestAttributes();
        if (requisicao != null
                && requisicao.getAttribute(ATRIBUTO_CACHE, RequestAttributes.SCOPE_REQUEST) instanceof Optional<?> cache) {
            return (Optional<Usuario>) cache;
        }
        Optional<Usuario> usuario = usuarioGateway.buscarPorEmail(emailDaSessao());
        if (requisicao != null) {
            requisicao.setAttribute(ATRIBUTO_CACHE, usuario, RequestAttributes.SCOPE_REQUEST);
        }
        return usuario;
    }

    /** Descarta o cache da requisição depois de alterar o próprio usuário (ex.: aceite dos termos). */
    public void recarregar() {
        RequestAttributes requisicao = RequestContextHolder.getRequestAttributes();
        if (requisicao != null) {
            requisicao.removeAttribute(ATRIBUTO_CACHE, RequestAttributes.SCOPE_REQUEST);
        }
    }

    public boolean autenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    public String emailDaSessao() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        if (principal instanceof OAuth2User oauth2User && oauth2User.getAttribute("email") instanceof String email) {
            return email;
        }
        return authentication.getName();
    }

    /**
     * Garante que um recurso pertence à empresa da sessão. Recursos de outra empresa são tratados
     * como inexistentes (404), para não revelar que o identificador existe.
     */
    public void exigir(Long empresaIdDoRecurso) {
        if (empresaIdDoRecurso == null || !empresaIdDoRecurso.equals(id())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Recurso não encontrado.");
        }
    }
}
