package com.americanworx.toolsworx_backend.config.mcp;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * Adds RFC9728-style WWW-Authenticate headers mentioning the metadata location when clients hit /mcp
 * without credentials.
 */
public class ProtectedResourceMetadataEntryPoint implements AuthenticationEntryPoint {

    private final ProtectedResourceMetadataService metadataService;
    private final String realm;

    public ProtectedResourceMetadataEntryPoint(ProtectedResourceMetadataService metadataService, String realm) {
        this.metadataService = metadataService;
        this.realm = realm;
    }

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        addAuthenticateHeader(request, response, "invalid_token", null);
        response.sendError(HttpStatus.UNAUTHORIZED.value(), authException.getMessage());
    }

    private void addAuthenticateHeader(HttpServletRequest request,
                                       HttpServletResponse response,
                                       String error,
                                       String scope) {
        String metadataUrl = metadataService.metadataUrl(request);
        StringBuilder header = new StringBuilder("Bearer realm=\"").append(realm).append("\"");
        header.append(", resource_metadata=\"").append(metadataUrl).append("\"");
        if (StringUtils.hasText(error)) {
            header.append(", error=\"").append(error).append("\"");
        }
        if (StringUtils.hasText(scope)) {
            header.append(", scope=\"").append(scope).append("\"");
        }
        response.setHeader(HttpHeaders.WWW_AUTHENTICATE, header.toString());
    }
}
