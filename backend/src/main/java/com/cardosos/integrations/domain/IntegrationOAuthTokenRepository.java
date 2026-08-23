package com.cardosos.integrations.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface IntegrationOAuthTokenRepository extends JpaRepository<IntegrationOAuthToken, String> {
}
