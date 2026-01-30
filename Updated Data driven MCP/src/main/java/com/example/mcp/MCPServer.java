package com.example.mcp;

import com.example.mcp.handlers.DataDrivenTestHandler;
import com.example.mcp.handlers.ExcelDataHandler;
import com.example.mcp.handlers.SeleniumWebDriverHandler;
import com.example.mcp.models.MCPRequest;
import com.example.mcp.models.MCPResponse;
import com.example.mcp.tools.MCPToolFactory;
import com.example.mcp.models.MCPToolDefinition;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.*;

/**
 * MCP (Model Context Protocol) Server for Selenium WebDriver Framework
 * Exposes test automation functions as tools for AI assistants
 */
public class MCPServer {
    private static final Gson gson = new Gson();
    private static final Map<String, MCPToolDefinition> tools = new LinkedHashMap<>();

    static {
        // Register all available tools
        tools.put("load_test_data", MCPToolFactory.createLoadTestDataTool());
        tools.put("save_test_results", MCPToolFactory.createSaveTestResultsTool());
        tools.put("launch_browser", MCPToolFactory.createLaunchBrowserTool());
        tools.put("fill_form_field", MCPToolFactory.createFillFormTool());
        tools.put("click_element", MCPToolFactory.createClickElementTool());
        tools.put("wait_for_element", MCPToolFactory.createWaitForElementTool());
        tools.put("close_browser", MCPToolFactory.createCloseBrowserTool());
        tools.put("execute_data_driven_test", MCPToolFactory.createExecuteDataDrivenTestTool());
        tools.put("get_test_data_summary", MCPToolFactory.createGetTestDataSummaryTool());
    }

    /**
     * Get all available tools
     */
    public static JsonArray getAvailableTools() {
        JsonArray toolsArray = new JsonArray();
        for (MCPToolDefinition tool : tools.values()) {
            toolsArray.add(tool.toJson());
        }
        return toolsArray;
    }

    /**
     * Execute a tool based on the request
     */
    public static MCPResponse executeTool(String toolName, JsonObject arguments) {
        MCPRequest request = new MCPRequest(toolName, arguments);

        return switch (toolName) {
            // Excel/Data Tools
            case "load_test_data" -> ExcelDataHandler.loadTestData(request);
            case "save_test_results" -> ExcelDataHandler.saveTestResults(request);
            case "get_test_data_summary" -> ExcelDataHandler.getTestDataSummary(request);

            // Selenium/Browser Tools
            case "launch_browser" -> SeleniumWebDriverHandler.launchBrowser(request);
            case "fill_form_field" -> SeleniumWebDriverHandler.fillFormField(request);
            case "click_element" -> SeleniumWebDriverHandler.clickElement(request);
            case "wait_for_element" -> SeleniumWebDriverHandler.waitForElement(request);
            case "close_browser" -> SeleniumWebDriverHandler.closeBrowser(request);

            // Test Execution Tools
            case "execute_data_driven_test" -> DataDrivenTestHandler.executeDataDrivenTest(request);

            default -> MCPResponse.error("Unknown tool: " + toolName);
        };
    }

    /**
     * Get server information
     */
    public static JsonObject getServerInfo() {
        JsonObject info = new JsonObject();
        info.addProperty("name", "Selenium MCP Data-Driven Framework");
        info.addProperty("version", "1.0.0");
        info.addProperty("description", "MCP server for automating Selenium WebDriver tests with Excel data");
        info.addProperty("toolCount", tools.size());

        JsonArray supportedTools = new JsonArray();
        for (String toolName : tools.keySet()) {
            supportedTools.add(toolName);
        }
        info.add("supportedTools", supportedTools);

        return info;
    }

    /**
     * Initialize the server
     */
    public static void init() {
        System.out.println("========================================");
        System.out.println("Selenium MCP Data-Driven Framework");
        System.out.println("========================================");
        System.out.println("Server initialized with " + tools.size() + " tools");
        System.out.println("");
        System.out.println("Available Tools:");
        for (String toolName : tools.keySet()) {
            System.out.println("  - " + toolName);
        }
        System.out.println("");
        System.out.println("Ready to accept MCP requests...");
        System.out.println("========================================");
    }

    /**
     * Cleanup resources
     */
    public static void shutdown() {
        System.out.println("Shutting down MCP Server...");
        SeleniumWebDriverHandler.cleanupAllSessions();
        System.out.println("MCP Server shutdown complete.");
    }

    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        init();

        // Example: Launch browser
        JsonObject launchArgs = new JsonObject();
        launchArgs.addProperty("browser", "chrome");
        launchArgs.addProperty("headless", false);
        launchArgs.addProperty("maximize", true);

        MCPResponse response = executeTool("launch_browser", launchArgs);
        System.out.println("\nLaunch Browser Response:");
        System.out.println(response.toJson().toString());

        // Cleanup
        shutdown();
    }
}
