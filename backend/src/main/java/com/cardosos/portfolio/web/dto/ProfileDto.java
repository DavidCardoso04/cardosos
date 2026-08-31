package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Profile;

/** Ja resolvido no idioma pedido: o site nao tem de saber que existem dois. */
public record ProfileDto(
        String role, String heroLine, String bio, String aboutLead, String base,
        String availability, String languages, String photoCaption, String photoAlt,
        String githubUrl, String linkedinUrl,
        String ownerName, String siteName, String siteUrl,
        String metaTitle, String metaDescription) {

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
                p.getGithubUrl(), p.getLinkedinUrl(),
                p.getOwnerName(), nomeDoSite(p), p.getSiteUrl(),
                tituloMeta(p, en), escolher(en, p.getMetaDescriptionEn(), p.getMetaDescriptionPt()));
    }

    /** Sem nome de site usa-se o nome da pessoa: um site sem nome nenhum nao existe. */
    private static String nomeDoSite(Profile p) {
        return p.getSiteName() == null || p.getSiteName().isBlank() ? p.getOwnerName() : p.getSiteName();
    }

    /** Sem titulo escrito, compoe-se com o que ha: nome e cargo. */
    private static String tituloMeta(Profile p, boolean en) {
        String escrito = escolher(en, p.getMetaTitleEn(), p.getMetaTitlePt());
        if (escrito != null && !escrito.isBlank()) {
            return escrito;
        }
        String cargo = escolher(en, p.getRoleEn(), p.getRolePt());
        return cargo == null || cargo.isBlank() ? p.getOwnerName() : p.getOwnerName() + " — " + cargo;
    }

    /** Ingles vazio cai para portugues: melhor a lingua errada do que um espaco em branco. */
    private static String escolher(boolean en, String ingles, String portugues) {
        return en && ingles != null && !ingles.isBlank() ? ingles : portugues;
    }
}
