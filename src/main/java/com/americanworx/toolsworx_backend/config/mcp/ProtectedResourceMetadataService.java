package com.americanworx.toolsworx_backend.config.mcp;

import com.americanworx.toolsworx_backend.domain.mcp.AuthorizationServerMetadata;
import com.americanworx.toolsworx_backend.domain.mcp.ProtectedResourceMetadata;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Builds resource metadata documents and metadata URLs for MCP discovery.
 */
@Component
public class ProtectedResourceMetadataService {

    private final McpDiscoveryProperties discoveryProperties;
    private final List<AuthorizationServerMetadata> authorizationServers;
    private final String fallbackResourcePath;

    public ProtectedResourceMetadataService(McpDiscoveryProperties discoveryProperties,
                                            @Value("${firebase.project-id}") String firebaseProjectId,
                                            @Value("${spring.ai.mcp.server.streamable-http.mcp-endpoint:/mcp}") String defaultMcpEndpoint) {
        this.discoveryProperties = discoveryProperties;
        this.fallbackResourcePath = StringUtils.hasText(discoveryProperties.getResourcePath())
                ? discoveryProperties.getResourcePath()
                : defaultMcpEndpoint;
        this.authorizationServers = resolveServers(discoveryProperties, firebaseProjectId);
    }

    public ProtectedResourceMetadata metadata(HttpServletRequest request) {
        return metadata(request, null);
    }

    public ProtectedResourceMetadata metadata(HttpServletRequest request, String resourceOverride) {
        String resource = resolveResource(request, resourceOverride);
        List<String> audiences = resolveAudiences(resource);
        return new ProtectedResourceMetadata(
                resource,
                authorizationServers,
                discoveryProperties.getBearerMethodsSupported(),
                audiences,
                discoveryProperties.getResourceDocumentation());
    }

    public String metadataUrl(HttpServletRequest request) {
        String base = baseUrl(request);
        String path = discoveryProperties.getMetadataPath();
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        return ServletUriComponentsBuilder.fromUriString(base)
                .path(path)
                .build()
                .toUriString();
    }

    private String resolveResource(HttpServletRequest request, String override) {
        String path = StringUtils.hasText(override) ? override : fallbackResourcePath;
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        return ServletUriComponentsBuilder.fromUriString(baseUrl(request))
                .path(path)
                .build()
                .toUriString();
    }

    private List<String> resolveAudiences(String resource) {
        List<String> supported = new ArrayList<>(discoveryProperties.getAudiencesSupported());
        if (supported.isEmpty()) {
            supported.add(resource);
        } else if (!supported.contains(resource)) {
            supported.add(resource);
        }
        return Collections.unmodifiableList(supported);
    }

    private List<AuthorizationServerMetadata> resolveServers(McpDiscoveryProperties properties, String firebaseProjectId) {
        List<McpDiscoveryProperties.AuthorizationServerProperties> configured = properties.getAuthorizationServers();
        if (!configured.isEmpty()) {
            return configured.stream()
                    .map(McpDiscoveryProperties.AuthorizationServerProperties::toMetadata)
                    .collect(Collectors.toUnmodifiableList());
        }
        return List.of(defaultFirebaseAuthorizationServer(firebaseProjectId));
    }

    private AuthorizationServerMetadata defaultFirebaseAuthorizationServer(String projectId) {
        String issuer = "https://securetoken.google.com/" + projectId;
        return new AuthorizationServerMetadata(
                issuer,
                "https://accounts.google.com/o/oauth2/v2/auth",
                "https://oauth2.googleapis.com/token",
                "https://www.googleapis.com/service_accounts/v1/jwk/securetoken@system.gserviceaccount.com",
                List.of("openid", "email", "profile"),
                List.of("authorization_code", "refresh_token"),
                List.of("code"),
                List.of("client_secret_basic"),
                List.of("public"),
                List.of("sub", "email", "email_verified"));
    }

    public List<AuthorizationServerMetadata> getAuthorizationServers() {
        return authorizationServers;
    }

    private String baseUrl(HttpServletRequest request) {
        return ServletUriComponentsBuilder.fromRequestUri(request)
                .replacePath(null)
                .replaceQuery(null)
                .build()
                .toUriString();
    }
}
