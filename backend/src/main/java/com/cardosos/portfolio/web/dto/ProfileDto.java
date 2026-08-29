package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Profile;

/** Ja resolvido no idioma pedido: o site nao tem de saber que existem dois. */
public record ProfileDto(
        String role, String heroLine, String bio, String aboutLead, String base,
        String availability, String languages, String photoCaption, String photoAlt,
        String githubUrl, String linkedinUrl) {

    public static ProfileDto from(Profile p, String locale) {
        boolean en = "en".equalsIgnoreCase(locale);
        return new ProfileDto(
                escolher(en, p.getRoleEn(), p.getRolePt()),
                escolher(en, p.getHeroLineEn(), p.getHeroLinePt()),
                escolher(en, p.getBioEn(), p.getBioPt()),
                escolher(en, p.getAboutLeadEn(), p.getAboutLeadPt()),
                escolher(en, p.getBaseEn(), p.getBasePt()),
                escolher(en, p.getAvailabilityEn(), p.getAvailabilityPt()),
                escolher(en, p.getLanguagesEn(), p.getLanguagesPt()),
                escolher(en, p.getPhotoCaptionEn(), p.getPhotoCaptionPt()),
                escolher(en, p.getPhotoAltEn(), p.getPhotoAltPt()),
                p.getGithubUrl(), p.getLinkedinUrl());
    }

    /** Ingles vazio cai para portugues: melhor a lingua errada do que um espaco em branco. */
    private static String escolher(boolean en, String ingles, String portugues) {
        return en && ingles != null && !ingles.isBlank() ? ingles : portugues;
    }
}
