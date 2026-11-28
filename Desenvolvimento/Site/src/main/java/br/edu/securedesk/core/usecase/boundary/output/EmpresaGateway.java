package br.edu.securedesk.core.usecase.boundary.output;

import br.edu.securedesk.core.domain.Empresa;

import java.util.Optional;

/**
 * Output Boundary (Gateway) de persistência do perfil da PME.
 */
public interface EmpresaGateway {

    Empresa salvar(Empresa empresa);

    /** Insere uma nova empresa sem risco de sobrescrever um registro já existente. */
    Empresa inserir(Empresa empresa);

    Optional<Empresa> buscarPorId(Long id);

    /** Maior identificador de empresa já gravado (0 se não houver nenhuma). */
    long maiorId();
}
