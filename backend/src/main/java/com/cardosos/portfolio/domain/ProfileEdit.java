package com.cardosos.portfolio.domain;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Campo a null fica por alterar. Nos obrigatorios, cadeia em branco tambem nao limpa:
 * um perfil sem cargo deixava o hero mudo. Nos opcionais (motivacoes, fora do codigo),
 * em branco limpa — o painel envia o perfil inteiro e tem de poder apagar.
 *
 * E tambem o corpo do PATCH do painel. Havia um ProfileEditRequest igual a este, campo a
 * campo, com um toEdit() de 27 argumentos posicionais — trocar basePt com baseEn compilava.
 * Os limites batem certo com a tabela: um texto maior do que a coluna dava 500 na
 * gravacao em vez de 400 na entrada.
 *
 * Os URLs exigem http(s): vao para href em todas as paginas publicas, e um
 * "javascript:" guardado aqui era um link executavel para quem clicasse.
 */
public record ProfileEdit(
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
        @Size(max = 400) @Pattern(regexp = URL_HTTP, message = URL_MENSAGEM) String githubUrl,
        @Size(max = 400) @Pattern(regexp = URL_HTTP, message = URL_MENSAGEM) String linkedinUrl,
        @Size(max = 120) String ownerName,
        @Size(max = 80) String siteName,
        @Size(max = 400) @Pattern(regexp = URL_HTTP, message = URL_MENSAGEM) String siteUrl,
        @Size(max = 200) String metaTitlePt,
        @Size(max = 200) String metaTitleEn,
        @Size(max = 400) String metaDescriptionPt,
        @Size(max = 400) String metaDescriptionEn,
        @Size(max = 2000) String motivationsPt,
        @Size(max = 2000) String motivationsEn,
        @Size(max = 160) String beyondCodePt,
        @Size(max = 160) String beyondCodeEn) {

    /** Vazio passa (e "nao mexer" ou "limpar", conforme o campo); qualquer outra coisa tem de ser http(s). */
    public static final String URL_HTTP = "^$|^https?://\\S+$";
    public static final String URL_MENSAGEM = "tem de comecar por http:// ou https://";
}
