package com.cardosos.chat.web.dto;

public record ChatResponse(String reply, String sessionKey, Meta meta) {

    /** Contrato do Documento Tecnico §884. */
    public record Meta(String model, long latencyMs, long remainingToday) {}
}
