package br.edu.securedesk.core.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Redireciona falhas de autenticação para a tela de login,
 * distinguindo o usuário inativo (?error=inativo) de credenciais inválidas (?error=true).
 */
@Component
public class LoginFailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                        AuthenticationException exception) throws IOException {
        boolean inativo = exception instanceof DisabledException;
        response.sendRedirect(request.getContextPath() + (inativo ? "/login?error=inativo" : "/login?error=true"));
    }
}
