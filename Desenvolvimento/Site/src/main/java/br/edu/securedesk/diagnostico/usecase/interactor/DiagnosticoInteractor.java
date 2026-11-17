package br.edu.securedesk.diagnostico.usecase.interactor;

import br.edu.securedesk.diagnostico.domain.Diagnostico;
import br.edu.securedesk.diagnostico.domain.DiagnosticoResult;
import br.edu.securedesk.diagnostico.domain.FuncaoNist;
import br.edu.securedesk.diagnostico.domain.Gap;
import br.edu.securedesk.diagnostico.domain.NivelMil;
import br.edu.securedesk.diagnostico.domain.QuestaoDiagnostico;
import br.edu.securedesk.diagnostico.usecase.boundary.input.DiagnosticoInputBoundary;
import br.edu.securedesk.diagnostico.usecase.boundary.input.QuestionarioIncompletoException;
import br.edu.securedesk.diagnostico.usecase.boundary.output.CatalogoQuestoesGateway;
import br.edu.securedesk.diagnostico.usecase.boundary.output.DiagnosticoGateway;
import br.edu.securedesk.diagnostico.usecase.boundary.output.TarefaRemediacaoGateway;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel.GapModel;
import br.edu.securedesk.diagnostico.usecase.model.DiagnosticoResponseModel.ScoreFuncaoModel;
import br.edu.securedesk.diagnostico.usecase.model.QuestionarioResponseModel;
import br.edu.securedesk.diagnostico.usecase.model.QuestionarioResponseModel.OpcaoModel;
import br.edu.securedesk.diagnostico.usecase.model.QuestionarioResponseModel.QuestaoModel;
import br.edu.securedesk.diagnostico.usecase.model.QuestionarioResponseModel.SecaoModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Interactor do Diagnóstico de Maturidade: carrega o questionário das 6 funções NIST, mantém o rascunho
 * de respostas e conclui o diagnóstico calculando os scores cumulativos e, opcionalmente,
 * convertendo os Gaps em tarefas no Kanban de Governança.
 */
@Service
public class DiagnosticoInteractor implements DiagnosticoInputBoundary {

    private final DiagnosticoGateway diagnosticoGateway;
    private final CatalogoQuestoesGateway catalogoGateway;
    private final TarefaRemediacaoGateway tarefaRemediacaoGateway;
    private final CalcularScoreInteractor calcularScore;

    public DiagnosticoInteractor(DiagnosticoGateway diagnosticoGateway,
                                 CatalogoQuestoesGateway catalogoGateway,
                                 TarefaRemediacaoGateway tarefaRemediacaoGateway,
                                 CalcularScoreInteractor calcularScore) {
        this.diagnosticoGateway = diagnosticoGateway;
        this.catalogoGateway = catalogoGateway;
        this.tarefaRemediacaoGateway = tarefaRemediacaoGateway;
        this.calcularScore = calcularScore;
    }

    @Override
    @Transactional(readOnly = true)
    public QuestionarioResponseModel carregarQuestionario(Long empresaId) {
        Map<String, Integer> respostas = diagnosticoGateway.buscarRascunho(empresaId)
                .map(Diagnostico::getRespostas)
                .orElseGet(Map::of);
        return montarQuestionario(respostas);
    }

    @Override
    @Transactional
    public QuestionarioResponseModel salvarRascunho(Long empresaId, Map<String, Integer> respostas) {
        Set<String> codigosValidos = catalogoGateway.listarQuestoes().stream()
                .map(QuestaoDiagnostico::codigo)
                .collect(Collectors.toSet());
        Map<String, Integer> validas = new HashMap<>();
        if (respostas != null) {
            respostas.forEach((codigo, nivel) -> {
                if (nivel != null && codigosValidos.contains(codigo)) {
                    NivelMil.validar(nivel);
                    validas.put(codigo, nivel);
                }
            });
        }

        Diagnostico rascunho = diagnosticoGateway.buscarRascunho(empresaId)
                .orElseGet(() -> Diagnostico.novoRascunho(empresaId));
        rascunho.substituirRespostas(validas);
        return montarQuestionario(diagnosticoGateway.salvar(rascunho).getRespostas());
    }

