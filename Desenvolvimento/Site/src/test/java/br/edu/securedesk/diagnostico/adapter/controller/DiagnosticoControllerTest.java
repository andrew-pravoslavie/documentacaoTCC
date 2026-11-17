package br.edu.securedesk.diagnostico.adapter.controller;

import br.edu.securedesk.diagnostico.infrastructure.persistence.JpaDiagnosticoRepository;
import br.edu.securedesk.diagnostico.usecase.model.QuestionarioResponseModel;
import br.edu.securedesk.governanca.infrastructure.persistence.JpaTarefaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração (MockMvc + H2) do DiagnosticoController: questionário das 6 funções NIST,
 * rascunho, conclusão com a Regra Cumulativa C2M2, radar dinâmico e conversão de Gaps em tarefas.
 */
@SpringBootTest
@AutoConfigureMockMvc
class DiagnosticoControllerTest {

    private static final String[] FUNCOES = {"GV", "ID", "PR", "DE", "RS", "RC"};
    private static final String PREFIXO_TAREFA_DE_GAP = "[";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaDiagnosticoRepository jpaDiagnosticoRepository;

    @Autowired
    private JpaTarefaRepository jpaTarefaRepository;

    @BeforeEach
    @AfterEach
    void limpar() {
        // Os demais testes de navegação esperam a empresa sem diagnóstico concluído (valores demonstrativos).
        jpaDiagnosticoRepository.deleteAll();
        jpaTarefaRepository.findAll().stream()
                .filter(t -> t.getTitulo() != null && t.getTitulo().startsWith(PREFIXO_TAREFA_DE_GAP))
                .forEach(jpaTarefaRepository::delete);
    }

    private long tarefasDeGap() {
        return jpaTarefaRepository.findAll().stream()
                .filter(t -> t.getTitulo() != null && t.getTitulo().startsWith(PREFIXO_TAREFA_DE_GAP))
                .count();
    }

    @Test
    @DisplayName("GET /diagnostico exibe as 6 funções NIST com as 30 questões e opções MIL 0 a MIL 3")
    void deveExibirQuestionarioCompleto() throws Exception {
        mockMvc.perform(get("/diagnostico"))
                .andExpect(status().isOk())
                .andExpect(view().name("diagnostico/diagnostico"))
                .andExpect(model().attributeExists("questionario"))
                .andExpect(content().string(containsString("Diagnóstico de Maturidade")))
                .andExpect(content().string(containsString("name=\"q_GV-01\"")))
                .andExpect(content().string(containsString("name=\"q_ID-03\"")))
                .andExpect(content().string(containsString("name=\"q_RC-05\"")))
                .andExpect(content().string(containsString("MIL 3")))
                .andExpect(content().string(containsString("/diagnostico/finalizar")))
                .andExpect(content().string(containsString("/diagnostico/rascunho")));
    }

    @Test
    @DisplayName("POST /diagnostico/rascunho grava respostas parciais e as reapresenta marcadas")
    void deveSalvarRascunhoEReapresentarRespostas() throws Exception {
        mockMvc.perform(post("/diagnostico/rascunho")
                        .param("q_GV-01", "2")
                        .param("q_GV-02", "0")
                        .param("q_XX-99", "3")       // questão inexistente: ignorada
                        .param("q_GV-03", "7"))      // nível fora da escala: ignorado
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/diagnostico"))
                .andExpect(flash().attribute("sucesso", containsString("2 de 30")));

        var questionario = (QuestionarioResponseModel)
                mockMvc.perform(get("/diagnostico")).andExpect(status().isOk())
                        .andReturn().getModelAndView().getModel().get("questionario");
        assertEquals(2, questionario.totalRespondidas());
        assertEquals(2, questionario.secoes().getFirst().questoes().get(0).nivelSelecionado());
        assertEquals(0, questionario.secoes().getFirst().questoes().get(1).nivelSelecionado());
    }

