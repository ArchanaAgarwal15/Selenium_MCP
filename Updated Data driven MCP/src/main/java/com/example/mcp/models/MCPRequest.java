package com.example.mcp.models;

import com.google.gson.JsonObject;

/**
 * MCP Request - Represents a request to execute a tool
 */
public class MCPRequest {
    private String toolName;
    private JsonObject arguments;

    public MCPRequest(String toolName, JsonObject arguments) {
        this.toolName = toolName;
        this.arguments = arguments;
    }

    public String getToolName() {
        return toolName;
    }

    public JsonObject getArguments() {
        return arguments;
    }

    public String getStringArgument(String key) {
        return arguments.has(key) ? arguments.get(key).getAsString() : null;
    }

    public int getIntArgument(String key) {
        return arguments.has(key) ? arguments.get(key).getAsInt() : 0;
    }

    public boolean getBooleanArgument(String key) {
        return arguments.has(key) && arguments.get(key).getAsBoolean();
    }
}
