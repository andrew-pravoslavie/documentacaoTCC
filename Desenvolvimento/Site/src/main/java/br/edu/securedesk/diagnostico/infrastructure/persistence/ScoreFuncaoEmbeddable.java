package br.edu.securedesk.diagnostico.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Score persistido de uma função NIST dentro de um diagnóstico concluído.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ScoreFuncaoEmbeddable {

    @Column(name = "mil_alcancado", nullable = false)
    private Integer milAlcancado;

    @Column(name = "score_percentual", nullable = false)
    private Double scorePercentual;

    @Column(name = "total_questoes", nullable = false)
    private Integer totalQuestoes;
}
