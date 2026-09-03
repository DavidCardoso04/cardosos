package com.cardosos.chat.internal;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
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
                   ClientHttpRequestFactoryBuilder<?> factoryBuilder,
                   HttpClientSettings settings,
                   @Value("${llm.api-key:}") String apiKey,
                   @Value("${llm.base-url:https://api.deepseek.com}") String baseUrl,
                   @Value("${llm.model:deepseek-chat}") String model,
                   @Value("${llm.max-tokens:500}") int maxTokens,
                   @Value("${llm.timeout-seconds:30}") int timeoutSeconds) {
        // O modelo demora mais do que qualquer outra API que chamamos, por isso tem o seu
        // proprio limite de leitura. Sem limite, um pedido pendurado ficava com a thread
        // do Tomcat para sempre — e o tecto diario de perguntas e igual ao pool de threads.
        this.client = builder
                .baseUrl(baseUrl)
                .requestFactory(factoryBuilder.build(settings.withReadTimeout(Duration.ofSeconds(timeoutSeconds))))
                .build();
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
            Completion body = client.post()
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
                    .body(Completion.class);

            return parse(body);
        } catch (Exception e) {
            log.error("Falha ao chamar o modelo", e);
            return null;
        }
    }

    private LlmResponse parse(Completion body) {
        if (body == null) {
            return null;
        }
        if (body.choices() == null || body.choices().isEmpty()) {
            log.error("Resposta do modelo sem choices: {}", body);
            return null;
        }
        Message message = body.choices().get(0).message();
        String reply = message == null ? null : message.content();
        if (reply == null || reply.isBlank()) {
            log.error("Resposta do modelo sem conteudo");
            return null;
        }

        Usage usage = body.usage() == null ? new Usage(0, 0) : body.usage();
        String usedModel = body.model() == null ? model : body.model();

        return new LlmResponse(reply.trim(), usedModel, usage.promptTokens(), usage.completionTokens());
    }

    // So os campos que lemos da resposta OpenAI-compatível; o resto e ignorado.
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Completion(String model, List<Choice> choices, Usage usage) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Choice(Message message) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Message(String content) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Usage(@JsonProperty("prompt_tokens") int promptTokens,
                 @JsonProperty("completion_tokens") int completionTokens) {
    }
}
