package com.cardosos.chat.internal;

import java.util.List;

/**
 * Documento Tecnico §741. A API do DeepSeek e do Gemini Flash sao ambas compativeis com
 * o formato da OpenAI, por isso trocar de fornecedor e mudar variaveis de ambiente, nao
 * codigo — e por isso e que esta interface existe em vez de se chamar o RestClient direto.
 */
public interface LlmClient {

    record ChatTurn(String role, String content) {}

    record LlmResponse(String reply, String model, int promptTokens, int completionTokens) {}

    /**
     * Nunca lanca. Devolve null se o modelo nao estiver configurado ou se a chamada
     * falhar — quem chama responde com indisponibilidade em vez de 500, e a pergunta
     * do visitante fica guardada na mesma.
     */
    LlmResponse complete(String systemPrompt, List<ChatTurn> history, String userMessage);
}
