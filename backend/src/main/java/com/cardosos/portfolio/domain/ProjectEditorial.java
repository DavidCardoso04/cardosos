package com.cardosos.portfolio.domain;

/**
 * Os campos que o painel escreve e a sincronizacao nunca toca (§644).
 *
 * Campo a null fica por alterar — e um PATCH, nao um PUT. Para limpar um campo de texto
 * envia-se cadeia vazia, que o dominio converte em null.
 */
public record ProjectEditorial(
        Boolean featured,
        Boolean hidden,
        Integer sortOrder,
        ProjectStatus status,
        String descriptionPt,
        String descriptionEn,
        String codeFile,
        String codeSnippet) {
}
