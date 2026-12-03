package com.staybits.gigmapapi.gateway.infrastructure.configuration;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Answers 503 when the service behind a route cannot be reached.
 */
@Component
public class UnavailableServiceFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(UnavailableServiceFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        try {
            chain.doFilter(request, response);
        } catch (ServletException e) {
            if (!(e.getCause() instanceof ResourceAccessException) || response.isCommitted()) {
                throw e;
            }
            LOGGER.warn("No service available for {}: {}", request.getRequestURI(), e.getCause().getMessage());
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
    }
}
