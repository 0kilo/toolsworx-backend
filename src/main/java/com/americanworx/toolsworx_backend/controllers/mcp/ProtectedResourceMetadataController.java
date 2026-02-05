package com.americanworx.toolsworx_backend.controllers.mcp;

import com.americanworx.toolsworx_backend.config.mcp.McpDiscoveryProperties;
import com.americanworx.toolsworx_backend.config.mcp.ProtectedResourceMetadataService;
import com.americanworx.toolsworx_backend.domain.mcp.ProtectedResourceMetadata;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes the Protected Resource Metadata document at the standard well-known location.
 */
@RestController
@RequestMapping("/.well-known/oauth-protected-resource")
public class ProtectedResourceMetadataController {

    private final ProtectedResourceMetadataService metadataService;
    private final McpDiscoveryProperties discoveryProperties;

    public ProtectedResourceMetadataController(ProtectedResourceMetadataService metadataService,
                                               McpDiscoveryProperties discoveryProperties) {
        this.metadataService = metadataService;
        this.discoveryProperties = discoveryProperties;
    }

    @GetMapping("/**")
    public ProtectedResourceMetadata discovery(HttpServletRequest request) {
        return metadataService.metadata(request);
    }

    @GetMapping("/mcp")
    public ProtectedResourceMetadata discoveryForMcp(HttpServletRequest request) {
        return metadataService.metadata(request, discoveryProperties.getResourcePath());
    }

}
