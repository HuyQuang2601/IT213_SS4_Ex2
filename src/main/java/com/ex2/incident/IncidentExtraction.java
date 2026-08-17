package com.ex2.incident;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/** Raw, immutable data returned by the LLM output converter. */
public record IncidentExtraction(
        String rawMessage,
        String driverId,
        String incidentType,
        String description,
        Instant occurredAt,
        String location,
        BigDecimal confidence) {

    public IncidentExtraction {
        rawMessage = requireText(rawMessage, "rawMessage", 4_000);
        driverId = normalize(driverId);
        incidentType = normalize(incidentType);
        description = normalize(description);
        location = normalize(location);

        if (confidence != null && (confidence.signum() < 0
                || confidence.compareTo(BigDecimal.ONE) > 0)) {
            throw new IllegalArgumentException("confidence must be between 0 and 1");
        }
    }

    private static String requireText(String value, String name, int maximumLength) {
        String normalized = normalize(Objects.requireNonNull(value, name + " must not be null"));
        if (normalized == null) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        if (normalized.length() > maximumLength) {
            throw new IllegalArgumentException(name + " exceeds " + maximumLength + " characters");
        }
        return normalized;
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
