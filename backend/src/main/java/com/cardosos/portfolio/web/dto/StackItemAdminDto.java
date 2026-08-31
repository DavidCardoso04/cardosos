package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.StackCategory;
import com.cardosos.portfolio.domain.TechStack;

import java.util.UUID;

/** Inclui os invisiveis e a ordem, ao contrario do DTO publico. */
public record StackItemAdminDto(UUID id, String name, StackCategory category, int sortOrder,
                                boolean visible, boolean featured) {

    public static StackItemAdminDto from(TechStack t) {
        return new StackItemAdminDto(t.getId(), t.getName(), t.getCategory(), t.getSortOrder(),
                t.isVisible(), t.isFeatured());
    }
}
