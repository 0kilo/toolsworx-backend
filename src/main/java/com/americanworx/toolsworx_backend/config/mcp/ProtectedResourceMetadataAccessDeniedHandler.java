package com.americanworx.toolsworx_backend.config.mcp;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * Adds RFC9728 WWW-Authenticate metadata headers when authenticated clients lack the required scope.
 */
public class ProtectedResourceMetadataAccessDeniedHandler implements AccessDeniedHandler {

    private final ProtectedResourceMetadataService metadataService;
    private final String realm;
    private final String scope;

    public ProtectedResourceMetadataAccessDeniedHandler(ProtectedResourceMetadataService metadataService,
                                                       String realm,
                                                       String scope) {
        this.metadataService = metadataService;
        this.realm = realm;
        this.scope = scope;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        addAuthenticateHeader(request, response, "insufficient_scope", scope);
        response.sendError(HttpStatus.FORBIDDEN.value(), accessDeniedException.getMessage());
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
