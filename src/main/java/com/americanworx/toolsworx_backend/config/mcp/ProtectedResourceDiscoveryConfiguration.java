package com.americanworx.toolsworx_backend.config.mcp;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(McpDiscoveryProperties.class)
public class ProtectedResourceDiscoveryConfiguration {
}
