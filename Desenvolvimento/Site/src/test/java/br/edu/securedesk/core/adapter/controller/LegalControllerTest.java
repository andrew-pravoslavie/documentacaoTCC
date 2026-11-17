package br.edu.securedesk.core.adapter.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Páginas legais, modo escuro e modelos para download, com a exigência de sessão LIGADA (como em dev/prod):
 * os documentos legais e os recursos do tema são públicos; os modelos exigem login.
 */
@SpringBootTest(properties = {
        "securedesk.security.exigir-autenticacao=true",
        "securedesk.legal.contato-email=privacidade@securedesk.test"
})
@AutoConfigureMockMvc
class LegalControllerTest {

    private static final String[] MODELOS = {
            "Template_PSI_Base.docx", "Template_Controle_Acesso_Base.docx", "Template_Backup_Base.docx",
            "Template_LGPD_Base.docx", "Template_Resposta_Incidentes_Base.docx", "Template_Senhas_Base.docx",
            "Inventario_Ativos_Base.xlsx", "Analise_Riscos_Base.xlsx", "Checklist_NIST_CSF_Base.xlsx"
    };

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /termos é público e exibe os Termos de Uso com versão, vigência e contato configurados")
    void deveExibirTermosDeUsoSemLogin() throws Exception {
        mockMvc.perform(get("/termos"))
                .andExpect(status().isOk())
                .andExpect(view().name("core/termos"))
                .andExpect(content().string(containsString("<h1>Termos de Uso</h1>")))
                .andExpect(content().string(containsString("Versão <span>0.1</span>")))
                .andExpect(content().string(containsString("Limitação de responsabilidade")))
                .andExpect(content().string(containsString("href=\"/privacidade\"")))
                .andExpect(content().string(containsString("mailto:privacidade@securedesk.test")));
    }

    @Test
    @DisplayName("GET /privacidade é público e descreve dados tratados, bases legais e direitos do titular (LGPD)")
    void deveExibirPoliticaDePrivacidadeSemLogin() throws Exception {
        mockMvc.perform(get("/privacidade"))
                .andExpect(status().isOk())
                .andExpect(view().name("core/privacidade"))
                .andExpect(content().string(containsString("<h1>Política de Privacidade</h1>")))
                .andExpect(content().string(containsString("Finalidades e bases legais")))
                .andExpect(content().string(containsString("Seus direitos")))
                .andExpect(content().string(containsString("JSESSIONID")))
                .andExpect(content().string(containsString("mailto:privacidade@securedesk.test")));
    }

    @Test
    @DisplayName("Login e landing page apontam para os documentos legais; a landing tem o botão de modo escuro")
    void deveLigarPaginasAosDocumentosLegaisEAoTema() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(content().string(containsString("href=\"/termos\"")))
                .andExpect(content().string(containsString("href=\"/privacidade\"")))
                .andExpect(content().string(containsString("src=\"/js/theme.js\"")));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("data-theme-toggle")))
                .andExpect(content().string(containsString("src=\"/js/theme.js\"")))
                .andExpect(content().string(containsString("href=\"/termos\"")));

        mockMvc.perform(get("/js/theme.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("securedesk-theme")));
        mockMvc.perform(get("/css/legal.css")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Modelos base para download exigem sessão: anônimo é redirecionado para /login")
    void deveProtegerModelosParaDownload() throws Exception {
        for (String modelo : MODELOS) {
            mockMvc.perform(get("/downloads/templates/" + modelo))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }
}
