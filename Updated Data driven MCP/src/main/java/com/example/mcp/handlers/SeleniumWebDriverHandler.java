package com.example.mcp.handlers;

import com.example.mcp.models.MCPRequest;
import com.example.mcp.models.MCPResponse;
import com.google.gson.JsonObject;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Handles Selenium WebDriver operations for MCP
 */
public class SeleniumWebDriverHandler {
    private static final Map<String, WebDriver> driverSessions = new HashMap<>();
    private static final Map<String, WebDriverWait> waitSessions = new HashMap<>();

    /**
     * Launch a web browser
     */
    public static MCPResponse launchBrowser(MCPRequest request) {
        try {
            String browser = request.getStringArgument("browser");
            if (browser == null) {
                browser = "chrome";
            }

            boolean headless = request.getBooleanArgument("headless");
            boolean maximize = request.getBooleanArgument("maximize");

            String sessionId = "session-" + System.currentTimeMillis();
            WebDriver driver = createWebDriver(browser, headless);

            if (maximize) {
                driver.manage().window().maximize();
            }

            driverSessions.put(sessionId, driver);
            waitSessions.put(sessionId, new WebDriverWait(driver, Duration.ofSeconds(10)));

            JsonObject response = new JsonObject();
            response.addProperty("sessionId", sessionId);
            response.addProperty("browser", browser);
            response.addProperty("headless", headless);
            response.addProperty("status", "launched");

            return MCPResponse.success("Browser launched successfully", response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to launch browser: " + e.getMessage());
        }
    }

    /**
     * Fill a form field
     */
    public static MCPResponse fillFormField(MCPRequest request) {
        try {
            String sessionId = getLatestSessionId();
            WebDriver driver = getDriver(sessionId);

            String elementId = request.getStringArgument("elementId");
            String value = request.getStringArgument("value");
            String locatorType = request.getStringArgument("locatorType");

            if (locatorType == null) {
                locatorType = "id";
            }

            By locator = getLocator(locatorType, elementId);
            WebElement element = driver.findElement(locator);
            element.clear();
            element.sendKeys(value);

            JsonObject response = new JsonObject();
            response.addProperty("elementId", elementId);
            response.addProperty("value", value);
            response.addProperty("status", "filled");

            return MCPResponse.success("Form field filled successfully", response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to fill form field: " + e.getMessage());
        }
    }

    /**
     * Click an element
     */
    public static MCPResponse clickElement(MCPRequest request) {
        try {
            String sessionId = getLatestSessionId();
            WebDriver driver = getDriver(sessionId);

            String elementId = request.getStringArgument("elementId");
            String locatorType = request.getStringArgument("locatorType");

            if (locatorType == null) {
                locatorType = "id";
            }

            By locator = getLocator(locatorType, elementId);
            WebElement element = driver.findElement(locator);
            element.click();

            JsonObject response = new JsonObject();
            response.addProperty("elementId", elementId);
            response.addProperty("status", "clicked");

            return MCPResponse.success("Element clicked successfully", response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to click element: " + e.getMessage());
        }
    }

    /**
     * Wait for an element to appear
     */
    public static MCPResponse waitForElement(MCPRequest request) {
        try {
            String sessionId = getLatestSessionId();
            WebDriverWait wait = getWait(sessionId);

            String elementId = request.getStringArgument("elementId");
            int timeoutSeconds = request.getIntArgument("timeoutSeconds");

            if (timeoutSeconds <= 0) {
                timeoutSeconds = 10;
            }

            WebDriverWait customWait = new WebDriverWait(getDriver(sessionId), Duration.ofSeconds(timeoutSeconds));
            By locator = By.id(elementId);

            customWait.until(ExpectedConditions.presenceOfElementLocated(locator));

            JsonObject response = new JsonObject();
            response.addProperty("elementId", elementId);
            response.addProperty("timeoutSeconds", timeoutSeconds);
            response.addProperty("status", "found");

            return MCPResponse.success("Element found within timeout", response);

        } catch (Exception e) {
            return MCPResponse.error("Element not found: " + e.getMessage());
        }
    }

    /**
     * Close the browser
     */
    public static MCPResponse closeBrowser(MCPRequest request) {
        try {
            String sessionId = getLatestSessionId();
            WebDriver driver = getDriver(sessionId);

            if (driver != null) {
                driver.quit();
                driverSessions.remove(sessionId);
                waitSessions.remove(sessionId);
            }

            JsonObject response = new JsonObject();
            response.addProperty("sessionId", sessionId);
            response.addProperty("status", "closed");

            return MCPResponse.success("Browser closed successfully", response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to close browser: " + e.getMessage());
        }
    }

    /**
     * Navigate to a URL
     */
    public static MCPResponse navigateToUrl(String url) {
        try {
            String sessionId = getLatestSessionId();
            WebDriver driver = getDriver(sessionId);

            driver.get(url);

            JsonObject response = new JsonObject();
            response.addProperty("url", url);
            response.addProperty("status", "navigated");

            return MCPResponse.success("Navigated to " + url, response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to navigate: " + e.getMessage());
        }
    }

    /**
     * Get current page title
     */
    public static MCPResponse getPageTitle() {
        try {
            String sessionId = getLatestSessionId();
            WebDriver driver = getDriver(sessionId);

            String title = driver.getTitle();

            JsonObject response = new JsonObject();
            response.addProperty("title", title);

            return MCPResponse.success("Page title retrieved", response);

        } catch (Exception e) {
            return MCPResponse.error("Failed to get page title: " + e.getMessage());
        }
    }

    /**
     * Create WebDriver instance
     */
    private static WebDriver createWebDriver(String browser, boolean headless) {
        if ("chrome".equalsIgnoreCase(browser)) {
            WebDriverManager.chromedriver().setup();
            ChromeOptions options = new ChromeOptions();

            if (headless) {
                options.addArguments("--headless");
            }

            options.addArguments("--start-maximized");
            return new ChromeDriver(options);
        }

        throw new IllegalArgumentException("Unsupported browser: " + browser);
    }

    /**
     * Get locator by type
     */
    private static By getLocator(String locatorType, String value) {
        return switch (locatorType.toLowerCase()) {
            case "id" -> By.id(value);
            case "name" -> By.name(value);
            case "css" -> By.cssSelector(value);
            case "xpath" -> By.xpath(value);
            case "class" -> By.className(value);
            default -> By.id(value);
        };
    }

    /**
     * Get WebDriver from session
     */
    private static WebDriver getDriver(String sessionId) {
        WebDriver driver = driverSessions.get(sessionId);
        if (driver == null) {
            throw new RuntimeException("No WebDriver session found: " + sessionId);
        }
        return driver;
    }

    /**
     * Get WebDriverWait from session
     */
    private static WebDriverWait getWait(String sessionId) {
        WebDriverWait wait = waitSessions.get(sessionId);
        if (wait == null) {
            throw new RuntimeException("No WebDriverWait session found: " + sessionId);
        }
        return wait;
    }

    /**
     * Get latest session ID
     */
    private static String getLatestSessionId() {
        if (driverSessions.isEmpty()) {
            throw new RuntimeException("No browser session is active");
        }
        return driverSessions.keySet().stream().max(String::compareTo).orElseThrow();
    }

    /**
     * Cleanup all sessions
     */
    public static void cleanupAllSessions() {
        for (WebDriver driver : driverSessions.values()) {
            try {
                driver.quit();
            } catch (Exception e) {
                System.err.println("Error closing driver: " + e.getMessage());
            }
        }
        driverSessions.clear();
        waitSessions.clear();
    }
}
