package br.edu.securedesk.diagnostico.infrastructure.persistence;

import br.edu.securedesk.diagnostico.domain.StatusDiagnostico;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Entidade de persistência JPA (Data Mapper) do diagnóstico de maturidade no padrão Clean Architecture.
 * As respostas e os scores por função ficam em tabelas-filhas indexadas pelo código da questão / sigla da função.
 */
@Entity
@Table(name = "tb_diagnostico_clean")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiagnosticoDataMapper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "empresa_id", nullable = false)
    private Long empresaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusDiagnostico status;

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tb_diagnostico_resposta_clean", joinColumns = @JoinColumn(name = "diagnostico_id"))
    @MapKeyColumn(name = "codigo_questao", length = 10)
    @Column(name = "nivel_mil", nullable = false)
    private Map<String, Integer> respostas = new HashMap<>();

    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "tb_diagnostico_score_clean", joinColumns = @JoinColumn(name = "diagnostico_id"))
    @MapKeyColumn(name = "funcao_sigla", length = 2)
    private Map<String, ScoreFuncaoEmbeddable> scores = new HashMap<>();

    @Column(name = "score_global", nullable = false)
    private Double scoreGlobal;

    @Column(name = "mil_global", nullable = false)
    private Double milGlobal;

    @Column(name = "total_gaps", nullable = false)
    private Integer totalGaps;

    @Column(name = "gaps_criticos", nullable = false)
    private Integer gapsCriticos;

    @Column(name = "data_inicio", nullable = false, updatable = false)
    private LocalDateTime dataInicio;

    @Column(name = "data_conclusao")
    private LocalDateTime dataConclusao;
}
