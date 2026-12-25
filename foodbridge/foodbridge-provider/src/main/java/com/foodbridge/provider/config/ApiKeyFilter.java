package com.foodbridge.provider.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Only GET (the WSDL) is public. Every SOAP call needs the secret key. */
@Component
public class ApiKeyFilter extends OncePerRequestFilter {
    private final byte[] key;

    public ApiKeyFilter(@Value("${foodbridge.api-key}") String key) {
        this.key = key.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String sent = request.getHeader("X-API-KEY");
        boolean allowed = "GET".equals(request.getMethod())
                || (sent != null && MessageDigest.isEqual(key, sent.getBytes(StandardCharsets.UTF_8)));
        if (allowed) chain.doFilter(request, response);
        else response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or wrong API key");
    }
}
