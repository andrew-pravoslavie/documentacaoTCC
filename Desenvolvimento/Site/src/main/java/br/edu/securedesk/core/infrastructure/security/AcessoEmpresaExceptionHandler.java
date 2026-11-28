package br.edu.securedesk.core.infrastructure.security;

import br.edu.securedesk.core.domain.AcessoEmpresaNegadoException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.io.IOException;

/**
 * Traduz violações de isolamento multiempresa (RN04) para HTTP 404 Not Found.
 */
@ControllerAdvice
public class AcessoEmpresaExceptionHandler {

    @ExceptionHandler(AcessoEmpresaNegadoException.class)
    public void tratarAcessoEmpresaNegado(AcessoEmpresaNegadoException ex, HttpServletResponse response) throws IOException {
        response.sendError(HttpStatus.NOT_FOUND.value(), ex.getMessage());
    }
}
