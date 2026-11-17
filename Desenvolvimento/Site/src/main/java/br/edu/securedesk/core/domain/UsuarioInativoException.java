package br.edu.securedesk.core.domain;

/**
 * Lançada quando um usuário com cadastro inativo tenta se autenticar.
 */
public class UsuarioInativoException extends RuntimeException {

    public UsuarioInativoException(String email) {
        super("O usuário " + email + " está inativo. Procure o administrador da empresa.");
    }
}
