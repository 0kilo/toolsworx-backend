package com.americanworx.toolsworx_backend.domain.mcp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Server metadata reported during the MCP registration handshake.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class McpServerInfo {

    private final String name;
    private final String version;
    private final String loginUrl;

    @JsonCreator
    public McpServerInfo(
            @JsonProperty("name") String name,
            @JsonProperty("version") String version,
            @JsonProperty("loginUrl") String loginUrl) {
        this.name = name;
        this.version = version;
        this.loginUrl = loginUrl;
    }

    public String getName() {
        return name;
    }

    public String getVersion() {
        return version;
    }

    public String getLoginUrl() {
        return loginUrl;
    }
}
