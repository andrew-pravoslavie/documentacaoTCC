package br.edu.securedesk.core.usecase.interactor;

import br.edu.securedesk.core.domain.AcessoEmpresaNegadoException;
import br.edu.securedesk.core.domain.Usuario;
import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.usecase.boundary.output.UsuarioGateway;
import br.edu.securedesk.core.usecase.model.UsuarioRequestModel;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure unit tests for {@link UsuarioInteractor} covering registration, email uniqueness,
 * company isolation, updates, activation toggle and deletion.
 */
class UsuarioInteractorTest {

    private UsuarioInteractor interactor;
    private InMemoryUsuarioGateway gateway;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        gateway = new InMemoryUsuarioGateway();
        passwordEncoder = new BCryptPasswordEncoder();
        interactor = new UsuarioInteractor(gateway, passwordEncoder);
    }

    private UsuarioRequestModel req(Long empresaId, String email, String senha, boolean ativo) {
        return new UsuarioRequestModel(
                "Nome",
                "Sobrenome",
                email,
                senha,
                PerfilUsuario.ADMINISTRADOR,
                ativo,
                true, // consentimento LGPD
                empresaId
        );
    }

    @Test
    @DisplayName("1) Cadastro cria hash BCrypt e persiste usuário")
    void cadastrarCriaHash() {
        UsuarioResponseModel resp = interactor.cadastrar(req(1L, "user@example.com", "secret123", true));
        assertNotNull(resp.id());
        Usuario stored = gateway.buscarPorId(resp.id()).orElseThrow();
        assertTrue(passwordEncoder.matches("secret123", stored.getSenhaHash()));
    }

    @Test
    @DisplayName("2) Cadastro bloqueia e-mail duplicado")
    void cadastrarEmailDuplicado() {
        interactor.cadastrar(req(1L, "dup@example.com", "pass1234", true));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> interactor.cadastrar(req(2L, "dup@example.com", "pass4567", true)));
        assertTrue(ex.getMessage().contains("Já existe um usuário cadastrado"));
    }

    @Test
    @DisplayName("3) Listar por empresa isolado por empresaId")
    void listarIsoladoPorEmpresa() {
        interactor.cadastrar(req(1L, "a@c1.com", "secret12", true));
        interactor.cadastrar(req(2L, "b@c2.com", "secret23", true));
        List<UsuarioResponseModel> c1 = interactor.listarPorEmpresa(1L);
        assertEquals(1, c1.size());
        assertEquals("a@c1.com", c1.get(0).email());
    }

    @Test
    @DisplayName("4) Atualizar preserva hash quando senha não informada")
    void atualizarMantemHash() {
        UsuarioResponseModel created = interactor.cadastrar(req(1L, "upd@example.com", "oldpass1", true));
        UsuarioResponseModel updated = interactor.atualizar(created.id(), 1L, new UsuarioRequestModel(
                "NomeNovo",
                "SobrenomeNovo",
                "upd@example.com",
                null, // sem senha nova
                PerfilUsuario.EDITOR,
                true,
                true,
                1L
        ));
        Usuario stored = gateway.buscarPorId(updated.id()).orElseThrow();
        assertTrue(passwordEncoder.matches("oldpass1", stored.getSenhaHash()));
        assertEquals("NomeNovo", stored.getNome());
        assertEquals(PerfilUsuario.EDITOR, stored.getPerfil());
    }

    @Test
    @DisplayName("5) Alternar status ativo/inativo")
    void alternarStatusAtivo() {
        UsuarioResponseModel created = interactor.cadastrar(req(1L, "toggle@example.com", "pass1234", true));
        UsuarioResponseModel after = interactor.alternarStatusAtivo(created.id(), 1L);
        assertFalse(after.ativo());
        after = interactor.alternarStatusAtivo(created.id(), 1L);
        assertTrue(after.ativo());
    }

    @Test
    @DisplayName("6) Exclusão remove usuário")
    void excluirUsuario() {
        UsuarioResponseModel created = interactor.cadastrar(req(1L, "del@example.com", "pass1234", true));
        interactor.excluir(created.id(), 1L);
        assertTrue(gateway.buscarPorId(created.id()).isEmpty());
    }

    @Test
    @DisplayName("7) Cadastro e atualização rejeitam senha com menos de 8 caracteres")
    void rejeitaSenhaMenorQue8Caracteres() {
        IllegalArgumentException exCadastro = assertThrows(IllegalArgumentException.class,
                () -> interactor.cadastrar(req(1L, "curta@example.com", "1234567", true)));
        assertTrue(exCadastro.getMessage().contains("8 caracteres"));

        UsuarioResponseModel created = interactor.cadastrar(req(1L, "valida@example.com", "Senha@123", true));
        IllegalArgumentException exAtualizar = assertThrows(IllegalArgumentException.class,
                () -> interactor.atualizar(created.id(), 1L, new UsuarioRequestModel(
                        "Nome", "Sobrenome", "valida@example.com", "1234567",
                        PerfilUsuario.EDITOR, true, false, 1L)));
        assertTrue(exAtualizar.getMessage().contains("8 caracteres"));
    }

    @Test
    @DisplayName("8) Consentimento LGPD padrão é false quando omitido no cadastro")
    void consentimentoLgpdPadraoFalse() {
        UsuarioRequestModel semLgpd = new UsuarioRequestModel(
                "Ana", "Silva", "ana@example.com", "Senha@123",
                PerfilUsuario.EDITOR, true, null, 1L);
        assertFalse(semLgpd.consentimentoLgpd());

        UsuarioResponseModel resp = interactor.cadastrar(semLgpd);
        assertFalse(resp.consentimentoLgpdAceito());
        assertFalse(UsuarioRequestModel.padrao(1L).consentimentoLgpd());
    }

    @Test
    @DisplayName("9) Operações com empresaId divergente lançam AcessoEmpresaNegadoException")
    void bloqueiaAcessoDeOutraEmpresa() {
        UsuarioResponseModel created = interactor.cadastrar(req(1L, "iso@example.com", "Senha@123", true));
        assertThrows(AcessoEmpresaNegadoException.class, () -> interactor.buscarPorId(created.id(), 2L));
        assertThrows(AcessoEmpresaNegadoException.class,
                () -> interactor.atualizar(created.id(), 2L, req(2L, "iso@example.com", null, true)));
        assertThrows(AcessoEmpresaNegadoException.class, () -> interactor.alternarStatusAtivo(created.id(), 2L));
        assertThrows(AcessoEmpresaNegadoException.class, () -> interactor.excluir(created.id(), 2L));
    }

    // ---------------------------------------------------------------------
    // In‑memory gateway implementation used by the tests
    // ---------------------------------------------------------------------
    private static class InMemoryUsuarioGateway implements UsuarioGateway {
        private final Map<Long, Usuario> store = new HashMap<>();
        private final AtomicLong idSeq = new AtomicLong(1);

        @Override
        public Usuario salvar(Usuario usuario) {
            if (usuario.getId() == null) {
                usuario.setId(idSeq.getAndIncrement());
            }
            store.put(usuario.getId(), usuario);
            return usuario;
        }

        @Override
        public Optional<Usuario> buscarPorId(Long id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public Optional<Usuario> buscarPorEmail(String email) {
            return store.values().stream()
                    .filter(u -> u.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        @Override
        public List<Usuario> listarPorEmpresa(Long empresaId) {
            List<Usuario> list = new ArrayList<>();
            for (Usuario u : store.values()) {
                if (Objects.equals(u.getEmpresaId(), empresaId)) {
                    list.add(u);
                }
            }
            return list;
        }

        @Override
        public boolean existePorEmail(String email) {
            return store.values().stream().anyMatch(u -> u.getEmail().equalsIgnoreCase(email));
        }

        @Override
        public void removerPorId(Long id) {
            store.remove(id);
        }
    }
}
