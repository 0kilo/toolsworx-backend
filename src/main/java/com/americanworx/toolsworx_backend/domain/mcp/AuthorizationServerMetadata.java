package com.americanworx.toolsworx_backend.domain.mcp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.List;

/**
 * Represents an authorization server declaration inside the Protected Resource Metadata document.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class AuthorizationServerMetadata {

    private final String issuer;
    private final String authorizationEndpoint;
    private final String tokenEndpoint;
    private final String jwksUri;
    private final List<String> scopesSupported;
    private final List<String> grantTypesSupported;
    private final List<String> responseTypesSupported;
    private final List<String> tokenEndpointAuthMethodsSupported;
    private final List<String> subjectTypesSupported;
    private final List<String> claimsSupported;

    @JsonCreator
    public AuthorizationServerMetadata(
            @JsonProperty("issuer") String issuer,
            @JsonProperty("authorization_endpoint") String authorizationEndpoint,
            @JsonProperty("token_endpoint") String tokenEndpoint,
            @JsonProperty("jwks_uri") String jwksUri,
            @JsonProperty("scopes_supported") List<String> scopesSupported,
            @JsonProperty("grant_types_supported") List<String> grantTypesSupported,
            @JsonProperty("response_types_supported") List<String> responseTypesSupported,
            @JsonProperty("token_endpoint_auth_methods_supported") List<String> tokenEndpointAuthMethodsSupported,
            @JsonProperty("subject_types_supported") List<String> subjectTypesSupported,
            @JsonProperty("claims_supported") List<String> claimsSupported) {
        this.issuer = issuer;
        this.authorizationEndpoint = authorizationEndpoint;
        this.tokenEndpoint = tokenEndpoint;
        this.jwksUri = jwksUri;
        this.scopesSupported = scopesSupported == null ? Collections.emptyList() : Collections.unmodifiableList(List.copyOf(scopesSupported));
        this.grantTypesSupported = grantTypesSupported == null ? Collections.emptyList() : Collections.unmodifiableList(List.copyOf(grantTypesSupported));
        this.responseTypesSupported = responseTypesSupported == null ? Collections.emptyList() : Collections.unmodifiableList(List.copyOf(responseTypesSupported));
        this.tokenEndpointAuthMethodsSupported = tokenEndpointAuthMethodsSupported == null ? Collections.emptyList()
                : Collections.unmodifiableList(List.copyOf(tokenEndpointAuthMethodsSupported));
        this.subjectTypesSupported = subjectTypesSupported == null ? Collections.emptyList() : Collections.unmodifiableList(List.copyOf(subjectTypesSupported));
        this.claimsSupported = claimsSupported == null ? Collections.emptyList() : Collections.unmodifiableList(List.copyOf(claimsSupported));
    }

    public String getIssuer() {
        return issuer;
    }

    public String getAuthorizationEndpoint() {
        return authorizationEndpoint;
    }

    public String getTokenEndpoint() {
        return tokenEndpoint;
    }

    public String getJwksUri() {
        return jwksUri;
    }

    public List<String> getScopesSupported() {
        return scopesSupported;
    }

    public List<String> getGrantTypesSupported() {
        return grantTypesSupported;
    }

    public List<String> getResponseTypesSupported() {
        return responseTypesSupported;
    }

    public List<String> getTokenEndpointAuthMethodsSupported() {
        return tokenEndpointAuthMethodsSupported;
    }

    public List<String> getSubjectTypesSupported() {
        return subjectTypesSupported;
    }

    public List<String> getClaimsSupported() {
        return claimsSupported;
    }
}
