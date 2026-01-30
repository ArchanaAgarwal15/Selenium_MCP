package com.example.mcp.models;

import com.google.gson.JsonObject;

/**
 * Represents the result of a test execution
 */
public class TestExecutionResult {
    private String testName;
    private boolean passed;
    private String message;
    private long executionTimeMs;
    private String errorDetails;

    public TestExecutionResult(String testName, boolean passed, String message) {
        this.testName = testName;
        this.passed = passed;
        this.message = message;
        this.executionTimeMs = 0;
    }

    public TestExecutionResult(String testName, boolean passed, String message, long executionTimeMs) {
        this.testName = testName;
        this.passed = passed;
        this.message = message;
        this.executionTimeMs = executionTimeMs;
    }

    public String getTestName() {
        return testName;
    }

    public boolean isPassed() {
        return passed;
    }

    public String getMessage() {
        return message;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public String getErrorDetails() {
        return errorDetails;
    }

    public void setErrorDetails(String errorDetails) {
        this.errorDetails = errorDetails;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("testName", testName);
        json.addProperty("passed", passed);
        json.addProperty("message", message);
        json.addProperty("executionTimeMs", executionTimeMs);
        if (errorDetails != null) {
            json.addProperty("errorDetails", errorDetails);
        }
        return json;
    }
}
