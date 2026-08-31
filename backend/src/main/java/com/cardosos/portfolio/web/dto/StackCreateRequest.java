package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.StackCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StackCreateRequest(
        @NotBlank @Size(max = 64) String name,
        @NotNull StackCategory category,
        Integer sortOrder,
        Boolean visible,
        Boolean featured) {
}
