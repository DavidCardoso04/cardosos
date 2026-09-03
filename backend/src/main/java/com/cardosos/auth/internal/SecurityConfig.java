package com.cardosos.auth.internal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Vive em auth.internal, não em shared: a configuração de segurança é matéria do módulo
 * auth, e mantê-la aqui evita que outro módulo dependa dos internos deste.
 *
 * É pública para os testes de fatia web de outros módulos poderem importá-la e exercer
 * as regras de autorização a sério — sem isso, um @WebMvcTest não carrega esta cadeia de
 * filtros e qualquer teste de "isto está protegido?" passa sem testar nada.
 */
// @EnableWebSecurity explícito para a classe ser autossuficiente: traz o HttpSecurity
// de que o filterChain precisa. Sem isto, funciona na aplicação (a auto-configuração
// trata do assunto) mas rebenta quando um @WebMvcTest a importa isolada.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final List<String> corsOrigins;

    SecurityConfig(@Value("${app.cors-origins:}") List<String> corsOrigins) {
        this.corsOrigins = corsOrigins;
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http, JwtDecoder jwtDecoder) throws Exception {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("role");
        authorities.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);

        http
                .cors(cors -> cors.configurationSource(corsSource()))
                // API sem sessão nem formulário: CSRF não se aplica, o token é que autentica.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        // O webhook autentica-se pela assinatura HMAC do corpo, nao por token
                        // (GithubWebhookController). Sem esta linha levava 403 antes de chegar la.
                        .requestMatchers(HttpMethod.POST, "/webhooks/github").permitAll()
                        // Tudo o resto em /api/v1 e publico (leitura do portfolio, auth,
                        // contacto, chat). Consequencia a ter em conta: um endpoint novo fora
                        // de /admin nasce publico — o que precisar de token vai para /admin.
                        .requestMatchers("/api/v1/**", "/actuator/health").permitAll()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt
                        .decoder(jwtDecoder)
                        .jwtAuthenticationConverter(converter)));

        return http.build();
    }

    private CorsConfigurationSource corsSource() {
        CorsConfiguration config = new CorsConfiguration();
        // §439 do Documento Técnico. Vem de app.cors-origins e em produção fica vazio:
        // o browser nunca chama esta API — fala com o Next, que a chama por dentro da
        // rede. Estava fixo em localhost:3000 com um comentário a prometer que alguém
        // se lembraria de acrescentar o domínio.
        config.setAllowedOrigins(corsOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
