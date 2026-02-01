package com.americanworx.toolsworx_backend.domain.mcp;

/**
 * Response delivered back to the agent: Base64 payload plus a file name.
 */
public record ConversionResult(String fileName, String payload) {
}
