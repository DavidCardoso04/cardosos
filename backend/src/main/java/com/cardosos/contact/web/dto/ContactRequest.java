package com.cardosos.contact.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @Size(max = 200) String subject,
        @NotBlank @Size(max = 5000) String message,
        /**
         * Honeypot: campo escondido por CSS no formulário. Um humano nunca o vê, logo
         * nunca o preenche; a maioria dos bots preenche tudo o que encontra. Se vier
         * preenchido, a resposta é de sucesso na mesma — dizer "rejeitado" ensinaria o
         * bot a contornar. Ver §743 do Documento de Design.
         */
        String website) {

    public boolean looksLikeBot() {
        return website != null && !website.isBlank();
    }
}
