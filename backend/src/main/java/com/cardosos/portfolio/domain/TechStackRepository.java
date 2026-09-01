package com.cardosos.portfolio.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TechStackRepository extends JpaRepository<TechStack, UUID> {

    List<TechStack> findByVisibleTrueOrderBySortOrderAscNameAsc();

    List<TechStack> findAllByOrderBySortOrderAscNameAsc();

    boolean existsByNameIgnoreCase(String name);
}
