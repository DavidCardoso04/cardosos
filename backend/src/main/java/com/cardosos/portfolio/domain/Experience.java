package com.cardosos.portfolio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "portfolio_experience")
public class Experience {

    @Id
    private UUID id;

    @Column(nullable = false, length = 24)
    private String kind;

    @Column(nullable = false, length = 160)
    private String organization;

    @Column(name = "role", nullable = false, length = 160)
    private String role;

    @Column(length = 120)
    private String location;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "description_pt", columnDefinition = "text")
    private String descriptionPt;

    @Column(name = "description_en", columnDefinition = "text")
    private String descriptionEn;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected Experience() {
        // JPA
    }

    /**
     * Só WORK e INTERNSHIP contam para o total de experiência profissional. Somar
     * também a formação daria, com os dados reais, cerca de sete anos de "experiência"
     * por contar a escola profissional desde 2019 — falso e indefensável.
     */
    public boolean isProfessional() {
        return "WORK".equals(kind) || "INTERNSHIP".equals(kind);
    }

    public boolean isCurrent() {
        return endDate == null;
    }

    public UUID getId() { return id; }
    public String getKind() { return kind; }
    public String getOrganization() { return organization; }
    public String getRole() { return role; }
    public String getLocation() { return location; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getDescriptionPt() { return descriptionPt; }
    public String getDescriptionEn() { return descriptionEn; }
    public int getSortOrder() { return sortOrder; }
}
