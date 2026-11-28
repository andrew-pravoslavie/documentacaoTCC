package br.edu.securedesk.compliance.usecase.boundary.input;

import br.edu.securedesk.compliance.usecase.model.PoliticaRequestModel;
import br.edu.securedesk.compliance.usecase.model.PoliticaResponseModel;

import java.util.List;

/**
 * Input Boundary para Compliance e Gestão de Políticas de Segurança (CRUD 4).
 */
public interface PoliticaInputBoundary {

    PoliticaResponseModel adotarOuCriar(PoliticaRequestModel request);

    PoliticaResponseModel adotarTemplatePadrao(String codigoTemplate, Long empresaId, String revisorNome);

    default PoliticaResponseModel adotarTemplatePadrao(String codigoTemplate, Long empresaId) {
        return adotarTemplatePadrao(codigoTemplate, empresaId, null);
    }

    List<PoliticaResponseModel> listarPorEmpresa(Long empresaId);

    PoliticaResponseModel buscarPorId(Long id, Long empresaId);

    PoliticaResponseModel revisarEAtualizar(Long id, Long empresaId, PoliticaRequestModel request);

    void revogarOuExcluir(Long id, Long empresaId);
}
