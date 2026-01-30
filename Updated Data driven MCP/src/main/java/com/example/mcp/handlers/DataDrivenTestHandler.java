package com.example.mcp.handlers;

import com.example.mcp.models.MCPRequest;
import com.example.mcp.models.MCPResponse;
import com.example.mcp.models.TestExecutionResult;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.*;

/**
 * Handles data-driven test execution for MCP
 */
public class DataDrivenTestHandler {

    /**
     * Execute a data-driven test
     */
    public static MCPResponse executeDataDrivenTest(MCPRequest request) {
        try {
            String testName = request.getStringArgument("testName");
            String dataFile = request.getStringArgument("dataFile");
            String sheetName = request.getStringArgument("sheetName");
            String outputFile = request.getStringArgument("outputFile");

            if (testName == null || dataFile == null || sheetName == null) {
                return MCPResponse.error("testName, dataFile, and sheetName are required");
            }

            // Load test data
            List<Map<String, String>> testDataList = loadTestData(dataFile, sheetName);

            if (testDataList.isEmpty()) {
                return MCPResponse.error("No test data found in " + sheetName);
            }

            // Execute test for each data row
            List<TestExecutionResult> results = new ArrayList<>();
            for (Map<String, String> testData : testDataList) {
                TestExecutionResult result = executeTestWithData(testName, testData);
                results.add(result);
            }

            // Save results if output file specified
            if (outputFile != null) {
                saveResults(outputFile, results);
            }

            // Prepare response
            JsonObject response = new JsonObject();
            response.addProperty("testName", testName);
            response.addProperty("totalTests", results.size());
            response.addProperty("passed", countPassed(results));
            response.addProperty("failed", countFailed(results));

            JsonArray resultsArray = new JsonArray();
            for (TestExecutionResult result : results) {
                resultsArray.add(result.toJson());
            }
            response.add("results", resultsArray);

            String message = String.format("Test execution complete: %d passed, %d failed",
                    countPassed(results), countFailed(results));

            return MCPResponse.success(message, response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to execute data-driven test: " + e.getMessage());
        }
    }

    /**
     * Load test data from Excel
     */
    private static List<Map<String, String>> loadTestData(String filePath, String sheetName) throws Exception {
        // This would use ExcelDataHandler.loadTestData
        // For now, returning empty list - in real implementation, call ExcelDataHandler
        return new ArrayList<>();
    }

    /**
     * Execute a single test with provided data
     */
    private static TestExecutionResult executeTestWithData(String testName, Map<String, String> testData) {
        long startTime = System.currentTimeMillis();

        try {
            // Simulate test execution
            // In real implementation, this would execute actual test logic

            // Example: perform form filling and submission
            performTestActions(testData);

            long executionTime = System.currentTimeMillis() - startTime;
            return new TestExecutionResult(
                    testName,
                    true,
                    "Test passed",
                    executionTime
            );

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            TestExecutionResult result = new TestExecutionResult(
                    testName,
                    false,
                    "Test failed: " + e.getMessage(),
                    executionTime
            );
            result.setErrorDetails(e.toString());
            return result;
        }
    }

    /**
     * Perform test actions
     */
    private static void performTestActions(Map<String, String> testData) {
        // Get current browser session
        String firstName = testData.get("FirstName");
        String lastName = testData.get("LastName");
        String jobTitle = testData.get("JobTitle");

        // Create MCP requests for each action
        // These would be executed through the MCP handlers

        // Example: Fill form fields
        JsonObject firstNameArgs = new JsonObject();
        firstNameArgs.addProperty("elementId", "first-name");
        firstNameArgs.addProperty("value", firstName);
        MCPRequest fillFirstNameRequest = new MCPRequest("fill_form_field", firstNameArgs);

        JsonObject lastNameArgs = new JsonObject();
        lastNameArgs.addProperty("elementId", "last-name");
        lastNameArgs.addProperty("value", lastName);
        MCPRequest fillLastNameRequest = new MCPRequest("fill_form_field", lastNameArgs);

        // Execute the requests
        // In real implementation: SeleniumWebDriverHandler.fillFormField(fillFirstNameRequest)
    }

    /**
     * Save test results
     */
    private static void saveResults(String filePath, List<TestExecutionResult> results) throws Exception {
        // This would use ExcelDataHandler.saveTestResults
        // For now, just a placeholder
    }

    /**
     * Count passed tests
     */
    private static long countPassed(List<TestExecutionResult> results) {
        return results.stream().filter(TestExecutionResult::isPassed).count();
    }

    /**
     * Count failed tests
     */
    private static long countFailed(List<TestExecutionResult> results) {
        return results.stream().filter(r -> !r.isPassed()).count();
    }
}
