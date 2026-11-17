package br.edu.securedesk.core.infrastructure.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

/**
 * Login com Google via OpenID Connect (scope "openid" — é o fluxo que o Google usa de fato):
 * vincula a identidade do ID Token ao usuário de tb_usuario_clean, provisionando-o no primeiro acesso.
 */
@Service
public class CustomOidcUserService implements OAuth2UserService<OidcUserRequest, OidcUser> {

    private final OAuth2UserService<OidcUserRequest, OidcUser> delegate;
    private final GoogleUsuarioProvisioner provisioner;

    @Autowired
    public CustomOidcUserService(GoogleUsuarioProvisioner provisioner) {
        this(new OidcUserService(), provisioner);
    }

    CustomOidcUserService(OAuth2UserService<OidcUserRequest, OidcUser> delegate,
                          GoogleUsuarioProvisioner provisioner) {
        this.delegate = delegate;
        this.provisioner = provisioner;
    }

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser contaExterna = delegate.loadUser(userRequest);
        return new DefaultOidcUser(provisioner.vincular(contaExterna), contaExterna.getIdToken(),
                contaExterna.getUserInfo(), GoogleUsuarioProvisioner.ATRIBUTO_EMAIL);
    }
}
