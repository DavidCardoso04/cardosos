package com.cardosos.portfolio.domain;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Optional<Project> findByGithubId(long githubId);

    Optional<Project> findBySlugAndHiddenFalse(String slug);

    /** Inclui os escondidos — o painel tem de os poder editar para os voltar a mostrar. */
    Optional<Project> findBySlug(String slug);

    boolean existsBySlug(String slug);

    // languageBytes e @ElementCollection, portanto LAZY: sem o EntityGraph, montar os DTOs
    // fazia mais uma consulta por projeto (N+1), e o filtro ?lang= forcava-as a todas.
    @EntityGraph(attributePaths = "languageBytes")
    List<Project> findByHiddenFalseOrderBySortOrderAscPushedAtDesc();

    @EntityGraph(attributePaths = "languageBytes")
    List<Project> findByHiddenFalseAndFeaturedTrueOrderBySortOrderAscPushedAtDesc();
}
