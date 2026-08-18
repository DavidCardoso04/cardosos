package com.cardosos.chat.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
class DeepSeekClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekClient.class);

    private final RestClient client;
    private final String apiKey;
    private final String model;
    private final int maxTokens;

    DeepSeekClient(RestClient.Builder builder,
                   @Value("${llm.api-key:}") String apiKey,
                   @Value("${llm.base-url:https://api.deepseek.com}") String baseUrl,
                   @Value("${llm.model:deepseek-chat}") String model,
                   @Value("${llm.max-tokens:500}") int maxTokens) {
        this.client = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.model = model;
        this.maxTokens = maxTokens;
    }

    boolean isConfigured() {
        return !apiKey.isBlank();
    }

    @Override
    public LlmResponse complete(String systemPrompt, List<ChatTurn> history, String userMessage) {
        if (!isConfigured()) {
            log.warn("LLM sem chave configurada — pedido de chat nao enviado");
            return null;
        }

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        history.forEach(turn -> messages.add(Map.of("role", turn.role(), "content", turn.content())));
        // A pergunta do visitante entra SEMPRE como mensagem separada, nunca concatenada
        // ao system prompt (§772). E isto que impede que uma pergunta reescreva as regras.
        messages.add(Map.of("role", "user", "content", userMessage));

        try {
            Map<String, Object> body = client.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "model", model,
                            "messages", messages,
                            "max_tokens", maxTokens,
                            // Temperatura baixa de proposito: queremos fidelidade ao
                            // contexto, nao criatividade. Um assistente de portfolio que
                            // inventa e pior do que nao existir.
                            "temperature", 0.3))
                    .retrieve()
                    .body(Map.class);

            return parse(body);
        } catch (Exception e) {
            log.error("Falha ao chamar o modelo", e);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private LlmResponse parse(Map<String, Object> body) {
        if (body == null) {
            return null;
        }
        List<Map<String, Object>> choices = (List<Map<String, Object>>) body.get("choices");
        if (choices == null || choices.isEmpty()) {
            log.error("Resposta do modelo sem choices: {}", body);
            return null;
        }
        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        String reply = message == null ? null : (String) message.get("content");
        if (reply == null || reply.isBlank()) {
            log.error("Resposta do modelo sem conteudo");
            return null;
        }

        Map<String, Object> usage = (Map<String, Object>) body.get("usage");
        int prompt = usage == null ? 0 : toInt(usage.get("prompt_tokens"));
        int completion = usage == null ? 0 : toInt(usage.get("completion_tokens"));
        String usedModel = body.get("model") instanceof String m ? m : model;

        return new LlmResponse(reply.trim(), usedModel, prompt, completion);
    }

    private static int toInt(Object value) {
        return value instanceof Number n ? n.intValue() : 0;
    }
}
