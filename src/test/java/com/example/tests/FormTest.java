package com.example.tests;

import com.example.framework.ExcelUtils;
import com.example.framework.FormPage;
import com.example.framework.TestBase;
import com.example.framework.model.FormData;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class FormTest extends TestBase {

    private static final Path INPUT_PATH = Path.of("data", "form-input.xlsx");
    private static final Path OUTPUT_PATH = Path.of("data", "form-output.xlsx");
    private static final String SHEET_NAME = "FormData";

    private final List<ExcelUtils.FormResult> results = new ArrayList<>();

    @DataProvider(name = "formData")
    public Iterator<Object[]> formData() throws Exception {
        List<FormData> data = ExcelUtils.readFormData(INPUT_PATH, SHEET_NAME);
        List<Object[]> wrapper = new ArrayList<>();
        for (FormData row : data) {
            wrapper.add(new Object[]{row});
        }
        return wrapper.iterator();
    }

    @Test(dataProvider = "formData")
    public void submitForm_shouldShowSuccess(FormData data) {
        FormPage page = new FormPage(driver);
        page.open();
        page.fillFirstName(data.getFirstName());
        page.fillLastName(data.getLastName());
        page.fillJobTitle(data.getJobTitle());
        page.selectEducation(data.getEducation());
        page.selectGender(data.getGender());
        page.selectExperience(data.getExperience());
        page.pickDate(data.getDate());
        page.submit();

        boolean success = page.waitForSuccess();
        String note = success ? "Submitted" : "Alert missing";
        results.add(new ExcelUtils.FormResult(data, success ? "PASS" : "FAIL", note));
        Assert.assertTrue(success, "Success alert should appear");
    }

    @Test(dependsOnMethods = "submitForm_shouldShowSuccess", alwaysRun = true)
    public void writeResults() throws Exception {
        ExcelUtils.writeResults(OUTPUT_PATH, SHEET_NAME + "_Results", results);
    }
}
