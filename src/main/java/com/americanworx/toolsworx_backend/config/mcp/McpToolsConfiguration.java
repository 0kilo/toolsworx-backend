package com.americanworx.toolsworx_backend.config.mcp;

import com.americanworx.toolsworx_backend.domain.mcp.ConversionRequest;
import com.americanworx.toolsworx_backend.domain.mcp.ConversionResult;
import com.americanworx.toolsworx_backend.services.mcp.McpConversionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.Assert;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.definition.DefaultToolDefinition;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.chat.model.ToolContext;

import java.io.IOException;
import java.util.List;
import java.util.function.Function;

/**
 * Registers the document/audio/video/image conversion tools with the Spring AI MCP server.
 */
@Configuration
public class McpToolsConfiguration {

    private static final String CONVERSION_SCHEMA = """
            {
              "type": "object",
              "properties": {
                "sourceType": { "type": "string" },
                "targetType": { "type": "string" },
                "payload": { "type": "string" },
                "fileName": { "type": "string" }
              },
              "required": ["sourceType", "targetType", "payload"]
            }
            """;

    private final ObjectMapper objectMapper;

    public McpToolsConfiguration(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public List<ToolCallback> convertToolCallbacks(McpConversionService conversionService) {
        return List.of(
                createTool("document-converter",
                        "Convert between office/document formats using POI, PDFBox, OpenOffice automation.",
                        conversionService::convertDocument),
                createTool("audio-converter",
                        "Transcode audio between MP3, WAV, AAC, FLAC, OPUS, OGG, M4A, ALAC and AIFF.",
                        conversionService::convertAudio),
                createTool("video-converter",
                        "Transcode video containers between MP4, MOV, WEBM, MKV, AVI, FLV, WMV, MPEG and OGV.",
                        conversionService::convertVideo),
                createTool("image-converter",
                        "Re-encode image files while keeping popular container formats (PNG, JPEG, GIF, BMP, TIFF, WEBP, HEIC, SVG).",
                        conversionService::convertImage)
        );
    }

    @Bean
    public ToolCallbackProvider toolCallbackProvider(List<ToolCallback> callbacks) {
        return ToolCallbackProvider.from(callbacks);
    }

    private ToolCallback createTool(String name, String description, Function<ConversionRequest, ConversionResult> executor) {
        Assert.hasText(name, "tool name is required");
        ToolDefinition definition = new DefaultToolDefinition(name, description, CONVERSION_SCHEMA);
        return new SimpleToolCallback(definition, executor, objectMapper);
    }

    private static final class SimpleToolCallback implements ToolCallback {

        private final ToolDefinition definition;
        private final Function<ConversionRequest, ConversionResult> executor;
        private final ObjectMapper mapper;

        SimpleToolCallback(ToolDefinition definition,
                           Function<ConversionRequest, ConversionResult> executor,
                           ObjectMapper mapper) {
            this.definition = definition;
            this.executor = executor;
            this.mapper = mapper;
        }

        // @Override
        // public String getName() {
        //     return definition.name();
        // }

        // @Override
        // public String getDescription() {
        //     return definition.description();
        // }

        // @Override
        // public String getInputTypeSchema() {
        //     return definition.inputSchema();
        // }

        @Override
        public String call(String request) {
            return callInternal(request);
        }

        @Override
        public String call(String request, ToolContext context) {
            return callInternal(request);
        }

        @Override
        public ToolDefinition getToolDefinition() {
            return definition;
        }

        private String callInternal(String request) {
            try {
                ConversionRequest conversionRequest = mapper.readValue(request, ConversionRequest.class);
                ConversionResult result = executor.apply(conversionRequest);
                return mapper.writeValueAsString(result);
            } catch (IOException ex) {
                throw new IllegalArgumentException("Failed to serialize tool payload", ex);
            }
        }
    }
}
