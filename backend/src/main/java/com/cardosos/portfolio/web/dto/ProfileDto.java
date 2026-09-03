package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.Profile;

import java.util.Arrays;
import java.util.List;

/** Ja resolvido no idioma pedido: o site nao tem de saber que existem dois. */
public record ProfileDto(
        String role, String heroLine, String bio, String aboutLead, String base,
        String availability, String languages, String photoCaption, String photoAlt,
        String githubUrl, String linkedinUrl,
        String ownerName, String siteName, String siteUrl,
        String metaTitle, String metaDescription,
        List<String> motivations, String beyondCode) {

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
                tituloMeta(p, en), escolher(en, p.getMetaDescriptionEn(), p.getMetaDescriptionPt()),
                linhas(escolher(en, p.getMotivationsEn(), p.getMotivationsPt())),
                escolher(en, p.getBeyondCodeEn(), p.getBeyondCodePt()));
    }

    /** Uma motivação por linha no textarea; linhas vazias nao chegam ao site. */
    static List<String> linhas(String texto) {
        if (texto == null || texto.isBlank()) {
            return List.of();
        }
        return Arrays.stream(texto.split("\\R"))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toList();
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
