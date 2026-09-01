package com.cardosos.chat.internal;

import com.cardosos.chat.domain.ChatConversation;
import com.cardosos.chat.domain.ChatConversationRepository;
import com.cardosos.chat.domain.ChatMessage;
import com.cardosos.chat.domain.ChatMessageRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * As escritas do chat, cada uma na sua transacao curta.
 *
 * Existe por causa de um defeito: o ChatController inteiro era @Transactional e a
 * chamada ao modelo — ate 30 segundos — acontecia la dentro. Duas consequencias, ambas
 * ms:
 *
 *  - uma ligacao do pool ficava presa durante a chamada externa. Com o pool a 10, dez
 *    perguntas ao mesmo tempo deixavam o site inteiro sem ligacoes.
 *  - quando o modelo falhava, a excecao desfazia a transacao, e com ela a gravacao da
 *    pergunta e o incremento do limite. O comentario do metodo prometia o contrario:
 *    "conta para o limite diario — senao um modelo em baixo transformava-se em quota
 *    infinita". Era exatamente isso que acontecia.
 *
 * Agora a pergunta e gravada e confirmada antes de o modelo ser chamado, e a resposta
 * e gravada depois, noutra transacao.
 */
@Component
public class ChatStore {

    private final ChatConversationRepository conversations;
    private final ChatMessageRepository messages;

    ChatStore(ChatConversationRepository conversations, ChatMessageRepository messages) {
        this.conversations = conversations;
        this.messages = messages;
    }

    /** A conversa e o que ja se disse nela, antes de a pergunta nova entrar. */
    public record Pergunta(UUID conversaId, List<ChatMessage> historico) {
    }

    /**
     * Abre ou reencontra a conversa e grava a pergunta. Confirma antes de sair.
     *
     * O historico e lido ANTES da gravacao: senao a pergunta que estamos a fazer ia ao
     * modelo duas vezes, uma no historico e outra como pergunta.
     */
    @Transactional
    public Pergunta registarPergunta(String sessionKey, String locale, String ipHash, String pergunta) {
        ChatConversation conversa = conversations.findBySessionKey(sessionKey)
                .orElseGet(() -> conversations.save(new ChatConversation(sessionKey, locale, ipHash)));
        conversa.touch();
        conversations.save(conversa);

        List<ChatMessage> historico = historicoRecente(conversa.getId());
        messages.save(ChatMessage.user(conversa.getId(), pergunta));
        return new Pergunta(conversa.getId(), historico);
    }

    @Transactional
    public void registarResposta(UUID conversaId, String resposta, String modelo,
                                 Integer tokensPrompt, Integer tokensResposta, int latenciaMs) {
        messages.save(ChatMessage.assistant(conversaId, resposta, modelo, tokensPrompt, tokensResposta, latenciaMs));
    }

    /** Ultimas 6 mensagens, por ordem cronologica — limite de custo do §749. */
    private List<ChatMessage> historicoRecente(UUID conversaId) {
        List<ChatMessage> recentes = new ArrayList<>(
                messages.findTop6ByConversationIdOrderByCreatedAtDesc(conversaId));
        recentes.sort(Comparator.comparing(ChatMessage::getCreatedAt));
        return recentes;
    }
}
