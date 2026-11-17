package br.edu.securedesk.diagnostico.domain;

import java.util.List;

/**
 * Questão do instrumento de diagnóstico: mapeia uma prática de uma função do NIST CSF 2.0
 * e carrega os metadados usados na geração de Gap (impacto, custo e recomendação).
 */
public record QuestaoDiagnostico(
        String codigo,
        FuncaoNist funcao,
        String titulo,
        String enunciado,
        String explicacaoAjuda,
        String referenciaNormativa,
        NivelImpacto impacto,
        CustoMitigacao custo,
        String recomendacao,
        List<OpcaoResposta> opcoes
) {
    public QuestaoDiagnostico {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("O código da questão é obrigatório.");
        }
        if (funcao == null) {
            throw new IllegalArgumentException("A função NIST da questão é obrigatória.");
        }
        if (impacto == null) {
            impacto = NivelImpacto.ALTO;
        }
        if (custo == null) {
            custo = CustoMitigacao.MEDIO;
        }
        opcoes = opcoes == null ? List.of() : List.copyOf(opcoes);
    }

    /** Fábrica enxuta para cenários de cálculo em que só importam função, impacto e custo. */
    public static QuestaoDiagnostico simples(String codigo, FuncaoNist funcao,
                                             NivelImpacto impacto, CustoMitigacao custo) {
        return new QuestaoDiagnostico(codigo, funcao, codigo, codigo, null, null, impacto, custo, null, List.of());
    }
}
