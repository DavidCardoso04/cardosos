package com.cardosos.shared.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

import java.util.List;

/**
 * ETags nos endpoints de leitura publica. O ShallowEtagHeaderFilter calcula o hash do
 * corpo JA gerado: poupa largura de banda, nao trabalho de servidor. E a escolha
 * proporcional aqui — o trabalho pesado ja e evitado pelo revalidate do Next.
 */
@Configuration
class EtagConfig {

    @Bean
    FilterRegistrationBean<ShallowEtagHeaderFilter> etagFilter() {
        var registration = new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
        // So nos endpoints de leitura publica. Nunca em /chat (cada resposta e diferente,
        // o ETag so gastaria CPU a fazer hash de coisas que nunca repetem) nem em /admin
        // (dados por sessao — um ETag partilhado entre pedidos autenticados e uma forma
        // de servir a um utilizador o corpo calculado para outro).
        registration.setUrlPatterns(List.of("/api/v1/projects/*", "/api/v1/experience", "/api/v1/stack"));
        registration.setName("etagFilter");
        return registration;
    }
}
