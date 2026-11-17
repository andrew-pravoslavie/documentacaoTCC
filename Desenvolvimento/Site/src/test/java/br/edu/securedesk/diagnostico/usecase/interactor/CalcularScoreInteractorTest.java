package br.edu.securedesk.diagnostico.usecase.interactor;

import br.edu.securedesk.diagnostico.domain.CustoMitigacao;
import br.edu.securedesk.diagnostico.domain.DiagnosticoResult;
import br.edu.securedesk.diagnostico.domain.FuncaoNist;
import br.edu.securedesk.diagnostico.domain.Gap;
import br.edu.securedesk.diagnostico.domain.NivelImpacto;
import br.edu.securedesk.diagnostico.domain.PrioridadeGap;
import br.edu.securedesk.diagnostico.domain.QuestaoDiagnostico;
import br.edu.securedesk.diagnostico.domain.RespostaQuestao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Casos de teste determinísticos do motor de score (UT-SCORE-01 a UT-SCORE-08),
 * espelhando a matriz da seção 4 de docs/ESPECIFICACAO_SCORE_C2M2.md.
 */
class CalcularScoreInteractorTest {

    private static final double DELTA = 0.01;

    private final CalcularScoreInteractor interactor = new CalcularScoreInteractor();

    /** Respostas de uma função com os níveis informados (impacto ALTO e custo BAIXO por padrão). */
    private static List<RespostaQuestao> funcao(FuncaoNist funcao, int... niveis) {
        List<RespostaQuestao> respostas = new ArrayList<>();
        for (int i = 0; i < niveis.length; i++) {
            QuestaoDiagnostico questao = QuestaoDiagnostico.simples(
                    String.format("%s-%02d", funcao.name(), i + 1), funcao, NivelImpacto.ALTO, CustoMitigacao.BAIXO);
            respostas.add(new RespostaQuestao(questao, niveis[i]));
        }
        return respostas;
    }

    /** As 6 funções com 5 questões cada, todas respondidas no mesmo nível. */
    private static List<RespostaQuestao> todasAsFuncoesEm(int nivel) {
        List<RespostaQuestao> respostas = new ArrayList<>();
        for (FuncaoNist funcao : FuncaoNist.values()) {
            respostas.addAll(funcao(funcao, nivel, nivel, nivel, nivel, nivel));
        }
        return respostas;
    }

    @Test
    @DisplayName("UT-SCORE-01: empresa iniciada — tudo em MIL 0 resulta em MIL 0 e 0% em todas as funções")
    void utScore01_empresaIniciadaMil0() {
        DiagnosticoResult resultado = interactor.calcular(todasAsFuncoesEm(0));

        for (FuncaoNist funcao : FuncaoNist.values()) {
            assertEquals(0, resultado.score(funcao).milAlcancado());
            assertEquals(0.0, resultado.score(funcao).scorePercentual(), DELTA);
        }
        assertEquals(0.0, resultado.milGlobal(), DELTA);
        assertEquals(0.0, resultado.scoreGlobal(), DELTA);
        assertEquals(30, resultado.gaps().size());
    }

    @Test
    @DisplayName("UT-SCORE-02: MIL 1 completo — tudo em MIL 1 resulta em MIL 1 e 33,33%")
    void utScore02_nivelMil1Completo() {
        DiagnosticoResult resultado = interactor.calcular(todasAsFuncoesEm(1));

        for (FuncaoNist funcao : FuncaoNist.values()) {
            assertEquals(1, resultado.score(funcao).milAlcancado());
            assertEquals(33.33, resultado.score(funcao).scorePercentual(), DELTA);
        }
        assertEquals(1.0, resultado.milGlobal(), DELTA);
        assertEquals(33.33, resultado.scoreGlobal(), DELTA);
    }

