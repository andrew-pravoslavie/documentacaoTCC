package br.edu.securedesk.diagnostico.domain;

/**
 * Custo/complexidade de mitigação de um Gap (eixo horizontal da Matriz de Priorização).
 */
public enum CustoMitigacao {
    BAIXO(1, "Baixo"),
    MEDIO(2, "Médio"),
    ALTO(3, "Alto");

    private final int peso;
    private final String descricao;

    CustoMitigacao(int peso, String descricao) {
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
