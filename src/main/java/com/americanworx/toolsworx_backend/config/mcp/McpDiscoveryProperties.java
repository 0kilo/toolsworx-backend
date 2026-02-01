package com.americanworx.toolsworx_backend.config.mcp;

import com.americanworx.toolsworx_backend.domain.mcp.AuthorizationServerMetadata;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Configuration properties that drive the MCP protected resource discovery document.
 */
@ConfigurationProperties(prefix = "toolsworx.auth.discovery")
public class McpDiscoveryProperties {

    private String metadataPath = "/.well-known/oauth-protected-resource";
    private String resourcePath = "/mcp";
    private String resourceDocumentation = "https://toolsworx.com/docs/mcp-auth";
    private String realm = "Toolsworx Backend";
    private String requiredScope = "toolsworx.mcp";
    private final List<String> bearerMethodsSupported = new ArrayList<>(List.of("https://www.rfc-editor.org/rfc/rfc6750#section-2.1"));
    private final List<String> audiencesSupported = new ArrayList<>();
    private final List<AuthorizationServerProperties> authorizationServers = new ArrayList<>();

    public String getMetadataPath() {
        return metadataPath;
    }

    public void setMetadataPath(String metadataPath) {
        this.metadataPath = metadataPath;
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public void setResourcePath(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public String getResourceDocumentation() {
        return resourceDocumentation;
    }

    public void setResourceDocumentation(String resourceDocumentation) {
        this.resourceDocumentation = resourceDocumentation;
    }

    public String getRealm() {
        return realm;
    }

    public void setRealm(String realm) {
        this.realm = realm;
    }

    public String getRequiredScope() {
        return requiredScope;
    }

    public void setRequiredScope(String requiredScope) {
        this.requiredScope = requiredScope;
    }

    public List<String> getBearerMethodsSupported() {
        return Collections.unmodifiableList(bearerMethodsSupported);
    }

    public void setBearerMethodsSupported(List<String> methods) {
        this.bearerMethodsSupported.clear();
        if (methods != null) {
            this.bearerMethodsSupported.addAll(methods);
        }
    }

    public List<String> getAudiencesSupported() {
        return Collections.unmodifiableList(audiencesSupported);
    }

    public void setAudiencesSupported(List<String> audiencesSupported) {
        this.audiencesSupported.clear();
        if (audiencesSupported != null) {
            this.audiencesSupported.addAll(audiencesSupported);
        }
    }

    public List<AuthorizationServerProperties> getAuthorizationServers() {
        return Collections.unmodifiableList(authorizationServers);
    }

    public void setAuthorizationServers(List<AuthorizationServerProperties> authorizationServers) {
        this.authorizationServers.clear();
        if (authorizationServers != null) {
            this.authorizationServers.addAll(authorizationServers);
        }
    }

    public static final class AuthorizationServerProperties {

        private String issuer;
        private String authorizationEndpoint;
        private String tokenEndpoint;
        private String jwksUri;
        private final List<String> scopesSupported = new ArrayList<>();
        private final List<String> grantTypesSupported = new ArrayList<>();
        private final List<String> responseTypesSupported = new ArrayList<>();
        private final List<String> tokenEndpointAuthMethodsSupported = new ArrayList<>();
        private final List<String> subjectTypesSupported = new ArrayList<>();
        private final List<String> claimsSupported = new ArrayList<>();

        public String getIssuer() {
            return issuer;
        }

        public void setIssuer(String issuer) {
            this.issuer = issuer;
        }

        public String getAuthorizationEndpoint() {
            return authorizationEndpoint;
        }

        public void setAuthorizationEndpoint(String authorizationEndpoint) {
            this.authorizationEndpoint = authorizationEndpoint;
        }

        public String getTokenEndpoint() {
            return tokenEndpoint;
        }

        public void setTokenEndpoint(String tokenEndpoint) {
            this.tokenEndpoint = tokenEndpoint;
        }

        public String getJwksUri() {
            return jwksUri;
        }

        public void setJwksUri(String jwksUri) {
            this.jwksUri = jwksUri;
        }

        public List<String> getScopesSupported() {
            return Collections.unmodifiableList(scopesSupported);
        }

        public void setScopesSupported(List<String> scopesSupported) {
            this.scopesSupported.clear();
            if (scopesSupported != null) {
                this.scopesSupported.addAll(scopesSupported);
            }
        }

        public List<String> getGrantTypesSupported() {
            return Collections.unmodifiableList(grantTypesSupported);
        }

        public void setGrantTypesSupported(List<String> grantTypesSupported) {
            this.grantTypesSupported.clear();
            if (grantTypesSupported != null) {
                this.grantTypesSupported.addAll(grantTypesSupported);
            }
        }

        public List<String> getResponseTypesSupported() {
            return Collections.unmodifiableList(responseTypesSupported);
        }

        public void setResponseTypesSupported(List<String> responseTypesSupported) {
            this.responseTypesSupported.clear();
            if (responseTypesSupported != null) {
                this.responseTypesSupported.addAll(responseTypesSupported);
            }
        }

        public List<String> getTokenEndpointAuthMethodsSupported() {
            return Collections.unmodifiableList(tokenEndpointAuthMethodsSupported);
        }

        public void setTokenEndpointAuthMethodsSupported(List<String> tokenEndpointAuthMethodsSupported) {
            this.tokenEndpointAuthMethodsSupported.clear();
            if (tokenEndpointAuthMethodsSupported != null) {
                this.tokenEndpointAuthMethodsSupported.addAll(tokenEndpointAuthMethodsSupported);
            }
        }

        public List<String> getSubjectTypesSupported() {
            return Collections.unmodifiableList(subjectTypesSupported);
        }

        public void setSubjectTypesSupported(List<String> subjectTypesSupported) {
            this.subjectTypesSupported.clear();
            if (subjectTypesSupported != null) {
                this.subjectTypesSupported.addAll(subjectTypesSupported);
            }
        }

        public List<String> getClaimsSupported() {
            return Collections.unmodifiableList(claimsSupported);
        }

        public void setClaimsSupported(List<String> claimsSupported) {
            this.claimsSupported.clear();
            if (claimsSupported != null) {
                this.claimsSupported.addAll(claimsSupported);
            }
        }

        AuthorizationServerMetadata toMetadata() {
            return new AuthorizationServerMetadata(
                    issuer,
                    authorizationEndpoint,
                    tokenEndpoint,
                    jwksUri,
                    scopesSupported,
                    grantTypesSupported,
                    responseTypesSupported,
                    tokenEndpointAuthMethodsSupported,
                    subjectTypesSupported,
                    claimsSupported);
        }
    }
}
