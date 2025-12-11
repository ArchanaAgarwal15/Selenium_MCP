package com.example.framework;

import com.example.framework.model.FormData;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ExcelUtils {

    private ExcelUtils() {}

    public static List<FormData> readFormData(Path excelPath, String sheetName) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelPath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet not found: " + sheetName);
            }

            Iterator<Row> rows = sheet.iterator();
            if (!rows.hasNext()) {
                throw new IllegalArgumentException("Sheet is empty: " + sheetName);
            }

            Row header = rows.next();
            int firstNameIdx = findColumnIndex(header, "FirstName");
            int lastNameIdx = findColumnIndex(header, "LastName");
            int jobTitleIdx = findColumnIndex(header, "JobTitle");
            int educationIdx = findColumnIndex(header, "Education");
            int genderIdx = findColumnIndex(header, "Gender");
            int expIdx = findColumnIndex(header, "Experience");
            int dateIdx = findColumnIndex(header, "Date");

            List<FormData> result = new ArrayList<>();
            while (rows.hasNext()) {
                Row row = rows.next();
                if (isRowEmpty(row)) {
                    continue;
                }
                int rowIndex = row.getRowNum();
                result.add(new FormData(
                        rowIndex,
                        getStringCell(row, firstNameIdx),
                        getStringCell(row, lastNameIdx),
                        getStringCell(row, jobTitleIdx),
                        getStringCell(row, educationIdx),
                        getStringCell(row, genderIdx),
                        getStringCell(row, expIdx),
                        getStringCell(row, dateIdx)
                ));
            }
            return result;
        }
    }

    public static void writeResults(Path outputPath, String sheetName, List<FormResult> results) throws IOException {
        Files.createDirectories(outputPath.getParent());
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(sheetName);
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("FirstName");
            header.createCell(1).setCellValue("LastName");
            header.createCell(2).setCellValue("JobTitle");
            header.createCell(3).setCellValue("Education");
            header.createCell(4).setCellValue("Gender");
            header.createCell(5).setCellValue("Experience");
            header.createCell(6).setCellValue("Date");
            header.createCell(7).setCellValue("Status");
            header.createCell(8).setCellValue("Note");

            int rowIndex = 1;
            for (FormResult r : results) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(r.getData().getFirstName());
                row.createCell(1).setCellValue(r.getData().getLastName());
                row.createCell(2).setCellValue(r.getData().getJobTitle());
                row.createCell(3).setCellValue(r.getData().getEducation());
                row.createCell(4).setCellValue(r.getData().getGender());
                row.createCell(5).setCellValue(r.getData().getExperience());
                row.createCell(6).setCellValue(r.getData().getDate());
                row.createCell(7).setCellValue(r.getStatus());
                row.createCell(8).setCellValue(r.getNote());
            }

            try (FileOutputStream fos = new FileOutputStream(outputPath.toFile())) {
                workbook.write(fos);
            }
        }
    }

    private static int findColumnIndex(Row header, String columnName) {
        for (Cell cell : header) {
            if (columnName.equalsIgnoreCase(cell.getStringCellValue().trim())) {
                return cell.getColumnIndex();
            }
        }
        throw new IllegalArgumentException("Column not found: " + columnName);
    }

    private static String getStringCell(Row row, int idx) {
        Cell cell = row.getCell(idx);
        return cell == null ? "" : cell.toString().trim();
    }

    private static boolean isRowEmpty(Row row) {
        for (Cell cell : row) {
            if (cell != null && !cell.toString().trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    public static class FormResult {
        private final FormData data;
        private final String status;
        private final String note;

        public FormResult(FormData data, String status, String note) {
            this.data = data;
            this.status = status;
            this.note = note;
        }

        public FormData getData() {
            return data;
        }

        public String getStatus() {
            return status;
        }

        public String getNote() {
            return note;
        }
    }
}
