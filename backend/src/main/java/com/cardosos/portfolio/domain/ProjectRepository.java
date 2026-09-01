package com.cardosos.portfolio.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Optional<Project> findByGithubId(long githubId);

    Optional<Project> findBySlugAndHiddenFalse(String slug);

    /** Inclui os escondidos — o painel tem de os poder editar para os voltar a mostrar. */
    Optional<Project> findBySlug(String slug);

    List<Project> findByHiddenFalseOrderBySortOrderAscPushedAtDesc();

    List<Project> findByHiddenFalseAndFeaturedTrueOrderBySortOrderAscPushedAtDesc();
}
