// package com.americanworx.toolsworx_backend.controllers.mcp;

// import jakarta.servlet.ServletException;
// import jakarta.servlet.http.HttpServletRequest;
// import jakarta.servlet.http.HttpServletResponse;
// import org.slf4j.Logger;
// import org.slf4j.LoggerFactory;
// import org.springframework.web.bind.annotation.CrossOrigin;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import java.io.IOException;

// /**
//  * Forwards MCP streamable HTTP traffic under {@code /api/mcp} to the built-in MCP endpoint.
//  */
// @CrossOrigin(origins = "https://toolsworx.com,https://www.toolsworx.com,http://localhost:3000,http://localhost:6274", maxAge = 3600)
// @RestController
// @RequestMapping("/mcp")
// public class McpProxyController {

//     private static final Logger logger = LoggerFactory.getLogger(McpProxyController.class);
// // 
//     /**
//      * Delegates every request to the underlying MCP router so WebSocket, SSE, and JSON-RPC
//      * traffic can continue to live under {@code /mcp} while the external API surface stays
//      * on {@code /api/mcp}.
//      */
//     @RequestMapping
//     public void proxy(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
//         logger.debug("Forwarding {} request to MCP endpoint", request.getMethod());
//         request.getRequestDispatcher("/mcp").forward(request, response);
//     }
// }
