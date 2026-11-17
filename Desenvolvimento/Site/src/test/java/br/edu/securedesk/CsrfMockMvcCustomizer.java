package br.edu.securedesk;

import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.setup.ConfigurableMockMvcBuilder;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Faz todo MockMvc da suíte enviar um token CSRF válido por padrão, como um navegador que submete os
 * formulários Thymeleaf. Os testes que verificam a proteção em si sobrescrevem com
 * {@code csrf().useInvalidToken()}.
 */
@Component
public class CsrfMockMvcCustomizer implements MockMvcBuilderCustomizer {

    @Override
    public void customize(ConfigurableMockMvcBuilder<?> builder) {
        builder.defaultRequest(get("/").with(csrf()));
    }
}
