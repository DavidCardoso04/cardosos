package com.cardosos.portfolio.domain;

import jakarta.validation.constraints.Size;

/**
 * Os campos que o painel escreve e a sincronizacao nunca toca (§644).
 *
 * Campo a null fica por alterar — e um PATCH, nao um PUT. Para limpar um campo de texto
 * envia-se cadeia vazia, que o dominio converte em null.
 *
 * E tambem o corpo do PATCH do painel. O status e o enumerado e nao texto: um valor
 * desconhecido falha na desserializacao e responde 400, em vez de entrar na base de dados
 * e o site mostrar um selo vazio.
 */
public record ProjectEditorial(
        Boolean featured,
        Boolean hidden,
        Integer sortOrder,
        ProjectStatus status,
        @Size(max = 2000) String descriptionPt,
        @Size(max = 2000) String descriptionEn,
        @Size(max = 200) String codeFile,
        @Size(max = 4000) String codeSnippet) {
}
