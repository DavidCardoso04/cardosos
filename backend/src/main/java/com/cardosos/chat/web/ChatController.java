package com.cardosos.chat.web;

import com.cardosos.chat.domain.ChatMessage;
import com.cardosos.chat.internal.ChatRateLimiter;
import com.cardosos.chat.internal.ChatStore;
import com.cardosos.chat.internal.LlmClient;
import com.cardosos.chat.internal.PromptBuilder;
import com.cardosos.chat.web.dto.ChatRequest;
import com.cardosos.chat.web.dto.ChatResponse;
import com.cardosos.shared.web.ClientIp;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Sem @Transactional de proposito. A chamada ao modelo demora ate 30 segundos e nao pode
 * acontecer com uma ligacao a base de dados na mao — ver a nota no ChatStore, que e onde
 * as transacoes vivem agora.
 */
@RestController
class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatRateLimiter rateLimiter;
    private final ChatStore store;
    private final PromptBuilder promptBuilder;
    private final LlmClient llm;
    private final ClientIp clientIp;

    ChatController(ChatRateLimiter rateLimiter, ChatStore store, PromptBuilder promptBuilder,
                   LlmClient llm, ClientIp clientIp) {
        this.rateLimiter = rateLimiter;
        this.store = store;
        this.promptBuilder = promptBuilder;
        this.llm = llm;
        this.clientIp = clientIp;
    }

    @PostMapping("/api/v1/chat")
    ChatResponse ask(@Valid @RequestBody ChatRequest request, HttpServletRequest http) {
        String ipHash = clientIp.hashedFrom(http);

        if (!rateLimiter.allowGlobal()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "O assistente atingiu o limite diario de perguntas. Tenta amanha, ou usa o formulario de contacto.");
        }
        if (!rateLimiter.allowIp(ipHash)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                    "Demasiadas perguntas seguidas. Espera um pouco antes de continuar.");
        }

        // Gravada e confirmada antes de chamar o modelo: se a chamada falhar, a pergunta
        // fica registada e conta para o limite diario. Senao um modelo em baixo era
        // quota infinita.
        ChatStore.Pergunta pergunta = store.registarPergunta(
                request.sessionKey(), request.locale(), ipHash, request.message());

        long inicio = System.currentTimeMillis();
        LlmClient.LlmResponse resposta = llm.complete(
                promptBuilder.systemPrompt(), turnos(pergunta.historico()), request.message());
        long latencia = System.currentTimeMillis() - inicio;

        if (resposta == null) {
            log.warn("Modelo indisponivel — pergunta guardada, sem resposta");
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "O assistente esta indisponivel de momento. Tenta daqui a pouco, ou usa o formulario de contacto.");
        }

        store.registarResposta(pergunta.conversaId(), resposta.reply(), resposta.model(),
                resposta.promptTokens(), resposta.completionTokens(), (int) latencia);

        return new ChatResponse(resposta.reply(), request.sessionKey(),
                new ChatResponse.Meta(resposta.model(), latencia, rateLimiter.remainingToday()));
    }

    private List<LlmClient.ChatTurn> turnos(List<ChatMessage> historico) {
        return historico.stream()
                .map(m -> new LlmClient.ChatTurn("USER".equals(m.getRole()) ? "user" : "assistant", m.getContent()))
                .toList();
    }
}