    @Test
    @DisplayName("POST /diagnostico/finalizar com questionário incompleto volta ao formulário preservando o rascunho")
    void naoDeveFinalizarQuestionarioIncompleto() throws Exception {
        mockMvc.perform(post("/diagnostico/finalizar").param("q_GV-01", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/diagnostico"))
                .andExpect(flash().attribute("erro", containsString("faltam 29")));

        mockMvc.perform(get("/acompanhamento"))
                .andExpect(model().attribute("diagnosticoReal", false))
                .andExpect(model().attribute("scoreGlobalFormatado", "45%"));
    }

    @Test
    @DisplayName("POST /diagnostico/finalizar calcula os scores reais e /acompanhamento e /dashboard passam a exibi-los")
    void deveFinalizarEExibirScoresReais() throws Exception {
        // Tudo em MIL 2, exceto o "buraco cumulativo" em PR: [3,3,3,3,0] → MIL 0 formal com 80% de progresso.
        mockMvc.perform(post("/diagnostico/finalizar").params(parametrosCom(2,
                        "q_PR-01", "3", "q_PR-02", "3", "q_PR-03", "3", "q_PR-04", "3", "q_PR-05", "0")))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acompanhamento"))
                .andExpect(flash().attribute("sucesso", containsString("1 gap")));

        // Score global = (5 × 66,67 + 80) / 6 = 68,9%; MIL médio = (5 × 2 + 0) / 6 = 1,67.
        mockMvc.perform(get("/acompanhamento"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("diagnosticoReal", true))
                .andExpect(model().attribute("scoreGlobalFormatado", "68.9%"))
                .andExpect(model().attribute("milMedio", "1.67"))
                .andExpect(model().attribute("scorePrPercent", 80))
                .andExpect(model().attribute("scorePrMil", 0))
                .andExpect(model().attribute("scoreGvMil", 2))
                .andExpect(model().attribute("totalGaps", 1))
                .andExpect(model().attributeExists("matrizPrioridade", "historicoScores"))
                .andExpect(content().string(containsString("Radar de Maturidade NIST")))
                // Vértice de Proteger no radar: 80% do raio (120) a 30° → (303.9, 260.0).
                .andExpect(content().string(containsString("303.9,260.0")))
                .andExpect(content().string(not(containsString("Valores demonstrativos"))));

        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("68.9%")))
                .andExpect(content().string(containsString("Gaps Prioritários")));

        // Sem pedir a geração de tarefas, o Kanban não é tocado; o rascunho virou diagnóstico concluído,
        // então a reavaliação começa com o questionário em branco.
        assertEquals(0, tarefasDeGap());
        var questionario = (QuestionarioResponseModel) mockMvc.perform(get("/diagnostico"))
                .andReturn().getModelAndView().getModel().get("questionario");
        assertEquals(0, questionario.totalRespondidas());
    }

    @Test
    @DisplayName("Finalizar com gerarTarefas=true converte cada Gap em tarefa no Kanban, sem duplicar na reavaliação")
    void deveConverterGapsEmTarefasNoKanban() throws Exception {
        // Tudo em MIL 2, com dois gaps: GV-01 em MIL 0 e RC-02 em MIL 1.
        mockMvc.perform(post("/diagnostico/finalizar")
                        .params(parametrosCom(2, "q_GV-01", "0", "q_RC-02", "1"))
                        .param("gerarTarefas", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/acompanhamento"))
                .andExpect(flash().attribute("sucesso", containsString("2 tarefa(s)")));

        assertEquals(2, tarefasDeGap());
        mockMvc.perform(get("/governanca"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("[GV-01]")))
                .andExpect(content().string(containsString("[RC-02]")));

        // Reavaliação com os mesmos gaps: as tarefas em aberto são reaproveitadas, não duplicadas.
        mockMvc.perform(post("/diagnostico/finalizar")
                        .params(parametrosCom(2, "q_GV-01", "0", "q_RC-02", "1"))
                        .param("gerarTarefas", "true"))
                .andExpect(flash().attribute("sucesso", containsString("0 tarefa(s)")));
        assertEquals(2, tarefasDeGap());
        assertEquals(2, jpaDiagnosticoRepository.count());
    }

    /** As 30 respostas no nível padrão, com as exceções informadas em pares (campo, nível). */
    private static MultiValueMap<String, String> parametrosCom(int nivelPadrao, String... excecoes) {
        var parametros = new LinkedMultiValueMap<String, String>();
        for (String funcao : FUNCOES) {
            for (int i = 1; i <= 5; i++) {
                parametros.set(String.format("q_%s-%02d", funcao, i), String.valueOf(nivelPadrao));
            }
        }
        for (int i = 0; i < excecoes.length; i += 2) {
            parametros.set(excecoes[i], excecoes[i + 1]);
        }
        return parametros;
    }
}
