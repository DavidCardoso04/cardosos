package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.StackCategory;
import jakarta.validation.constraints.Size;

/** Campos a null ficam por alterar. */
public record StackEditRequest(
        @Size(max = 64) String name,
        StackCategory category,
        Integer sortOrder,
        Boolean visible,
        Boolean featured) {
}
