package com.teamb.employee;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class EmployeeSeleniumTest {

    private static WebDriver driver;
    private static final String BASE_URL = "http://10.0.0.4:8080";
    private static final String TEST_NAME = "Gowtham";

    @BeforeAll
    static void setup() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-gpu");
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--remote-allow-origins=*");
        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @Test
    @Order(1)
    @DisplayName("Test 1: Page loads successfully")
    void testPageLoads() {
        driver.get(BASE_URL);
        String title = driver.getTitle();
        assertTrue(title.contains("Employee"),
                "Page title should contain Employee. Got: " + title);
        System.out.println("✅ Test 1 PASSED: Page loaded. Title = " + title);
    }

    @Test
    @Order(2)
    @DisplayName("Test 2: Add employee and verify in list")
    void testAddEmployee() throws Exception {
        // POST employee via Java HTTP
        HttpURLConnection conn = (HttpURLConnection)
                new URL(BASE_URL + "/employees").openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        String body = "{\"name\":\"" + TEST_NAME + "\"}";
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        int code = conn.getResponseCode();
        String response = new String(
                conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        conn.disconnect();
        System.out.println("POST status: " + code + " | response: " + response);
        assertEquals(200, code, "POST failed with status: " + code);

        // Open browser and verify employee appears in list
        driver.get(BASE_URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("employeeList")));

        List<WebElement> items = driver.findElements(
                By.cssSelector("#employeeList li"));
        System.out.println("List items found: " + items.size());
        items.forEach(li -> System.out.println("  - " + li.getText()));

        boolean found = items.stream()
                .anyMatch(li -> li.getText().trim().equalsIgnoreCase(TEST_NAME));
        assertTrue(found, TEST_NAME + " not found in list.");
        System.out.println("✅ Test 2 PASSED: " + TEST_NAME + " found in list.");
    }

    @AfterAll
    static void teardown() {
        if (driver != null) driver.quit();
    }
}