package com.example.assignment9.logging;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for LogSanitizer validation, control-character stripping, and redaction.
 */
class LogSanitizerTest {

    @ParameterizedTest
    @ValueSource(strings = {"abc123", "req-001_test.v2", "550e8400-e29b-41d4-a716-446655440000"})
    @DisplayName("Should accept valid safe correlation IDs")
    void isValidCorrelationId_validValues_returnsTrue(String value) {
        assertTrue(LogSanitizer.isValidCorrelationId(value));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "bad id with spaces", "abc\r\nINFO forged", "id$with!symbols"})
    @DisplayName("Should reject blank or unsafe correlation IDs")
    void isValidCorrelationId_invalidValues_returnsFalse(String value) {
        assertFalse(LogSanitizer.isValidCorrelationId(value));
    }

    @Test
    @DisplayName("Should reject null and oversized correlation IDs")
    void isValidCorrelationId_nullOrTooLong_returnsFalse() {
        assertFalse(LogSanitizer.isValidCorrelationId(null));
        assertFalse(LogSanitizer.isValidCorrelationId("a".repeat(65)));
        assertTrue(LogSanitizer.isValidCorrelationId("a".repeat(64)));
    }

    @Test
    @DisplayName("Should sanitize CR/LF/tabs and truncate overly long strings")
    void sanitizeForLog_removesControlCharsAndTruncates() {
        assertEquals("", LogSanitizer.sanitizeForLog(null));
        assertEquals("line1__line2_end", LogSanitizer.sanitizeForLog("line1\r\nline2\tend"));
        String longInput = "x".repeat(150);
        String sanitized = LogSanitizer.sanitizeForLog(longInput);
        assertEquals(131, sanitized.length());
        assertTrue(sanitized.endsWith("..."));
    }

    @Test
    @DisplayName("Should redact non-blank sensitive values and mark empty values")
    void redact_masksSensitiveValues() {
        assertEquals("[REDACTED]", LogSanitizer.redact("super-secret-value"));
        assertEquals("[EMPTY]", LogSanitizer.redact(""));
        assertEquals("[EMPTY]", LogSanitizer.redact("   "));
        assertEquals("[EMPTY]", LogSanitizer.redact(null));
    }
}
