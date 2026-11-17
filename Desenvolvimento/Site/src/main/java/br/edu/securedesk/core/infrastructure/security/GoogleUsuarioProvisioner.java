package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.core.domain.UsuarioInativoException;
import br.edu.securedesk.core.usecase.boundary.input.AutenticacaoOAuthInputBoundary;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Lógica comum aos fluxos OAuth2 e OpenID Connect: vincula a conta do provedor de identidade ao
 * usuário do SecureDesk (provisionando-o no primeiro acesso) e devolve as authorities do seu perfil.
 */
@Component
public class GoogleUsuarioProvisioner {

    /** Código de erro OAuth2 usado para sinalizar à tela de login que o cadastro está inativo. */
    public static final String ERRO_USUARIO_INATIVO = "usuario_inativo";
    public static final String ATRIBUTO_EMAIL = "email";

    private final AutenticacaoOAuthInputBoundary autenticacaoOAuth;

    public GoogleUsuarioProvisioner(AutenticacaoOAuthInputBoundary autenticacaoOAuth) {
        this.autenticacaoOAuth = autenticacaoOAuth;
    }

    public List<GrantedAuthority> vincular(OAuth2User contaExterna) {
        String email = contaExterna.getAttribute(ATRIBUTO_EMAIL);
        try {
            UsuarioResponseModel usuario = autenticacaoOAuth.autenticarOuProvisionar(email,
                    contaExterna.getAttribute("given_name"), contaExterna.getAttribute("family_name"));
            return PerfilAuthorities.de(usuario.perfil());
        } catch (UsuarioInativoException ex) {
            throw new OAuth2AuthenticationException(new OAuth2Error(ERRO_USUARIO_INATIVO), ex.getMessage(), ex);
        } catch (IllegalArgumentException ex) {
            throw new OAuth2AuthenticationException(new OAuth2Error("email_indisponivel"), ex.getMessage(), ex);
        }
    }
}
