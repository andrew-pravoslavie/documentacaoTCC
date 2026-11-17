package br.edu.securedesk.core.usecase.boundary.output;

import br.edu.securedesk.core.domain.Empresa;

import java.util.Optional;

/**
 * Output Boundary (Gateway) de persistência do perfil da PME.
 */
public interface EmpresaGateway {

    Empresa salvar(Empresa empresa);

    Optional<Empresa> buscarPorId(Long id);
}
