package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.ativo.infrastructure.persistence.JpaAtivoRepository;
import br.edu.securedesk.compliance.infrastructure.persistence.JpaHistoricoRevisaoRepository;
import br.edu.securedesk.compliance.infrastructure.persistence.JpaPoliticaRepository;
import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.infrastructure.DataInitializer;
import br.edu.securedesk.core.infrastructure.persistence.JpaEmpresaRepository;
import br.edu.securedesk.core.infrastructure.persistence.JpaUsuarioRepository;
import br.edu.securedesk.core.infrastructure.persistence.UsuarioDataMapper;
import br.edu.securedesk.governanca.infrastructure.persistence.JpaEvidenciaRepository;
import br.edu.securedesk.governanca.infrastructure.persistence.JpaTarefaRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controle de acesso com a exigência de sessão LIGADA (como em dev/prod): perfis (RF02), proteção CSRF,
 * isolamento multiempresa (RN04), consentimento LGPD no primeiro acesso (RN05) e encerramento de sessão
 * de contas inativadas ou com perfil alterado.
 */
@SpringBootTest(properties = "securedesk.security.exigir-autenticacao=true")
@TestPropertySource(properties = "securedesk.uploads.dir=target/test-uploads-acesso")
@AutoConfigureMockMvc
class ControleDeAcessoTest {

    private static final String SENHA = "Senha@Forte1";

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private JpaUsuarioRepository jpaUsuarioRepository;
    @Autowired
    private JpaEmpresaRepository jpaEmpresaRepository;
    @Autowired
    private JpaAtivoRepository jpaAtivoRepository;
    @Autowired
    private JpaTarefaRepository jpaTarefaRepository;
    @Autowired
    private JpaEvidenciaRepository jpaEvidenciaRepository;
    @Autowired
    private JpaPoliticaRepository jpaPoliticaRepository;
    @Autowired
    private JpaHistoricoRevisaoRepository jpaHistoricoRevisaoRepository;
    @Autowired
    private DataInitializer dataInitializer;

    @BeforeEach
    void setUp() throws IOException {
        limpar();
        dataInitializer.garantirUsuariosPadrao();
    }

    @AfterEach
    void limpar() throws IOException {
        jpaEvidenciaRepository.deleteAll();
        jpaTarefaRepository.deleteAll();
        jpaHistoricoRevisaoRepository.deleteAll();
        jpaPoliticaRepository.deleteAll();
        jpaAtivoRepository.deleteAll();
        jpaEmpresaRepository.deleteAll();
        jpaUsuarioRepository.deleteAll();
        Path uploads = Paths.get("target/test-uploads-acesso");
        if (Files.exists(uploads)) {
            try (Stream<Path> caminhos = Files.walk(uploads)) {
                caminhos.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
            }
        }
    }

    private MockHttpSession login(String email, String senha) throws Exception {
        return (MockHttpSession) mockMvc.perform(formLogin("/login").userParameter("email").user(email).password(senha))
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn().getRequest().getSession(false);
    }

    private static MockHttpServletRequestBuilder novoAtivo(String nome) {
        return post("/ativos")
                .param("nome", nome)
                .param("tipo", "ENDPOINTS")
                .param("quantidade", "3")
                .param("ativo", "true");
    }

    /** Auto-cadastro que funda uma nova empresa; devolve a sessão do administrador recém-criado. */
    private MockHttpSession fundarEmpresa(String nomeEmpresa, String email) throws Exception {
        mockMvc.perform(post("/registro")
                        .param("nome", "Admin").param("sobrenome", nomeEmpresa)
                        .param("nomeEmpresa", nomeEmpresa)
                        .param("email", email)
                        .param("senha", SENHA).param("confirmarSenha", SENHA)
                        .param("perfil", "VISUALIZADOR")   // ignorado: quem funda a empresa é Administrador
                        .param("consentimentoLgpd", "true"))
                .andExpect(redirectedUrl("/login?registrado=true"));
        return login(email, SENHA);
    }

