package br.edu.securedesk.diagnostico.domain;

/**
 * Prioridade de tratamento de um Gap, derivada da tabela de decisão Impacto × Custo
 * (docs/ESPECIFICACAO_SCORE_C2M2.md, seção 2.6). A ordem de declaração vai da menor para a maior.
 */
public enum PrioridadeGap {
    BAIXA("Baixa"),
    MEDIA("Média"),
    ALTA("Alta"),
    CRITICA("Crítica");

    private final String descricao;

    PrioridadeGap(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    /**
     * Tabela de decisão direta para respostas abaixo do alvo (MIL 0 ou MIL 1).
     * Alto impacto com baixo custo é o "Quick Win" e recebe prioridade máxima.
     */
    public static PrioridadeGap calcular(NivelImpacto impacto, CustoMitigacao custo, int milAtual) {
        return switch (impacto) {
            case ALTO -> switch (custo) {
                case BAIXO -> CRITICA;
                case MEDIO -> ALTA;
                case ALTO -> milAtual == 0 ? ALTA : MEDIA;
            };
            case MEDIO -> switch (custo) {
                case BAIXO -> ALTA;
                case MEDIO -> MEDIA;
                case ALTO -> BAIXA;
            };
            case BAIXO -> custo == CustoMitigacao.BAIXO ? MEDIA : BAIXA;
        };
    }
}
