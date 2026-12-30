package com.example.assignment9.filter;

import com.example.assignment9.logging.LogSanitizer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * Servlet filter that ensures every incoming HTTP request has a valid
 * correlation ID stored in SLF4J MDC and echoed in the response header.
 *
 * <p>Never logs headers (such as Authorization), query parameters, or request
 * bodies to avoid leaking tokens, passwords, API keys, or PII.</p>
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CorrelationIdFilter extends OncePerRequestFilter {

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String MDC_CORRELATION_ID_KEY = "correlationId";

    private static final Logger logger = LoggerFactory.getLogger(CorrelationIdFilter.class);

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String incomingHeader = request.getHeader(CORRELATION_ID_HEADER);
        boolean validIncoming = LogSanitizer.isValidCorrelationId(incomingHeader);
        String correlationId = validIncoming ? incomingHeader.trim() : UUID.randomUUID().toString();

        long startTimeMs = System.currentTimeMillis();
        MDC.put(MDC_CORRELATION_ID_KEY, correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        String method = LogSanitizer.sanitizeForLog(request.getMethod());
        String uri = LogSanitizer.sanitizeForLog(request.getRequestURI());

        try {
            if (incomingHeader != null && !validIncoming) {
                logger.warn("Invalid {} header received; generated a new correlation ID", CORRELATION_ID_HEADER);
            }
            logger.debug("Request started: method={}, path={}", method, uri);
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = System.currentTimeMillis() - startTimeMs;
            int status = response.getStatus();
            logger.debug("Request completed: method={}, path={}, status={}, durationMs={}",
                    method, uri, status, durationMs);
            // Always clear MDC to prevent correlation ID leakage across pooled servlet threads.
            MDC.remove(MDC_CORRELATION_ID_KEY);
        }
    }
}
