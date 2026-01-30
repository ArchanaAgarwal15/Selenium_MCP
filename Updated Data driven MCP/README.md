# Selenium MCP Data-Driven Framework

## Overview

This is a **Model Context Protocol (MCP)** wrapper for your existing Selenium WebDriver data-driven automation framework. It exposes all framework functionality as MCP tools that can be called by AI assistants and other MCP-compatible applications.

## Architecture

```
MCP Server (MCPServer.java)
    ├── Tool Registry (MCPToolFactory.java)
    ├── Request Router (executeTool method)
    └── Handlers
        ├── ExcelDataHandler.java      (Excel I/O operations)
        ├── SeleniumWebDriverHandler.java (Browser automation)
        └── DataDrivenTestHandler.java   (Test execution)
```

## Available Tools

### 1. **load_test_data**
Load test data from an Excel file

**Parameters:**
- `filePath` (string): Path to Excel file (e.g., `data/form-input.xlsx`)
- `sheetName` (string): Name of the sheet to read (e.g., `FormData`)

**Returns:**
```json
{
  "rowCount": 2,
  "filePath": "data/form-input.xlsx",
  "sheetName": "FormData",
  "data": [
    {
      "FirstName": "John",
      "LastName": "Doe",
      "JobTitle": "QA Engineer",
      "Education": "college",
      "Gender": "male",
      "Experience": "10+ years",
      "Date": "12/31/2025",
      "rowIndex": 2
    }
  ]
}
```

### 2. **save_test_results**
Save test execution results to Excel

**Parameters:**
- `filePath` (string): Path to save results file
- `sheetName` (string): Sheet name for results
- `results` (string): JSON array of test results

**Returns:**
```json
{
  "filePath": "data/form-output.xlsx",
  "sheetName": "FormData_Results",
  "rowsWritten": 2
}
```

### 3. **launch_browser**
Launch and configure a web browser for testing

**Parameters:**
- `browser` (string): Browser type - `chrome` (default)
- `headless` (boolean): Run in headless mode (optional)
- `maximize` (boolean): Maximize window on launch (optional)

**Returns:**
```json
{
  "sessionId": "session-1702341849123",
  "browser": "chrome",
  "headless": false,
  "status": "launched"
}
```

### 4. **fill_form_field**
Fill a form field with a value

**Parameters:**
- `elementId` (string): Element ID/selector to fill
- `value` (string): Value to enter
- `locatorType` (string): Locator type - `id`, `name`, `css`, `xpath` (default: `id`)

**Returns:**
```json
{
  "elementId": "first-name",
  "value": "John",
  "status": "filled"
}
```

### 5. **click_element**
Click on a web element

**Parameters:**
- `elementId` (string): Element ID/selector to click
- `locatorType` (string): Locator type (default: `id`)

**Returns:**
```json
{
  "elementId": "submit-button",
  "status": "clicked"
}
```

### 6. **wait_for_element**
Wait for an element to appear on the page

**Parameters:**
- `elementId` (string): Element ID/selector to wait for
- `timeoutSeconds` (integer): Maximum wait time in seconds (default: 10)

**Returns:**
```json
{
  "elementId": "success-alert",
  "timeoutSeconds": 10,
  "status": "found"
}
```

### 7. **close_browser**
Close the browser and cleanup resources

**Parameters:** None

**Returns:**
```json
{
  "sessionId": "session-1702341849123",
  "status": "closed"
}
```

### 8. **execute_data_driven_test**
Execute a complete data-driven test with multiple data rows

**Parameters:**
- `testName` (string): Name of the test
- `dataFile` (string): Path to test data Excel file
- `sheetName` (string): Sheet name with test data
- `outputFile` (string): Path to save results (optional)

**Returns:**
```json
{
  "testName": "submitForm_shouldShowSuccess",
  "totalTests": 2,
  "passed": 2,
  "failed": 0,
  "results": [
    {
      "testName": "submitForm_shouldShowSuccess",
      "passed": true,
      "message": "Test passed",
      "executionTimeMs": 5234
    }
  ]
}
```

### 9. **get_test_data_summary**
Get summary information about test data

**Parameters:**
- `filePath` (string): Path to test data file
- `sheetName` (string): Sheet name to analyze

**Returns:**
```json
{
  "filePath": "data/form-input.xlsx",
  "sheetName": "FormData",
  "totalRows": 2,
  "totalColumns": 7,
  "columns": [
    "FirstName",
    "LastName",
    "JobTitle",
    "Education",
    "Gender",
    "Experience",
    "Date"
  ]
}
```

## Usage Examples

### Example 1: Simple Form Fill Test

