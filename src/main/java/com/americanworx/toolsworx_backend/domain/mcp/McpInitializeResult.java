package com.americanworx.toolsworx_backend.domain.mcp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response payload returned inside the registration JSON-RPC result.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class McpInitializeResult {

    private final String protocolVersion;
    private final McpCapabilities capabilities;
    private final McpServerInfo serverInfo;

    @JsonCreator
    public McpInitializeResult(
            @JsonProperty("protocolVersion") String protocolVersion,
            @JsonProperty("capabilities") McpCapabilities capabilities,
            @JsonProperty("serverInfo") McpServerInfo serverInfo) {
        this.protocolVersion = protocolVersion;
        this.capabilities = capabilities;
        this.serverInfo = serverInfo;
    }

    public String getProtocolVersion() {
        return protocolVersion;
    }

    public McpCapabilities getCapabilities() {
        return capabilities;
    }

    public McpServerInfo getServerInfo() {
        return serverInfo;
    }
}