    @Test
    @DisplayName("Visualizador consulta as telas, mas toda escrita devolve 403")
    void visualizadorSomenteLeitura() throws Exception {
        MockHttpSession sessao = login(DataInitializer.EMAIL_VISUALIZADOR, DataInitializer.SENHA_DEMO);

        for (String rota : new String[]{"/dashboard", "/ativos", "/diagnostico", "/acompanhamento",
                "/governanca", "/compliance", "/configuracoes"}) {
            mockMvc.perform(get(rota).session(sessao)).andExpect(status().isOk());
        }
        mockMvc.perform(get("/dashboard").session(sessao))
                .andExpect(model().attribute("podeEditar", false))
                .andExpect(content().string(containsString("Somente leitura")));

        mockMvc.perform(novoAtivo("Notebook indevido").session(sessao)).andExpect(status().isForbidden());
        mockMvc.perform(post("/diagnostico/rascunho").param("q_GV-01", "2").session(sessao)).andExpect(status().isForbidden());
        mockMvc.perform(post("/governanca").param("titulo", "x").session(sessao)).andExpect(status().isForbidden());
        mockMvc.perform(post("/compliance/templates/PSI/adotar").session(sessao)).andExpect(status().isForbidden());
        mockMvc.perform(post("/configuracoes/empresa").param("nomeEmpresa", "Invasão").session(sessao))
                .andExpect(status().isForbidden());

        assertEquals(0, jpaAtivoRepository.count());
        assertEquals(0, jpaEmpresaRepository.count());
    }

    @Test
    @DisplayName("Editor altera dados operacionais, mas não gerencia usuários nem os dados da empresa")
    void editorNaoAdministra() throws Exception {
        MockHttpSession sessao = login(DataInitializer.EMAIL_EDITOR, DataInitializer.SENHA_DEMO);
        Long idAdmin = jpaUsuarioRepository.findByEmailIgnoreCase(DataInitializer.EMAIL_ADMIN).orElseThrow().getId();

        mockMvc.perform(novoAtivo("Notebooks do financeiro").session(sessao))
                .andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("sucesso"));
        assertEquals(1, jpaAtivoRepository.count());

        mockMvc.perform(get("/configuracoes").session(sessao)).andExpect(status().isOk());
        mockMvc.perform(get("/configuracoes/usuarios/" + idAdmin + "/editar").session(sessao)).andExpect(status().isForbidden());
        mockMvc.perform(post("/configuracoes/usuarios/" + idAdmin + "/excluir").session(sessao)).andExpect(status().isForbidden());
        mockMvc.perform(post("/configuracoes/usuarios").session(sessao)
                        .param("nome", "Novo").param("email", "novo@innovatech.com.br")
                        .param("senha", SENHA).param("perfil", "ADMINISTRADOR"))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/configuracoes/empresa").param("nomeEmpresa", "Outro nome").session(sessao))
                .andExpect(status().isForbidden());

