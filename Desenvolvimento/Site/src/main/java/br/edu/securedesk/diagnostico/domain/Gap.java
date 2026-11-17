package br.edu.securedesk.diagnostico.domain;

/**
 * Lacuna de maturidade: questão respondida abaixo do patamar alvo (MIL 2),
 * já priorizada pela matriz Impacto × Custo.
 */
public record Gap(
        QuestaoDiagnostico questao,
        int milAtual,
        PrioridadeGap prioridade,
        double indicePrioridade
) {
    public FuncaoNist funcao() {
        return questao.funcao();
    }

    public boolean resolvido() {
        return false;
    }
}
