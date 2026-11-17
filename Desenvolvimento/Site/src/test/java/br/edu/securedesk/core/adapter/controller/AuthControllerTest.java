package br.edu.securedesk.core.adapter.controller;

import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.infrastructure.DataInitializer;
import br.edu.securedesk.core.infrastructure.persistence.JpaUsuarioRepository;
import br.edu.securedesk.core.infrastructure.persistence.UsuarioDataMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de integração da autenticação real (Spring Security) com a exigência de sessão LIGADA,
 * como em dev/prod: proteção das rotas, login local, auto-cadastro de múltiplos perfis,
 * bloqueio de usuário inativo, sessão no layout, logout e login com Google (OIDC simulado).
 */
@SpringBootTest(properties = "securedesk.security.exigir-autenticacao=true")
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JpaUsuarioRepository jpaUsuarioRepository;

    @Autowired
    private DataInitializer dataInitializer;

    @BeforeEach
    void setUp() {
        jpaUsuarioRepository.deleteAll();
        dataInitializer.garantirUsuariosPadrao();
    }

    private static MockHttpServletRequestBuilder registro(String nome, String sobrenome, String email,
                                                         String senha, String confirmarSenha, String perfil) {
        MockHttpServletRequestBuilder requisicao = post("/registro")
                .param("nome", nome)
                .param("sobrenome", sobrenome)
                .param("nomeEmpresa", "")   // em branco: entra na empresa de demonstração com o perfil escolhido
                .param("email", email)
                .param("senha", senha)
                .param("confirmarSenha", confirmarSenha)
                .param("consentimentoLgpd", "true");
        return perfil != null ? requisicao.param("perfil", perfil) : requisicao;
    }

    private MockHttpSession login(String email, String senha) throws Exception {
        MvcResult resultado = mockMvc.perform(formLogin("/login").userParameter("email").user(email).password(senha))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(authenticated().withUsername(email))
                .andReturn();
        return (MockHttpSession) resultado.getRequest().getSession(false);
    }

    @Test
    @DisplayName("Telas internas exigem sessão: anônimo é redirecionado para /login; landing e login seguem públicos")
    void deveProtegerRotasInternas() throws Exception {
        for (String rota : new String[]{"/dashboard", "/ativos", "/diagnostico", "/acompanhamento",
                "/governanca", "/compliance", "/configuracoes"}) {
            mockMvc.perform(get(rota))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
        mockMvc.perform(post("/configuracoes/empresa").param("nomeEmpresa", "Invasor"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/login")).andExpect(status().isOk());
        mockMvc.perform(get("/css/styles.css")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("GET /login exibe formulários de login e registro conectados e o botão do Google no fluxo OAuth2")
    void deveExibirTelaDeLoginConectada() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("core/login"))
                .andExpect(content().string(containsString("id=\"loginForm\"")))
                .andExpect(content().string(containsString("id=\"registerForm\"")))
                .andExpect(content().string(containsString("action=\"/registro\"")))
                .andExpect(content().string(containsString("name=\"confirmarSenha\"")))
                .andExpect(content().string(containsString("name=\"consentimentoLgpd\"")))
                .andExpect(content().string(containsString("value=\"VISUALIZADOR\"")))
                .andExpect(content().string(containsString("href=\"/oauth2/authorization/google\"")));

        mockMvc.perform(get("/login").param("error", "true"))
                .andExpect(content().string(containsString("E-mail ou senha inválidos")));
        mockMvc.perform(get("/login").param("error", "inativo"))
                .andExpect(content().string(containsString("Este usuário está inativo")));
        mockMvc.perform(get("/login").param("logout", "true"))
                .andExpect(content().string(containsString("Você saiu da plataforma")));
        mockMvc.perform(get("/login").param("registrado", "true"))
                .andExpect(content().string(containsString("Conta criada com sucesso")));
    }

    @Test
    @DisplayName("GET /oauth2/authorization/google inicia o fluxo OAuth2 redirecionando para o Google")
    void deveIniciarFluxoGoogle() throws Exception {
        mockMvc.perform(get("/oauth2/authorization/google"))
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string("Location", containsString("accounts.google.com")))
                .andExpect(header().string("Location", containsString("scope=openid")));
    }

    @Test
    @DisplayName("Login local com os usuários semeados (admin, editor, visualizador) autentica com a role do perfil")
    void deveAutenticarUsuariosSemeados() throws Exception {
        assertEquals(3, jpaUsuarioRepository.count());

        mockMvc.perform(formLogin("/login").userParameter("email")
                        .user(DataInitializer.EMAIL_ADMIN).password(DataInitializer.SENHA_DEMO))
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(authenticated().withRoles("ADMINISTRADOR"));
        mockMvc.perform(formLogin("/login").userParameter("email")
                        .user(DataInitializer.EMAIL_EDITOR).password(DataInitializer.SENHA_DEMO))
                .andExpect(authenticated().withRoles("EDITOR"));
        mockMvc.perform(formLogin("/login").userParameter("email")
                        .user(DataInitializer.EMAIL_VISUALIZADOR).password(DataInitializer.SENHA_DEMO))
                .andExpect(authenticated().withRoles("VISUALIZADOR"));
    }

    @Test
    @DisplayName("Senha errada ou e-mail desconhecido não autenticam e voltam para /login?error")
    void naoDeveAutenticarCredenciaisInvalidas() throws Exception {
        mockMvc.perform(formLogin("/login").userParameter("email")
                        .user(DataInitializer.EMAIL_ADMIN).password("senha-errada"))
                .andExpect(redirectedUrl("/login?error=true"))
                .andExpect(unauthenticated());
        mockMvc.perform(formLogin("/login").userParameter("email")
                        .user("ninguem@innovatech.com.br").password(DataInitializer.SENHA_DEMO))
                .andExpect(redirectedUrl("/login?error=true"))
                .andExpect(unauthenticated());
    }

    @Test
    @DisplayName("POST /registro cria usuários de perfis diferentes e cada um entra com a própria senha")
    void deveRegistrarMultiplosUsuariosDePerfisDiferentes() throws Exception {
        mockMvc.perform(registro("Marina", "Costa", "marina@pme.com.br", "Senha@Marina1", "Senha@Marina1", "ADMINISTRADOR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?registrado=true"))
                .andExpect(flash().attribute("sucesso", containsString("marina@pme.com.br")));
        mockMvc.perform(registro("Otávio", "Reis", "Otavio@PME.com.br", "Senha@Otavio1", "Senha@Otavio1", "EDITOR"))
                .andExpect(redirectedUrl("/login?registrado=true"));
        mockMvc.perform(registro("Lívia", "Prado", "livia@pme.com.br", "Senha@Livia12", "Senha@Livia12", "VISUALIZADOR"))
                .andExpect(redirectedUrl("/login?registrado=true"));
        // Sem o campo perfil, o padrão do auto-cadastro é ADMINISTRADOR.
        mockMvc.perform(registro("Paulo", "Nunes", "paulo@pme.com.br", "Senha@Paulo12", "Senha@Paulo12", null))
                .andExpect(redirectedUrl("/login?registrado=true"));

        assertEquals(7, jpaUsuarioRepository.count());
        UsuarioDataMapper otavio = jpaUsuarioRepository.findByEmailIgnoreCase("otavio@pme.com.br").orElseThrow();
        assertEquals(PerfilUsuario.EDITOR, otavio.getPerfil());
        assertEquals(1L, otavio.getEmpresaId());
        assertTrue(otavio.isAtivo());
        assertTrue(otavio.isConsentimentoLgpdAceito());
        assertNotEquals("Senha@Otavio1", otavio.getSenhaHash());
        assertTrue(otavio.getSenhaHash().startsWith("$2"));
        assertEquals(PerfilUsuario.ADMINISTRADOR,
                jpaUsuarioRepository.findByEmailIgnoreCase("paulo@pme.com.br").orElseThrow().getPerfil());

        mockMvc.perform(formLogin("/login").userParameter("email").user("marina@pme.com.br").password("Senha@Marina1"))
                .andExpect(authenticated().withRoles("ADMINISTRADOR"));
        mockMvc.perform(formLogin("/login").userParameter("email").user("otavio@pme.com.br").password("Senha@Otavio1"))
                .andExpect(authenticated().withRoles("EDITOR"));
        mockMvc.perform(formLogin("/login").userParameter("email").user("livia@pme.com.br").password("Senha@Livia12"))
                .andExpect(authenticated().withRoles("VISUALIZADOR"));
        // A senha de um usuário não serve para outro.
        mockMvc.perform(formLogin("/login").userParameter("email").user("livia@pme.com.br").password("Senha@Marina1"))
                .andExpect(unauthenticated());
    }

    @Test
    @DisplayName("POST /registro rejeita confirmação divergente, e-mail duplicado, senha curta e falta de consentimento LGPD")
    void deveValidarRegistro() throws Exception {
        mockMvc.perform(registro("Ana", "Lima", "ana@pme.com.br", "Senha@12345", "Outra@12345", "EDITOR"))
                .andExpect(redirectedUrl("/login?registro=erro"))
                .andExpect(flash().attribute("erro", containsString("confirmação de senha")));

        mockMvc.perform(registro("Ana", "Lima", DataInitializer.EMAIL_ADMIN, "Senha@12345", "Senha@12345", "EDITOR"))
                .andExpect(redirectedUrl("/login?registro=erro"))
                .andExpect(flash().attribute("erro", containsString("Já existe um usuário")));

        mockMvc.perform(registro("Ana", "Lima", "ana@pme.com.br", "curta", "curta", "EDITOR"))
                .andExpect(redirectedUrl("/login?registro=erro"))
                .andExpect(flash().attribute("erro", containsString("mínimo 8 caracteres")));

        mockMvc.perform(post("/registro")
                        .param("nome", "Ana").param("email", "ana@pme.com.br")
                        .param("senha", "Senha@12345").param("confirmarSenha", "Senha@12345"))
                .andExpect(redirectedUrl("/login?registro=erro"))
                .andExpect(flash().attribute("erro", containsString("LGPD")));

        assertTrue(jpaUsuarioRepository.findByEmailIgnoreCase("ana@pme.com.br").isEmpty());
        assertEquals(3, jpaUsuarioRepository.count());
    }

    @Test
    @DisplayName("Usuário inativo não entra, mesmo com a senha correta, e recebe a mensagem específica")
    void deveBloquearUsuarioInativo() throws Exception {
        UsuarioDataMapper editor = jpaUsuarioRepository.findByEmailIgnoreCase(DataInitializer.EMAIL_EDITOR).orElseThrow();
        editor.setAtivo(false);
        jpaUsuarioRepository.save(editor);

        mockMvc.perform(formLogin("/login").userParameter("email")
                        .user(DataInitializer.EMAIL_EDITOR).password(DataInitializer.SENHA_DEMO))
                .andExpect(redirectedUrl("/login?error=inativo"))
                .andExpect(unauthenticated());
    }

    @Test
    @DisplayName("Layout exibe o usuário da sessão (nome, perfil, iniciais) e o botão Sair; logout encerra a sessão")
    void deveExibirUsuarioLogadoNoLayoutEEncerrarSessao() throws Exception {
        mockMvc.perform(registro("Marina", "Costa", "marina@pme.com.br", "Senha@Marina1", "Senha@Marina1", "VISUALIZADOR"));
        MockHttpSession sessao = login("marina@pme.com.br", "Senha@Marina1");

        mockMvc.perform(get("/dashboard").session(sessao))
                .andExpect(status().isOk())
                .andExpect(model().attribute("usuarioNome", "Marina Costa"))
                .andExpect(model().attribute("usuarioEmail", "marina@pme.com.br"))
                .andExpect(model().attribute("usuarioPerfil", "Visualizador"))
                .andExpect(model().attribute("usuarioAvatar", "MC"))
                .andExpect(content().string(containsString("Marina Costa")))
                .andExpect(content().string(containsString("action=\"/logout\"")))
                .andExpect(content().string(containsString("Trocar de usuário")))
                .andExpect(content().string(not(containsString("Gabriel Andrew"))));

        // Outra sessão, outro usuário: cada um vê os próprios dados.
        MockHttpSession sessaoAdmin = login(DataInitializer.EMAIL_ADMIN, DataInitializer.SENHA_DEMO);
        mockMvc.perform(get("/configuracoes").session(sessaoAdmin))
                .andExpect(model().attribute("usuarioNome", "Gabriel Andrew"))
                .andExpect(model().attribute("usuarioPerfil", "Administrador"));

        mockMvc.perform(post("/logout").session(sessao))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
        assertTrue(sessao.isInvalid());
        mockMvc.perform(get("/dashboard").session(sessaoAdmin)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Sessão autenticada pelo Google (OIDC simulado) acessa as telas e o layout mostra o usuário vinculado ao e-mail")
    void deveAceitarSessaoGoogleOidc() throws Exception {
        mockMvc.perform(get("/dashboard")
                        .with(oidcLogin().idToken(token -> token.claim("email", DataInitializer.EMAIL_EDITOR))))
                .andExpect(status().isOk())
                .andExpect(model().attribute("usuarioAutenticado", true))
                .andExpect(model().attribute("usuarioNome", "Editor Demo"))
                .andExpect(model().attribute("usuarioPerfil", "Editor"));
    }
}
