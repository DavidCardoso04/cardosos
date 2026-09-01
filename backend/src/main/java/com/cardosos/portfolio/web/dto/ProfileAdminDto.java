package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Profile;

/** O painel edita os dois idiomas ao mesmo tempo, portanto ve os vinte campos. */
public record ProfileAdminDto(
        String rolePt,
        String roleEn,
        String heroLinePt,
        String heroLineEn,
        String bioPt,
        String bioEn,
        String aboutLeadPt,
        String aboutLeadEn,
        String basePt,
        String baseEn,
        String availabilityPt,
        String availabilityEn,
        String languagesPt,
        String languagesEn,
        String photoCaptionPt,
        String photoCaptionEn,
        String photoAltPt,
        String photoAltEn,
        String githubUrl,
        String linkedinUrl,
        String ownerName,
        String siteName,
        String siteUrl,
        String metaTitlePt,
        String metaTitleEn,
        String metaDescriptionPt,
        String metaDescriptionEn) {

    public static ProfileAdminDto from(Profile p) {
        return new ProfileAdminDto(
                p.getRolePt(),
                p.getRoleEn(),
                p.getHeroLinePt(),
                p.getHeroLineEn(),
                p.getBioPt(),
                p.getBioEn(),
                p.getAboutLeadPt(),
                p.getAboutLeadEn(),
                p.getBasePt(),
                p.getBaseEn(),
                p.getAvailabilityPt(),
                p.getAvailabilityEn(),
                p.getLanguagesPt(),
                p.getLanguagesEn(),
                p.getPhotoCaptionPt(),
                p.getPhotoCaptionEn(),
                p.getPhotoAltPt(),
                p.getPhotoAltEn(),
                p.getGithubUrl(),
                p.getLinkedinUrl(),
                p.getOwnerName(),
                p.getSiteName(),
                p.getSiteUrl(),
                p.getMetaTitlePt(),
                p.getMetaTitleEn(),
                p.getMetaDescriptionPt(),
                p.getMetaDescriptionEn());
    }
}