    @Test
    @DisplayName("UT-SCORE-03: buraco cumulativo — [3,3,3,3,0] em PR trava a função em MIL 0 com 80% de progresso")
    void utScore03_buracoCumulativoTravaEmMil0() {
        DiagnosticoResult resultado = interactor.calcular(funcao(FuncaoNist.PR, 3, 3, 3, 3, 0));

        // A média simples seria 2,4 (MIL 2), mas a regra cumulativa estrita trava o nível formal em MIL 0.
        assertEquals(0, resultado.score(FuncaoNist.PR).milAlcancado());
        assertEquals(80.0, resultado.score(FuncaoNist.PR).scorePercentual(), DELTA);
        assertEquals(1, resultado.gaps().size());
        assertEquals("PR-05", resultado.gaps().getFirst().questao().codigo());
    }

    @Test
    @DisplayName("UT-SCORE-04: buraco no MIL 2 — [2,2,2,2,1] em ID fecha apenas o MIL 1 com 60%")
    void utScore04_buracoNoMil2() {
        DiagnosticoResult resultado = interactor.calcular(funcao(FuncaoNist.ID, 2, 2, 2, 2, 1));

        assertEquals(1, resultado.score(FuncaoNist.ID).milAlcancado());
        assertEquals(60.0, resultado.score(FuncaoNist.ID).scorePercentual(), DELTA);
        assertEquals(1, resultado.gaps().size());
    }

    @Test
    @DisplayName("UT-SCORE-05: patamar alvo — tudo em MIL 2 resulta em MIL 2, 66,67% e nenhum Gap")
    void utScore05_patamarAlvoMil2() {
        DiagnosticoResult resultado = interactor.calcular(todasAsFuncoesEm(2));

        for (FuncaoNist funcao : FuncaoNist.values()) {
            assertEquals(2, resultado.score(funcao).milAlcancado());
            assertEquals(66.67, resultado.score(funcao).scorePercentual(), DELTA);
        }
        assertEquals(2.0, resultado.milGlobal(), DELTA);
        assertEquals(66.67, resultado.scoreGlobal(), DELTA);
        assertTrue(resultado.gaps().isEmpty());
    }

    @Test
    @DisplayName("UT-SCORE-06: excelência — tudo em MIL 3 resulta em MIL 3 e 100%")
    void utScore06_excelenciaMil3() {
        DiagnosticoResult resultado = interactor.calcular(todasAsFuncoesEm(3));

        for (FuncaoNist funcao : FuncaoNist.values()) {
            assertEquals(3, resultado.score(funcao).milAlcancado());
            assertEquals(100.0, resultado.score(funcao).scorePercentual(), DELTA);
        }
        assertEquals(3.0, resultado.milGlobal(), DELTA);
        assertEquals(100.0, resultado.scoreGlobal(), DELTA);
        assertTrue(resultado.gaps().isEmpty());
    }

    @Test
    @DisplayName("UT-SCORE-07: desbalanceamento realista de PME — GV=1, ID=2, PR=1, DE=0, RS=0, RC=1")
    void utScore07_desbalanceamentoRealistaDePme() {
        Map<FuncaoNist, Integer> niveis = Map.of(
                FuncaoNist.GV, 1, FuncaoNist.ID, 2, FuncaoNist.PR, 1,
                FuncaoNist.DE, 0, FuncaoNist.RS, 0, FuncaoNist.RC, 1);
        List<RespostaQuestao> respostas = new ArrayList<>();
        niveis.forEach((funcao, nivel) -> respostas.addAll(funcao(funcao, nivel, nivel, nivel, nivel, nivel)));

        DiagnosticoResult resultado = interactor.calcular(respostas);

        niveis.forEach((funcao, nivel) -> {
            assertEquals(nivel, resultado.score(funcao).milAlcancado());
            assertEquals(100.0 * nivel / 3, resultado.score(funcao).scorePercentual(), DELTA);
        });
        assertEquals(0.83, resultado.milGlobal(), DELTA);          // média dos MILs: 5 / 6
        assertEquals(0, resultado.milMinimo());                    // mínimo estrito
        assertEquals(27.78, resultado.scoreGlobal(), DELTA);       // média dos 6 scores: (5/3 × 100) / 6
    }

