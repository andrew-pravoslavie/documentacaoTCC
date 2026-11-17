package br.edu.securedesk.core.usecase.boundary.input;

import br.edu.securedesk.core.usecase.model.EmpresaRequestModel;
import br.edu.securedesk.core.usecase.model.EmpresaResponseModel;

/**
 * Input Boundary para o Perfil da Empresa (/configuracoes).
 */
public interface EmpresaInputBoundary {

    /** Perfil persistido da empresa ou, se ela ainda não gravou seus dados, o perfil demonstrativo. */
    EmpresaResponseModel buscarPerfil(Long empresaId);

    EmpresaResponseModel atualizarPerfil(Long empresaId, EmpresaRequestModel request);

    /** Cria uma nova empresa (tenant) com o nome informado e devolve o perfil com o id gerado. */
    EmpresaResponseModel criar(String nome);
}
