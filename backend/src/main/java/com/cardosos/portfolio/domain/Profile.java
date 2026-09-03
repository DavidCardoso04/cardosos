package com.cardosos.portfolio.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

/**
 * O que o site diz sobre o David em texto: cargo, linha do hero, biografia, base,
 * disponibilidade, linguas e legendas da fotografia. Uma linha so — o check da migracao
 * V17 impede uma segunda.
 *
 * Cada campo tem par PT/EN. O idioma resolve-se no DTO, nao aqui: a entidade guarda os
 * dois e nao sabe quem esta a ler.
 */
@Entity
@Table(name = "portfolio_profile")
public class Profile {

    @Id
    private Short id;

    @Column(name = "role_pt", nullable = false, length = 160)
    private String rolePt;

    @Column(name = "role_en", nullable = false, length = 160)
    private String roleEn;

    @Column(name = "hero_line_pt", nullable = false, columnDefinition = "text")
    private String heroLinePt;

    @Column(name = "hero_line_en", nullable = false, columnDefinition = "text")
    private String heroLineEn;

    @Column(name = "bio_pt", nullable = false, columnDefinition = "text")
    private String bioPt;

    @Column(name = "bio_en", nullable = false, columnDefinition = "text")
    private String bioEn;

    @Column(name = "about_lead_pt", nullable = false, columnDefinition = "text")
    private String aboutLeadPt;

    @Column(name = "about_lead_en", nullable = false, columnDefinition = "text")
    private String aboutLeadEn;

    @Column(name = "base_pt", nullable = false, length = 120)
    private String basePt;

    @Column(name = "base_en", nullable = false, length = 120)
    private String baseEn;

    @Column(name = "availability_pt", nullable = false, length = 160)
    private String availabilityPt;

    @Column(name = "availability_en", nullable = false, length = 160)
    private String availabilityEn;

    @Column(name = "languages_pt", nullable = false, length = 160)
    private String languagesPt;

    @Column(name = "languages_en", nullable = false, length = 160)
    private String languagesEn;

    @Column(name = "photo_caption_pt", nullable = false, length = 160)
    private String photoCaptionPt;

    @Column(name = "photo_caption_en", nullable = false, length = 160)
    private String photoCaptionEn;

    @Column(name = "photo_alt_pt", nullable = false, length = 200)
    private String photoAltPt;

    @Column(name = "photo_alt_en", nullable = false, length = 200)
    private String photoAltEn;

    @Column(name = "github_url", nullable = false, columnDefinition = "text")
    private String githubUrl;

    @Column(name = "linkedin_url", nullable = false, columnDefinition = "text")
    private String linkedinUrl;

    @Column(name = "owner_name", nullable = false, length = 120)
    private String ownerName;

    @Column(name = "site_name", length = 80)
    private String siteName;

    @Column(name = "site_url", columnDefinition = "text")
    private String siteUrl;

    @Column(name = "meta_title_pt", length = 200)
    private String metaTitlePt;

    @Column(name = "meta_title_en", length = 200)
    private String metaTitleEn;

    @Column(name = "meta_description_pt", columnDefinition = "text")
    private String metaDescriptionPt;

    @Column(name = "meta_description_en", columnDefinition = "text")
    private String metaDescriptionEn;

    @Column(name = "motivations_pt", columnDefinition = "text")
    private String motivationsPt;

    @Column(name = "motivations_en", columnDefinition = "text")
    private String motivationsEn;

    @Column(name = "beyond_code_pt", length = 160)
    private String beyondCodePt;

    @Column(name = "beyond_code_en", length = 160)
    private String beyondCodeEn;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Profile() {
    }

