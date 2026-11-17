package br.edu.securedesk.diagnostico.domain;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Agregado de domínio (POJO puro) de um diagnóstico de maturidade de uma empresa:
 * respostas por código de questão e, depois de concluído, o retrato dos scores calculados.
 */
public class Diagnostico {

    private Long id;
    private final Long empresaId;
    private StatusDiagnostico status;
    private final Map<String, Integer> respostas;
    private List<ScoreFuncaoResult> scoresPorFuncao;
    private double scoreGlobal;
    private double milGlobal;
    private int totalGaps;
    private int gapsCriticos;
    private final LocalDateTime dataInicio;
    private LocalDateTime dataConclusao;

    public Diagnostico(Long id, Long empresaId, StatusDiagnostico status, Map<String, Integer> respostas,
                       List<ScoreFuncaoResult> scoresPorFuncao, double scoreGlobal, double milGlobal,
                       int totalGaps, int gapsCriticos, LocalDateTime dataInicio, LocalDateTime dataConclusao) {
        if (empresaId == null || empresaId <= 0) {
            throw new IllegalArgumentException("O identificador da empresa é obrigatório para o diagnóstico (RN04).");
        }
        this.id = id;
        this.empresaId = empresaId;
        this.status = status != null ? status : StatusDiagnostico.RASCUNHO;
        this.respostas = new LinkedHashMap<>();
        if (respostas != null) {
            // Reconstituição do agregado: valida a escala, mas não aplica a trava de edição de concluídos.
            respostas.forEach((codigo, nivel) -> {
                NivelMil.validar(nivel);
                this.respostas.put(codigo, nivel);
            });
        }
        this.scoresPorFuncao = scoresPorFuncao != null ? List.copyOf(scoresPorFuncao) : List.of();
        this.scoreGlobal = scoreGlobal;
        this.milGlobal = milGlobal;
        this.totalGaps = totalGaps;
        this.gapsCriticos = gapsCriticos;
        this.dataInicio = dataInicio != null ? dataInicio : LocalDateTime.now();
        this.dataConclusao = dataConclusao;
    }

    public static Diagnostico novoRascunho(Long empresaId) {
        return new Diagnostico(null, empresaId, StatusDiagnostico.RASCUNHO, null, null, 0, 0, 0, 0, null, null);
    }

    public void responder(String codigoQuestao, int nivel) {
        exigirRascunho();
        NivelMil.validar(nivel);
        respostas.put(codigoQuestao, nivel);
    }

    /** Substitui as respostas do rascunho pelas informadas (o formulário sempre envia o estado completo). */
    public void substituirRespostas(Map<String, Integer> novas) {
        exigirRascunho();
        respostas.clear();
        if (novas != null) {
            novas.forEach(this::responder);
        }
    }

    public void concluir(DiagnosticoResult resultado) {
        exigirRascunho();
        this.scoresPorFuncao = resultado.scoresPorFuncao();
        this.scoreGlobal = resultado.scoreGlobal();
        this.milGlobal = resultado.milGlobal();
        this.totalGaps = resultado.gaps().size();
        this.gapsCriticos = (int) resultado.totalGapsCriticos();
        this.status = StatusDiagnostico.CONCLUIDO;
        this.dataConclusao = LocalDateTime.now();
    }

    private void exigirRascunho() {
        if (status == StatusDiagnostico.CONCLUIDO) {
            throw new IllegalStateException("Um diagnóstico concluído não pode ser alterado; inicie uma reavaliação.");
        }
    }

    public boolean isConcluido() {
        return status == StatusDiagnostico.CONCLUIDO;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEmpresaId() { return empresaId; }
    public StatusDiagnostico getStatus() { return status; }
    public Map<String, Integer> getRespostas() { return Map.copyOf(respostas); }
    public List<ScoreFuncaoResult> getScoresPorFuncao() { return scoresPorFuncao; }
    public double getScoreGlobal() { return scoreGlobal; }
    public double getMilGlobal() { return milGlobal; }
    public int getTotalGaps() { return totalGaps; }
    public int getGapsCriticos() { return gapsCriticos; }
    public LocalDateTime getDataInicio() { return dataInicio; }
    public LocalDateTime getDataConclusao() { return dataConclusao; }
}
