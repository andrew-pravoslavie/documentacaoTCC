package br.edu.securedesk.core.usecase.interactor;

import br.edu.securedesk.core.domain.Empresa;
import br.edu.securedesk.core.domain.PerfilUsuario;
import br.edu.securedesk.core.domain.Usuario;
import br.edu.securedesk.core.domain.UsuarioInativoException;
import br.edu.securedesk.core.usecase.boundary.input.AutenticacaoOAuthInputBoundary;
import br.edu.securedesk.core.usecase.boundary.input.EmpresaInputBoundary;
import br.edu.securedesk.core.usecase.boundary.output.UsuarioGateway;
import br.edu.securedesk.core.usecase.model.UsuarioResponseModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Interactor do login com Google: reaproveita o cadastro existente (por e-mail) ou provisiona
 * automaticamente um novo usuário ativo, com senha local aleatória (BCrypt)
 * — quem entra pelo Google não conhece nem precisa dessa senha.
 */
@Service
public class AutenticacaoOAuthInteractor implements AutenticacaoOAuthInputBoundary {

    /** Na empresa de demonstração: menor privilégio que ainda permite experimentar a plataforma. */
    static final PerfilUsuario PERFIL_NA_DEMONSTRACAO = PerfilUsuario.EDITOR;

    private final UsuarioGateway usuarioGateway;
    private final EmpresaInputBoundary empresaInputBoundary;
    private final PasswordEncoder passwordEncoder;
    private final boolean permitirEmpresaDemo;

    public AutenticacaoOAuthInteractor(UsuarioGateway usuarioGateway,
                                       EmpresaInputBoundary empresaInputBoundary,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${securedesk.registro.permitir-empresa-demo:true}") boolean permitirEmpresaDemo) {
        this.usuarioGateway = usuarioGateway;
        this.empresaInputBoundary = empresaInputBoundary;
        this.passwordEncoder = passwordEncoder;
        this.permitirEmpresaDemo = permitirEmpresaDemo;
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
        // Conta nova sem convite: na demonstração entra como Editor da empresa de demonstração; com a
        // demonstração desligada (produção), funda a própria empresa e é o seu Administrador.
        Long empresaId = permitirEmpresaDemo
                ? Empresa.ID_DEMONSTRACAO
                : empresaInputBoundary.criar("Empresa de " + nomeEfetivo).id();
        PerfilUsuario perfil = permitirEmpresaDemo ? PERFIL_NA_DEMONSTRACAO : PerfilUsuario.ADMINISTRADOR;
        // consentimentoLgpdAceito = false: o aceite dos termos é colhido na tela de consentimento (RN05).
        Usuario novo = new Usuario(null, empresaId, nomeEfetivo,
                sobrenome != null && !sobrenome.isBlank() ? sobrenome.trim() : null,
                emailNormalizado, passwordEncoder.encode(UUID.randomUUID().toString()),
                perfil, true, false, LocalDateTime.now());
        return UsuarioResponseModel.fromDomain(usuarioGateway.salvar(novo));
    }
}
