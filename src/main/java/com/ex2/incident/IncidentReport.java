package com.ex2.incident;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "incident_reports")
public class IncidentReport {

    private static final Set<String> INCIDENT_TYPES = Set.of("ACCIDENT", "DELAY", "DAMAGE", "OTHER");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50, updatable = false)
    private String driverId;

    @Column(nullable = false, length = 20)
    private String incidentType;

    @Column(nullable = false, length = 2_000)
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant occurredAt;

    @Column(length = 255)
    private String location;

    @Column(nullable = false, precision = 3, scale = 2, updatable = false)
    private BigDecimal aiConfidence;

    @Column(nullable = false, length = 4_000, updatable = false)
    private String rawMessage;

    protected IncidentReport() {
    }

    private IncidentReport(String driverId, String incidentType, String description, Instant occurredAt,
                           String location, BigDecimal aiConfidence, String rawMessage) {
        this.driverId = driverId;
        this.incidentType = incidentType;
        this.description = description;
        this.occurredAt = occurredAt;
        this.location = location;
        this.aiConfidence = aiConfidence;
        this.rawMessage = rawMessage;
        validate();
    }

    public static IncidentReport create(String driverId, String incidentType, String description, Instant occurredAt,
                                        String location, BigDecimal aiConfidence, String rawMessage) {
        return new IncidentReport(driverId, incidentType, description, occurredAt, location, aiConfidence, rawMessage);
    }

    public Long getId() {
        return id;
    }

    public String getDriverId() {
        return driverId;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public String getDescription() {
        return description;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public String getLocation() {
        return location;
    }

    public BigDecimal getAiConfidence() {
        return aiConfidence;
    }

    public String getRawMessage() {
        return rawMessage;
    }

    @PrePersist
    @PreUpdate
    private void validateBeforeSaving() {
        validate();
    }

    private void validate() {
        requireText(driverId, "driverId", 50);
        requireText(incidentType, "incidentType", 20);
        requireText(description, "description", 2_000);
        requireText(rawMessage, "rawMessage", 4_000);
        Objects.requireNonNull(occurredAt, "occurredAt must not be null");
        Objects.requireNonNull(aiConfidence, "aiConfidence must not be null");

        if (!INCIDENT_TYPES.contains(incidentType)) {
            throw new IllegalArgumentException("incidentType is not supported: " + incidentType);
        }
        if (occurredAt.isAfter(Instant.now())) {
            throw new IllegalArgumentException("occurredAt must not be in the future");
        }
        if (aiConfidence.compareTo(new BigDecimal("0.70")) < 0
                || aiConfidence.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("aiConfidence must be between 0.70 and 1");
        }
        if (location != null && location.length() > 255) {
            throw new IllegalArgumentException("location exceeds 255 characters");
        }
    }

    private static void requireText(String value, String name, int maximumLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        if (value.length() > maximumLength) {
            throw new IllegalArgumentException(name + " exceeds " + maximumLength + " characters");
        }
    }
}
