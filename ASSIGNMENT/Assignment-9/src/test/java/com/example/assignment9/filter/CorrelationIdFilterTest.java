package com.example.assignment9.filter;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests verifying CorrelationIdFilter UUID generation, valid header
 * propagation, unsafe header rejection, response headers, and MDC cleanup.
 */
class CorrelationIdFilterTest {

    private CorrelationIdFilter filter;
    private Logger filterLogger;
    private ListAppender<ILoggingEvent> logAppender;

    @BeforeEach
    void setUp() {
        filter = new CorrelationIdFilter();
        filterLogger = (Logger) LoggerFactory.getLogger(CorrelationIdFilter.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        filterLogger.addAppender(logAppender);
        MDC.clear();
    }

    @AfterEach
    void tearDown() {
        filterLogger.detachAppender(logAppender);
        MDC.clear();
    }

    @Test
    @DisplayName("Should generate UUID correlation ID when header is missing and clear MDC afterwards")
    void doFilter_missingHeader_generatesUuidAndClearsMdc() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/students");
        request.addHeader("Authorization", "Bearer dummy-test-token-do-not-log");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInsideChain = new AtomicReference<>();

        FilterChain chain = (req, res) -> mdcInsideChain.set(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));

        filter.doFilter(request, response, chain);

        String responseHeader = response.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
        assertNotNull(responseHeader);
        assertDoesNotThrow(() -> UUID.fromString(responseHeader));
        assertEquals(responseHeader, mdcInsideChain.get());
        assertNull(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));
        assertTrue(logAppender.list.stream()
                .noneMatch(event -> event.getFormattedMessage().contains("dummy-test-token-do-not-log")));
    }

    @Test
    @DisplayName("Should propagate valid incoming X-Correlation-ID header into MDC and response")
    void doFilter_validHeader_propagatesIdAndClearsMdc() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/students/1");
        request.addHeader(CorrelationIdFilter.CORRELATION_ID_HEADER, "req-abc-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInsideChain = new AtomicReference<>();

        FilterChain chain = (req, res) -> mdcInsideChain.set(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));

        filter.doFilter(request, response, chain);

        assertEquals("req-abc-123", mdcInsideChain.get());
        assertEquals("req-abc-123", response.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER));
        assertNull(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));
    }

    @Test
    @DisplayName("Should reject invalid correlation ID header, log WARN without echoing it, and generate UUID")
    void doFilter_invalidHeader_replacesIdAndLogsWarnSafely() throws ServletException, IOException {
        String maliciousHeader = "bad\r\nINFO forged-entry";
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/students");
        request.addHeader(CorrelationIdFilter.CORRELATION_ID_HEADER, maliciousHeader);
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInsideChain = new AtomicReference<>();

        FilterChain chain = (req, res) -> mdcInsideChain.set(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));

        filter.doFilter(request, response, chain);

        String responseHeader = response.getHeader(CorrelationIdFilter.CORRELATION_ID_HEADER);
        assertNotNull(responseHeader);
        assertNotEquals(maliciousHeader, responseHeader);
        assertDoesNotThrow(() -> UUID.fromString(responseHeader));
        assertEquals(responseHeader, mdcInsideChain.get());
        assertNull(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));

        assertTrue(logAppender.list.stream()
                .anyMatch(event -> event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("Invalid X-Correlation-ID header")));
        assertFalse(logAppender.list.stream()
                .anyMatch(event -> event.getFormattedMessage().contains("forged-entry")));
    }

    @Test
    @DisplayName("Should always clear MDC even when downstream filter chain throws an exception")
    void doFilter_downstreamThrowsException_stillClearsMdc() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/students/99");
        request.addHeader(CorrelationIdFilter.CORRELATION_ID_HEADER, "err-req-456");
        MockHttpServletResponse response = new MockHttpServletResponse();

        FilterChain failingChain = (req, res) -> {
            assertEquals("err-req-456", MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));
            throw new RuntimeException("Simulated downstream failure");
        };

        assertThrows(RuntimeException.class, () -> filter.doFilter(request, response, failingChain));
        assertNull(MDC.get(CorrelationIdFilter.MDC_CORRELATION_ID_KEY));
    }
}
