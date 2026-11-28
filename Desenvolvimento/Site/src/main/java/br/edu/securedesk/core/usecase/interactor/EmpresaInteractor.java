package br.edu.securedesk.core.usecase.interactor;

import br.edu.securedesk.core.domain.Empresa;
import br.edu.securedesk.core.usecase.boundary.input.EmpresaInputBoundary;
import br.edu.securedesk.core.usecase.boundary.output.EmpresaGateway;
import br.edu.securedesk.core.usecase.model.EmpresaRequestModel;
import br.edu.securedesk.core.usecase.model.EmpresaResponseModel;
import jakarta.persistence.EntityExistsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Interactor do Perfil da Empresa: consulta e persiste os dados cadastrais da PME.
 */
@Service
public class EmpresaInteractor implements EmpresaInputBoundary {

    private static final Object LOCK_CRIACAO = new Object();
    private static final int MAX_TENTATIVAS_CRIACAO = 3;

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
        synchronized (LOCK_CRIACAO) {
            RuntimeException ultimaFalha = null;
            for (int tentativa = 1; tentativa <= MAX_TENTATIVAS_CRIACAO; tentativa++) {
                // O id 1 é reservado à empresa de demonstração, mesmo que ela ainda não tenha sido gravada.
                long novoId = Math.max(empresaGateway.maiorId(), Empresa.ID_DEMONSTRACAO) + 1;
                Empresa nova = new Empresa(novoId, nome, null, null, null, null, null);
                try {
                    return EmpresaResponseModel.fromDomain(empresaGateway.inserir(nova));
                } catch (DataIntegrityViolationException | EntityExistsException ex) {
                    ultimaFalha = ex;
                }
            }
            throw new IllegalStateException("Não foi possível alocar um identificador exclusivo para a nova empresa.", ultimaFalha);
        }
    }
}
