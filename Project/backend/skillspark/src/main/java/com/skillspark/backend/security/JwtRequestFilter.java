package com.skillspark.backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * JWT filter that intercepts each request and validates JWT tokens.
 */
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    // Endpoints to exclude from JWT validation (login/signup/public APIs)
    private static final List<String> EXCLUDED_URLS = List.of(
            "/api/login",
            "/api/signup"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getRequestURI();

        // ✅ Skip JWT validation for whitelisted endpoints
        if (EXCLUDED_URLS.stream().anyMatch(path::equals)) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        String email = null;
        String jwt = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                email = jwtUtil.extractEmail(jwt);

                if (!jwtUtil.validateToken(jwt, email)) {
                    email = null;
                }
            } catch (Exception e) {
                logger.warn("JWT validation failed: " + e.getMessage());
                email = null;
            }
        }

        // ✅ If valid JWT found, authenticate user in Spring Security context
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(email, null, Collections.emptyList());
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // (Optional: attach email to request)
            request.setAttribute("email", email);
        }

        filterChain.doFilter(request, response);
    }
}
