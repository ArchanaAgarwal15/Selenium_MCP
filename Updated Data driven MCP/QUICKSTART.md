# MCP Server Quick Start Guide

## What is the MCP Framework?

The **Updated Data driven MCP** folder contains a modern MCP (Model Context Protocol) wrapper around your Selenium testing framework. Instead of writing TestNG tests directly, you interact with the framework through **MCP tools** that can be called by AI assistants, scripts, or other applications.

## Quick Start

### 1. Build the Project

```bash
cd "c:\Archana_Docs\Selenium Framework\Selenium_MCP\Updated Data driven MCP"
mvn clean package
```

### 2. Access the Tools

The MCP Server exposes 9 powerful tools:

```
1. load_test_data          - Load Excel test data
2. save_test_results       - Save test results to Excel
3. launch_browser          - Start a Chrome browser
4. fill_form_field         - Enter text in form fields
5. click_element           - Click buttons/links
6. wait_for_element        - Wait for elements to appear
7. close_browser           - Quit the browser
8. execute_data_driven_test - Run complete data-driven tests
9. get_test_data_summary   - Get info about test data
```

### 3. Use from Java Code

```java
import com.example.mcp.MCPServer;
import com.google.gson.JsonObject;

public class TestExample {
    public static void main(String[] args) {
        MCPServer.init();
        
        // Launch browser
        JsonObject launchArgs = new JsonObject();
        launchArgs.addProperty("browser", "chrome");
        launchArgs.addProperty("maximize", true);
        
        var response = MCPServer.executeTool("launch_browser", launchArgs);
        System.out.println(response.toJson());
        
        MCPServer.shutdown();
    }
}
```

### 4. Use from AI Assistant

Tell your AI assistant: *"Use the MCP Server to load test data from 'data/form-input.xlsx' and execute a form submission test"*

The AI will:
1. Load the test data using `load_test_data` tool
2. Launch a browser using `launch_browser` tool
3. Fill form fields using `fill_form_field` tool
4. Submit the form using `click_element` tool
5. Verify results using `wait_for_element` tool
6. Save results using `save_test_results` tool

## Tool Usage Examples

### Load Test Data
```json
{
  "toolName": "load_test_data",
  "arguments": {
    "filePath": "data/form-input.xlsx",
    "sheetName": "FormData"
  }
}
```

### Launch Browser
```json
{
  "toolName": "launch_browser",
  "arguments": {
    "browser": "chrome",
    "headless": false,
    "maximize": true
  }
}
```

### Fill Form Field
```json
{
  "toolName": "fill_form_field",
  "arguments": {
    "elementId": "first-name",
    "value": "John",
    "locatorType": "id"
  }
}
```

### Execute Data-Driven Test
```json
{
  "toolName": "execute_data_driven_test",
  "arguments": {
    "testName": "submitForm_shouldShowSuccess",
    "dataFile": "data/form-input.xlsx",
    "sheetName": "FormData",
    "outputFile": "data/form-output.xlsx"
  }
}
```

## How It Works

```
You / AI Assistant
       ↓
  MCP Request (JSON)
       ↓
  MCPServer.executeTool()
       ↓
  Tool Handlers
  ├── ExcelDataHandler      (reads/writes Excel)
  ├── SeleniumWebDriverHandler (controls browser)
  └── DataDrivenTestHandler    (runs tests)
       ↓
  MCP Response (JSON)
       ↓
You / AI Assistant
```

## File Structure

```
Updated Data driven MCP/
├── pom.xml                    ← Maven build file
├── README.md                  ← Full documentation
├── QUICKSTART.md              ← This file
├── src/main/java/com/example/mcp/
│   ├── MCPServer.java                    ← Main entry point
│   ├── models/
│   │   ├── MCPToolDefinition.java        ← Tool schema
│   │   ├── MCPRequest.java               ← Request structure
│   │   ├── MCPResponse.java              ← Response structure
│   │   └── TestExecutionResult.java      ← Test result model
│   ├── tools/
│   │   └── MCPToolFactory.java           ← Creates tool definitions
│   └── handlers/
│       ├── ExcelDataHandler.java         ← Excel operations
│       ├── SeleniumWebDriverHandler.java ← Browser automation
│       └── DataDrivenTestHandler.java    ← Test execution
```

## Key Differences

### Original Framework (Old)
```java
@Test(dataProvider = "formData")
public void submitForm_shouldShowSuccess(FormData data) {
    FormPage page = new FormPage(driver);
    page.open();
    page.fillFirstName(data.getFirstName());
    // ... more code
}
```

### MCP Framework (New)
```java
MCPServer.executeTool("execute_data_driven_test", new JsonObject() {{
    addProperty("testName", "submitForm_shouldShowSuccess");
    addProperty("dataFile", "data/form-input.xlsx");
    addProperty("sheetName", "FormData");
}});
```

## Benefits

| Benefit | Description |
|---------|-------------|
| **AI Integration** | Works with AI assistants and chatbots |
| **Language Agnostic** | Call from any programming language |
| **Protocol Standard** | Follows Model Context Protocol |
| **Reusable Tools** | Use same tools across projects |
| **Session Management** | Browser sessions handled automatically |
| **Easy Testing** | No need to write Java test code |

## Next: Connect to AI Assistants

Once you have the MCP Server running, you can connect it to:

- **GitHub Copilot** - Via MCP configuration
- **Claude** - Using MCP server settings
- **Custom Bots** - Using HTTP/WebSocket API
- **Automation Tools** - Using standard MCP clients

## Troubleshooting

**Q: How do I run the MCP Server?**
A: Execute `java -cp target/selenium-mcp-framework-1.0.0-SNAPSHOT.jar com.example.mcp.MCPServer`

**Q: Can I use multiple browser sessions?**
A: Yes! Each `launch_browser` call creates a unique session ID.

**Q: How do I save test results?**
A: Use the `save_test_results` tool with your test results in JSON format.

**Q: What if my element locator is not an ID?**
A: Use the `locatorType` parameter: `"css"`, `"xpath"`, `"name"`, or `"class"`

---

**Need Help?** See README.md for complete documentation and examples.
