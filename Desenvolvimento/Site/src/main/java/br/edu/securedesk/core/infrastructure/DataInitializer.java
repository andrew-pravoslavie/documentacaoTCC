package br.edu.securedesk.core.infrastructure;

import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.domain.Usuario;
import br.edu.securedesk.core.usecase.boundary.output.UsuarioGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Seeder de usuários de demonstração: garante, ao subir a aplicação, que existam em tb_usuario_clean
 * o administrador padrão e um usuário de cada perfil para testar o controle de acesso.
 * Usuários já existentes nunca são alterados. Desligue com {@code securedesk.seed.usuarios-demo=false}.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    public static final String SENHA_DEMO = "12345678";
    public static final String EMAIL_ADMIN = "admin@innovatech.com.br";
    public static final String EMAIL_EDITOR = "editor@innovatech.com.br";
    public static final String EMAIL_VISUALIZADOR = "visualizador@innovatech.com.br";

    private static final Long EMPRESA_PADRAO_ID = 1L;

    private final UsuarioGateway usuarioGateway;
    private final PasswordEncoder passwordEncoder;
    private final boolean seedHabilitado;
    private final String versaoTermos;

    public DataInitializer(UsuarioGateway usuarioGateway, PasswordEncoder passwordEncoder,
                           @Value("${securedesk.seed.usuarios-demo:true}") boolean seedHabilitado,
                           @Value("${securedesk.legal.versao:0.1}") String versaoTermos) {
        this.versaoTermos = versaoTermos;
        this.usuarioGateway = usuarioGateway;
        this.passwordEncoder = passwordEncoder;
        this.seedHabilitado = seedHabilitado;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (seedHabilitado) {
            garantirUsuariosPadrao();
        }
    }

    @Transactional
    public void garantirUsuariosPadrao() {
        garantir(EMAIL_ADMIN, "SecureDesk", "User", PerfilUsuario.ADMINISTRADOR);
        garantir(EMAIL_EDITOR, "Editor", "Demo", PerfilUsuario.EDITOR);
        garantir(EMAIL_VISUALIZADOR, "Visualizador", "Demo", PerfilUsuario.VISUALIZADOR);
    }

    private void garantir(String email, String nome, String sobrenome, PerfilUsuario perfil) {
        if (usuarioGateway.existePorEmail(email)) {
            return;
        }
        Usuario usuario = new Usuario(null, EMPRESA_PADRAO_ID, nome, sobrenome, email,
                passwordEncoder.encode(SENHA_DEMO), perfil, true, true, LocalDateTime.now());
        // Contas fictícias de demonstração: já nascem com o aceite da versão vigente, sem IP de origem.
        usuario.registrarAceiteTermos(versaoTermos, null);
        usuarioGateway.salvar(usuario);
    }
}
