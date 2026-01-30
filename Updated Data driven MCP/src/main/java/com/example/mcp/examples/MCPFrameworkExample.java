package com.example.mcp.examples;

import com.example.mcp.MCPServer;
import com.google.gson.JsonObject;

/**
 * Example usage of the Selenium MCP Framework
 */
public class MCPFrameworkExample {

    public static void main(String[] args) {
        // Initialize the MCP Server
        MCPServer.init();

        try {
            // Example 1: Load test data from Excel
            exampleLoadTestData();

            // Example 2: Launch browser and fill form
            exampleLaunchAndFillForm();

            // Example 3: Execute data-driven test
            exampleDataDrivenTest();

            // Example 4: Get test data summary
            exampleGetTestDataSummary();

        } finally {
            // Cleanup
            MCPServer.shutdown();
        }
    }

    /**
     * Example 1: Load test data from Excel
     */
    private static void exampleLoadTestData() {
        System.out.println("\n--- Example 1: Load Test Data ---");

        JsonObject arguments = new JsonObject();
        arguments.addProperty("filePath", "data/form-input.xlsx");
        arguments.addProperty("sheetName", "FormData");

        var response = MCPServer.executeTool("load_test_data", arguments);

        if (response.isSuccess()) {
            System.out.println("✓ Test data loaded successfully");
            System.out.println("Response: " + response.toJson().toString());
        } else {
            System.out.println("✗ Failed to load test data: " + response.getError());
        }
    }

    /**
     * Example 2: Launch browser and fill form
     */
    private static void exampleLaunchAndFillForm() {
        System.out.println("\n--- Example 2: Launch Browser and Fill Form ---");

        // Step 1: Launch browser
        System.out.println("\nStep 1: Launching browser...");
        JsonObject launchArgs = new JsonObject();
        launchArgs.addProperty("browser", "chrome");
        launchArgs.addProperty("headless", false);
        launchArgs.addProperty("maximize", true);

        var launchResponse = MCPServer.executeTool("launch_browser", launchArgs);
        if (!launchResponse.isSuccess()) {
            System.out.println("✗ Failed to launch browser: " + launchResponse.getError());
            return;
        }

        String sessionId = launchResponse.getData().get("sessionId").getAsString();
        System.out.println("✓ Browser launched with session: " + sessionId);

        try {
            // Step 2: Fill form field - First Name
            System.out.println("\nStep 2: Filling first name field...");
            JsonObject fillFirstNameArgs = new JsonObject();
            fillFirstNameArgs.addProperty("elementId", "first-name");
            fillFirstNameArgs.addProperty("value", "John");
            fillFirstNameArgs.addProperty("locatorType", "id");

            var fillResponse = MCPServer.executeTool("fill_form_field", fillFirstNameArgs);
            if (fillResponse.isSuccess()) {
                System.out.println("✓ First name filled: " + fillResponse.getMessage());
            }

            // Step 3: Fill form field - Last Name
            System.out.println("\nStep 3: Filling last name field...");
            JsonObject fillLastNameArgs = new JsonObject();
            fillLastNameArgs.addProperty("elementId", "last-name");
            fillLastNameArgs.addProperty("value", "Doe");

            fillResponse = MCPServer.executeTool("fill_form_field", fillLastNameArgs);
            if (fillResponse.isSuccess()) {
                System.out.println("✓ Last name filled: " + fillResponse.getMessage());
            }

            // Step 4: Fill form field - Job Title
            System.out.println("\nStep 4: Filling job title field...");
            JsonObject fillJobTitleArgs = new JsonObject();
            fillJobTitleArgs.addProperty("elementId", "job-title");
            fillJobTitleArgs.addProperty("value", "QA Engineer");

            fillResponse = MCPServer.executeTool("fill_form_field", fillJobTitleArgs);
            if (fillResponse.isSuccess()) {
                System.out.println("✓ Job title filled: " + fillResponse.getMessage());
            }

            // Step 5: Click submit button
            System.out.println("\nStep 5: Clicking submit button...");
            JsonObject clickArgs = new JsonObject();
            clickArgs.addProperty("elementId", "submit-button");
            clickArgs.addProperty("locatorType", "id");

            var clickResponse = MCPServer.executeTool("click_element", clickArgs);
            if (clickResponse.isSuccess()) {
                System.out.println("✓ Submit button clicked: " + clickResponse.getMessage());
            }

            // Step 6: Wait for success alert
            System.out.println("\nStep 6: Waiting for success alert...");
            JsonObject waitArgs = new JsonObject();
            waitArgs.addProperty("elementId", "success-alert");
            waitArgs.addProperty("timeoutSeconds", 10);

            var waitResponse = MCPServer.executeTool("wait_for_element", waitArgs);
            if (waitResponse.isSuccess()) {
                System.out.println("✓ Success alert appeared: " + waitResponse.getMessage());
            }

        } finally {
            // Step 7: Close browser
            System.out.println("\nStep 7: Closing browser...");
            var closeResponse = MCPServer.executeTool("close_browser", new JsonObject());
            if (closeResponse.isSuccess()) {
                System.out.println("✓ Browser closed: " + closeResponse.getMessage());
            }
        }
    }

    /**
     * Example 3: Execute data-driven test
     */
    private static void exampleDataDrivenTest() {
        System.out.println("\n--- Example 3: Execute Data-Driven Test ---");

        JsonObject arguments = new JsonObject();
        arguments.addProperty("testName", "submitForm_shouldShowSuccess");
        arguments.addProperty("dataFile", "data/form-input.xlsx");
        arguments.addProperty("sheetName", "FormData");
        arguments.addProperty("outputFile", "data/form-output.xlsx");

        var response = MCPServer.executeTool("execute_data_driven_test", arguments);

        if (response.isSuccess()) {
            System.out.println("✓ Data-driven test executed");

            var data = response.getData();
            int totalTests = data.get("totalTests").getAsInt();
            int passed = data.get("passed").getAsInt();
            int failed = data.get("failed").getAsInt();

            System.out.println(String.format("  Total Tests: %d", totalTests));
            System.out.println(String.format("  Passed: %d", passed));
            System.out.println(String.format("  Failed: %d", failed));
            System.out.println(String.format("  Results saved to: data/form-output.xlsx"));
        } else {
            System.out.println("✗ Test failed: " + response.getError());
        }
    }

    /**
     * Example 4: Get test data summary
     */
    private static void exampleGetTestDataSummary() {
        System.out.println("\n--- Example 4: Get Test Data Summary ---");

        JsonObject arguments = new JsonObject();
        arguments.addProperty("filePath", "data/form-input.xlsx");
        arguments.addProperty("sheetName", "FormData");

        var response = MCPServer.executeTool("get_test_data_summary", arguments);

        if (response.isSuccess()) {
            System.out.println("✓ Test data summary retrieved");

            var data = response.getData();
            System.out.println("  File: " + data.get("filePath").getAsString());
            System.out.println("  Sheet: " + data.get("sheetName").getAsString());
            System.out.println("  Total Rows: " + data.get("totalRows").getAsInt());
            System.out.println("  Total Columns: " + data.get("totalColumns").getAsInt());
            System.out.println("  Columns: " + data.get("columns").toString());
        } else {
            System.out.println("✗ Failed to get summary: " + response.getError());
        }
    }
}
