package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.core.domain.PerfilUsuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

/**
 * Converte o perfil de acesso da PME (RF02) na authority do Spring Security (ROLE_ADMINISTRADOR etc.).
 */
final class PerfilAuthorities {

    private PerfilAuthorities() {
    }

    static List<GrantedAuthority> de(PerfilUsuario perfil) {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }
}
