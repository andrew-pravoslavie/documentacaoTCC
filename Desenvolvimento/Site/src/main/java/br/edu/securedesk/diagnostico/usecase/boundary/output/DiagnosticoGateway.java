package br.edu.securedesk.diagnostico.usecase.boundary.output;

import br.edu.securedesk.diagnostico.domain.Diagnostico;

import java.util.List;
import java.util.Optional;

/**
 * Output Boundary (Gateway) de persistência dos diagnósticos de maturidade.
 */
public interface DiagnosticoGateway {

    Diagnostico salvar(Diagnostico diagnostico);

    Optional<Diagnostico> buscarRascunho(Long empresaId);

    Optional<Diagnostico> buscarUltimoConcluido(Long empresaId);

    /** Diagnósticos concluídos da empresa, do mais recente para o mais antigo. */
    List<Diagnostico> listarConcluidos(Long empresaId);
}
