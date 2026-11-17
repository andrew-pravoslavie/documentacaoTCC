package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.infrastructure.persistence.JpaUsuarioRepository;
import br.edu.securedesk.core.infrastructure.persistence.UsuarioDataMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Login com Google mockado: a chamada ao provedor é substituída por um delegate que devolve o perfil
 * da conta, exercitando de verdade o vínculo/provisionamento em tb_usuario_clean (H2), sem rede.
 */
@SpringBootTest
class GoogleOAuth2LoginTest {

    @Autowired
    private GoogleUsuarioProvisioner provisioner;

    @Autowired
    private JpaUsuarioRepository jpaUsuarioRepository;

    @BeforeEach
    void setUp() {
        jpaUsuarioRepository.deleteAll();
    }

    private static OidcUser contaGoogle(String email, String nome, String sobrenome) {
        OidcIdToken.Builder token = OidcIdToken.withTokenValue("id-token-de-teste")
                .subject("google-sub-123")
                .claim("email", email);
        if (nome != null) {
            token.claim("given_name", nome);
        }
        if (sobrenome != null) {
            token.claim("family_name", sobrenome);
        }
        return new DefaultOidcUser(List.of(), token.build());
    }

    private OidcUser entrarComGoogle(OidcUser conta) {
        return new CustomOidcUserService(requisicao -> conta, provisioner).loadUser(null);
    }

    @Test
    @DisplayName("Primeiro login com Google provisiona usuário ativo na empresa padrão com senha BCrypt aleatória")
    void deveProvisionarUsuarioNoPrimeiroLogin() {
        OidcUser autenticado = entrarComGoogle(contaGoogle("Helena.Duarte@gmail.com", "Helena", "Duarte"));

        UsuarioDataMapper usuario = jpaUsuarioRepository.findByEmailIgnoreCase("helena.duarte@gmail.com").orElseThrow();
        assertEquals("Helena", usuario.getNome());
        assertEquals("Duarte", usuario.getSobrenome());
        assertEquals(1L, usuario.getEmpresaId());
        assertEquals(PerfilUsuario.EDITOR, usuario.getPerfil());
        assertTrue(usuario.isAtivo());
        assertTrue(usuario.getSenhaHash().startsWith("$2"));

        assertEquals("Helena.Duarte@gmail.com", autenticado.getName());
        assertEquals(List.of("ROLE_EDITOR"),
                autenticado.getAuthorities().stream().map(Object::toString).toList());
    }

    @Test
    @DisplayName("Login com Google de e-mail já cadastrado reaproveita o usuário e o perfil, sem duplicar nem trocar a senha")
    void deveReaproveitarUsuarioExistente() {
        jpaUsuarioRepository.save(UsuarioDataMapper.builder()
                .empresaId(1L).nome("Rafael").sobrenome("Melo").email("rafael@innovatech.com.br")
                .senhaHash("$2a$10$hashOriginalDoCadastroLocal").perfil(PerfilUsuario.ADMINISTRADOR).build());

        OidcUser primeiro = entrarComGoogle(contaGoogle("rafael@innovatech.com.br", "Rafa", "M."));
        entrarComGoogle(contaGoogle("RAFAEL@innovatech.com.br", "Rafa", "M."));

        assertEquals(1, jpaUsuarioRepository.count());
        UsuarioDataMapper usuario = jpaUsuarioRepository.findByEmailIgnoreCase("rafael@innovatech.com.br").orElseThrow();
        assertEquals("Rafael", usuario.getNome());
        assertEquals("$2a$10$hashOriginalDoCadastroLocal", usuario.getSenhaHash());
        assertEquals(List.of("ROLE_ADMINISTRADOR"),
                primeiro.getAuthorities().stream().map(Object::toString).toList());
    }

    @Test
    @DisplayName("Usuário inativo é barrado no login com Google com o erro usuario_inativo")
    void deveBloquearUsuarioInativo() {
        jpaUsuarioRepository.save(UsuarioDataMapper.builder()
                .empresaId(1L).nome("Carla").email("carla@innovatech.com.br")
                .senhaHash("$2a$10$hash").perfil(PerfilUsuario.EDITOR).ativo(false).build());

        OAuth2AuthenticationException erro = assertThrows(OAuth2AuthenticationException.class,
                () -> entrarComGoogle(contaGoogle("carla@innovatech.com.br", "Carla", null)));

        assertEquals(GoogleUsuarioProvisioner.ERRO_USUARIO_INATIVO, erro.getError().getErrorCode());
    }

    @Test
    @DisplayName("Conta sem nome no perfil usa a parte local do e-mail; fluxo OAuth2 puro também provisiona")
    void deveProvisionarPeloFluxoOAuth2SemOidc() {
        OAuth2User conta = new DefaultOAuth2User(List.of(), Map.of("sub", "42", "email", "suporte@pme.com.br"), "sub");

        OAuth2User autenticado = new CustomOAuth2UserService(requisicao -> conta, provisioner).loadUser(null);

        UsuarioDataMapper usuario = jpaUsuarioRepository.findByEmailIgnoreCase("suporte@pme.com.br").orElseThrow();
        assertEquals("suporte", usuario.getNome());
        assertNull(usuario.getSobrenome());
        assertEquals("suporte@pme.com.br", autenticado.getName());
    }

    @Test
    @DisplayName("Provedor que não informa o e-mail não cria usuário")
    void deveRecusarContaSemEmail() {
        OAuth2User conta = new DefaultOAuth2User(List.of(), Map.of("sub", "42"), "sub");

        assertThrows(OAuth2AuthenticationException.class,
                () -> new CustomOAuth2UserService(requisicao -> conta, provisioner).loadUser(null));
        assertEquals(0, jpaUsuarioRepository.count());
    }
}
