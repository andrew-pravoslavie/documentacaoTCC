package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.core.infrastructure.persistence.EmpresaDataMapper;
import br.edu.securedesk.core.infrastructure.persistence.JpaEmpresaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração (MockMvc + H2) da persistência do Perfil da Empresa em /configuracoes/empresa.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EmpresaConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaEmpresaRepository jpaEmpresaRepository;

    @BeforeEach
    @AfterEach
    void limpar() {
        // Sem registro persistido a aplicação volta ao perfil demonstrativo esperado pelos demais testes.
        jpaEmpresaRepository.deleteAll();
    }

    @Test
    @DisplayName("GET /configuracoes exibe o formulário do perfil da empresa ligado ao botão da topbar")
    void deveExibirFormularioDaEmpresa() throws Exception {
        mockMvc.perform(get("/configuracoes"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("empresaNome", "InnovaTech Soluções Ltda."))
                .andExpect(content().string(containsString("id=\"empresaForm\"")))
                .andExpect(content().string(containsString("action=\"/configuracoes/empresa\"")))
                .andExpect(content().string(containsString("form=\"empresaForm\"")))
                .andExpect(content().string(containsString("name=\"nomeEmpresa\"")))
                .andExpect(content().string(containsString("name=\"numeroFuncionarios\"")));
    }

    @Test
    @DisplayName("POST /configuracoes/empresa persiste os dados da PME e o novo nome aparece em todas as telas")
    void deveAtualizarEmpresaERefletirGlobalmente() throws Exception {
        mockMvc.perform(post("/configuracoes/empresa")
                        .param("nomeEmpresa", "  Padaria Pão Quente ME  ")
                        .param("cnpj", "98.765.432/0001-10")
                        .param("setor", "Comércio")
                        .param("porte", "Microempresa")
                        .param("numeroFuncionarios", "8")
                        .param("endereco", "Av. Central, 500 - Campinas, SP"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/configuracoes"))
                .andExpect(flash().attribute("empresaSucesso", containsString("Padaria Pão Quente ME")));

        EmpresaDataMapper salva = jpaEmpresaRepository.findById(1L).orElseThrow();
        assertEquals("Padaria Pão Quente ME", salva.getNome());
        assertEquals("98.765.432/0001-10", salva.getCnpj());
        assertEquals("Comércio", salva.getSetor());
        assertEquals("Microempresa", salva.getPorte());
        assertEquals(8, salva.getNumeroFuncionarios());
        assertEquals("Av. Central, 500 - Campinas, SP", salva.getEndereco());

        mockMvc.perform(get("/configuracoes"))
                .andExpect(model().attribute("empresaNome", "Padaria Pão Quente ME"))
                .andExpect(model().attribute("empresaSetor", "Comércio"))
                .andExpect(content().string(containsString("value=\"Padaria Pão Quente ME\"")))
                .andExpect(content().string(containsString("value=\"98.765.432/0001-10\"")))
                .andExpect(content().string(containsString("<option value=\"Comércio\" selected=\"selected\">")));
        mockMvc.perform(get("/dashboard"))
                .andExpect(model().attribute("empresaNome", "Padaria Pão Quente ME"))
                .andExpect(content().string(containsString("Padaria Pão Quente ME")));
        mockMvc.perform(get("/acompanhamento"))
                .andExpect(content().string(containsString("Padaria Pão Quente ME")));

        // Segunda gravação atualiza o mesmo registro (não cria outra empresa).
        mockMvc.perform(post("/configuracoes/empresa")
                        .param("nomeEmpresa", "Padaria Pão Quente Ltda.")
                        .param("numeroFuncionarios", "15"))
                .andExpect(flash().attributeExists("empresaSucesso"));
        assertEquals(1, jpaEmpresaRepository.count());
        assertEquals("Padaria Pão Quente Ltda.", jpaEmpresaRepository.findById(1L).orElseThrow().getNome());
        assertEquals(15, jpaEmpresaRepository.findById(1L).orElseThrow().getNumeroFuncionarios());
    }

    @Test
    @DisplayName("POST /configuracoes/empresa com nome em branco ou funcionários negativos não persiste nada")
    void deveRejeitarDadosInvalidos() throws Exception {
        mockMvc.perform(post("/configuracoes/empresa").param("nomeEmpresa", "   "))
                .andExpect(redirectedUrl("/configuracoes"))
                .andExpect(flash().attribute("empresaErro", containsString("nome da empresa é obrigatório")));

        mockMvc.perform(post("/configuracoes/empresa")
                        .param("nomeEmpresa", "Empresa Válida")
                        .param("numeroFuncionarios", "-3"))
                .andExpect(redirectedUrl("/configuracoes"))
                .andExpect(flash().attributeExists("empresaErro"));

        assertTrue(jpaEmpresaRepository.findById(1L).isEmpty());
    }
}
