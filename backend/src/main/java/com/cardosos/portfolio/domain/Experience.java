package com.cardosos.portfolio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "portfolio_experience")
public class Experience {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ExperienceKind kind;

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

    @Column(name = "organization_url", columnDefinition = "text")
    private String organizationUrl;

    /** Lista separada por virgulas, como o topics dos projetos. */
    @Column(length = 300)
    private String technologies;

    @Column(name = "credential_id", length = 120)
    private String credentialId;

    @Column(name = "credential_url", columnDefinition = "text")
    private String credentialUrl;

    /** So faz sentido em CERTIFICATION: a data em que a credencial caduca. */
    @Column(name = "expires_at")
    private LocalDate expiresAt;

    protected Experience() {
        // JPA
    }

    public Experience(ExperienceKind kind, String organization, String role, LocalDate startDate) {
        this.id = UUID.randomUUID();
        this.kind = kind;
        this.organization = organization;
        this.role = role;
        this.startDate = startDate;
    }

    /** Campo a null fica por alterar; cadeia vazia limpa os opcionais. */
    public void applyEdit(ExperienceEdit e) {
        if (e.kind() != null) {
            this.kind = e.kind();
        }
        if (e.organization() != null && !e.organization().isBlank()) {
            this.organization = e.organization();
        }
        if (e.role() != null && !e.role().isBlank()) {
            this.role = e.role();
        }
        if (e.startDate() != null) {
            this.startDate = e.startDate();
        }
        if (e.sortOrder() != null) {
            this.sortOrder = e.sortOrder();
        }
        if (e.location() != null) {
            this.location = vazioParaNulo(e.location());
        }
        if (e.endDate() != null) {
            this.endDate = e.endDate();
        } else if (Boolean.TRUE.equals(e.clearEndDate())) {
            this.endDate = null;
        }
        if (e.descriptionPt() != null) {
            this.descriptionPt = vazioParaNulo(e.descriptionPt());
        }
        if (e.descriptionEn() != null) {
            this.descriptionEn = vazioParaNulo(e.descriptionEn());
        }
        if (e.organizationUrl() != null) {
            this.organizationUrl = vazioParaNulo(e.organizationUrl());
        }
        if (e.technologies() != null) {
            this.technologies = vazioParaNulo(e.technologies());
        }
        if (e.credentialId() != null) {
            this.credentialId = vazioParaNulo(e.credentialId());
        }
        if (e.credentialUrl() != null) {
            this.credentialUrl = vazioParaNulo(e.credentialUrl());
        }
        if (e.expiresAt() != null) {
            this.expiresAt = e.expiresAt();
        } else if (Boolean.TRUE.equals(e.clearExpiresAt())) {
            this.expiresAt = null;
        }
    }

    private static String vazioParaNulo(String valor) {
        return valor.isBlank() ? null : valor;
    }

    /**
     * Só WORK e INTERNSHIP contam para o total de experiência profissional. Somar
     * também a formação daria, com os dados reais, cerca de sete anos de "experiência"
     * por contar a escola profissional desde 2019 — falso e indefensável.
     */
    public boolean isProfessional() {
        return kind == ExperienceKind.WORK || kind == ExperienceKind.INTERNSHIP;
    }

    /**
     * Uma certificacao nao "esta a decorrer": sem validade, apenas nao caduca. Sem esta
     * excecao, uma certificacao entrava no site com selo "Agora" e duracao a contar desde
     * a data de emissao.
     */
    public boolean isCurrent() {
        return endDate == null && kind != ExperienceKind.CERTIFICATION;
    }

    public UUID getId() { return id; }
    public ExperienceKind getKind() { return kind; }
    public String getOrganization() { return organization; }
    public String getRole() { return role; }
    public String getLocation() { return location; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getDescriptionPt() { return descriptionPt; }
    public String getDescriptionEn() { return descriptionEn; }
    public int getSortOrder() { return sortOrder; }
    public String getOrganizationUrl() { return organizationUrl; }
    public String getTechnologies() { return technologies; }
    public String getCredentialId() { return credentialId; }
    public String getCredentialUrl() { return credentialUrl; }
    public LocalDate getExpiresAt() { return expiresAt; }
}
