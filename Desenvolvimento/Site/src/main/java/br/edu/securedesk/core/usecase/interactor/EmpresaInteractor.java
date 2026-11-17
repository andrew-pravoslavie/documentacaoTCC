package br.edu.securedesk.core.usecase.interactor;

import br.edu.securedesk.core.domain.Empresa;
import br.edu.securedesk.core.usecase.boundary.input.EmpresaInputBoundary;
import br.edu.securedesk.core.usecase.boundary.output.EmpresaGateway;
import br.edu.securedesk.core.usecase.model.EmpresaRequestModel;
import br.edu.securedesk.core.usecase.model.EmpresaResponseModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Interactor do Perfil da Empresa: consulta e persiste os dados cadastrais da PME.
 */
@Service
public class EmpresaInteractor implements EmpresaInputBoundary {

    private final EmpresaGateway empresaGateway;

    public EmpresaInteractor(EmpresaGateway empresaGateway) {
        this.empresaGateway = empresaGateway;
    }

    @Override
    @Transactional(readOnly = true)
    public EmpresaResponseModel buscarPerfil(Long empresaId) {
        Empresa empresa = empresaGateway.buscarPorId(empresaId).orElseGet(() -> Empresa.padrao(empresaId));
        return EmpresaResponseModel.fromDomain(empresa);
    }

    @Override
    @Transactional
    public EmpresaResponseModel atualizarPerfil(Long empresaId, EmpresaRequestModel request) {
        Empresa empresa = empresaGateway.buscarPorId(empresaId).orElseGet(() -> Empresa.padrao(empresaId));
        empresa.atualizarPerfil(request.nomeEmpresa(), request.cnpj(), request.setor(), request.porte(),
                request.numeroFuncionarios(), request.endereco());
        return EmpresaResponseModel.fromDomain(empresaGateway.salvar(empresa));
    }

    @Override
    @Transactional
    public EmpresaResponseModel criar(String nome) {
        // O id 1 é reservado à empresa de demonstração, mesmo que ela ainda não tenha sido gravada.
        long novoId = Math.max(empresaGateway.maiorId(), Empresa.ID_DEMONSTRACAO) + 1;
        Empresa nova = new Empresa(novoId, nome, null, null, null, null, null);
        return EmpresaResponseModel.fromDomain(empresaGateway.salvar(nova));
    }
}
