package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.TechStack;

public record TechStackDto(String name, String category, boolean featured) {

    public static TechStackDto from(TechStack t) {
        return new TechStackDto(t.getName(), t.getCategory().name(), t.isFeatured());
    }
}