```java
// Step 1: Launch Browser
MCPResponse launchResp = MCPServer.executeTool("launch_browser", 
    new JsonObject() {{
        addProperty("browser", "chrome");
        addProperty("maximize", true);
    }});

// Step 2: Load Test Data
MCPResponse loadResp = MCPServer.executeTool("load_test_data",
    new JsonObject() {{
        addProperty("filePath", "data/form-input.xlsx");
        addProperty("sheetName", "FormData");
    }});

// Step 3: Fill Form Fields
MCPServer.executeTool("fill_form_field",
    new JsonObject() {{
        addProperty("elementId", "first-name");
        addProperty("value", "John");
    }});

MCPServer.executeTool("fill_form_field",
    new JsonObject() {{
        addProperty("elementId", "last-name");
        addProperty("value", "Doe");
    }});

// Step 4: Click Submit
MCPServer.executeTool("click_element",
    new JsonObject() {{
        addProperty("elementId", "submit-button");
    }});

// Step 5: Wait for Result
MCPServer.executeTool("wait_for_element",
    new JsonObject() {{
        addProperty("elementId", "success-alert");
        addProperty("timeoutSeconds", 10);
    }});

// Step 6: Close Browser
MCPServer.executeTool("close_browser", new JsonObject());
```

### Example 2: Data-Driven Test Execution

```java
MCPResponse response = MCPServer.executeTool("execute_data_driven_test",
    new JsonObject() {{
        addProperty("testName", "submitForm_shouldShowSuccess");
        addProperty("dataFile", "data/form-input.xlsx");
        addProperty("sheetName", "FormData");
        addProperty("outputFile", "data/form-output.xlsx");
    }});

// Check results
if (response.isSuccess()) {
    System.out.println(response.getData().get("passed") + " tests passed");
}
```

## Integration with AI Assistants

The MCP protocol allows AI assistants to:

1. **Discover available tools** using `getAvailableTools()`
2. **Call tools** using the standard MCP request format
3. **Process responses** in JSON format

### MCP Request Format
```json
{
  "toolName": "fill_form_field",
  "arguments": {
    "elementId": "first-name",
    "value": "John"
  }
}
```

### MCP Response Format
```json
{
  "success": true,
  "message": "Form field filled successfully",
  "data": {
    "elementId": "first-name",
    "value": "John",
    "status": "filled"
  }
}
```

## Building the Project

```bash
cd "Updated Data driven MCP"
mvn clean compile
mvn package
```

## Running the Server

```bash
java -cp target/selenium-mcp-framework-1.0.0-SNAPSHOT.jar com.example.mcp.MCPServer
```

## Differences from Original Framework

| Feature | Original Framework | MCP Framework |
|---------|-------------------|---------------|
| Interface | Java/TestNG Classes | MCP Protocol Tools |
| Test Data | Excel + DataProvider | MCP `load_test_data` tool |
| Results | Excel + Test Reports | MCP `save_test_results` tool |
| Browser Control | WebDriver Reference | Session-based (sessionId) |
| Extensibility | Java only | MCP-compatible tools |
| AI Integration | None | Full MCP support |

## Key Benefits

✅ **Decoupled Architecture** - Framework logic separated from test implementation  
✅ **AI-Ready** - Can be called by AI assistants and autonomous agents  
✅ **Language Agnostic** - Any language can call MCP tools via JSON  
✅ **Reusable Tools** - Same tools work across different test scenarios  
✅ **Session Management** - Browser sessions managed by MCP server  
✅ **Standardized Protocol** - Follows Model Context Protocol specification  

## Project Structure

```
Updated Data driven MCP/
├── pom.xml                                 (Maven configuration)
├── src/main/java/com/example/mcp/
│   ├── MCPServer.java                     (Main MCP server)
│   ├── models/
│   │   ├── MCPToolDefinition.java         (Tool definition model)
│   │   ├── MCPRequest.java                (Request model)
│   │   ├── MCPResponse.java               (Response model)
│   │   └── TestExecutionResult.java       (Test result model)
│   ├── tools/
│   │   └── MCPToolFactory.java            (Tool definitions factory)
│   └── handlers/
│       ├── ExcelDataHandler.java          (Excel I/O operations)
│       ├── SeleniumWebDriverHandler.java  (Browser automation)
│       └── DataDrivenTestHandler.java     (Test execution logic)
└── src/main/resources/                    (Configuration files)
```

## Next Steps

1. **Compile** the MCP framework
2. **Integrate** with your CI/CD pipeline
3. **Connect** to AI assistants via MCP protocol
4. **Automate** test creation and execution with AI assistance

---

**Original Framework**: Folder `Selenium_MCP/` - Contains the standard TestNG framework  
**MCP Framework**: Folder `Updated Data driven MCP/` - Contains MCP-compatible wrapper (NEW)
