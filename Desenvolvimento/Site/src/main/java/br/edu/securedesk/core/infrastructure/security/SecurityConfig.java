package br.edu.securedesk.core.infrastructure.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Configuração do Spring Security: login por formulário (e-mail/senha em tb_usuario_clean),
 * login com Google (OAuth2 / OpenID Connect) e logout.
 *
 * <p>Com {@code securedesk.security.exigir-autenticacao=true} (padrão) só a landing page, a tela de login,
 * o auto-cadastro e os recursos estáticos são públicos. Os testes MockMvc de navegação desligam a
 * exigência em {@code src/test/resources/application.properties} para acessar as telas sem sessão.</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String[] ROTAS_PUBLICAS = {
            "/", "/login", "/registro", "/termos", "/privacidade", "/error",
            "/css/**", "/js/**", "/images/**", "/favicon.ico",
            "/oauth2/**", "/login/oauth2/**"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            @Value("${securedesk.security.exigir-autenticacao:true}") boolean exigirAutenticacao,
            LoginFailureHandler loginFailureHandler,
            CustomOAuth2UserService customOAuth2UserService,
            CustomOidcUserService customOidcUserService) throws Exception {
        http
            .authorizeHttpRequests(auth -> {
                auth.requestMatchers(ROTAS_PUBLICAS).permitAll();
                if (exigirAutenticacao) {
                    auth.anyRequest().authenticated();
                } else {
                    auth.anyRequest().permitAll();
                }
            })
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .defaultSuccessUrl("/dashboard", true)
                .failureHandler(loginFailureHandler)
                .permitAll()
            )
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true)
                .failureHandler(loginFailureHandler)
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(customOAuth2UserService)
                    .oidcUserService(customOidcUserService)
                )
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll()
            )
            // CSRF segue desativado como no protótipo: os formulários Thymeleaf ainda não enviam o token.
            .csrf(AbstractHttpConfigurer::disable)
            .headers(headers -> headers
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin)
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