    public void applyEdit(ProfileEdit e) {
        this.rolePt = ouAnterior(e.rolePt(), this.rolePt);
        this.roleEn = ouAnterior(e.roleEn(), this.roleEn);
        this.heroLinePt = ouAnterior(e.heroLinePt(), this.heroLinePt);
        this.heroLineEn = ouAnterior(e.heroLineEn(), this.heroLineEn);
        this.bioPt = ouAnterior(e.bioPt(), this.bioPt);
        this.bioEn = ouAnterior(e.bioEn(), this.bioEn);
        this.aboutLeadPt = ouAnterior(e.aboutLeadPt(), this.aboutLeadPt);
        this.aboutLeadEn = ouAnterior(e.aboutLeadEn(), this.aboutLeadEn);
        this.basePt = ouAnterior(e.basePt(), this.basePt);
        this.baseEn = ouAnterior(e.baseEn(), this.baseEn);
        this.availabilityPt = ouAnterior(e.availabilityPt(), this.availabilityPt);
        this.availabilityEn = ouAnterior(e.availabilityEn(), this.availabilityEn);
        this.languagesPt = ouAnterior(e.languagesPt(), this.languagesPt);
        this.languagesEn = ouAnterior(e.languagesEn(), this.languagesEn);
        this.photoCaptionPt = ouAnterior(e.photoCaptionPt(), this.photoCaptionPt);
        this.photoCaptionEn = ouAnterior(e.photoCaptionEn(), this.photoCaptionEn);
        this.photoAltPt = ouAnterior(e.photoAltPt(), this.photoAltPt);
        this.photoAltEn = ouAnterior(e.photoAltEn(), this.photoAltEn);
        this.githubUrl = ouAnterior(e.githubUrl(), this.githubUrl);
        this.linkedinUrl = ouAnterior(e.linkedinUrl(), this.linkedinUrl);
        this.ownerName = ouAnterior(e.ownerName(), this.ownerName);
        this.siteName = ouAnterior(e.siteName(), this.siteName);
        this.siteUrl = ouAnterior(e.siteUrl(), this.siteUrl);
        this.metaTitlePt = ouAnterior(e.metaTitlePt(), this.metaTitlePt);
        this.metaTitleEn = ouAnterior(e.metaTitleEn(), this.metaTitleEn);
        this.metaDescriptionPt = ouAnterior(e.metaDescriptionPt(), this.metaDescriptionPt);
        this.metaDescriptionEn = ouAnterior(e.metaDescriptionEn(), this.metaDescriptionEn);
        this.motivationsPt = opcional(e.motivationsPt(), this.motivationsPt);
        this.motivationsEn = opcional(e.motivationsEn(), this.motivationsEn);
        this.beyondCodePt = opcional(e.beyondCodePt(), this.beyondCodePt);
        this.beyondCodeEn = opcional(e.beyondCodeEn(), this.beyondCodeEn);
    }

    /** Nulo ou em branco fica como estava: campos obrigatorios nao se limpam por engano. */
    private static String ouAnterior(String novo, String anterior) {
        return novo == null || novo.isBlank() ? anterior : novo;
    }

    /** Nulo = nao mexer. Em branco = limpar. O painel envia o perfil inteiro e tem de poder apagar. */
    private static String opcional(String novo, String anterior) {
        if (novo == null) {
            return anterior;
        }
        return novo.isBlank() ? null : novo;
    }

    public Short getId() { return id; }
    public Instant getUpdatedAt() { return updatedAt; }
    public String getRolePt() { return rolePt; }
    public String getRoleEn() { return roleEn; }
    public String getHeroLinePt() { return heroLinePt; }
    public String getHeroLineEn() { return heroLineEn; }
    public String getBioPt() { return bioPt; }
    public String getBioEn() { return bioEn; }
    public String getAboutLeadPt() { return aboutLeadPt; }
    public String getAboutLeadEn() { return aboutLeadEn; }
    public String getBasePt() { return basePt; }
    public String getBaseEn() { return baseEn; }
    public String getAvailabilityPt() { return availabilityPt; }
    public String getAvailabilityEn() { return availabilityEn; }
    public String getLanguagesPt() { return languagesPt; }
    public String getLanguagesEn() { return languagesEn; }
    public String getPhotoCaptionPt() { return photoCaptionPt; }
    public String getPhotoCaptionEn() { return photoCaptionEn; }
    public String getPhotoAltPt() { return photoAltPt; }
    public String getPhotoAltEn() { return photoAltEn; }
    public String getGithubUrl() { return githubUrl; }
    public String getLinkedinUrl() { return linkedinUrl; }
    public String getOwnerName() { return ownerName; }
    public String getSiteName() { return siteName; }
    public String getSiteUrl() { return siteUrl; }
    public String getMetaTitlePt() { return metaTitlePt; }
    public String getMetaTitleEn() { return metaTitleEn; }
    public String getMetaDescriptionPt() { return metaDescriptionPt; }
    public String getMetaDescriptionEn() { return metaDescriptionEn; }
    public String getMotivationsPt() { return motivationsPt; }
    public String getMotivationsEn() { return motivationsEn; }
    public String getBeyondCodePt() { return beyondCodePt; }
    public String getBeyondCodeEn() { return beyondCodeEn; }
}
