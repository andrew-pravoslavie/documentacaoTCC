package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.core.domain.Usuario;
import br.edu.securedesk.core.usecase.boundary.output.UsuarioGateway;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Autenticação local (e-mail/senha): carrega o usuário de tb_usuario_clean via UsuarioGateway.
 * Usuários inativos são devolvidos como desabilitados, o que faz o Spring Security recusar o login.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioGateway usuarioGateway;

    public CustomUserDetailsService(UsuarioGateway usuarioGateway) {
        this.usuarioGateway = usuarioGateway;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioGateway.buscarPorEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
        return User.withUsername(usuario.getEmail())
                .password(usuario.getSenhaHash())
                .authorities(PerfilAuthorities.de(usuario.getPerfil()))
                .disabled(!usuario.isAtivo())
                .build();
    }
}
