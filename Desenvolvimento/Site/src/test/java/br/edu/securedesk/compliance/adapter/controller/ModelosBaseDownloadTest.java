package br.edu.securedesk.compliance.adapter.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Modelos base (políticas .docx e planilhas .xlsx) oferecidos para download na tela de Compliance.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ModelosBaseDownloadTest {

    private static final String[] MODELOS = {
            "Template_PSI_Base.docx", "Template_Controle_Acesso_Base.docx", "Template_Backup_Base.docx",
            "Template_LGPD_Base.docx", "Template_Resposta_Incidentes_Base.docx", "Template_Senhas_Base.docx",
            "Inventario_Ativos_Base.xlsx", "Analise_Riscos_Base.xlsx", "Checklist_NIST_CSF_Base.xlsx"
    };

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /compliance lista os 9 modelos com links reais de download (sem o alerta de download simulado)")
    void deveListarLinksDeDownload() throws Exception {
        var pagina = mockMvc.perform(get("/compliance"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Download simulado"))));
        for (String modelo : MODELOS) {
            pagina.andExpect(content().string(containsString(
                    "href=\"/downloads/templates/" + modelo + "\" class=\"base-template-item\" download=\"" + modelo + "\"")));
        }
    }

    @Test
    @DisplayName("Cada modelo é servido como arquivo Office (contêiner ZIP) não vazio")
    void deveServirCadaModelo() throws Exception {
        for (String modelo : MODELOS) {
            byte[] conteudo = mockMvc.perform(get("/downloads/templates/" + modelo))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsByteArray();

            assertTrue(conteudo.length > 2000, modelo + " está vazio ou truncado");
            // .docx e .xlsx são arquivos ZIP: começam com a assinatura "PK".
            assertEquals('P', conteudo[0], modelo);
            assertEquals('K', conteudo[1], modelo);
        }
    }
}
