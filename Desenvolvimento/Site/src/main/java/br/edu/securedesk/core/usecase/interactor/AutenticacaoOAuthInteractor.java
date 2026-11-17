package br.edu.securedesk.core.usecase.interactor;

import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.domain.Usuario;
import br.edu.securedesk.core.domain.UsuarioInativoException;
import br.edu.securedesk.core.usecase.boundary.input.AutenticacaoOAuthInputBoundary;
import br.edu.securedesk.core.usecase.boundary.output.UsuarioGateway;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Interactor do login com Google: reaproveita o cadastro existente (por e-mail) ou provisiona
 * automaticamente um novo usuário ativo na empresa padrão, com senha local aleatória (BCrypt)
 * — quem entra pelo Google não conhece nem precisa dessa senha.
 */
@Service
public class AutenticacaoOAuthInteractor implements AutenticacaoOAuthInputBoundary {

    static final Long EMPRESA_PADRAO_ID = 1L;
    /** Menor privilégio para contas criadas sem convite; um Administrador pode promover em /configuracoes. */
    static final PerfilUsuario PERFIL_PROVISIONADO = PerfilUsuario.EDITOR;

    private final UsuarioGateway usuarioGateway;
    private final PasswordEncoder passwordEncoder;

    public AutenticacaoOAuthInteractor(UsuarioGateway usuarioGateway, PasswordEncoder passwordEncoder) {
        this.usuarioGateway = usuarioGateway;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UsuarioResponseModel autenticarOuProvisionar(String email, String nome, String sobrenome) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O provedor de identidade não informou o e-mail da conta.");
        }
        String emailNormalizado = email.trim().toLowerCase();

        Optional<Usuario> existente = usuarioGateway.buscarPorEmail(emailNormalizado);
        if (existente.isPresent()) {
            if (!existente.get().isAtivo()) {
                throw new UsuarioInativoException(emailNormalizado);
            }
            return UsuarioResponseModel.fromDomain(existente.get());
        }

        String nomeEfetivo = (nome != null && !nome.isBlank())
                ? nome.trim()
                : emailNormalizado.substring(0, emailNormalizado.indexOf('@'));
        Usuario novo = new Usuario(null, EMPRESA_PADRAO_ID, nomeEfetivo,
                sobrenome != null && !sobrenome.isBlank() ? sobrenome.trim() : null,
                emailNormalizado, passwordEncoder.encode(UUID.randomUUID().toString()),
                PERFIL_PROVISIONADO, true, true, LocalDateTime.now());
        return UsuarioResponseModel.fromDomain(usuarioGateway.salvar(novo));
    }
}
