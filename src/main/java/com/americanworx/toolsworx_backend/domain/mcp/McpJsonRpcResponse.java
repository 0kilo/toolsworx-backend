package com.americanworx.toolsworx_backend.domain.mcp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Typed wrapper for MCP JSON-RPC responses such as the registration handshake reply.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class McpJsonRpcResponse<T> {

    private final String jsonrpc;
    private final Object id;
    private final T result;

    @JsonCreator
    public McpJsonRpcResponse(
            @JsonProperty("jsonrpc") String jsonrpc,
            @JsonProperty("id") Object id,
            @JsonProperty("result") T result) {
        this.jsonrpc = jsonrpc;
        this.id = id;
        this.result = result;
    }

    public String getJsonrpc() {
        return jsonrpc;
    }

    public Object getId() {
        return id;
    }

    public T getResult() {
        return result;
    }
}
