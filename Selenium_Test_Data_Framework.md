# Selenium Test Data Driven Framework - Complete Flow Documentation

## 📋 Table of Contents
1. [Framework Overview](#framework-overview)
2. [Architecture](#architecture)
3. [Component Details](#component-details)
4. [Data Flow](#data-flow)
5. [Execution Flow](#execution-flow)
6. [Technology Stack](#technology-stack)
7. [Design Patterns](#design-patterns)
8. [File Structure](#file-structure)

---

## 🎯 Framework Overview

This is a **Data-Driven Test Automation Framework** built with Selenium WebDriver, TestNG, and Apache POI. It separates test data from test logic, allowing the same test scripts to execute with multiple datasets stored in Excel files.

### Key Features
✅ **Data-Driven Testing** - Tests run with multiple data sets from Excel  
✅ **Page Object Model (POM)** - Maintainable and reusable page interactions  
✅ **Excel Integration** - Read input data and write test results  
✅ **TestNG Framework** - Advanced test configuration and reporting  
✅ **WebDriverManager** - Automatic browser driver management  
✅ **Structured Logging** - Clear test execution tracking  
✅ **Report Generation** - HTML and Excel reports  

---

## 🏗️ Architecture

### High-Level Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                    TEST EXECUTION LAYER                         │
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │              FormTest.java (Test Class)                   │  │
│  │  • @DataProvider - Loads test data from Excel            │  │
│  │  • @Test methods - Execute test scenarios                │  │
│  │  • Result collection - Aggregates outcomes               │  │
│  └────────────────┬─────────────────────────────────────────┘  │
└─────────────────┼─────────────────────────────────────────────┘
                   │
      ┌────────────┼────────────┐
      │            │            │
      ▼            ▼            ▼
┌──────────┐ ┌─────────┐ ┌──────────┐
│ TestNG   │ │  Excel  │ │ TestBase │
│Framework │ │ Utils   │ │ (Setup)  │
└──────────┘ └────┬────┘ └─────┬────┘
                   │            │
                   │            ▼
                   │     ┌─────────────┐
                   │     │ WebDriver   │
                   │     │ Management  │
                   │     └──────┬──────┘
                   │            │
                   ▼            ▼
            ┌─────────────────────────┐
            │   PAGE OBJECT LAYER     │
            │                         │
            │  ┌───────────────────┐ │
            │  │  FormPage.java    │ │
            │  │  • Element locators│ │
            │  │  • Action methods │ │
            │  │  • Waits & sync   │ │
            │  └────────┬──────────┘ │
            └───────────┼────────────┘
                        │
                        ▼
            ┌─────────────────────┐
            │   DATA MODEL LAYER  │
            │                     │
            │ ┌─────────────────┐ │
            │ │ FormData.java   │ │
            │ │ (Data POJO)     │ │
            │ └─────────────────┘ │
            └─────────────────────┘
                        │
                        ▼
            ┌─────────────────────┐
            │   DATA SOURCE       │
            │                     │
            │  form-input.xlsx    │
            │  • Sheet: FormData  │
            │  • Multiple rows    │
            └─────────────────────┘
                        │
                        ▼
            ┌─────────────────────┐
            │   WEB APPLICATION   │
            │  formy-project.     │
            │  herokuapp.com/form │
            └─────────────────────┘
```

---

## 📦 Component Details

### 1. **TestBase.java** - Base Test Configuration

**Location:** `src/main/java/com/example/framework/TestBase.java`

**Purpose:** Manages WebDriver lifecycle for all tests

**Key Responsibilities:**
- Initialize Chrome WebDriver before each test
- Configure browser options (maximize window)
- Clean up browser session after each test
- Provide driver instance to child test classes

**Flow:**
```
@BeforeMethod (runs before each test)
    ↓
WebDriverManager.chromedriver().setup()
    ↓
Create ChromeOptions
    ↓
Initialize ChromeDriver with options
    ↓
Test executes (driver available)
    ↓
@AfterMethod (runs after each test)
    ↓
driver.quit() - Close browser
```

**Code Structure:**
```java
public class TestBase {
    protected WebDriver driver;
    
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        // Setup ChromeDriver
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
    }
    
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
```

---

### 2. **FormData.java** - Data Model

**Location:** `src/main/java/com/example/framework/model/FormData.java`

**Purpose:** POJO (Plain Old Java Object) representing form test data

**Attributes:**
- `firstName` - First name field value
- `lastName` - Last name field value
- `jobTitle` - Job title field value
- `education` - Education level (highschool/college/grad)
- `gender` - Gender selection (male/female/other)
- `experience` - Years of experience
- `date` - Date picker value
- `rowIndex` - Excel row number for tracking

**Why Use a Data Model?**
✓ Type safety  
✓ Easy data access  
✓ Reusable across tests  
✓ Clear contract for test data structure  

---

### 3. **ExcelUtils.java** - Excel Data Handler

**Location:** `src/main/java/com/example/framework/ExcelUtils.java`

**Purpose:** Read test data from Excel and write test results

#### Method 1: `readFormData()`

**Flow:**
```
Open Excel file (form-input.xlsx)
    ↓
Locate sheet by name (FormData)
    ↓
Read header row
    ↓
Map column names to indices
    ↓
Loop through data rows
    ↓
For each row:
    - Extract cell values
    - Create FormData object
    - Add to List
    ↓
Return List<FormData>
```

**Column Mapping:**
- Dynamically finds columns by header name
- No hardcoded column indices
- Flexible Excel structure

#### Method 2: `writeResults()`

**Flow:**
```
Create new Excel workbook
    ↓
Create sheet (FormData_Results)
    ↓
Write header row
    ↓
Loop through test results
    ↓
For each result:
    - Write all FormData fields
    - Add Status column (PASS/FAIL)
    - Add Note column
    ↓
Save file (form-output.xlsx)
```

**Output Columns:**
| FirstName | LastName | JobTitle | Education | Gender | Experience | Date | Status | Note |
|-----------|----------|----------|-----------|--------|------------|------|--------|------|
| John      | Doe      | QA       | college   | male   | 10+ years  | ...  | PASS   | Submitted |

---

### 4. **FormPage.java** - Page Object Model

**Location:** `src/main/java/com/example/framework/FormPage.java`

**Purpose:** Encapsulate all web interactions with the form page

**Design Pattern:** Page Object Model (POM)

**Benefits:**
- Separation of test logic from page structure
- Reusable page methods
- Easy maintenance (locators in one place)
- Readable test code

**Key Methods:**

| Method | Purpose | Element Locator |
|--------|---------|----------------|
| `open()` | Navigate to form URL | N/A |
| `fillFirstName(value)` | Enter first name | `By.id("first-name")` |
| `fillLastName(value)` | Enter last name | `By.id("last-name")` |
| `fillJobTitle(value)` | Enter job title | `By.id("job-title")` |
| `selectEducation(level)` | Select radio button | `By.id("radio-button-1/2/3")` |
| `selectGender(gender)` | Check gender box | `By.id("checkbox-1/2/3")` |
| `selectExperience(years)` | Select dropdown | `By.id("select-menu")` |
| `pickDate(date)` | Enter date | `By.id("datepicker")` |
| `submit()` | Click submit button | `By.cssSelector("a.btn...")` |
| `waitForSuccess()` | Wait for success alert | `By.className("alert")` |

**Wait Strategy:**
- Uses `WebDriverWait` with 10-second timeout
- Explicit waits for element presence
- Avoids flaky tests due to timing issues

---

### 5. **FormTest.java** - Test Execution Class

**Location:** `src/test/java/com/example/tests/FormTest.java`

**Purpose:** Orchestrate data-driven test execution

**Key Components:**

#### A. Data Provider Method

```java
@DataProvider(name = "formData")
public Iterator<Object[]> formData() throws Exception {
    List<FormData> data = ExcelUtils.readFormData(INPUT_PATH, SHEET_NAME);
    List<Object[]> wrapper = new ArrayList<>();
    for (FormData row : data) {
        wrapper.add(new Object[]{row});
    }
    return wrapper.iterator();
}
```

**What it does:**
1. Reads Excel file using `ExcelUtils`
2. Gets list of `FormData` objects
3. Wraps each object in `Object[]` (TestNG requirement)
4. Returns iterator for TestNG to consume

#### B. Test Method

```java
@Test(dataProvider = "formData")
public void submitForm_shouldShowSuccess(FormData data) {
    // Test logic using 'data' parameter
}
```

**Execution:**
- TestNG calls this method once per Excel row
- Each invocation gets a different `FormData` object
- Appears as separate test in reports

#### C. Result Writer Method

```java
@Test(dependsOnMethods = "submitForm_shouldShowSuccess", alwaysRun = true)
public void writeResults() throws Exception {
    ExcelUtils.writeResults(OUTPUT_PATH, SHEET_NAME + "_Results", results);
}
```

**Why separate method?**
- Runs only after all data-driven tests complete
- Writes all results in one batch
- Uses `dependsOnMethods` for sequencing
- `alwaysRun = true` ensures it runs even if tests fail

---

## 🔄 Data Flow

### Complete End-to-End Data Flow

```
┌──────────────────────────────────────────────────────────────────┐
│ STEP 1: DATA PREPARATION                                         │
└──────────────────────────────────────────────────────────────────┘
    Excel File: data/form-input.xlsx
    Sheet: FormData
    ┌─────────────────────────────────────────────────────────────┐
    │ FirstName │ LastName │ JobTitle │ Education │ Gender │ ...  │
    ├───────────┼──────────┼──────────┼───────────┼────────┼──────┤
    │ John      │ Doe      │ QA Eng   │ college   │ male   │ ...  │
    │ Jane      │ Smith    │ Dev      │ grad      │ female │ ...  │
    └─────────────────────────────────────────────────────────────┘
                            ↓
┌──────────────────────────────────────────────────────────────────┐
│ STEP 2: DATA LOADING (Before Test Execution)                    │
└──────────────────────────────────────────────────────────────────┘
    @DataProvider method invoked
                            ↓
    ExcelUtils.readFormData(INPUT_PATH, SHEET_NAME)
                            ↓
    Apache POI reads Excel file
                            ↓
    Creates List<FormData> objects
    [FormData(John, Doe, ...), FormData(Jane, Smith, ...)]
                            ↓
┌──────────────────────────────────────────────────────────────────┐
│ STEP 3: TEST EXECUTION (Data-Driven Loop)                       │
└──────────────────────────────────────────────────────────────────┘
    TestNG invokes test method multiple times
    
    ╔════════════════════════════════════════════════════════════╗
    ║ ITERATION 1: FormData(John, Doe, QA Eng, college, male)   ║
    ╚════════════════════════════════════════════════════════════╝
        @BeforeMethod → Launch Chrome
                ↓
        FormPage.open() → Navigate to URL
                ↓
        FormPage.fillFirstName("John")
        FormPage.fillLastName("Doe")
        FormPage.fillJobTitle("QA Eng")
        FormPage.selectEducation("college")
        FormPage.selectGender("male")
        ... (fill remaining fields)
                ↓
        FormPage.submit() → Click submit button
                ↓
        FormPage.waitForSuccess() → Wait for alert
                ↓
        Capture result → FormResult("John Doe", "PASS", "Submitted")
                ↓
        Add to results list
                ↓
        @AfterMethod → Close Chrome
    
    ╔════════════════════════════════════════════════════════════╗
    ║ ITERATION 2: FormData(Jane, Smith, Dev, grad, female)     ║
    ╚════════════════════════════════════════════════════════════╝
        @BeforeMethod → Launch Chrome (new session)
                ↓
        [Same steps as Iteration 1]
                ↓
        Capture result → FormResult("Jane Smith", "PASS", "Submitted")
                ↓
        Add to results list
                ↓
        @AfterMethod → Close Chrome
    
    ... (continues for all rows in Excel)
                            ↓
┌──────────────────────────────────────────────────────────────────┐
│ STEP 4: RESULT WRITING (After All Tests)                        │
└──────────────────────────────────────────────────────────────────┘
    @Test(dependsOnMethods = "submitForm_shouldShowSuccess")
    writeResults() method invoked
                            ↓
    ExcelUtils.writeResults(OUTPUT_PATH, results)
                            ↓
    Create new Excel workbook
                            ↓
    Write header row
                            ↓
    Loop through results list:
        - Write FormData fields
        - Write Status (PASS/FAIL)
        - Write Note
                            ↓
    Save to: data/form-output.xlsx
                            ↓
┌──────────────────────────────────────────────────────────────────┐
│ STEP 5: OUTPUT GENERATION                                        │
└──────────────────────────────────────────────────────────────────┘
    Excel File: data/form-output.xlsx
    Sheet: FormData_Results
    ┌──────────────────────────────────────────────────────────────┐
    │ FirstName │ LastName │ ... │ Status │ Note                  │
    ├───────────┼──────────┼─────┼────────┼───────────────────────┤
    │ John      │ Doe      │ ... │ PASS   │ Submitted             │
    │ Jane      │ Smith    │ ... │ PASS   │ Submitted             │
    └──────────────────────────────────────────────────────────────┘
    
    TestNG HTML Reports: target/surefire-reports/
    - index.html (TestNG report)
    - emailable-report.html (Email-friendly report)
    - testng-results.xml (XML results)
```

---

## ⚙️ Execution Flow

### Detailed Step-by-Step Execution

#### Phase 1: Test Initialization

```
Maven Command: mvn clean test
    ↓
Maven Surefire Plugin
    ↓
Loads testng.xml
    ↓
TestNG identifies test class: FormTest
    ↓
Scans for @DataProvider methods
    ↓
Executes formData() DataProvider
    ↓
Returns 2 data sets (John Doe, Jane Smith)
    ↓
TestNG plans 2 test executions
```

#### Phase 2: First Test Iteration

```
TestNG starts Iteration 1
    ↓
@BeforeMethod: setUp()
    ├─→ WebDriverManager.chromedriver().setup()
    │   (Downloads/configures ChromeDriver if needed)
    ├─→ Create ChromeOptions
    └─→ driver = new ChromeDriver(options)
    ✓ Chrome browser launches (maximized)
    
    ↓
@Test: submitForm_shouldShowSuccess(FormData[0])
    │
    ├─→ FormPage page = new FormPage(driver)
    │
    ├─→ page.open()
    │   └─→ driver.get("https://formy-project.herokuapp.com/form")
    │       ✓ Browser navigates to form
    │
    ├─→ page.fillFirstName("John")
    │   └─→ wait.until(...).sendKeys("John")
    │       ✓ "John" typed in first name field
    │
    ├─→ page.fillLastName("Doe")
    │   └─→ driver.findElement(By.id("last-name")).sendKeys("Doe")
    │       ✓ "Doe" typed in last name field
    │
    ├─→ page.fillJobTitle("QA Engineer")
    │   └─→ driver.findElement(By.id("job-title")).sendKeys("QA Engineer")
    │       ✓ "QA Engineer" typed in job title field
    │
    ├─→ page.selectEducation("college")
    │   └─→ driver.findElement(By.id("radio-button-2")).click()
    │       ✓ College radio button selected
    │
    ├─→ page.selectGender("male")
    │   └─→ driver.findElement(By.id("checkbox-1")).click()
    │       ✓ Male checkbox checked
    │
    ├─→ page.selectExperience("10+ years")
    │   └─→ driver.findElement(By.id("select-menu")).sendKeys("10+ years")
    │       ✓ Experience dropdown set
    │
    ├─→ page.pickDate("12/31/2025")
    │   └─→ driver.findElement(By.id("datepicker")).sendKeys("12/31/2025\n")
    │       ✓ Date entered and picker closed
    │
    ├─→ page.submit()
    │   └─→ driver.findElement(By.cssSelector("a.btn...")).click()
    │       ✓ Submit button clicked
    │       ✓ Form submitted to server
    │
    ├─→ boolean success = page.waitForSuccess()
    │   └─→ wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(...))
    │       ✓ Success alert appears
    │       ✓ Returns true
    │
    ├─→ String note = success ? "Submitted" : "Alert missing"
    │   └─→ note = "Submitted"
    │
    ├─→ results.add(new FormResult(data, "PASS", "Submitted"))
    │   ✓ Result added to list
    │
    └─→ Assert.assertTrue(success, "Success alert should appear")
        ✓ Assertion passes
        ✓ Test marked as PASSED
    
    ↓
@AfterMethod: tearDown()
    └─→ driver.quit()
        ✓ Chrome browser closes
        ✓ WebDriver session terminated
```

#### Phase 3: Second Test Iteration

```
TestNG starts Iteration 2
    ↓
@BeforeMethod: setUp()
    ✓ New Chrome browser launches
    
    ↓
@Test: submitForm_shouldShowSuccess(FormData[1])
    ✓ Same steps as Iteration 1
    ✓ Uses Jane Smith data
    ✓ Result added to list
    
    ↓
@AfterMethod: tearDown()
    ✓ Chrome browser closes
```

#### Phase 4: Result Writing

```
All data-driven tests completed
    ↓
TestNG executes dependent method
    ↓
@Test: writeResults()
    ├─→ ExcelUtils.writeResults(OUTPUT_PATH, SHEET_NAME + "_Results", results)
    │   │
    │   ├─→ Create new XSSFWorkbook
    │   ├─→ Create sheet "FormData_Results"
    │   ├─→ Write header row
    │   ├─→ Loop through results list (2 results)
    │   │   ├─→ Write John Doe row with PASS status
    │   │   └─→ Write Jane Smith row with PASS status
    │   └─→ Save workbook to data/form-output.xlsx
    │       ✓ Excel file created
    │
    └─→ Method completes successfully
    
    ↓
@AfterMethod: tearDown()
    └─→ driver.quit()
        ✓ Cleanup complete
```

#### Phase 5: Report Generation

```
TestNG test execution complete
    ↓
Maven Surefire generates reports
    ├─→ target/surefire-reports/TestSuite.txt (summary)
    ├─→ target/surefire-reports/testng-results.xml (XML data)
    └─→ target/surefire-reports/index.html (HTML report)
    
    ↓
TestNG generates additional reports
    ├─→ target/surefire-reports/emailable-report.html
    └─→ target/surefire-reports/testng-reports.js (interactive report)
    
    ↓
Console Output Shows:
    Tests run: 3
    Failures: 0
    Errors: 0
    Skipped: 0
    Time elapsed: 12.78 s
    BUILD SUCCESS
```

---

## 🛠️ Technology Stack

### Core Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| **Java** | 21 (LTS) | Programming language |
| **Maven** | 3.x | Build and dependency management |
| **Selenium WebDriver** | 4.26.0 | Browser automation |
| **TestNG** | 7.10.2 | Test framework |
| **Apache POI** | 5.2.5 | Excel file handling |
| **WebDriverManager** | 5.9.2 | Automatic driver management |

### Dependencies

```xml
<!-- Selenium WebDriver -->
<dependency>
    <groupId>org.seleniumhq.selenium</groupId>
    <artifactId>selenium-java</artifactId>
    <version>4.26.0</version>
</dependency>

<!-- WebDriverManager (Automatic driver setup) -->
<dependency>
    <groupId>io.github.bonigarcia</groupId>
    <artifactId>webdrivermanager</artifactId>
    <version>5.9.2</version>
</dependency>

<!-- TestNG (Test framework) -->
<dependency>
    <groupId>org.testng</groupId>
    <artifactId>testng</artifactId>
    <version>7.10.2</version>
</dependency>

<!-- Apache POI (Excel handling) -->
<dependency>
    <groupId>org.apache.poi</groupId>
    <artifactId>poi-ooxml</artifactId>
    <version>5.2.5</version>
</dependency>
```

---

## 🎨 Design Patterns

### 1. **Page Object Model (POM)**

**Implementation:** [FormPage.java](src/main/java/com/example/framework/FormPage.java)

**Benefits:**
- Encapsulation of page elements and actions
- Reduced code duplication
- Easy maintenance
- Better readability

**Example:**
```java
// Instead of:
driver.findElement(By.id("first-name")).sendKeys("John");

// Use:
page.fillFirstName("John");
```

### 2. **Data Transfer Object (DTO)**

**Implementation:** [FormData.java](src/main/java/com/example/framework/model/FormData.java)

**Benefits:**
- Type-safe data representation
- Clear data structure
- Easy to pass between layers
- Validation support

### 3. **Factory Pattern**

**Implementation:** [ExcelUtils.java](src/main/java/com/example/framework/ExcelUtils.java)

**Benefits:**
- Centralized object creation
- Consistent data loading
- Easy to extend for new data sources

### 4. **Data-Driven Testing Pattern**

**Implementation:** [FormTest.java](src/test/java/com/example/tests/FormTest.java) with `@DataProvider`

**Benefits:**
- Separation of test data and test logic
- Easy to add new test cases (just add Excel rows)
- Parameterized test execution
- Better test coverage

---

## 📁 File Structure

```
Selenium_MCP/
│
├── pom.xml                                    (Maven configuration)
├── testng.xml                                 (TestNG suite configuration)
│
├── data/                                      (Test data & results)
│   ├── form-input.xlsx                       (Input test data)
│   └── form-output.xlsx                      (Test results - generated)
│
├── src/
│   ├── main/java/com/example/framework/
│   │   ├── TestBase.java                     (WebDriver setup/teardown)
│   │   ├── FormPage.java                     (Page Object Model)
│   │   ├── ExcelUtils.java                   (Excel read/write utilities)
│   │   └── model/
│   │       └── FormData.java                 (Data model POJO)
│   │
│   └── test/java/com/example/tests/
│       └── FormTest.java                     (Test execution class)
│
└── target/                                    (Build output - generated)
    ├── classes/                              (Compiled framework classes)
    ├── test-classes/                         (Compiled test classes)
    └── surefire-reports/                     (Test reports)
        ├── index.html                        (Main TestNG report)
        ├── emailable-report.html             (Email-friendly report)
        ├── testng-results.xml                (XML results)
        └── TestSuite.txt                     (Text summary)
```

---

## 🚀 Execution Instructions

### 1. Prerequisites
```bash
# Java 21 installed
java -version

# Maven installed
mvn -version
```

### 2. Run Tests
```bash
# Navigate to project directory
cd "c:\Archana_Docs\Selenium Framework\Selenium_MCP"

# Run all tests
mvn clean test

# Run specific test suite
mvn test -DsuiteXmlFile=testng.xml
```

### 3. View Reports
```bash
# Open HTML report
target/surefire-reports/index.html

# Check console output
# Shows: Tests run, Failures, Errors, Time elapsed

# View Excel results
data/form-output.xlsx
```

---

## 📊 Test Execution Timeline

```
Time: 0s
├─ Maven build starts
│  └─ Compile source and test classes
│
Time: 2s
├─ TestNG initializes
│  └─ Load test configuration from testng.xml
│
Time: 3s
├─ @DataProvider executes
│  └─ Excel file read (form-input.xlsx)
│  └─ 2 FormData objects created
│
Time: 4s
├─ Test Iteration 1 begins
│  ├─ @BeforeMethod: Chrome launches
│  ├─ Navigate to form
│  ├─ Fill all fields (John Doe)
│  ├─ Submit form
│  ├─ Verify success
│  └─ @AfterMethod: Chrome closes
│
Time: 8s
├─ Test Iteration 2 begins
│  ├─ @BeforeMethod: Chrome launches (new session)
│  ├─ Navigate to form
│  ├─ Fill all fields (Jane Smith)
│  ├─ Submit form
│  ├─ Verify success
│  └─ @AfterMethod: Chrome closes
│
Time: 12s
├─ writeResults() test executes
│  └─ Excel file written (form-output.xlsx)
│
Time: 13s
├─ TestNG generates reports
│  └─ HTML, XML reports created
│
Time: 14s
└─ BUILD SUCCESS
```

**Total Execution Time:** ~12-15 seconds  
**Tests Executed:** 3 (2 data-driven + 1 result writer)  
**Browser Sessions:** 2 (one per test iteration)  

---

## 🔍 Key Concepts Explained

### What is Data-Driven Testing?

**Traditional Testing:**
```java
@Test
public void test1() {
    fillForm("John", "Doe", "QA Engineer");
    submit();
    verify();
}

@Test
public void test2() {
    fillForm("Jane", "Smith", "Developer");
    submit();
    verify();
}
// Need to write separate test for each dataset
```

**Data-Driven Testing:**
```java
@Test(dataProvider = "formData")
public void testForm(FormData data) {
    fillForm(data.getFirstName(), data.getLastName(), data.getJobTitle());
    submit();
    verify();
}
// One test, runs with multiple datasets from Excel
```

### Why Use TestNG @DataProvider?

✅ **Scalability** - Add 100 test cases by adding Excel rows  
✅ **Maintainability** - Change data without touching code  
✅ **Reusability** - Same test logic for all datasets  
✅ **Reporting** - Each iteration appears as separate test  
✅ **Parallel Execution** - Can run iterations in parallel  

### Why Use Page Object Model?

**Without POM:**
```java
// Test code
driver.findElement(By.id("first-name")).sendKeys("John");
driver.findElement(By.id("last-name")).sendKeys("Doe");
// Locators scattered in test code
// Hard to maintain if UI changes
```

**With POM:**
```java
// Test code
page.fillFirstName("John");
page.fillLastName("Doe");
// Clean test code
// Locators in FormPage class
// Easy to update if UI changes
```

---

## 📈 Framework Advantages

### Scalability
- ✅ Add unlimited test cases via Excel rows
- ✅ No code changes needed for new test data
- ✅ Support for multiple Excel sheets/files

### Maintainability
- ✅ Centralized element locators (POM)
- ✅ Reusable page methods
- ✅ Clear separation of concerns
- ✅ Easy to debug and update

### Reporting
- ✅ HTML reports with TestNG
- ✅ Excel reports with test results
- ✅ XML reports for CI/CD integration
- ✅ Detailed execution logs

### Reliability
- ✅ Explicit waits prevent flaky tests
- ✅ Automatic browser driver management
- ✅ Proper cleanup after tests
- ✅ Error handling and assertions

---

## 🎯 Real-World Usage Scenarios

### Scenario 1: Adding New Test Data
```
1. Open data/form-input.xlsx
2. Add new row with test data
3. Save file
4. Run: mvn test
5. Check data/form-output.xlsx for results
```

### Scenario 2: Updating Form Locators
```
1. If form UI changes, update FormPage.java
2. Modify element locators in affected methods
3. Test code remains unchanged
4. Run tests to verify
```

### Scenario 3: Adding New Form Field
```
1. Add column in Excel file
2. Add field to FormData.java
3. Add method to FormPage.java
4. Update test to use new field
5. Update ExcelUtils if needed
```

---

## 🏁 Summary

This **Data-Driven Test Automation Framework** provides:

✅ **Structured approach** to Selenium testing  
✅ **Separation of concerns** (data, tests, pages)  
✅ **Scalable design** for growing test suites  
✅ **Maintainable code** using design patterns  
✅ **Comprehensive reporting** for test results  
✅ **Industry best practices** (POM, data-driven, TestNG)  

### Test Execution Summary (Current Run)
- **Total Tests:** 3
- **Passed:** 3
- **Failed:** 0
- **Duration:** 12.78 seconds
- **Data Rows Tested:** 2 (John Doe, Jane Smith)
- **Reports Generated:** HTML, Excel, XML

---

**Framework Version:** 1.0.0  
**Last Updated:** January 23, 2026  
**Status:** Production Ready ✅
