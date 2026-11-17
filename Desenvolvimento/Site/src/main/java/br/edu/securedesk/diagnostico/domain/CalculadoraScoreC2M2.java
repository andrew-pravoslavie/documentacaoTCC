package br.edu.securedesk.diagnostico.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Motor de cálculo da Regra Cumulativa Estrita do C2M2 sobre as funções do NIST CSF 2.0
 * (docs/ESPECIFICACAO_SCORE_C2M2.md).
 *
 * <ul>
 *   <li>MIL da função: maior nível k tal que TODAS as questões da função têm resposta ≥ k
 *       (equivale à menor resposta da função — uma única questão em MIL 0 trava a função em MIL 0).</li>
 *   <li>Score percentual da função: soma dos níveis respondidos / (3 × nº de questões) × 100.</li>
 *   <li>Score global: média dos scores das 6 funções; MIL global: média dos MILs das 6 funções.</li>
 *   <li>Toda resposta abaixo de MIL 2 gera um Gap priorizado por Impacto × Custo.</li>
 * </ul>
 */
public class CalculadoraScoreC2M2 {

    public DiagnosticoResult calcular(List<RespostaQuestao> respostas) {
        List<RespostaQuestao> todas = respostas == null ? List.of() : respostas;

        List<ScoreFuncaoResult> scores = new ArrayList<>();
        double somaScores = 0;
        double somaMil = 0;
        for (FuncaoNist funcao : FuncaoNist.values()) {
            ScoreFuncaoResult score = calcularFuncao(funcao, todas);
            scores.add(score);
            somaScores += score.scorePercentual();
            somaMil += score.milAlcancado();
        }

        int totalFuncoes = FuncaoNist.values().length;
        return new DiagnosticoResult(scores, somaScores / totalFuncoes, somaMil / totalFuncoes, gerarGaps(todas));
    }

    private ScoreFuncaoResult calcularFuncao(FuncaoNist funcao, List<RespostaQuestao> respostas) {
        int total = 0;
        int soma = 0;
        int menorNivel = NivelMil.MAXIMO;
        for (RespostaQuestao resposta : respostas) {
            if (resposta.questao().funcao() != funcao) {
                continue;
            }
            total++;
            soma += resposta.nivelRespondido();
            menorNivel = Math.min(menorNivel, resposta.nivelRespondido());
        }
        if (total == 0) {
            // Função não avaliada: nenhuma prática comprovada.
            return new ScoreFuncaoResult(funcao, 0, 0.0, 0);
        }
        double percentual = 100.0 * soma / (NivelMil.MAXIMO * total);
        return new ScoreFuncaoResult(funcao, menorNivel, percentual, total);
    }

    private List<Gap> gerarGaps(List<RespostaQuestao> respostas) {
        return respostas.stream()
                .filter(RespostaQuestao::abaixoDoAlvo)
                .map(CalculadoraScoreC2M2::paraGap)
                .sorted(Comparator.comparing(Gap::prioridade).reversed()
                        .thenComparing(Comparator.comparingDouble(Gap::indicePrioridade).reversed())
                        .thenComparing(g -> g.questao().codigo()))
                .toList();
    }

    private static Gap paraGap(RespostaQuestao resposta) {
        QuestaoDiagnostico questao = resposta.questao();
        int mil = resposta.nivelRespondido();
        PrioridadeGap prioridade = PrioridadeGap.calcular(questao.impacto(), questao.custo(), mil);
        double indice = (double) (questao.impacto().getPeso() * (NivelMil.ALVO - mil)) / questao.custo().getPeso();
        return new Gap(questao, mil, prioridade, indice);
    }
}
