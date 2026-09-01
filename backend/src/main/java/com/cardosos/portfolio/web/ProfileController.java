package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.Profile;
import com.cardosos.portfolio.domain.ProfileRepository;
import com.cardosos.portfolio.web.dto.ProfileDto;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ProfileController {

    private final ProfileRepository perfis;

    ProfileController(ProfileRepository perfis) {
        this.perfis = perfis;
    }

    /**
     * Sem linha na tabela responde 404, para o site saber que nao conseguiu ler em vez de
     * mostrar campos vazios como se fossem a verdade.
     */
    @GetMapping("/api/v1/profile")
    @Transactional(readOnly = true)
    public ApiEnvelope<ProfileDto> get(@RequestParam(required = false) String locale) {
        Profile perfil = perfis.carregar()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil por preencher"));
        return ApiEnvelope.of(ProfileDto.from(perfil, locale), "EDITORIAL", perfil.getUpdatedAt());
    }
}
