package com.balineseretreat.airbnbapis;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Set;

/** Protect every modifying request, including alternate URL spellings. */
@Component
public class AdminTokenFilter extends OncePerRequestFilter {
    private static final Set<String> PUBLIC_METHODS = Set.of("GET", "HEAD", "OPTIONS");
    private final byte[] expectedAuthorization;

    public AdminTokenFilter(@Value("${admin.api.token:}") String token) {
        if (!token.isEmpty() && (token.length() < 32 || !token.equals(token.strip()))) {
            throw new IllegalArgumentException("ADMIN_API_TOKEN must be at least 32 characters with no surrounding whitespace");
        }
        expectedAuthorization = token.isEmpty() ? null
                : ("Bearer " + token).getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                  FilterChain chain) throws ServletException, IOException {
        if (PUBLIC_METHODS.contains(request.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        String supplied = request.getHeader("Authorization");
        if (expectedAuthorization == null || supplied == null || !MessageDigest.isEqual(
                expectedAuthorization, supplied.getBytes(StandardCharsets.UTF_8))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setHeader("WWW-Authenticate", "Bearer");
            response.setHeader("Cache-Control", "no-store");
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Unauthorized\"}");
            return;
        }
        chain.doFilter(request, response);
    }
}
