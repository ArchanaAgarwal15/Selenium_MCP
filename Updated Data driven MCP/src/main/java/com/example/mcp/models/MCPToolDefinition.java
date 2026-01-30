package com.example.mcp.models;

import com.google.gson.JsonObject;

/**
 * MCP Tool Definition - Defines a tool that can be called by AI assistants
 * Follows Model Context Protocol specification
 */
public class MCPToolDefinition {
    private String name;
    private String description;
    private JsonObject inputSchema;

    public MCPToolDefinition(String name, String description, JsonObject inputSchema) {
        this.name = name;
        this.description = description;
        this.inputSchema = inputSchema;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public JsonObject getInputSchema() {
        return inputSchema;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("name", name);
        json.addProperty("description", description);
        json.add("inputSchema", inputSchema);
        return json;
    }
}
