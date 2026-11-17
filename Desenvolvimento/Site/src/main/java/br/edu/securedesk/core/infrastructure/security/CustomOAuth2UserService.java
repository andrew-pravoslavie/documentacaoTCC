package br.edu.securedesk.core.infrastructure.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

/**
 * Login OAuth2 puro (sem OpenID Connect): busca o perfil no provedor e o vincula ao usuário
 * de tb_usuario_clean, provisionando-o no primeiro acesso.
 */
@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate;
    private final GoogleUsuarioProvisioner provisioner;

    @Autowired
    public CustomOAuth2UserService(GoogleUsuarioProvisioner provisioner) {
        this(new DefaultOAuth2UserService(), provisioner);
    }

    CustomOAuth2UserService(OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate,
                            GoogleUsuarioProvisioner provisioner) {
        this.delegate = delegate;
        this.provisioner = provisioner;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User contaExterna = delegate.loadUser(userRequest);
        return new DefaultOAuth2User(provisioner.vincular(contaExterna), contaExterna.getAttributes(),
                GoogleUsuarioProvisioner.ATRIBUTO_EMAIL);
    }
}
