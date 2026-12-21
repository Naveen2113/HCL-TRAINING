package com.hcl.assignment7.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Intercepts incoming HTTP requests once per request, extracts a Bearer JWT token if present,
 * validates its signature and expiration, and populates Spring's SecurityContext.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            request.setAttribute(JwtAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE, "Bearer token is empty.");
            SecurityContextHolder.clearContext();
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Claims claims = jwtUtil.parseAndValidateClaims(token);
            String username = claims.getSubject();

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                if (userDetails.isEnabled() && username.equals(userDetails.getUsername())) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    SecurityContextHolder.clearContext();
                    request.setAttribute(JwtAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE, "User account is disabled.");
                }
            }
        } catch (ExpiredJwtException ex) {
            log.debug("Rejected expired JWT token for path {}", request.getRequestURI());
            SecurityContextHolder.clearContext();
            request.setAttribute(JwtAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE, "JWT token has expired. Please log in again.");
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("Rejected invalid JWT token for path {}", request.getRequestURI());
            SecurityContextHolder.clearContext();
            request.setAttribute(JwtAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE, "Invalid JWT token.");
        } catch (UsernameNotFoundException ex) {
            log.debug("JWT subject not found for path {}", request.getRequestURI());
            SecurityContextHolder.clearContext();
            request.setAttribute(JwtAuthenticationEntryPoint.JWT_ERROR_ATTRIBUTE, "Invalid JWT token subject.");
        }

        filterChain.doFilter(request, response);
    }
}
