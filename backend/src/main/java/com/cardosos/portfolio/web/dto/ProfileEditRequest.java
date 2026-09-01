package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.ProfileEdit;
import jakarta.validation.constraints.Size;

/**
 * Campos a null ficam por alterar. Os limites batem certo com a tabela: um texto maior do
 * que a coluna dava 500 na gravacao em vez de 400 na entrada.
 */
public record ProfileEditRequest(
        @Size(max = 160) String rolePt,
        @Size(max = 160) String roleEn,
        @Size(max = 600) String heroLinePt,
        @Size(max = 600) String heroLineEn,
        @Size(max = 6000) String bioPt,
        @Size(max = 6000) String bioEn,
        @Size(max = 600) String aboutLeadPt,
        @Size(max = 600) String aboutLeadEn,
        @Size(max = 120) String basePt,
        @Size(max = 120) String baseEn,
        @Size(max = 160) String availabilityPt,
        @Size(max = 160) String availabilityEn,
        @Size(max = 160) String languagesPt,
        @Size(max = 160) String languagesEn,
        @Size(max = 160) String photoCaptionPt,
        @Size(max = 160) String photoCaptionEn,
        @Size(max = 200) String photoAltPt,
        @Size(max = 200) String photoAltEn,
        @Size(max = 400) String githubUrl,
        @Size(max = 400) String linkedinUrl,
        @Size(max = 120) String ownerName,
        @Size(max = 80) String siteName,
        @Size(max = 400) String siteUrl,
        @Size(max = 200) String metaTitlePt,
        @Size(max = 200) String metaTitleEn,
        @Size(max = 400) String metaDescriptionPt,
        @Size(max = 400) String metaDescriptionEn) {

    public ProfileEdit toEdit() {
        return new ProfileEdit(
                rolePt,
                roleEn,
                heroLinePt,
                heroLineEn,
                bioPt,
                bioEn,
                aboutLeadPt,
                aboutLeadEn,
                basePt,
                baseEn,
                availabilityPt,
                availabilityEn,
                languagesPt,
                languagesEn,
                photoCaptionPt,
                photoCaptionEn,
                photoAltPt,
                photoAltEn,
                githubUrl,
                linkedinUrl,
                ownerName,
                siteName,
                siteUrl,
                metaTitlePt,
                metaTitleEn,
                metaDescriptionPt,
                metaDescriptionEn);
    }
}
