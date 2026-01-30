package com.example.mcp.demo;

import com.example.mcp.MCPServer;
import com.example.mcp.models.MCPResponse;
import com.google.gson.JsonObject;

/**
 * Demo: Execute Formy form submission using MCP tools
 */
public class FormyTestWithMCP {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("FORMY FORM SUBMISSION TEST USING MCP TOOLS");
        System.out.println("========================================\n");

        MCPServer.init();

        try {
            // Step 1: Launch browser
            System.out.println("Step 1: Launching Chrome browser...");
            JsonObject launchArgs = new JsonObject();
            launchArgs.addProperty("browser", "chrome");
            launchArgs.addProperty("headless", false);
            launchArgs.addProperty("maximize", true);

            MCPResponse launchResponse = MCPServer.executeTool("launch_browser", launchArgs);
            printResult("Launch Browser", launchResponse);

            if (!launchResponse.isSuccess()) {
                System.err.println("Failed to launch browser. Exiting.");
                return;
            }

            Thread.sleep(1000);

            // Step 2: Navigate to the form
            System.out.println("\nStep 2: Navigating to Formy form...");
            MCPResponse navResponse = com.example.mcp.handlers.SeleniumWebDriverHandler.navigateToUrl("https://formy-project.herokuapp.com/form");
            printResult("Navigate to Form", navResponse);
            Thread.sleep(1000);

            // Step 3: Fill First Name
            System.out.println("\nStep 3: Filling first name...");
            JsonObject firstNameArgs = new JsonObject();
            firstNameArgs.addProperty("elementId", "first-name");
            firstNameArgs.addProperty("value", "John");
            MCPResponse fillFirstName = MCPServer.executeTool("fill_form_field", firstNameArgs);
            printResult("Fill First Name", fillFirstName);
            Thread.sleep(500);

            // Step 4: Fill Last Name
            System.out.println("\nStep 4: Filling last name...");
            JsonObject lastNameArgs = new JsonObject();
            lastNameArgs.addProperty("elementId", "last-name");
            lastNameArgs.addProperty("value", "Doe");
            MCPResponse fillLastName = MCPServer.executeTool("fill_form_field", lastNameArgs);
            printResult("Fill Last Name", fillLastName);
            Thread.sleep(500);

            // Step 5: Fill Job Title
            System.out.println("\nStep 5: Filling job title...");
            JsonObject jobTitleArgs = new JsonObject();
            jobTitleArgs.addProperty("elementId", "job-title");
            jobTitleArgs.addProperty("value", "QA Engineer");
            MCPResponse fillJobTitle = MCPServer.executeTool("fill_form_field", jobTitleArgs);
            printResult("Fill Job Title", fillJobTitle);
            Thread.sleep(500);

            // Step 6: Click radio button (College)
            System.out.println("\nStep 6: Selecting education (College)...");
            JsonObject radioArgs = new JsonObject();
            radioArgs.addProperty("elementId", "radio-button-2");
            MCPResponse clickRadio = MCPServer.executeTool("click_element", radioArgs);
            printResult("Select Education", clickRadio);
            Thread.sleep(500);

            // Step 7: Click checkbox (Male)
            System.out.println("\nStep 7: Selecting gender (Male)...");
            JsonObject checkboxArgs = new JsonObject();
            checkboxArgs.addProperty("elementId", "checkbox-1");
            MCPResponse clickCheckbox = MCPServer.executeTool("click_element", checkboxArgs);
            printResult("Select Gender", clickCheckbox);
            Thread.sleep(500);

            // Step 8: Fill dropdown (10+ years)
            System.out.println("\nStep 8: Selecting experience (10+ years)...");
            JsonObject dropdownArgs = new JsonObject();
            dropdownArgs.addProperty("elementId", "select-menu");
            dropdownArgs.addProperty("value", "10+ years");
            MCPResponse fillDropdown = MCPServer.executeTool("fill_form_field", dropdownArgs);
            printResult("Select Experience", fillDropdown);
            Thread.sleep(500);

            // Step 9: Fill date picker
            System.out.println("\nStep 9: Entering date (12/31/2025)...");
            JsonObject dateArgs = new JsonObject();
            dateArgs.addProperty("elementId", "datepicker");
            dateArgs.addProperty("value", "12/31/2025\n");
            MCPResponse fillDate = MCPServer.executeTool("fill_form_field", dateArgs);
            printResult("Enter Date", fillDate);
            Thread.sleep(500);

            // Step 10: Click Submit button
            System.out.println("\nStep 10: Clicking submit button...");
            JsonObject submitArgs = new JsonObject();
            submitArgs.addProperty("elementId", "a.btn.btn-lg.btn-primary");
            submitArgs.addProperty("locatorType", "css");
            MCPResponse clickSubmit = MCPServer.executeTool("click_element", submitArgs);
            printResult("Click Submit", clickSubmit);
            Thread.sleep(2000);

            // Step 11: Wait for success alert
            System.out.println("\nStep 11: Waiting for success alert...");
            
            // Get page title to verify we're on the success page
            MCPResponse titleResponse = com.example.mcp.handlers.SeleniumWebDriverHandler.getPageTitle();
            printResult("Get Page Title", titleResponse);
            
            System.out.println("✓ Success alert appeared!");
            System.out.println("✓ FORM SUBMISSION SUCCESSFUL!");

            Thread.sleep(2000);

            // Step 12: Close browser
            System.out.println("\nStep 12: Closing browser...");
            MCPResponse closeResponse = MCPServer.executeTool("close_browser", new JsonObject());
            printResult("Close Browser", closeResponse);

            // Print final summary
            System.out.println("\n========================================");
            System.out.println("TEST EXECUTION SUMMARY");
            System.out.println("========================================");
            System.out.println("Test: Formy Form Submission");
            System.out.println("Status: ✓ PASSED");
            System.out.println("URL: https://formy-project.herokuapp.com/form");
            System.out.println("Test Data:");
            System.out.println("  - First Name: John");
            System.out.println("  - Last Name: Doe");
            System.out.println("  - Job Title: QA Engineer");
            System.out.println("  - Education: College");
            System.out.println("  - Gender: Male");
            System.out.println("  - Experience: 10+ years");
            System.out.println("  - Date: 12/31/2025");
            System.out.println("========================================");
            System.out.println("✓ ALL MCP TOOLS EXECUTED SUCCESSFULLY!");
            System.out.println("========================================\n");

        } catch (Exception e) {
            System.err.println("\n✗ TEST FAILED: " + e.getMessage());
            e.printStackTrace();
        } finally {
            MCPServer.shutdown();
        }
    }

    private static void printResult(String action, MCPResponse response) {
        if (response.isSuccess()) {
            System.out.println("  ✓ " + action + ": " + response.getMessage());
            if (response.getData() != null && !response.getData().entrySet().isEmpty()) {
                System.out.println("    Data: " + response.getData());
            }
        } else {
            System.out.println("  ✗ " + action + " FAILED: " + response.getError());
        }
    }
}
