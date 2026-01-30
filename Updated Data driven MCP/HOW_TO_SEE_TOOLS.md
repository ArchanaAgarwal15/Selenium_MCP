# How to See and Use Your MCP Tools

## Understanding MCP Tools

The 9 MCP tools you created are **not VS Code extensions**. They are:
- Java classes that implement the Model Context Protocol
- Tools that can be called by AI assistants (GitHub Copilot, Claude, ChatGPT)
- A framework that wraps your Selenium automation

## Where to See Them

### Method 1: List Tools via Java Program

Build and run the tool lister:

```bash
cd "c:\Archana_Docs\Selenium Framework\Selenium_MCP\Updated Data driven MCP"
mvn clean compile
java -cp target/classes;target/dependency/* com.example.mcp.ListMCPTools
```

This will display all 9 tools with their descriptions.

### Method 2: View in MCPServer Code

Open these files to see the tools:
- `src/main/java/com/example/mcp/MCPServer.java` (line 23-31) - Tool registry
- `src/main/java/com/example/mcp/tools/MCPToolFactory.java` - All 9 tool definitions

### Method 3: Check via API (once server is running)

```bash
# Start MCP Server
java -cp target/classes;target/dependency/* com.example.mcp.MCPServer

# In another terminal, query available tools
curl http://localhost:8080/tools
```

## The 9 MCP Tools You Have

| # | Tool Name | What It Does |
|---|-----------|--------------|
| 1 | `load_test_data` | Load test data from Excel files |
| 2 | `save_test_results` | Save test results to Excel |
| 3 | `launch_browser` | Start Chrome browser |
| 4 | `fill_form_field` | Enter text in form fields |
| 5 | `click_element` | Click buttons/links |
| 6 | `wait_for_element` | Wait for elements to appear |
| 7 | `close_browser` | Close browser & cleanup |
| 8 | `execute_data_driven_test` | Run complete data-driven tests |
| 9 | `get_test_data_summary` | Get info about test data |

## How to Configure for VS Code / GitHub Copilot

### For GitHub Copilot (MCP Protocol)

1. **Create MCP configuration file:**

Create: `%USERPROFILE%\.vscode\mcp-config.json`

```json
{
  "mcpServers": {
    "selenium-automation": {
      "command": "java",
      "args": [
        "-cp",
        "c:\\Archana_Docs\\Selenium Framework\\Selenium_MCP\\Updated Data driven MCP\\target\\selenium-mcp-framework-1.0.0-SNAPSHOT.jar",
        "com.example.mcp.MCPServer"
      ],
      "env": {}
    }
  }
}
```

2. **Build the MCP Server:**

```bash
cd "c:\Archana_Docs\Selenium Framework\Selenium_MCP\Updated Data driven MCP"
mvn clean package
```

3. **Restart VS Code** - The MCP tools should now be available to GitHub Copilot

### For Claude Desktop

Create: `%APPDATA%\Claude\claude_desktop_config.json`

```json
{
  "mcpServers": {
    "selenium-automation": {
      "command": "java",
      "args": [
        "-cp",
        "c:\\Archana_Docs\\Selenium Framework\\Selenium_MCP\\Updated Data driven MCP\\target\\selenium-mcp-framework-1.0.0-SNAPSHOT.jar",
        "com.example.mcp.MCPServer"
      ]
    }
  }
}
```

## Quick Test - See Your Tools Now

Run this command to see all your tools immediately:

```powershell
cd "c:\Archana_Docs\Selenium Framework\Selenium_MCP\Updated Data driven MCP"

# Compile first
mvn clean compile

# List all MCP tools
java -cp "target/classes;$env:USERPROFILE\.m2\repository\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar" com.example.mcp.ListMCPTools
```

## Why You Don't See Them in "Configure Tools"

**"Configure Tools" in VS Code shows:**
- VS Code extensions
- Task configurations (.vscode/tasks.json)
- Debug configurations
- Built-in VS Code features

**Your MCP Tools are:**
- Java application tools (not VS Code extensions)
- Accessible via Model Context Protocol
- Need to be registered in MCP configuration
- Used by AI assistants, not VS Code directly

## What You Should Do

1. **View your tools:**
   ```bash
   cd "Updated Data driven MCP"
   mvn compile
   java -cp target/classes;... com.example.mcp.ListMCPTools
   ```

2. **Or just run the MCP Server:**
   ```bash
   java -cp target/selenium-mcp-framework-1.0.0-SNAPSHOT.jar com.example.mcp.MCPServer
   ```
   
   This will print all available tools at startup.

3. **To use with AI:**
   - Configure MCP settings (see above)
   - Ask AI: "Use the MCP tools to execute my Selenium test"

---

**Bottom Line:** Your 9 MCP tools exist in the Java code. They're not VS Code extensions, but can be used by AI assistants once you configure MCP properly.
