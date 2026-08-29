package com.cardosos.portfolio.web.dto;

import com.cardosos.portfolio.domain.ProjectEditorial;
import com.cardosos.portfolio.domain.ProjectStatus;
import jakarta.validation.constraints.Size;

/**
 * Campos a null ficam por alterar — e um PATCH, nao um PUT. Para limpar um campo de texto
 * envia-se cadeia vazia.
 *
 * O status e o enumerado e nao texto: um valor desconhecido falha na desserializacao e
 * responde 400, em vez de entrar na base de dados e o site mostrar um selo vazio.
 */
public record ProjectEditRequest(
        Boolean featured,
        Boolean hidden,
        Integer sortOrder,
        ProjectStatus status,
        @Size(max = 2000) String descriptionPt,
        @Size(max = 2000) String descriptionEn,
        @Size(max = 200) String codeFile,
        @Size(max = 4000) String codeSnippet) {

    public ProjectEditorial toEditorial() {
        return new ProjectEditorial(featured, hidden, sortOrder, status,
                descriptionPt, descriptionEn, codeFile, codeSnippet);
    }
}
