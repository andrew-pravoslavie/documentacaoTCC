package br.edu.securedesk.diagnostico.usecase.interactor;

import br.edu.securedesk.diagnostico.domain.CalculadoraScoreC2M2;
import br.edu.securedesk.diagnostico.domain.DiagnosticoResult;
import br.edu.securedesk.diagnostico.domain.QuestaoDiagnostico;
import br.edu.securedesk.diagnostico.domain.RespostaQuestao;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Caso de uso de cálculo do score de maturidade: aplica a Regra Cumulativa Estrita C2M2
 * às respostas do questionário e devolve scores por função, indicadores globais e Gaps.
 */
@Service
public class CalcularScoreInteractor {

    private final CalculadoraScoreC2M2 calculadora = new CalculadoraScoreC2M2();

    public DiagnosticoResult calcular(List<RespostaQuestao> respostas) {
        return calculadora.calcular(respostas);
    }

    /** Cruza o catálogo com o mapa código → nível; questões sem resposta ficam fora do cálculo. */
    public DiagnosticoResult calcular(List<QuestaoDiagnostico> catalogo, Map<String, Integer> niveisPorCodigo) {
        List<RespostaQuestao> respostas = new ArrayList<>();
        for (QuestaoDiagnostico questao : catalogo) {
            Integer nivel = niveisPorCodigo.get(questao.codigo());
            if (nivel != null) {
                respostas.add(new RespostaQuestao(questao, nivel));
            }
        }
        return calcular(respostas);
    }
}
