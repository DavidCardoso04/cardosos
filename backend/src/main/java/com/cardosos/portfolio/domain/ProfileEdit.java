package com.cardosos.portfolio.domain;

/**
 * Campo a null fica por alterar. Cadeia em branco tambem nao limpa: todos os campos sao
 * obrigatorios na base de dados, e um perfil sem cargo deixava o hero mudo.
 */
public record ProfileEdit(
        String rolePt, String roleEn,
        String heroLinePt, String heroLineEn,
        String bioPt, String bioEn,
        String aboutLeadPt, String aboutLeadEn,
        String basePt, String baseEn,
        String availabilityPt, String availabilityEn,
        String languagesPt, String languagesEn,
        String photoCaptionPt, String photoCaptionEn,
        String photoAltPt, String photoAltEn,
        String githubUrl, String linkedinUrl,
        String ownerName, String siteName, String siteUrl,
        String metaTitlePt, String metaTitleEn,
        String metaDescriptionPt, String metaDescriptionEn) {
}
