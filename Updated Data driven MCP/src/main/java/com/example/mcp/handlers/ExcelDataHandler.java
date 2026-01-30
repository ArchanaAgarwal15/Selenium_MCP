package com.example.mcp.handlers;

import com.example.mcp.models.MCPRequest;
import com.example.mcp.models.MCPResponse;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.*;

/**
 * Handles Excel/Data operations for MCP
 */
public class ExcelDataHandler {
    private static final Gson gson = new Gson();

    /**
     * Load test data from Excel file
     */
    public static MCPResponse loadTestData(MCPRequest request) {
        try {
            String filePath = request.getStringArgument("filePath");
            String sheetName = request.getStringArgument("sheetName");

            if (filePath == null || sheetName == null) {
                return MCPResponse.error("filePath and sheetName are required");
            }

            List<Map<String, String>> data = readExcelData(filePath, sheetName);

            JsonObject response = new JsonObject();
            response.addProperty("rowCount", data.size());
            response.addProperty("filePath", filePath);
            response.addProperty("sheetName", sheetName);

            JsonArray jsonData = new JsonArray();
            for (int i = 0; i < data.size(); i++) {
                JsonObject row = gson.toJsonTree(data.get(i)).getAsJsonObject();
                row.addProperty("rowIndex", i + 2); // Row 1 is header
                jsonData.add(row);
            }
            response.add("data", jsonData);

            return MCPResponse.success("Loaded " + data.size() + " rows from Excel", response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to load test data: " + e.getMessage());
        }
    }

    /**
     * Save test results to Excel file
     */
    public static MCPResponse saveTestResults(MCPRequest request) {
        try {
            String filePath = request.getStringArgument("filePath");
            String sheetName = request.getStringArgument("sheetName");
            String resultsJson = request.getStringArgument("results");

            if (filePath == null || sheetName == null || resultsJson == null) {
                return MCPResponse.error("filePath, sheetName, and results are required");
            }

            JsonArray resultsArray = gson.fromJson(resultsJson, JsonArray.class);
            writeExcelResults(filePath, sheetName, resultsArray);

            JsonObject response = new JsonObject();
            response.addProperty("filePath", filePath);
            response.addProperty("sheetName", sheetName);
            response.addProperty("rowsWritten", resultsArray.size());

            return MCPResponse.success("Results saved to " + filePath, response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to save test results: " + e.getMessage());
        }
    }

    /**
     * Get test data summary
     */
    public static MCPResponse getTestDataSummary(MCPRequest request) {
        try {
            String filePath = request.getStringArgument("filePath");
            String sheetName = request.getStringArgument("sheetName");

            if (filePath == null || sheetName == null) {
                return MCPResponse.error("filePath and sheetName are required");
            }

            List<Map<String, String>> data = readExcelData(filePath, sheetName);
            Set<String> columns = data.isEmpty() ? new HashSet<>() : data.get(0).keySet();

            JsonObject response = new JsonObject();
            response.addProperty("filePath", filePath);
            response.addProperty("sheetName", sheetName);
            response.addProperty("totalRows", data.size());
            response.addProperty("totalColumns", columns.size());

            JsonArray columnsArray = new JsonArray();
            for (String col : columns) {
                columnsArray.add(col);
            }
            response.add("columns", columnsArray);

            return MCPResponse.success("Data summary retrieved", response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to get test data summary: " + e.getMessage());
        }
    }

    /**
     * Read Excel data and convert to list of maps
     */
    private static List<Map<String, String>> readExcelData(String filePath, String sheetName) throws IOException {
        List<Map<String, String>> result = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(fis)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet not found: " + sheetName);
            }

            Iterator<Row> rows = sheet.iterator();
            if (!rows.hasNext()) {
                return result;
            }

            // Read header
            Row headerRow = rows.next();
            List<String> headers = new ArrayList<>();
            for (Cell cell : headerRow) {
                headers.add(cell.getStringCellValue());
            }

            // Read data rows
            while (rows.hasNext()) {
                Row row = rows.next();
                if (isRowEmpty(row)) {
                    continue;
                }

                Map<String, String> rowData = new LinkedHashMap<>();
                for (int i = 0; i < headers.size(); i++) {
                    Cell cell = row.getCell(i);
                    String value = getCellValue(cell);
                    rowData.put(headers.get(i), value);
                }
                result.add(rowData);
            }
        }

        return result;
    }

    /**
     * Write results to Excel file
     */
    private static void writeExcelResults(String filePath, String sheetName, JsonArray resultsArray) throws IOException {
        Workbook workbook;
        File file = new File(filePath);

        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(filePath)) {
                workbook = new XSSFWorkbook(fis);
            }
        } else {
            workbook = new XSSFWorkbook();
        }

        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            sheet = workbook.createSheet(sheetName);
        }

        // Clear existing data
        for (int i = sheet.getLastRowNum(); i >= 0; i--) {
            Row row = sheet.getRow(i);
            if (row != null) {
                sheet.removeRow(row);
            }
        }

        // Write headers
        Row headerRow = sheet.createRow(0);
        String[] headers = {"TestName", "Status", "Message", "ExecutionTime(ms)"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        // Write data
        for (int i = 0; i < resultsArray.size(); i++) {
            JsonObject result = resultsArray.get(i).getAsJsonObject();
            Row dataRow = sheet.createRow(i + 1);

            dataRow.createCell(0).setCellValue(result.has("testName") ? result.get("testName").getAsString() : "");
            dataRow.createCell(1).setCellValue(result.has("status") ? result.get("status").getAsString() : "");
            dataRow.createCell(2).setCellValue(result.has("message") ? result.get("message").getAsString() : "");
            dataRow.createCell(3).setCellValue(result.has("executionTime") ? result.get("executionTime").getAsLong() : 0);
        }

        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
        }
        workbook.close();
    }

    /**
     * Get string value from cell
     */
    private static String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getDateCellValue().toString();
                } else {
                    yield String.valueOf((long) cell.getNumericCellValue());
                }
            }
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> "";
        };
    }

    /**
     * Check if row is empty
     */
    private static boolean isRowEmpty(Row row) {
        if (row == null) {
            return true;
        }
        for (Cell cell : row) {
            if (cell != null && cell.getCellType() != CellType.BLANK) {
                return false;
            }
        }
        return true;
    }
}
