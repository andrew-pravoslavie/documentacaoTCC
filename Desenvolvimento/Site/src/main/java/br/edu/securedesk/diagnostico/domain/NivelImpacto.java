package br.edu.securedesk.diagnostico.domain;

/**
 * Impacto no negócio de um controle ausente (eixo vertical da Matriz de Priorização).
 */
public enum NivelImpacto {
    BAIXO(1, "Baixo"),
    MEDIO(2, "Médio"),
    ALTO(3, "Alto");

    private final int peso;
    private final String descricao;

    NivelImpacto(int peso, String descricao) {
        this.peso = peso;
        this.descricao = descricao;
    }

    public int getPeso() {
        return peso;
    }

    public String getDescricao() {
        return descricao;
    }
}
