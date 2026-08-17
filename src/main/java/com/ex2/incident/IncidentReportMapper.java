package com.ex2.incident;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

public final class IncidentReportMapper {

    private static final BigDecimal MINIMUM_CONFIDENCE = new BigDecimal("0.70");

    private IncidentReportMapper() {
    }

    public static IncidentReport toEntity(IncidentExtraction extraction) {
        Objects.requireNonNull(extraction, "extraction must not be null");
        requirePresent(extraction.driverId(), "driverId");
        requirePresent(extraction.incidentType(), "incidentType");
        requirePresent(extraction.description(), "description");
        Objects.requireNonNull(extraction.occurredAt(), "occurredAt must not be null");
        Objects.requireNonNull(extraction.confidence(), "confidence must not be null");

        if (extraction.confidence().compareTo(MINIMUM_CONFIDENCE) < 0) {
            throw new IllegalArgumentException("LLM confidence is below the acceptance threshold");
        }

        return IncidentReport.create(
                extraction.driverId(),
                extraction.incidentType().toUpperCase(Locale.ROOT),
                extraction.description(),
                extraction.occurredAt(),
                extraction.location(),
                extraction.confidence(),
                extraction.rawMessage());
    }

    private static void requirePresent(String value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " is required before persistence");
        }
    }
}
