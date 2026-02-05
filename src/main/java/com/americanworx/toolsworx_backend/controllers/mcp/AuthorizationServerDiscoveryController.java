package com.americanworx.toolsworx_backend.controllers.mcp;

import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataService;
import com.americanworx.toolsworx_backend.domain.mcp.AuthorizationServerMetadata;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/.well-known")
public class AuthorizationServerDiscoveryController {

    private final ProtectedResourceMetadataService metadataService;

    public AuthorizationServerDiscoveryController(ProtectedResourceMetadataService metadataService) {
        this.metadataService = metadataService;
    }

    @GetMapping(value = "/oauth-authorization-server", produces = "application/json")
    public AuthorizationServerMetadata authorizationServerMetadata() {
        return firstServer();
    }

    @GetMapping(value = "/openid-configuration", produces = "application/json")
    public Map<String, Object> openIdConfiguration() {
        AuthorizationServerMetadata server = firstServer();
        Map<String, Object> configuration = new LinkedHashMap<>();
        configuration.put("issuer", server.getIssuer());
        configuration.put("authorization_endpoint", server.getAuthorizationEndpoint());
        configuration.put("token_endpoint", server.getTokenEndpoint());
        configuration.put("jwks_uri", server.getJwksUri());
        configuration.put("scopes_supported", server.getScopesSupported());
        configuration.put("grant_types_supported", server.getGrantTypesSupported());
        configuration.put("response_types_supported", server.getResponseTypesSupported());
        configuration.put("token_endpoint_auth_methods_supported", server.getTokenEndpointAuthMethodsSupported());
        configuration.put("subject_types_supported", server.getSubjectTypesSupported());
        configuration.put("claims_supported", server.getClaimsSupported());
        return configuration;
    }

    private AuthorizationServerMetadata firstServer() {
        List<AuthorizationServerMetadata> servers = metadataService.getAuthorizationServers();
        if (servers.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No authorization servers configured");
        }
        return servers.get(0);
    }
}
