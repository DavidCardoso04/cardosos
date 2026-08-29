package com.cardosos.portfolio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "portfolio_tech_stack")
public class TechStack {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 48)
    private StackCategory category;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "is_visible", nullable = false)
    private boolean visible;

    protected TechStack() {
        // JPA
    }

    public TechStack(String name, StackCategory category, int sortOrder, boolean visible) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.category = category;
        this.sortOrder = sortOrder;
        this.visible = visible;
    }

    /** Campo a null fica por alterar — a mesma semantica do PATCH dos projetos. */
    public void applyEdit(String name, StackCategory category, Integer sortOrder, Boolean visible) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
        if (category != null) {
            this.category = category;
        }
        if (sortOrder != null) {
            this.sortOrder = sortOrder;
        }
        if (visible != null) {
            this.visible = visible;
        }
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public StackCategory getCategory() { return category; }
    public int getSortOrder() { return sortOrder; }
    public boolean isVisible() { return visible; }
}
