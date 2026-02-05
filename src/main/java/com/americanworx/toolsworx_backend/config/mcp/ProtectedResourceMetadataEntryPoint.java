package com.americanworx.toolsworx_backend.config.mcp;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.util.StringUtils;


import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Adds RFC9728-style WWW-Authenticate headers mentioning the metadata location when clients hit /mcp
 * without credentials.
 */
public class ProtectedResourceMetadataEntryPoint implements AuthenticationEntryPoint {

    private final ProtectedResourceMetadataService metadataService;


    public ProtectedResourceMetadataEntryPoint(ProtectedResourceMetadataService metadataService, String realm) {
        this.metadataService = metadataService;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        addAuthenticateHeader(request, response, "invalid_token", null);
        writeUnauthorizedResponse(response, authException.getMessage());
    }

    private void addAuthenticateHeader(HttpServletRequest request,
                                       HttpServletResponse response,
                                       String error,
                                       String scope) {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); 

        String metadataUrl = metadataService.metadataUrl(request);
        StringBuilder header = new StringBuilder("Bearer realm=\"").append("mcp").append("\"");
        header.append(", resource_metadata=\"").append(metadataUrl).append("/.well-known/oauth-protected-resource").append("\"");
     
        if (StringUtils.hasText(error)) {
            header.append(", error=\"").append(error).append("\"");
        }
        if (StringUtils.hasText(scope)) {
            header.append(", scope=\"").append(scope).append("\"");
        }
        response.addHeader(HttpHeaders.WWW_AUTHENTICATE, header.toString());
    }

    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String body = "{\"error\":\"Unauthorized\",\"message\":\"" + escape(message) + "\"}";
        response.getWriter().write(body);
        response.flushBuffer();
    }

    private static String escape(String text) {
        if (!StringUtils.hasText(text)) {
            return "Authentication required";
        }
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