    @Test
    @DisplayName("UT-SCORE-08: priorização de Gaps — Quick Win (ALTO × BAIXO) é CRITICA; BAIXO × ALTO é BAIXA")
    void utScore08_geracaoEPriorizacaoDeGaps() {
        QuestaoDiagnostico questaoA = QuestaoDiagnostico.simples("PR-01", FuncaoNist.PR, NivelImpacto.ALTO, CustoMitigacao.BAIXO);
        QuestaoDiagnostico questaoB = QuestaoDiagnostico.simples("PR-02", FuncaoNist.PR, NivelImpacto.BAIXO, CustoMitigacao.ALTO);
        QuestaoDiagnostico questaoC = QuestaoDiagnostico.simples("PR-03", FuncaoNist.PR, NivelImpacto.ALTO, CustoMitigacao.BAIXO);

        DiagnosticoResult resultado = interactor.calcular(List.of(
                new RespostaQuestao(questaoB, 1),
                new RespostaQuestao(questaoA, 0),
                new RespostaQuestao(questaoC, 2)));   // no alvo: não gera Gap

        assertEquals(2, resultado.gaps().size());
        Gap gapA = resultado.gaps().get(0);          // ordenados da maior para a menor prioridade
        Gap gapB = resultado.gaps().get(1);

        assertEquals("PR-01", gapA.questao().codigo());
        assertEquals(PrioridadeGap.CRITICA, gapA.prioridade());
        assertEquals(6.0, gapA.indicePrioridade(), DELTA);      // (3 × (2 − 0)) / 1
        assertFalse(gapA.resolvido());

        assertEquals("PR-02", gapB.questao().codigo());
        assertEquals(PrioridadeGap.BAIXA, gapB.prioridade());
        assertEquals(0.33, gapB.indicePrioridade(), DELTA);     // (1 × (2 − 1)) / 3
        assertFalse(gapB.resolvido());

        assertEquals(1, resultado.totalGapsCriticos());
    }

    @Test
    @DisplayName("Tabela de decisão Impacto × Custo: ALTO × ALTO é MEDIA em MIL 1 e sobe para ALTA em MIL 0")
    void tabelaDeDecisaoImpactoCusto() {
        assertEquals(PrioridadeGap.ALTA, PrioridadeGap.calcular(NivelImpacto.ALTO, CustoMitigacao.MEDIO, 1));
        assertEquals(PrioridadeGap.MEDIA, PrioridadeGap.calcular(NivelImpacto.ALTO, CustoMitigacao.ALTO, 1));
        assertEquals(PrioridadeGap.ALTA, PrioridadeGap.calcular(NivelImpacto.ALTO, CustoMitigacao.ALTO, 0));
        assertEquals(PrioridadeGap.ALTA, PrioridadeGap.calcular(NivelImpacto.MEDIO, CustoMitigacao.BAIXO, 1));
        assertEquals(PrioridadeGap.MEDIA, PrioridadeGap.calcular(NivelImpacto.MEDIO, CustoMitigacao.MEDIO, 0));
        assertEquals(PrioridadeGap.BAIXA, PrioridadeGap.calcular(NivelImpacto.MEDIO, CustoMitigacao.ALTO, 0));
        assertEquals(PrioridadeGap.MEDIA, PrioridadeGap.calcular(NivelImpacto.BAIXO, CustoMitigacao.BAIXO, 0));
        assertEquals(PrioridadeGap.BAIXA, PrioridadeGap.calcular(NivelImpacto.BAIXO, CustoMitigacao.MEDIO, 0));
    }

    @Test
    @DisplayName("Resposta fora da escala MIL 0–3 é rejeitada pelo domínio")
    void rejeitaNivelForaDaEscala() {
        QuestaoDiagnostico questao = QuestaoDiagnostico.simples("GV-01", FuncaoNist.GV, NivelImpacto.ALTO, CustoMitigacao.BAIXO);
        assertThrows(IllegalArgumentException.class, () -> new RespostaQuestao(questao, 4));
        assertThrows(IllegalArgumentException.class, () -> new RespostaQuestao(questao, -1));
    }
}
