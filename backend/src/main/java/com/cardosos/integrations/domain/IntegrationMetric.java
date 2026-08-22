package com.cardosos.integrations.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Uma metrica de uma fonte externa, por dia. Serve para construir historico proprio das
 * APIs que so devolvem uma janela curta — a WakaTime gratuita so da 14 dias.
 */
@Entity
@Table(name = "integration_metric")
public class IntegrationMetric {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 32)
    private String source;

    @Column(name = "metric_key", nullable = false, length = 64)
    private String metricKey;

    @Column(name = "metric_value", nullable = false, precision = 14, scale = 2)
    private BigDecimal metricValue;

    @Column(nullable = false, length = 16)
    private String unit;

    @Column(name = "captured_for", nullable = false)
    private LocalDate capturedFor;

    @CreationTimestamp
    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt;

    protected IntegrationMetric() {
        // JPA
    }

    public IntegrationMetric(String source, String metricKey, BigDecimal metricValue, String unit,
                             LocalDate capturedFor) {
        this.source = source;
        this.metricKey = metricKey;
        this.metricValue = metricValue;
        this.unit = unit;
        this.capturedFor = capturedFor;
    }

    /** Sincronizar duas vezes no mesmo dia atualiza o valor em vez de duplicar a linha. */
    public void updateValue(BigDecimal novoValor) {
        this.metricValue = novoValor;
    }

    public UUID getId() { return id; }
    public String getSource() { return source; }
    public String getMetricKey() { return metricKey; }
    public BigDecimal getMetricValue() { return metricValue; }
    public String getUnit() { return unit; }
    public LocalDate getCapturedFor() { return capturedFor; }
    public Instant getCapturedAt() { return capturedAt; }
}
