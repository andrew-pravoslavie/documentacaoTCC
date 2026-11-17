package br.edu.securedesk.core.usecase.boundary.input;

import br.edu.securedesk.core.usecase.model.RegistroRequestModel;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;

/**
 * Input Boundary do auto-cadastro (aba "Criar Conta" da tela de login).
 */
public interface RegistroInputBoundary {

    /**
     * Cria a conta e registra o aceite dos documentos legais.
     * Com nome de empresa, cria uma nova empresa e o usuário entra como Administrador dela;
     * sem nome de empresa, entra na empresa de demonstração com o perfil escolhido — se isso estiver habilitado.
     *
     * @throws IllegalArgumentException se o e-mail já existir ou se faltar o nome da empresa quando exigido
     */
    UsuarioResponseModel registrar(RegistroRequestModel registro, String versaoTermos, String ipOrigem);
}
