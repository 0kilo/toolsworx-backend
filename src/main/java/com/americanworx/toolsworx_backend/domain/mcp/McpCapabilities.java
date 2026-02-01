package com.americanworx.toolsworx_backend.domain.mcp;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Capabilities object returned by the MCP registration handshake.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class McpCapabilities {

    private final Logging logging;
    private final Prompts prompts;
    private final Resources resources;
    private final Tools tools;

    @JsonCreator
    public McpCapabilities(
            @JsonProperty("logging") Logging logging,
            @JsonProperty("prompts") Prompts prompts,
            @JsonProperty("resources") Resources resources,
            @JsonProperty("tools") Tools tools) {
        this.logging = logging;
        this.prompts = prompts;
        this.resources = resources;
        this.tools = tools;
    }

    public Logging getLogging() {
        return logging;
    }

    public Prompts getPrompts() {
        return prompts;
    }

    public Resources getResources() {
        return resources;
    }

    public Tools getTools() {
        return tools;
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static final class Logging {
        @JsonCreator
        public Logging() {
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static final class Prompts {
        private final boolean listChanged;

        @JsonCreator
        public Prompts(@JsonProperty("listChanged") boolean listChanged) {
            this.listChanged = listChanged;
        }

        public boolean isListChanged() {
            return listChanged;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static final class Resources {
        private final boolean subscribe;
        private final boolean listChanged;

        @JsonCreator
        public Resources(
                @JsonProperty("subscribe") boolean subscribe,
                @JsonProperty("listChanged") boolean listChanged) {
            this.subscribe = subscribe;
            this.listChanged = listChanged;
        }

        public boolean isSubscribe() {
            return subscribe;
        }

        public boolean isListChanged() {
            return listChanged;
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static final class Tools {
        private final boolean listChanged;

        @JsonCreator
        public Tools(@JsonProperty("listChanged") boolean listChanged) {
            this.listChanged = listChanged;
        }

        public boolean isListChanged() {
            return listChanged;
        }
    }
}
