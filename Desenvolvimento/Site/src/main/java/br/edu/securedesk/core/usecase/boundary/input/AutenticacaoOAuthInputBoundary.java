package br.edu.securedesk.core.usecase.boundary.input;

import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;

/**
 * Input Boundary do login federado (Google OAuth2 / OpenID Connect).
 */
public interface AutenticacaoOAuthInputBoundary {

    /**
     * Localiza o usuário pelo e-mail do provedor de identidade ou o provisiona na empresa padrão.
     *
     * @throws br.edu.securedesk.core.domain.UsuarioInativoException se o cadastro existir e estiver inativo
     */
    UsuarioResponseModel autenticarOuProvisionar(String email, String nome, String sobrenome);
}
