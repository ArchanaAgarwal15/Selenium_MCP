package com.example.framework;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class FormPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    public FormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open() {
        driver.get("https://formy-project.herokuapp.com/form");
    }

    public void fillFirstName(String value) {
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("first-name"))).sendKeys(value);
    }

    public void fillLastName(String value) {
        driver.findElement(By.id("last-name")).sendKeys(value);
    }

    public void fillJobTitle(String value) {
        driver.findElement(By.id("job-title")).sendKeys(value);
    }

    public void selectEducation(String education) {
        // Map simple strings to radio buttons
        switch (education.toLowerCase()) {
            case "highschool":
                driver.findElement(By.id("radio-button-1")).click();
                break;
            case "college":
                driver.findElement(By.id("radio-button-2")).click();
                break;
            default:
                driver.findElement(By.id("radio-button-3")).click();
                break;
        }
    }

    public void selectGender(String gender) {
        if ("male".equalsIgnoreCase(gender)) {
            driver.findElement(By.id("checkbox-1")).click();
        } else if ("female".equalsIgnoreCase(gender)) {
            driver.findElement(By.id("checkbox-2")).click();
        } else {
            driver.findElement(By.id("checkbox-3")).click();
        }
    }

    public void selectExperience(String experience) {
        driver.findElement(By.id("select-menu")).sendKeys(experience);
    }

    public void pickDate(String date) {
        driver.findElement(By.id("datepicker")).sendKeys(date + "\n");
    }

    public void submit() {
        driver.findElement(By.cssSelector("a.btn.btn-lg.btn-primary")).click();
    }

    public boolean waitForSuccess() {
        return wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(By.className("alert"))).size() > 0;
    }
}
