package com.cardosos.integrations.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IntegrationMetricRepository extends JpaRepository<IntegrationMetric, UUID> {

    Optional<IntegrationMetric> findBySourceAndMetricKeyAndCapturedFor(String source, String metricKey,
                                                                      LocalDate capturedFor);

    List<IntegrationMetric> findBySourceAndCapturedForOrderByMetricValueDesc(String source, LocalDate capturedFor);
}
