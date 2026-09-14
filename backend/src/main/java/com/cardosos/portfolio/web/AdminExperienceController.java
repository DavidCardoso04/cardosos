package com.cardosos.portfolio.web;

import com.cardosos.portfolio.PortfolioChangedEvent;
import com.cardosos.portfolio.domain.Experience;
import com.cardosos.portfolio.domain.ExperienceEdit;
import com.cardosos.portfolio.domain.ExperienceKind;
import com.cardosos.portfolio.domain.ExperienceRepository;
import com.cardosos.portfolio.web.dto.ExperienceAdminDto;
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

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * CRUD do percurso — o §782 dizia que esta tabela e gerida no painel, e ate aqui so se
 * editava escrevendo uma migracao SQL.
 *
 * Sob /api/v1/admin/**, que o SecurityConfig ja exige ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/v1/admin/experience")
class AdminExperienceController {

    private final ExperienceRepository experiencias;
    private final ApplicationEventPublisher events;

    AdminExperienceController(ExperienceRepository experiencias, ApplicationEventPublisher events) {
        this.experiencias = experiencias;
        this.events = events;
    }

    @GetMapping
    @Transactional(readOnly = true)
    List<ExperienceAdminDto> list() {
        return experiencias.findAllByOrderByStartDateDesc().stream().map(ExperienceAdminDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    ExperienceAdminDto create(@Valid @RequestBody ExperienceEdit request) {
        if (request.kind() == null || vazio(request.organization()) || vazio(request.role())
                || request.startDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tipo, organizacao, cargo e data de inicio sao obrigatorios");
        }
        validar(request, request.kind());

        Experience nova = new Experience(request.kind(), request.organization(), request.role(),
                request.startDate());
        nova.applyEdit(request);
        events.publishEvent(new PortfolioChangedEvent());
        return ExperienceAdminDto.from(experiencias.save(nova));
    }

    @PatchMapping("/{id}")
    @Transactional
    ExperienceAdminDto edit(@PathVariable UUID id, @Valid @RequestBody ExperienceEdit request) {
        Experience entrada = carregar(id);
        // O tipo efetivo depois desta edicao — e contra ele que se valida.
        ExperienceKind tipo = request.kind() != null ? request.kind() : entrada.getKind();
        validar(request, tipo);
        LocalDate fim = request.endDate() != null ? request.endDate()
                : Boolean.TRUE.equals(request.clearEndDate()) ? null : entrada.getEndDate();
        validarDatas(request.startDate() != null ? request.startDate() : entrada.getStartDate(), fim);

        entrada.applyEdit(request);
        events.publishEvent(new PortfolioChangedEvent());
        return ExperienceAdminDto.from(entrada);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    void delete(@PathVariable UUID id) {
        experiencias.delete(carregar(id));
        events.publishEvent(new PortfolioChangedEvent());
    }

    private Experience carregar(UUID id) {
        return experiencias.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Entrada nao encontrada"));
    }

    /**
     * Os campos de credencial so fazem sentido numa certificacao. Guarda-los num emprego
     * nao rebentava nada — apareciam no site como uma certificacao a meio do percurso.
     */
    private void validar(ExperienceEdit request, ExperienceKind tipo) {
        if (tipo != ExperienceKind.CERTIFICATION && request.temCamposDeCertificacao()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "ID, URL de credencial e validade so se aplicam a certificacoes");
        }
        validarDatas(request.startDate(), request.endDate());
    }

    private void validarDatas(LocalDate inicio, LocalDate fim) {
        if (inicio != null && fim != null && fim.isBefore(inicio)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A data de fim e anterior a de inicio");
        }
    }

    private static boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}
