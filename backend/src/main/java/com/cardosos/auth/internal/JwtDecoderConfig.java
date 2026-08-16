package com.cardosos.auth.internal;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/**
 * Separado do SecurityConfig de propósito: assim os testes de fatia web podem importar
 * as regras de autorização reais (SecurityConfig) e substituir o JwtDecoder por um
 * mock, sem arrastar o JwtService e a chave HMAC para dentro do teste.
 */
@Configuration
class JwtDecoderConfig {

    @Bean
    JwtDecoder jwtDecoder(JwtService jwtService) {
        return jwtService.decoder();
    }
}