        assertEquals(3, jpaUsuarioRepository.count());
    }

    @Test
    @DisplayName("Administrador gerencia usuários e empresa, mas não inativa nem remove a própria conta")
    void administradorGerenciaSemSeTrancarParaFora() throws Exception {
        MockHttpSession sessao = login(DataInitializer.EMAIL_ADMIN, DataInitializer.SENHA_DEMO);
        Long idAdmin = jpaUsuarioRepository.findByEmailIgnoreCase(DataInitializer.EMAIL_ADMIN).orElseThrow().getId();

        mockMvc.perform(post("/configuracoes/empresa").param("nomeEmpresa", "InnovaTech Renomeada").session(sessao))
                .andExpect(flash().attributeExists("empresaSucesso"));
        mockMvc.perform(post("/configuracoes/usuarios/" + idAdmin + "/excluir").session(sessao))
                .andExpect(flash().attribute("erro", containsString("própria conta")));
        mockMvc.perform(post("/configuracoes/usuarios/" + idAdmin + "/status").session(sessao))
                .andExpect(flash().attribute("erro", containsString("própria conta")));
        mockMvc.perform(post("/configuracoes/usuarios/" + idAdmin).session(sessao)
                        .param("nome", "SecureDesk").param("sobrenome", "User")
                        .param("email", DataInitializer.EMAIL_ADMIN)
                        .param("perfil", "VISUALIZADOR").param("ativo", "true"))
                .andExpect(flash().attribute("erro", containsString("própria conta")));
        mockMvc.perform(post("/configuracoes/usuarios/" + idAdmin).session(sessao)
                        .param("nome", "SecureDesk").param("sobrenome", "User")
                        .param("email", DataInitializer.EMAIL_ADMIN)
                        .param("perfil", "ADMINISTRADOR").param("ativo", "false"))
                .andExpect(flash().attribute("erro", containsString("própria conta")));

        UsuarioDataMapper adminAtual = jpaUsuarioRepository.findById(idAdmin).orElseThrow();
        assertTrue(adminAtual.isAtivo());
        assertEquals(PerfilUsuario.ADMINISTRADOR, adminAtual.getPerfil());
    }

    @Test
    @DisplayName("POST sem token CSRF válido é recusado (403), mesmo para o Administrador")
    void csrfObrigatorio() throws Exception {
        MockHttpSession sessao = login(DataInitializer.EMAIL_ADMIN, DataInitializer.SENHA_DEMO);

        mockMvc.perform(novoAtivo("Sem token").session(sessao).with(csrf().useInvalidToken()))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/logout").session(sessao).with(csrf().useInvalidToken()))
                .andExpect(status().isForbidden());
        assertEquals(0, jpaAtivoRepository.count());

        // As páginas entregam o token nos formulários.
        mockMvc.perform(get("/ativos").session(sessao))
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    @DisplayName("Isolamento multiempresa: cada empresa só enxerga e altera os próprios dados (RN04)")
    void isolamentoEntreEmpresas() throws Exception {
        MockHttpSession sessaoA = fundarEmpresa("Padaria Alfa", "admin@alfa.com.br");
        MockHttpSession sessaoB = fundarEmpresa("Oficina Beta", "admin@beta.com.br");

        UsuarioDataMapper adminA = jpaUsuarioRepository.findByEmailIgnoreCase("admin@alfa.com.br").orElseThrow();
        UsuarioDataMapper adminB = jpaUsuarioRepository.findByEmailIgnoreCase("admin@beta.com.br").orElseThrow();
        assertEquals(PerfilUsuario.ADMINISTRADOR, adminA.getPerfil());
        assertTrue(adminA.getEmpresaId() > 1, "empresa nova nunca reutiliza o id da demonstração");
        assertNotEquals(adminA.getEmpresaId(), adminB.getEmpresaId());
        assertEquals("Padaria Alfa", jpaEmpresaRepository.findById(adminA.getEmpresaId()).orElseThrow().getNome());

        mockMvc.perform(novoAtivo("Forno industrial conectado").session(sessaoA)).andExpect(flash().attributeExists("sucesso"));
        Long idAtivoA = jpaAtivoRepository.findAll().getFirst().getId();

        // A vê o próprio ativo e o próprio nome de empresa; B não vê nada disso.
        mockMvc.perform(get("/ativos").session(sessaoA))
                .andExpect(content().string(containsString("Forno industrial conectado")))
                .andExpect(model().attribute("empresaNome", "Padaria Alfa"))
                .andExpect(model().attribute("ativosTexto", "3/100"));
        mockMvc.perform(get("/ativos").session(sessaoB))
                .andExpect(content().string(not(containsString("Forno industrial conectado"))))
                .andExpect(model().attribute("empresaNome", "Oficina Beta"))
                .andExpect(model().attribute("ativosTexto", "0/100"));

        // B não alcança o ativo de A nem conhecendo o id: 404, e nada muda.
        mockMvc.perform(get("/ativos/" + idAtivoA + "/editar").session(sessaoB)).andExpect(status().isNotFound());
        mockMvc.perform(post("/ativos/" + idAtivoA + "/excluir").session(sessaoB)).andExpect(status().isNotFound());
        mockMvc.perform(post("/ativos/" + idAtivoA).session(sessaoB)
                        .param("nome", "Sequestrado").param("tipo", "ENDPOINTS").param("quantidade", "1"))
                .andExpect(status().isNotFound());
        assertEquals("Forno industrial conectado", jpaAtivoRepository.findById(idAtivoA).orElseThrow().getNome());

        // B não gerencia usuários de A, e um empresaId forjado no formulário é ignorado.
        mockMvc.perform(post("/configuracoes/usuarios/" + adminA.getId() + "/excluir").session(sessaoB))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/configuracoes/usuarios").session(sessaoB)
                        .param("nome", "Infiltrado").param("email", "infiltrado@beta.com.br")
                        .param("senha", SENHA).param("perfil", "ADMINISTRADOR")
                        .param("empresaId", String.valueOf(adminA.getEmpresaId())))
                .andExpect(flash().attributeExists("sucesso"));
        assertEquals(adminB.getEmpresaId(),
                jpaUsuarioRepository.findByEmailIgnoreCase("infiltrado@beta.com.br").orElseThrow().getEmpresaId());
        assertTrue(jpaUsuarioRepository.findById(adminA.getId()).isPresent());

        // Diagnóstico e dados da empresa de demonstração também não vazam para as empresas novas.
        mockMvc.perform(get("/configuracoes").session(sessaoB))
                .andExpect(content().string(not(containsString(DataInitializer.EMAIL_ADMIN))))
                .andExpect(content().string(not(containsString("admin@alfa.com.br"))));

        // Governança (tarefas e evidências): B recebe 404 ao tentar alterar, baixar ou excluir recursos de A.
        mockMvc.perform(post("/governanca").session(sessaoA)
                        .param("titulo", "Ativar MFA Alfa")
                        .param("funcaoNistSigla", "PR")
                        .param("prioridade", "ALTA")
                        .param("status", "BACKLOG"))
                .andExpect(flash().attributeExists("sucesso"));
        Long idTarefaA = jpaTarefaRepository.findAll().getFirst().getId();
        MockMultipartFile arquivoA = new MockMultipartFile("arquivo", "evidencia-alfa.pdf", "application/pdf", "pdf".getBytes());
        mockMvc.perform(multipart("/governanca/" + idTarefaA + "/evidencias").file(arquivoA).session(sessaoA))
                .andExpect(flash().attributeExists("sucesso"));
        Long idEvidenciaA = jpaEvidenciaRepository.findAll().getFirst().getId();
        assertEquals("Admin Padaria Alfa", jpaEvidenciaRepository.findById(idEvidenciaA).orElseThrow().getAutorUpload());

        mockMvc.perform(get("/governanca/" + idTarefaA + "/editar").session(sessaoB)).andExpect(status().isNotFound());
        mockMvc.perform(post("/governanca/" + idTarefaA + "/status").param("status", "CONCLUIDO").session(sessaoB))
                .andExpect(status().isNotFound());
        mockMvc.perform(multipart("/governanca/" + idTarefaA + "/evidencias")
                        .file(new MockMultipartFile("arquivo", "invasor.pdf", "application/pdf", "x".getBytes()))
                        .session(sessaoB))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/governanca/" + idTarefaA + "/evidencias/" + idEvidenciaA).session(sessaoB))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/governanca/" + idTarefaA + "/excluir").session(sessaoB)).andExpect(status().isNotFound());
        mockMvc.perform(get("/governanca/" + idTarefaA + "/evidencias/" + idEvidenciaA).session(sessaoA))
                .andExpect(status().isOk());

        // Compliance (políticas): A adota com nome dinâmico e B recebe 404 ao acessar ou excluir.
        mockMvc.perform(post("/compliance/templates/PSI/adotar").session(sessaoA))
                .andExpect(flash().attributeExists("sucesso"));
        Long idPoliticaA = jpaPoliticaRepository.findAll().getFirst().getId();
        assertEquals("Admin Padaria Alfa",
                jpaHistoricoRevisaoRepository.findByPoliticaEmpresaIdOrderByDataRevisaoAscIdAsc(idPoliticaA)
                        .getFirst().getRevisorNome());

        mockMvc.perform(get("/compliance/" + idPoliticaA).session(sessaoB)).andExpect(status().isNotFound());
        mockMvc.perform(get("/compliance/" + idPoliticaA + "/editar").session(sessaoB)).andExpect(status().isNotFound());
        mockMvc.perform(post("/compliance/" + idPoliticaA + "/revisar").session(sessaoB)
                        .param("titulo", "Sequestrada").param("conteudoCustomizado", "Alterada"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/compliance/" + idPoliticaA + "/excluir").session(sessaoB)).andExpect(status().isNotFound());
        assertTrue(jpaPoliticaRepository.findById(idPoliticaA).isPresent());
    }

    @Test
    @DisplayName("Auto-cadastro registra versão, data e IP do aceite; conta criada pelo administrador aceita no 1º acesso (RN05)")
    void consentimentoLgpd() throws Exception {
        MockHttpSession sessaoAdmin = fundarEmpresa("Clínica Gama", "admin@gama.com.br");
        UsuarioDataMapper admin = jpaUsuarioRepository.findByEmailIgnoreCase("admin@gama.com.br").orElseThrow();
        assertEquals("0.1", admin.getVersaoTermosAceita());
        assertNotNull(admin.getDataAceiteTermos());
        assertEquals("127.0.0.1", admin.getIpAceiteTermos());

        mockMvc.perform(post("/configuracoes/usuarios").session(sessaoAdmin)
                        .param("nome", "Júlia").param("sobrenome", "Reis").param("email", "julia@gama.com.br")
                        .param("senha", SENHA).param("perfil", "EDITOR"))
                .andExpect(flash().attributeExists("sucesso"));
        UsuarioDataMapper juliaCriada = jpaUsuarioRepository.findByEmailIgnoreCase("julia@gama.com.br").orElseThrow();
        assertNull(juliaCriada.getVersaoTermosAceita());
        assertFalse(juliaCriada.isConsentimentoLgpdAceito());

        // Primeiro acesso da Júlia: qualquer tela interna leva ao consentimento.
        MockHttpSession sessaoJulia = login("julia@gama.com.br", SENHA);
        mockMvc.perform(get("/dashboard").session(sessaoJulia)).andExpect(redirectedUrl("/consentimento-lgpd"));
        mockMvc.perform(novoAtivo("Antes do aceite").session(sessaoJulia)).andExpect(redirectedUrl("/consentimento-lgpd"));
        mockMvc.perform(get("/consentimento-lgpd").session(sessaoJulia))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Júlia Reis")))
                .andExpect(content().string(containsString("href=\"/privacidade\"")));

        mockMvc.perform(post("/consentimento-lgpd").session(sessaoJulia))
                .andExpect(redirectedUrl("/consentimento-lgpd"))
                .andExpect(flash().attributeExists("erro"));
        mockMvc.perform(post("/consentimento-lgpd").param("aceito", "true").session(sessaoJulia))
                .andExpect(redirectedUrl("/dashboard"));

        UsuarioDataMapper julia = jpaUsuarioRepository.findByEmailIgnoreCase("julia@gama.com.br").orElseThrow();
        assertEquals("0.1", julia.getVersaoTermosAceita());
        assertNotNull(julia.getDataAceiteTermos());
        assertEquals("127.0.0.1", julia.getIpAceiteTermos());
        mockMvc.perform(get("/dashboard").session(sessaoJulia)).andExpect(status().isOk());
        assertEquals(0, jpaAtivoRepository.count());

        // Editar o cadastro pelo administrador não apaga a prova do aceite.
        mockMvc.perform(post("/configuracoes/usuarios/" + julia.getId()).session(sessaoAdmin)
                        .param("nome", "Júlia").param("sobrenome", "Reis Lima").param("email", "julia@gama.com.br")
                        .param("senha", "").param("perfil", "VISUALIZADOR"))
                .andExpect(flash().attributeExists("sucesso"));
        assertEquals("0.1", jpaUsuarioRepository.findById(julia.getId()).orElseThrow().getVersaoTermosAceita());
    }

    @Test
    @DisplayName("Conta inativada ou removida depois do login perde a sessão na requisição seguinte")
    void sessaoDeContaInativadaEhEncerrada() throws Exception {
        MockHttpSession sessaoEditor = login(DataInitializer.EMAIL_EDITOR, DataInitializer.SENHA_DEMO);
        mockMvc.perform(get("/dashboard").session(sessaoEditor)).andExpect(status().isOk());

        UsuarioDataMapper editor = jpaUsuarioRepository.findByEmailIgnoreCase(DataInitializer.EMAIL_EDITOR).orElseThrow();
        editor.setAtivo(false);
        jpaUsuarioRepository.save(editor);

        mockMvc.perform(get("/dashboard").session(sessaoEditor)).andExpect(redirectedUrl("/login?error=inativo"));
        assertTrue(sessaoEditor.isInvalid());
    }

    @Test
    @DisplayName("Usuário com perfil rebaixado perde a sessão imediatamente na requisição seguinte")
    void sessaoDeContaComPerfilAlteradoEhEncerrada() throws Exception {
        MockHttpSession sessaoEditor = login(DataInitializer.EMAIL_EDITOR, DataInitializer.SENHA_DEMO);
        mockMvc.perform(get("/dashboard").session(sessaoEditor)).andExpect(status().isOk());

        UsuarioDataMapper editor = jpaUsuarioRepository.findByEmailIgnoreCase(DataInitializer.EMAIL_EDITOR).orElseThrow();
        editor.setPerfil(PerfilUsuario.VISUALIZADOR);
        jpaUsuarioRepository.save(editor);

        mockMvc.perform(novoAtivo("Tentativa apos rebaixamento").session(sessaoEditor))
                .andExpect(redirectedUrl("/login?error=permissao"));
        assertTrue(sessaoEditor.isInvalid());
        assertEquals(0, jpaAtivoRepository.count());
    }
}
