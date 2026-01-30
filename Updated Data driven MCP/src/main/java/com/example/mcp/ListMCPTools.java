package com.example.mcp;

import com.example.mcp.models.MCPToolDefinition;
import com.example.mcp.tools.MCPToolFactory;

/**
 * Simple program to list all available MCP tools
 */
public class ListMCPTools {
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Available MCP Tools");
        System.out.println("========================================\n");

        MCPToolDefinition[] tools = {
            MCPToolFactory.createLoadTestDataTool(),
            MCPToolFactory.createSaveTestResultsTool(),
            MCPToolFactory.createLaunchBrowserTool(),
            MCPToolFactory.createFillFormTool(),
            MCPToolFactory.createClickElementTool(),
            MCPToolFactory.createWaitForElementTool(),
            MCPToolFactory.createCloseBrowserTool(),
            MCPToolFactory.createExecuteDataDrivenTestTool(),
            MCPToolFactory.createGetTestDataSummaryTool()
        };

        for (int i = 0; i < tools.length; i++) {
            MCPToolDefinition tool = tools[i];
            System.out.println((i + 1) + ". " + tool.getName());
            System.out.println("   Description: " + tool.getDescription());
            System.out.println("   Schema: " + tool.getInputSchema().toString());
            System.out.println();
        }

        System.out.println("========================================");
        System.out.println("Total Tools: " + tools.length);
        System.out.println("========================================");
    }
}
