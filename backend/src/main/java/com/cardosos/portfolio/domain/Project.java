package com.cardosos.portfolio.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "portfolio_project")
public class Project {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "github_id", unique = true)
    private Long githubId;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "description_pt", columnDefinition = "text")
    private String descriptionPt;

    @Column(name = "description_en", columnDefinition = "text")
    private String descriptionEn;

    @Column(name = "homepage_url", columnDefinition = "text")
    private String homepageUrl;

    @Column(name = "repo_url", columnDefinition = "text")
    private String repoUrl;

    @Column(name = "primary_language", length = 48)
    private String primaryLanguage;

    @Column(nullable = false)
    private int stars;

    @Column(nullable = false)
    private int forks;

    @Column(name = "is_featured", nullable = false)
    private boolean featured;

    @Column(name = "is_hidden", nullable = false)
    private boolean hidden;

    @Column(name = "sort_order")
    private Integer sortOrder;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private ProjectStatus status;

    @Column(name = "code_file", length = 200)
    private String codeFile;

    @Column(name = "code_snippet", columnDefinition = "text")
    private String codeSnippet;

    @Column(name = "pushed_at")
    private Instant pushedAt;

    @Column(name = "source_synced_at")
    private Instant sourceSyncedAt;

    @Column(name = "readme_markdown", columnDefinition = "text")
    private String readmeMarkdown;

    @Column(columnDefinition = "text")
    private String topics;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @ElementCollection
    @CollectionTable(name = "portfolio_project_language", joinColumns = @JoinColumn(name = "project_id"))
    @MapKeyColumn(name = "language")
    @Column(name = "bytes", nullable = false)
    private Map<String, Long> languageBytes = new LinkedHashMap<>();

    protected Project() {
        // JPA
    }

    public Project(long githubId, String slug) {
        this.githubId = githubId;
        this.slug = slug;
        this.name = slug;
        this.featured = false;
        this.hidden = false;
    }

    /** Atualiza só os campos de origem externa — nunca os editoriais (is_featured, is_hidden, sort_order, description_pt/en). */
    public void applySyncSnapshot(String name, String description, String homepageUrl, String repoUrl,
                                   String primaryLanguage, int stars, int forks, Instant pushedAt,
                                   Instant sourceSyncedAt, Map<String, Long> languageBytes,
                                   String readmeMarkdown, String topics) {
        this.name = name;
        this.description = description;
        this.homepageUrl = homepageUrl;
        this.repoUrl = repoUrl;
        this.primaryLanguage = primaryLanguage;
        this.stars = stars;
        this.forks = forks;
        this.pushedAt = pushedAt;
        this.sourceSyncedAt = sourceSyncedAt;
        this.languageBytes.clear();
        this.languageBytes.putAll(languageBytes);
        this.readmeMarkdown = readmeMarkdown;
        this.topics = topics;
    }

    public void markFeatured(boolean featured) {
        this.featured = featured;
    }

    /**
     * Campos editoriais — geridos no painel admin e nunca tocados pela sincronização
     * (§644: uma coluna ou é da sincronização ou é editorial, nunca ambas).
     * Argumentos a null ficam por alterar: isto serve um PATCH, não um PUT.
     */
    public void applyEditorial(ProjectEditorial edicao) {
        if (edicao.featured() != null) {
            this.featured = edicao.featured();
        }
        if (edicao.hidden() != null) {
            this.hidden = edicao.hidden();
        }
        if (edicao.sortOrder() != null) {
            this.sortOrder = edicao.sortOrder();
        }
        if (edicao.status() != null) {
            this.status = edicao.status();
        }
        if (edicao.descriptionPt() != null) {
            this.descriptionPt = vazioParaNulo(edicao.descriptionPt());
        }
        if (edicao.descriptionEn() != null) {
            this.descriptionEn = vazioParaNulo(edicao.descriptionEn());
        }
        if (edicao.codeFile() != null) {
            this.codeFile = vazioParaNulo(edicao.codeFile());
        }
        if (edicao.codeSnippet() != null) {
            this.codeSnippet = vazioParaNulo(edicao.codeSnippet());
        }
    }

    private static String vazioParaNulo(String valor) {
        return valor.isBlank() ? null : valor;
    }

    public UUID getId() { return id; }
    public Long getGithubId() { return githubId; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getDescriptionPt() { return descriptionPt; }
    public String getDescriptionEn() { return descriptionEn; }
    public ProjectStatus getStatus() { return status; }
    public String getCodeFile() { return codeFile; }
    public String getCodeSnippet() { return codeSnippet; }
    public String getHomepageUrl() { return homepageUrl; }
    public String getRepoUrl() { return repoUrl; }
    public String getPrimaryLanguage() { return primaryLanguage; }
    public int getStars() { return stars; }
    public int getForks() { return forks; }
    public boolean isFeatured() { return featured; }
    public boolean isHidden() { return hidden; }
    public Integer getSortOrder() { return sortOrder; }
    public Instant getPushedAt() { return pushedAt; }
    public Instant getSourceSyncedAt() { return sourceSyncedAt; }
    public Map<String, Long> getLanguageBytes() { return languageBytes; }
    public String getReadmeMarkdown() { return readmeMarkdown; }
    public String getTopics() { return topics; }
}
