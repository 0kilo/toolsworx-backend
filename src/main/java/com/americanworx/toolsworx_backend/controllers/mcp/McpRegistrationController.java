package com.americanworx.toolsworx_backend.controllers.mcp;

import com.americanworx.toolsworx_backend.domain.mcp.McpCapabilities;
import com.americanworx.toolsworx_backend.domain.mcp.McpInitializeResult;
import com.americanworx.toolsworx_backend.domain.mcp.McpJsonRpcRequest;
import com.americanworx.toolsworx_backend.domain.mcp.McpJsonRpcResponse;
import com.americanworx.toolsworx_backend.domain.mcp.McpServerInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Provides the MCP "register" handshake entry point required by the Model Context Protocol inspector.
 * Returns metadata (login URL + MCP endpoint) so agents know where to continue the auth + streamable
 * HTTP flow without having to hit a 404 (which caused the previous "Invalid OAuth error response").
 */
@CrossOrigin(origins = "https://toolsworx.com,https://www.toolsworx.com,http://localhost:3000,http://localhost:6274", maxAge = 3600)
@RestController
@RequestMapping("/register")
public class McpRegistrationController {

    private static final String JSON_RPC_VERSION = "2.0";
    private static final String PROTOCOL_VERSION = "2024-11-05";

    private final String loginUrl;
    private final McpServerInfo serverInfo;

    public McpRegistrationController(
            @Value("${toolsworx.frontend-base-url:http://localhost:3000}") String frontendBaseUrl,
            @Value("${toolsworx.server-name:Toolsworx Backend}") String serverName,
            @Value("${toolsworx.backend-version:0.0.1}") String serverVersion) {
        String normalized = frontendBaseUrl == null ? "" : frontendBaseUrl.trim();
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        this.loginUrl = normalized + "/login";
        this.serverInfo = new McpServerInfo(serverName, serverVersion, loginUrl);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public McpJsonRpcResponse<McpInitializeResult> register(@RequestBody McpJsonRpcRequest request) {
        Object requestId = request != null && request.getId() != null ? request.getId() : 1;
        McpCapabilities capabilities = new McpCapabilities(
                new McpCapabilities.Logging(),
                new McpCapabilities.Prompts(true),
                new McpCapabilities.Resources(true, true),
                new McpCapabilities.Tools(true));
        McpInitializeResult result = new McpInitializeResult(PROTOCOL_VERSION, capabilities, serverInfo);
        return new McpJsonRpcResponse<>(JSON_RPC_VERSION, requestId, result);
    }
}
