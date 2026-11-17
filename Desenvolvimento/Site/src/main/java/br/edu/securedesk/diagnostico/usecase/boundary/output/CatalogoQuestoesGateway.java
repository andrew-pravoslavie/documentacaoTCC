package br.edu.securedesk.diagnostico.usecase.boundary.output;

import br.edu.securedesk.diagnostico.domain.QuestaoDiagnostico;

import java.util.List;

/**
 * Output Boundary do catálogo de questões do instrumento de diagnóstico (NIST CSF 2.0 × C2M2).
 */
public interface CatalogoQuestoesGateway {

    List<QuestaoDiagnostico> listarQuestoes();
}
