package com.cardosos.chat.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        /**
         * Gerada no browser com crypto.randomUUID(). Validada em formato e comprimento
         * para nao virar vetor de crescimento descontrolado da tabela nem de injecao.
         */
        @NotBlank @Size(min = 8, max = 64) @Pattern(regexp = "[A-Za-z0-9-]+") String sessionKey,
        @NotBlank @Size(max = 1000) String message,
        @Pattern(regexp = "pt|en") String locale) {
}
