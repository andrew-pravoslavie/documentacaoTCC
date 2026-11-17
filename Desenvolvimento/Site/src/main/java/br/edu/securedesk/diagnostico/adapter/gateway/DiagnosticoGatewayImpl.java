package br.edu.securedesk.diagnostico.adapter.gateway;

import br.edu.securedesk.diagnostico.domain.Diagnostico;
import br.edu.securedesk.diagnostico.domain.FuncaoNist;
import br.edu.securedesk.diagnostico.domain.ScoreFuncaoResult;
import br.edu.securedesk.diagnostico.domain.StatusDiagnostico;
import br.edu.securedesk.diagnostico.infrastructure.persistence.DiagnosticoDataMapper;
import br.edu.securedesk.diagnostico.infrastructure.persistence.JpaDiagnosticoRepository;
import br.edu.securedesk.diagnostico.infrastructure.persistence.ScoreFuncaoEmbeddable;
import br.edu.securedesk.diagnostico.usecase.boundary.output.DiagnosticoGateway;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementação do Gateway de persistência do diagnóstico (Clean Architecture):
 * converte entre o agregado de domínio puro e o modelo relacional JPA.
 */
@Component
public class DiagnosticoGatewayImpl implements DiagnosticoGateway {

    private final JpaDiagnosticoRepository repository;

    public DiagnosticoGatewayImpl(JpaDiagnosticoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Diagnostico salvar(Diagnostico diagnostico) {
        return toDomain(repository.save(toDataMapper(diagnostico)));
    }

    @Override
    public Optional<Diagnostico> buscarRascunho(Long empresaId) {
        return repository.findFirstByEmpresaIdAndStatusOrderByIdDesc(empresaId, StatusDiagnostico.RASCUNHO)
                .map(DiagnosticoGatewayImpl::toDomain);
    }

    @Override
    public Optional<Diagnostico> buscarUltimoConcluido(Long empresaId) {
        return repository.findFirstByEmpresaIdAndStatusOrderByIdDesc(empresaId, StatusDiagnostico.CONCLUIDO)
                .map(DiagnosticoGatewayImpl::toDomain);
    }

    @Override
    public List<Diagnostico> listarConcluidos(Long empresaId) {
        return repository.findByEmpresaIdAndStatusOrderByIdDesc(empresaId, StatusDiagnostico.CONCLUIDO).stream()
                .map(DiagnosticoGatewayImpl::toDomain)
                .toList();
    }

    public static Diagnostico toDomain(DiagnosticoDataMapper mapper) {
        List<ScoreFuncaoResult> scores = Arrays.stream(FuncaoNist.values())
                .filter(f -> mapper.getScores().containsKey(f.name()))
                .map(f -> {
                    ScoreFuncaoEmbeddable s = mapper.getScores().get(f.name());
                    return new ScoreFuncaoResult(f, s.getMilAlcancado(), s.getScorePercentual(), s.getTotalQuestoes());
                })
                .toList();
        return new Diagnostico(mapper.getId(), mapper.getEmpresaId(), mapper.getStatus(),
                mapper.getRespostas(), scores, mapper.getScoreGlobal(), mapper.getMilGlobal(),
                mapper.getTotalGaps(), mapper.getGapsCriticos(), mapper.getDataInicio(), mapper.getDataConclusao());
    }

    public static DiagnosticoDataMapper toDataMapper(Diagnostico domain) {
        Map<String, ScoreFuncaoEmbeddable> scores = new HashMap<>();
        domain.getScoresPorFuncao().forEach(s -> scores.put(s.funcao().name(),
                new ScoreFuncaoEmbeddable(s.milAlcancado(), s.scorePercentual(), s.totalQuestoes())));
        return DiagnosticoDataMapper.builder()
                .id(domain.getId())
                .empresaId(domain.getEmpresaId())
                .status(domain.getStatus())
                .respostas(new HashMap<>(domain.getRespostas()))
                .scores(scores)
                .scoreGlobal(domain.getScoreGlobal())
                .milGlobal(domain.getMilGlobal())
                .totalGaps(domain.getTotalGaps())
                .gapsCriticos(domain.getGapsCriticos())
                .dataInicio(domain.getDataInicio())
                .dataConclusao(domain.getDataConclusao())
                .build();
    }
}
