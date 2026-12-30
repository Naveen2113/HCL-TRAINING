package com.example.assignment9.logging;

import java.util.regex.Pattern;

/**
 * Utility helpers for sanitizing diagnostic log values and validating
 * incoming correlation identifiers to prevent log injection and accidental
 * leakage of sensitive information.
 */
public final class LogSanitizer {

    private static final int MAX_CORRELATION_ID_LENGTH = 64;
    private static final int MAX_LOG_VALUE_LENGTH = 128;
    private static final Pattern SAFE_CORRELATION_ID_PATTERN = Pattern.compile("^[A-Za-z0-9._-]+$");

    private LogSanitizer() {
    }

    /**
     * Validates an incoming correlation ID header value.
     * Only alphanumeric characters, dots, underscores, and hyphens up to 64
     * characters are allowed to prevent log injection (CRLF) and oversized values.
     *
     * @param correlationId candidate correlation ID from HTTP header
     * @return true if safe and valid, false otherwise
     */
    public static boolean isValidCorrelationId(String correlationId) {
        if (correlationId == null || correlationId.isBlank()) {
            return false;
        }
        String trimmed = correlationId.trim();
        return trimmed.length() <= MAX_CORRELATION_ID_LENGTH
                && SAFE_CORRELATION_ID_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Removes control characters (including CR/LF/tabs) and truncates long strings
     * before writing untrusted text to logs.
     *
     * @param value raw text value
     * @return sanitized, single-line safe string
     */
    public static String sanitizeForLog(String value) {
        if (value == null) {
            return "";
        }
        String cleaned = value.replaceAll("[\\r\\n\\t\\p{Cntrl}]", "_");
        if (cleaned.length() > MAX_LOG_VALUE_LENGTH) {
            return cleaned.substring(0, MAX_LOG_VALUE_LENGTH) + "...";
        }
        return cleaned;
    }

    /**
     * Replaces a potentially sensitive value with a safe placeholder marker.
     *
     * @param value sensitive input value
     * @return "[REDACTED]" when non-blank, otherwise "[EMPTY]"
     */
    public static String redact(String value) {
        if (value == null || value.isBlank()) {
            return "[EMPTY]";
        }
        return "[REDACTED]";
    }
}
