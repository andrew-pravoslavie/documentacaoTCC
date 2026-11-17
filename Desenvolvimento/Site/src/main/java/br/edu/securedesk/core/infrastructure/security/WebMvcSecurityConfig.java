package br.edu.securedesk.core.infrastructure.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registra a guarda de sessão/consentimento nas telas internas. Ficam de fora as páginas públicas,
 * a própria tela de consentimento, o logout e os recursos estáticos.
 */
@Configuration
public class WebMvcSecurityConfig implements WebMvcConfigurer {

    private final ConsentimentoInterceptor consentimentoInterceptor;

    public WebMvcSecurityConfig(ConsentimentoInterceptor consentimentoInterceptor) {
        this.consentimentoInterceptor = consentimentoInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(consentimentoInterceptor)
                .excludePathPatterns("/", "/login", "/registro", "/logout", "/termos", "/privacidade",
                        "/consentimento-lgpd", "/error", "/css/**", "/js/**", "/images/**", "/favicon.ico",
                        "/oauth2/**", "/login/oauth2/**");
    }
}
