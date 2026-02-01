package com.americanworx.toolsworx_backend.domain.mcp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;

/**
 * Carries the metadata described in RFC9728 that tells clients where to locate
 * authorization servers for a protected resource.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ProtectedResourceMetadata {

    private final String resource;
    private final List<AuthorizationServerMetadata> authorizationServers;
    private final List<String> bearerMethodsSupported;
    private final List<String> audiencesSupported;
    private final String resourceDocumentation;

    @JsonCreator
    public ProtectedResourceMetadata(
            @JsonProperty("resource") String resource,
            @JsonProperty("authorization_servers") List<AuthorizationServerMetadata> authorizationServers,
            @JsonProperty("bearer_methods_supported") List<String> bearerMethodsSupported,
            @JsonProperty("audiences_supported") List<String> audiencesSupported,
            @JsonProperty("resource_documentation") String resourceDocumentation) {
        this.resource = resource;
        this.authorizationServers = authorizationServers == null ? Collections.emptyList() : List.copyOf(authorizationServers);
        this.bearerMethodsSupported = bearerMethodsSupported == null ? Collections.emptyList() : List.copyOf(bearerMethodsSupported);
        this.audiencesSupported = audiencesSupported == null ? Collections.emptyList() : List.copyOf(audiencesSupported);
        this.resourceDocumentation = resourceDocumentation;
    }

    public String getResource() {
        return resource;
    }

    public List<AuthorizationServerMetadata> getAuthorizationServers() {
        return authorizationServers;
    }

    public List<String> getBearerMethodsSupported() {
        return bearerMethodsSupported;
    }

    public List<String> getAudiencesSupported() {
        return audiencesSupported;
    }

    public String getResourceDocumentation() {
        return resourceDocumentation;
    }
}
