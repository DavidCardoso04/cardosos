package com.cardosos.portfolio.web;

import com.cardosos.portfolio.PortfolioChangedEvent;
import com.cardosos.portfolio.domain.TechStack;
import com.cardosos.portfolio.domain.TechStackRepository;
import com.cardosos.portfolio.web.dto.StackCreateRequest;
import com.cardosos.portfolio.web.dto.StackEditRequest;
import com.cardosos.portfolio.web.dto.StackItemAdminDto;
import jakarta.validation.Valid;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * CRUD da stack. Ate aqui a tabela existia e so se editava por migracao SQL escrita a mao.
 *
 * Sob /api/v1/admin/**, que o SecurityConfig ja exige ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/v1/admin/stack")
class AdminStackController {

    private final TechStackRepository stack;
    private final ApplicationEventPublisher events;

    AdminStackController(TechStackRepository stack, ApplicationEventPublisher events) {
        this.stack = stack;
        this.events = events;
    }

    /** Inclui os invisiveis, ao contrario do endpoint publico. */
    @GetMapping
    @Transactional(readOnly = true)
    List<StackItemAdminDto> list() {
        return stack.findAllByOrderBySortOrderAscNameAsc().stream().map(StackItemAdminDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    StackItemAdminDto create(@Valid @RequestBody StackCreateRequest request) {
        // O nome e unico na base de dados: sem esta verificacao, o pedido rebentava com 500
        // em vez de dizer o que se passou.
        if (stack.existsByNameIgnoreCase(request.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe: " + request.name());
        }
        TechStack item = new TechStack(request.name(), request.category(),
                request.sortOrder() == null ? 0 : request.sortOrder(),
                request.visible() == null || request.visible());
        item.applyEdit(null, null, null, null, request.featured());
        events.publishEvent(new PortfolioChangedEvent());
        return StackItemAdminDto.from(stack.save(item));
    }

    @PatchMapping("/{id}")
    @Transactional
    StackItemAdminDto edit(@PathVariable UUID id, @Valid @RequestBody StackEditRequest request) {
        TechStack item = stack.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tecnologia nao encontrada"));
        if (request.name() != null && !request.name().equalsIgnoreCase(item.getName())
                && stack.existsByNameIgnoreCase(request.name())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ja existe: " + request.name());
        }
        item.applyEdit(request.name(), request.category(), request.sortOrder(), request.visible(),
                request.featured());
        events.publishEvent(new PortfolioChangedEvent());
        return StackItemAdminDto.from(item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void delete(@PathVariable UUID id) {
        TechStack item = stack.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tecnologia nao encontrada"));
        stack.delete(item);
        events.publishEvent(new PortfolioChangedEvent());
    }
}
