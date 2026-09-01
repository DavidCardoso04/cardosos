package com.cardosos.contact.web;

import com.cardosos.contact.domain.ContactMessage;
import com.cardosos.contact.domain.ContactMessageRepository;
import com.cardosos.contact.web.dto.ContactMessageDto;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * As mensagens do formulario, para o painel de administracao.
 *
 * Ate aqui so chegavam por email — e um email perdido no spam era uma mensagem perdida
 * sem ninguem saber que existiu. A base de dados sempre as guardou; faltava poder le-las.
 *
 * Sob /api/v1/admin/**, que o SecurityConfig ja exige ROLE_ADMIN. Ha um teste que o
 * prova: sao mensagens de pessoas reais, com o email delas.
 */
@RestController
@RequestMapping("/api/v1/admin/messages")
class AdminMessagesController {

    private final ContactMessageRepository messages;

    AdminMessagesController(ContactMessageRepository messages) {
        this.messages = messages;
    }

    @GetMapping
    Map<String, Object> list() {
        List<ContactMessageDto> lista = messages.findTop50ByOrderBySubmittedAtDesc().stream()
                .map(ContactMessageDto::from)
                .toList();
        return Map.of("data", lista, "unread", messages.countByReadAtIsNull());
    }

    @PatchMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void markRead(@PathVariable UUID id) {
        ContactMessage mensagem = messages.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mensagem nao encontrada"));
        mensagem.markRead();
        messages.save(mensagem);
    }

    /**
     * Apagar e definitivo: leva o texto, o email de quem escreveu e a data. Nao ha
     * lixeira, e por isso o painel confirma antes de chamar isto.
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void delete(@PathVariable UUID id) {
        ContactMessage mensagem = messages.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mensagem nao encontrada"));
        messages.delete(mensagem);
    }
}
