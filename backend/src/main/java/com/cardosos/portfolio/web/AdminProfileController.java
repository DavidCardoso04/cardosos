package com.cardosos.portfolio.web;

import com.cardosos.portfolio.PortfolioChangedEvent;
import com.cardosos.portfolio.domain.Profile;
import com.cardosos.portfolio.domain.ProfileEdit;
import com.cardosos.portfolio.domain.ProfileRepository;
import com.cardosos.portfolio.web.dto.ProfileAdminDto;
import jakarta.validation.Valid;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Sob /api/v1/admin/**, que o SecurityConfig ja exige ROLE_ADMIN. */
@RestController
@RequestMapping("/api/v1/admin/profile")
class AdminProfileController {

    private final ProfileRepository perfis;
    private final ApplicationEventPublisher events;

    AdminProfileController(ProfileRepository perfis, ApplicationEventPublisher events) {
        this.perfis = perfis;
        this.events = events;
    }

    @GetMapping
    @Transactional(readOnly = true)
    ProfileAdminDto get() {
        return ProfileAdminDto.from(carregar());
    }

    @PatchMapping
    @Transactional
    ProfileAdminDto edit(@Valid @RequestBody ProfileEdit edicao) {
        Profile perfil = carregar();
        perfil.applyEdit(edicao);
        events.publishEvent(new PortfolioChangedEvent());
        return ProfileAdminDto.from(perfil);
    }

    private Profile carregar() {
        return perfis.carregar()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil por preencher"));
    }
}
