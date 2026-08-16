package com.cardosos.portfolio.web.dto;

import jakarta.validation.constraints.Size;

/** Campos a null ficam por alterar — é um PATCH, não um PUT. */
public record ProjectEditRequest(
        Boolean featured,
        Integer sortOrder,
        @Size(max = 2000) String descriptionPt) {
}
