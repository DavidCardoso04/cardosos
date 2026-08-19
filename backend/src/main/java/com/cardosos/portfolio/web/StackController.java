package com.cardosos.portfolio.web;

import com.cardosos.portfolio.domain.TechStackRepository;
import com.cardosos.portfolio.web.dto.TechStackDto;
import com.cardosos.shared.web.ApiEnvelope;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class StackController {

    private final TechStackRepository stack;

    StackController(TechStackRepository stack) {
        this.stack = stack;
    }

    @GetMapping("/api/v1/stack")
    @Transactional(readOnly = true)
    ApiEnvelope<List<TechStackDto>> list() {
        List<TechStackDto> dtos = stack.findByVisibleTrueOrderBySortOrderAscNameAsc().stream()
                .map(TechStackDto::from).toList();
        return ApiEnvelope.of(dtos, "EDITORIAL", null);
    }
}
