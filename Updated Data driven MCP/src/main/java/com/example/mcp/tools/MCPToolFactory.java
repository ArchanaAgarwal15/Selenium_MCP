package com.example.mcp.tools;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.example.mcp.models.MCPToolDefinition;

/**
 * Factory class to create all available MCP tools
 */
public class MCPToolFactory {

    /**
     * Creates a tool to load test data from Excel file
     */
    public static MCPToolDefinition createLoadTestDataTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Load test data from Excel file");

        JsonObject properties = new JsonObject();

        JsonObject filePath = new JsonObject();
        filePath.addProperty("type", "string");
        filePath.addProperty("description", "Path to the Excel file (e.g., data/form-input.xlsx)");
        properties.add("filePath", filePath);

        JsonObject sheetName = new JsonObject();
        sheetName.addProperty("type", "string");
        sheetName.addProperty("description", "Name of the Excel sheet to read");
        properties.add("sheetName", sheetName);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("filePath");
        required.add("sheetName");
        schema.add("required", required);

        return new MCPToolDefinition(
                "load_test_data",
                "Load test data from an Excel file and return as structured data",
                schema
        );
    }

    /**
     * Creates a tool to save test results to Excel
     */
    public static MCPToolDefinition createSaveTestResultsTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Save test results to Excel file");

        JsonObject properties = new JsonObject();

        JsonObject filePath = new JsonObject();
        filePath.addProperty("type", "string");
        filePath.addProperty("description", "Path to save the results Excel file");
        properties.add("filePath", filePath);

        JsonObject sheetName = new JsonObject();
        sheetName.addProperty("type", "string");
        sheetName.addProperty("description", "Name of the sheet to create/update");
        properties.add("sheetName", sheetName);

        JsonObject results = new JsonObject();
        results.addProperty("type", "string");
        results.addProperty("description", "JSON string containing test results array");
        properties.add("results", results);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("filePath");
        required.add("sheetName");
        required.add("results");
        schema.add("required", required);

        return new MCPToolDefinition(
                "save_test_results",
                "Save test execution results to an Excel file",
                schema
        );
    }

    /**
     * Creates a tool to launch and configure Selenium WebDriver
     */
    public static MCPToolDefinition createLaunchBrowserTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Launch and configure a web browser for testing");

        JsonObject properties = new JsonObject();

        JsonObject browser = new JsonObject();
        browser.addProperty("type", "string");
        browser.addProperty("enum", "chrome");
        browser.addProperty("description", "Browser type to launch (currently supports Chrome)");
        properties.add("browser", browser);

        JsonObject headless = new JsonObject();
        headless.addProperty("type", "boolean");
        headless.addProperty("description", "Run browser in headless mode");
        properties.add("headless", headless);

        JsonObject maximize = new JsonObject();
        maximize.addProperty("type", "boolean");
        maximize.addProperty("description", "Maximize browser window on launch");
        properties.add("maximize", maximize);

        schema.add("properties", properties);

        return new MCPToolDefinition(
                "launch_browser",
                "Launch a web browser configured for automated testing",
                schema
        );
    }

    /**
     * Creates a tool to interact with web forms
     */
    public static MCPToolDefinition createFillFormTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Fill form fields with provided data");

        JsonObject properties = new JsonObject();

        JsonObject elementId = new JsonObject();
        elementId.addProperty("type", "string");
        elementId.addProperty("description", "HTML element ID of the field to fill");
        properties.add("elementId", elementId);

        JsonObject value = new JsonObject();
        value.addProperty("type", "string");
        value.addProperty("description", "Value to enter in the field");
        properties.add("value", value);

        JsonObject locatorType = new JsonObject();
        locatorType.addProperty("type", "string");
        locatorType.addProperty("description", "Locator type: id, name, css, xpath");
        locatorType.addProperty("enum", "id");
        properties.add("locatorType", locatorType);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("elementId");
        required.add("value");
        schema.add("required", required);

        return new MCPToolDefinition(
                "fill_form_field",
                "Fill a form field with the provided value",
                schema
        );
    }

    /**
     * Creates a tool to click elements
     */
    public static MCPToolDefinition createClickElementTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Click on a web element");

        JsonObject properties = new JsonObject();

        JsonObject elementId = new JsonObject();
        elementId.addProperty("type", "string");
        elementId.addProperty("description", "Element ID or selector to click");
        properties.add("elementId", elementId);

        JsonObject locatorType = new JsonObject();
        locatorType.addProperty("type", "string");
        locatorType.addProperty("description", "Locator type: id, css, xpath");
        properties.add("locatorType", locatorType);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("elementId");
        schema.add("required", required);

        return new MCPToolDefinition(
                "click_element",
                "Click on a specific web element",
                schema
        );
    }

    /**
     * Creates a tool to execute data-driven tests
     */
    public static MCPToolDefinition createExecuteDataDrivenTestTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Execute a data-driven test with multiple test data rows");

        JsonObject properties = new JsonObject();

        JsonObject testName = new JsonObject();
        testName.addProperty("type", "string");
        testName.addProperty("description", "Name of the test to execute");
        properties.add("testName", testName);

        JsonObject dataFile = new JsonObject();
        dataFile.addProperty("type", "string");
        dataFile.addProperty("description", "Path to the test data Excel file");
        properties.add("dataFile", dataFile);

        JsonObject sheetName = new JsonObject();
        sheetName.addProperty("type", "string");
        sheetName.addProperty("description", "Name of the sheet containing test data");
        properties.add("sheetName", sheetName);

        JsonObject outputFile = new JsonObject();
        outputFile.addProperty("type", "string");
        outputFile.addProperty("description", "Path to save test results Excel file");
        properties.add("outputFile", outputFile);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("testName");
        required.add("dataFile");
        required.add("sheetName");
        schema.add("required", required);

        return new MCPToolDefinition(
                "execute_data_driven_test",
                "Execute a complete data-driven test with test data from Excel",
                schema
        );
    }

    /**
     * Creates a tool to wait for elements
     */
    public static MCPToolDefinition createWaitForElementTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Wait for an element to appear on the page");

        JsonObject properties = new JsonObject();

        JsonObject elementId = new JsonObject();
        elementId.addProperty("type", "string");
        elementId.addProperty("description", "Element ID or selector to wait for");
        properties.add("elementId", elementId);

        JsonObject timeoutSeconds = new JsonObject();
        timeoutSeconds.addProperty("type", "integer");
        timeoutSeconds.addProperty("description", "Maximum time to wait in seconds");
        timeoutSeconds.addProperty("default", 10);
        properties.add("timeoutSeconds", timeoutSeconds);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("elementId");
        schema.add("required", required);

        return new MCPToolDefinition(
                "wait_for_element",
                "Wait for an element to be present on the page",
                schema
        );
    }

    /**
     * Creates a tool to close the browser
     */
    public static MCPToolDefinition createCloseBrowserTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Close the browser and cleanup resources");

        return new MCPToolDefinition(
                "close_browser",
                "Close the web browser and cleanup all resources",
                schema
        );
    }

    /**
     * Creates a tool to get test data summary
     */
    public static MCPToolDefinition createGetTestDataSummaryTool() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "object");
        schema.addProperty("description", "Get summary information about test data");

        JsonObject properties = new JsonObject();

        JsonObject filePath = new JsonObject();
        filePath.addProperty("type", "string");
        filePath.addProperty("description", "Path to the Excel test data file");
        properties.add("filePath", filePath);

        JsonObject sheetName = new JsonObject();
        sheetName.addProperty("type", "string");
        sheetName.addProperty("description", "Name of the sheet to analyze");
        properties.add("sheetName", sheetName);

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("filePath");
        required.add("sheetName");
        schema.add("required", required);

        return new MCPToolDefinition(
                "get_test_data_summary",
                "Get summary statistics about test data (row count, columns, etc.)",
                schema
        );
    }
}
