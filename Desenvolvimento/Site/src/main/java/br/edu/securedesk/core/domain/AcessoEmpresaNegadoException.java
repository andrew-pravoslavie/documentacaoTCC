package br.edu.securedesk.core.domain;

/**
 * Exceção lançada quando um usuário tenta acessar ou alterar um recurso que pertence a outra empresa (RN04).
 * Traduzida na camada web para HTTP 404 para não revelar a existência do identificador.
 */
public class AcessoEmpresaNegadoException extends RuntimeException {

    public AcessoEmpresaNegadoException() {
        super("Recurso não encontrado.");
    }
}
