package com.americanworx.toolsworx_backend.domain.mcp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Minimal representation of an MCP JSON-RPC request. We only model the fields needed
 * to keep the registration handshake typed while allowing arbitrary params.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class McpJsonRpcRequest {

    private final String jsonrpc;
    private final Object id;
    private final String method;
    private final Object params;

    @JsonCreator
    public McpJsonRpcRequest(
            @JsonProperty("jsonrpc") String jsonrpc,
            @JsonProperty("id") Object id,
            @JsonProperty("method") String method,
            @JsonProperty("params") Object params) {
        this.jsonrpc = jsonrpc;
        this.id = id;
        this.method = method;
        this.params = params;
    }

    public String getJsonrpc() {
        return jsonrpc;
    }

    public Object getId() {
        return id;
    }

    public String getMethod() {
        return method;
    }

    public Object getParams() {
        return params;
    }
}
