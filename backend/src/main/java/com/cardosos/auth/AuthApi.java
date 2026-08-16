package com.cardosos.auth;

import org.springframework.modulith.NamedInterface;

/**
 * Superfície pública do módulo auth. Está vazia de propósito: a validação do token é
 * feita pelo filtro do Spring Security, não por chamadas de outros módulos. Existe para
 * que o Modulith documente a fronteira e para que qualquer necessidade futura entre por
 * aqui, não por dentro do módulo.
 */
@NamedInterface("auth-api")
public interface AuthApi {
}
