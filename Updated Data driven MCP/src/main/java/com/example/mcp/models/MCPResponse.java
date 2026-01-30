package com.example.mcp.models;

import com.google.gson.JsonObject;

/**
 * MCP Response - Response returned by tool execution
 */
public class MCPResponse {
    private boolean success;
    private String message;
    private JsonObject data;
    private String error;

    public MCPResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
        this.data = new JsonObject();
    }

    public MCPResponse(boolean success, String message, JsonObject data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static MCPResponse success(String message, JsonObject data) {
        return new MCPResponse(true, message, data);
    }

    public static MCPResponse error(String errorMessage) {
        MCPResponse response = new MCPResponse(false, "Error");
        response.error = errorMessage;
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public JsonObject getData() {
        return data;
    }

    public String getError() {
        return error;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("success", success);
        json.addProperty("message", message);
        json.add("data", data);
        if (error != null) {
            json.addProperty("error", error);
        }
        return json;
    }
}
