package com.cardosos.portfolio.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

    Optional<Project> findByGithubId(long githubId);

    Optional<Project> findBySlugAndHiddenFalse(String slug);

    List<Project> findByHiddenFalseOrderBySortOrderAscPushedAtDesc();

    List<Project> findByHiddenFalseAndFeaturedTrueOrderBySortOrderAscPushedAtDesc();
}