    @Override
    @Transactional
    public DiagnosticoResponseModel finalizar(Long empresaId, boolean gerarTarefas) {
        List<QuestaoDiagnostico> catalogo = catalogoGateway.listarQuestoes();
        Diagnostico rascunho = diagnosticoGateway.buscarRascunho(empresaId)
                .orElseThrow(() -> new QuestionarioIncompletoException(catalogo.size()));

        Map<String, Integer> respostas = rascunho.getRespostas();
        int pendentes = (int) catalogo.stream().filter(q -> !respostas.containsKey(q.codigo())).count();
        if (pendentes > 0) {
            throw new QuestionarioIncompletoException(pendentes);
        }

        DiagnosticoResult resultado = calcularScore.calcular(catalogo, respostas);
        rascunho.concluir(resultado);
        Diagnostico concluido = diagnosticoGateway.salvar(rascunho);

        int tarefasGeradas = 0;
        if (gerarTarefas) {
            for (Gap gap : resultado.gaps()) {
                if (tarefaRemediacaoGateway.criarTarefaParaGap(empresaId, gap)) {
                    tarefasGeradas++;
                }
            }
        }
        return paraResponse(concluido, resultado, tarefasGeradas);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DiagnosticoResponseModel> buscarUltimoConcluido(Long empresaId) {
        return diagnosticoGateway.buscarUltimoConcluido(empresaId).map(this::paraResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DiagnosticoResponseModel> listarHistorico(Long empresaId, int limite) {
        List<DiagnosticoResponseModel> recentes = diagnosticoGateway.listarConcluidos(empresaId).stream()
                .limit(Math.max(0, limite))
                .map(this::paraResponse)
                .toList();
        return recentes.reversed();
    }

    private DiagnosticoResponseModel paraResponse(Diagnostico concluido) {
        // Os Gaps são função determinística das respostas; recalcular evita persistir dado derivado.
        DiagnosticoResult resultado = calcularScore.calcular(catalogoGateway.listarQuestoes(), concluido.getRespostas());
        return paraResponse(concluido, resultado, 0);
    }

    private static DiagnosticoResponseModel paraResponse(Diagnostico concluido, DiagnosticoResult resultado,
                                                         int tarefasGeradas) {
        List<ScoreFuncaoModel> scores = concluido.getScoresPorFuncao().stream()
                .map(s -> new ScoreFuncaoModel(s.funcao().name(), s.funcao().getNome(),
                        s.milAlcancado(), s.scorePercentual()))
                .toList();
        List<GapModel> gaps = resultado.gaps().stream()
                .map(g -> new GapModel(g.questao().codigo(), g.questao().titulo(), g.funcao().name(), g.milAtual(),
                        g.questao().impacto(), g.questao().custo(), g.prioridade(), g.questao().recomendacao()))
                .toList();
        return new DiagnosticoResponseModel(concluido.getId(), concluido.getDataConclusao(),
                concluido.getScoreGlobal(), concluido.getMilGlobal(), scores, gaps,
                concluido.getGapsCriticos(), tarefasGeradas);
    }

    private QuestionarioResponseModel montarQuestionario(Map<String, Integer> respostas) {
        List<QuestaoDiagnostico> catalogo = catalogoGateway.listarQuestoes();
        List<SecaoModel> secoes = new ArrayList<>();
        int respondidas = 0;
        for (FuncaoNist funcao : FuncaoNist.values()) {
            List<QuestaoModel> questoes = catalogo.stream()
                    .filter(q -> q.funcao() == funcao)
                    .map(q -> new QuestaoModel(q.codigo(), q.titulo(), q.enunciado(), q.explicacaoAjuda(),
                            q.referenciaNormativa(),
                            q.opcoes().stream().map(o -> new OpcaoModel(o.nivelMil(), o.texto())).toList(),
                            respostas.get(q.codigo())))
                    .toList();
            int respondidasSecao = (int) questoes.stream().filter(q -> q.nivelSelecionado() != null).count();
            respondidas += respondidasSecao;
            secoes.add(new SecaoModel(funcao.name(), funcao.getNome(), questoes, respondidasSecao));
        }
        int total = catalogo.size();
        int percentual = total == 0 ? 0 : Math.round(100f * respondidas / total);
        return new QuestionarioResponseModel(secoes, total, respondidas, percentual);
    }
}
