package com.americanworx.toolsworx_backend.domain.mcp;

/**
 * Payload expected by the MCP conversion tools.
 */
public record ConversionRequest(String sourceType, String targetType, String payload, String fileName) {
}
