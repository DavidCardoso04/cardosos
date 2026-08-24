package com.cardosos.auth.internal;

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
                        // O callback do OAuth e chamado pelo browser vindo do proprio
                        // servico, sem cabecalho nenhum — nao pode exigir token. Fica
                        // protegido pelo `state` gerado no authorize-url, que so quem
                        // pediu conhece (OAuthAdminController).
                        .requestMatchers(HttpMethod.GET, "/api/v1/admin/oauth/*/callback").permitAll()
                        .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/contact", "/api/v1/chat").permitAll()
                        // O webhook autentica-se pela assinatura HMAC do corpo, nao por token
                        // (GithubWebhookController). Sem esta linha levava 403 antes de chegar la.
                        .requestMatchers(HttpMethod.POST, "/webhooks/github").permitAll()
                        .requestMatchers("/api/v1/**", "/actuator/health").permitAll()
                        .anyRequest().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt
                        .decoder(jwtDecoder)
                        .jwtAuthenticationConverter(converter)));

        return http.build();
    }

    private CorsConfigurationSource corsSource() {
        CorsConfiguration config = new CorsConfiguration();
        // §439 do Documento Técnico. Em produção junta-se https://cardosos.dev.
        config.setAllowedOrigins(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
