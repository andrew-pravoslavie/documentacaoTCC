package br.edu.securedesk.ativo.usecase.boundary.input;

import br.edu.securedesk.ativo.usecase.model.AtivoRequestModel;
import br.edu.securedesk.ativo.usecase.model.AtivoResponseModel;

import java.util.List;

/**
 * Input Boundary (Contrato de Entrada) dos casos de uso de Gestão de Ativos de TI.
 */
public interface AtivoInputBoundary {

    AtivoResponseModel cadastrar(AtivoRequestModel request);

    List<AtivoResponseModel> listarPorEmpresa(Long empresaId);

    AtivoResponseModel buscarPorId(Long id, Long empresaId);

    AtivoResponseModel atualizar(Long id, Long empresaId, AtivoRequestModel request);

    void inativar(Long id, Long empresaId);

    void excluir(Long id, Long empresaId);

    int consultarTotalAtivosPorEmpresa(Long empresaId);
}
