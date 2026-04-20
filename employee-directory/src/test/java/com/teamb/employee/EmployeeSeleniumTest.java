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
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        System.out.println("Using BASE_URL: " + BASE_URL);
    }

    // ─────────────────────────────────────────
    // CREATE — Test 1: Add one employee
    // ─────────────────────────────────────────
    @Test
    @Order(1)
    @DisplayName("CREATE Test 1: Add one employee via API and verify in browser")
    void testCreateEmployee() throws Exception {
        System.out.println("\n===== CREATE TEST 1: Add Employee =====");

        HttpURLConnection conn = (HttpURLConnection)
                new URL(BASE_URL + "/employees").openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        String body = "{\"name\":\"Gowtham\"}";
        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.getBytes(StandardCharsets.UTF_8));
        }
        int code = conn.getResponseCode();
        String response = new String(
                conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        conn.disconnect();

        System.out.println("POST status : " + code);
        System.out.println("POST response: " + response);

        assertEquals(200, code, "POST should return 200");
        assertTrue(response.contains("Gowtham"), "Response should contain name");

        driver.get(BASE_URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("employeeList")));

        List<WebElement> items = driver.findElements(By.cssSelector("#employeeList li"));
        System.out.println("Employees in list: " + items.size());
        items.forEach(li -> System.out.println("  - " + li.getText()));

        boolean found = items.stream()
                .anyMatch(li -> li.getText().trim().equalsIgnoreCase("Gowtham"));
        assertTrue(found, "Gowtham not found in list");

        System.out.println("✅ CREATE Test 1 PASSED: Employee 'Gowtham' created and visible.");
    }

    // ─────────────────────────────────────────
    // CREATE — Test 2: Add multiple employees
    // ─────────────────────────────────────────
    @Test
    @Order(2)
    @DisplayName("CREATE Test 2: Add multiple employees and verify all in browser")
    void testCreateMultipleEmployees() throws Exception {
        System.out.println("\n===== CREATE TEST 2: Add Multiple Employees =====");

        String[] names = {"Alice", "Bob", "Charlie"};

        for (String name : names) {
            HttpURLConnection conn = (HttpURLConnection)
                    new URL(BASE_URL + "/employees").openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            String body = "{\"name\":\"" + name + "\"}";
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.getBytes(StandardCharsets.UTF_8));
            }
            int code = conn.getResponseCode();
            conn.disconnect();
            System.out.println("POST " + name + " -> status: " + code);
        }

        driver.get(BASE_URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("employeeList")));

        List<WebElement> items = driver.findElements(By.cssSelector("#employeeList li"));
        System.out.println("Total employees in list: " + items.size());
        items.forEach(li -> System.out.println("  - " + li.getText()));

        for (String name : names) {
            boolean found = items.stream()
                    .anyMatch(li -> li.getText().trim().equalsIgnoreCase(name));
            assertTrue(found, name + " not found in list");
            System.out.println("  ✅ " + name + " found.");
        }

        System.out.println("✅ CREATE Test 2 PASSED: All employees created and visible.");
    }

    // ─────────────────────────────────────────
    // READ — Test 3: Read all employees via GET API
    // ─────────────────────────────────────────
    @Test
    @Order(3)
    @DisplayName("READ Test 3: GET /employees returns all employees")
    void testReadAllEmployees() throws Exception {
        System.out.println("\n===== READ TEST 3: Get All Employees =====");

        HttpURLConnection conn = (HttpURLConnection)
                new URL(BASE_URL + "/employees").openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        int code = conn.getResponseCode();
        String response = new String(
                conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        conn.disconnect();

        System.out.println("GET status  : " + code);
        System.out.println("GET response: " + response);

        assertEquals(200, code, "GET should return 200");
        assertTrue(response.startsWith("["), "Response should be JSON array");
        assertTrue(response.contains("Gowtham"), "Should contain Gowtham");
        assertTrue(response.contains("Alice"),   "Should contain Alice");
        assertTrue(response.contains("Bob"),     "Should contain Bob");
        assertTrue(response.contains("Charlie"), "Should contain Charlie");

        driver.get(BASE_URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("employeeList")));

        List<WebElement> items = driver.findElements(By.cssSelector("#employeeList li"));
        System.out.println("Employees shown in browser: " + items.size());
        assertTrue(items.size() >= 4, "At least 4 employees should be in list");

        System.out.println("✅ READ Test 3 PASSED: All employees retrieved from API.");
    }

    // ─────────────────────────────────────────
    // READ — Test 4: Add via browser UI
    // ─────────────────────────────────────────
    @Test
    @Order(4)
    @DisplayName("READ Test 4: Add employee via browser UI and verify in list")
    void testReadViaUI() throws Exception {
        System.out.println("\n===== READ TEST 4: Add via Browser UI =====");

        driver.get(BASE_URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("employeeName")));

        WebElement input = driver.findElement(By.id("employeeName"));
        input.clear();
        input.sendKeys("David");

        WebElement button = driver.findElement(By.id("addBtn"));
        button.click();

        wait.until(driver -> {
            List<WebElement> list = driver.findElements(
                    By.cssSelector("#employeeList li"));
            return list.stream().anyMatch(
                    li -> li.getText().trim().equalsIgnoreCase("David"));
        });

        List<WebElement> items = driver.findElements(By.cssSelector("#employeeList li"));
        System.out.println("Employees in list after UI add: " + items.size());
        items.forEach(li -> System.out.println("  - " + li.getText()));

        boolean found = items.stream()
                .anyMatch(li -> li.getText().trim().equalsIgnoreCase("David"));
        assertTrue(found, "David not found in list after UI add");

        System.out.println("✅ READ Test 4 PASSED: Employee 'David' added via UI and visible.");
    }

    // ─────────────────────────────────────────
    // UPDATE — Test 5: Update employee via PUT
    // ─────────────────────────────────────────
    @Test
    @Order(5)
    @DisplayName("UPDATE Test 5: Update employee name via PUT API")
    void testUpdateEmployee() throws Exception {
        System.out.println("\n===== UPDATE TEST 5: Update Employee =====");

        // Create employee to update
        HttpURLConnection createConn = (HttpURLConnection)
                new URL(BASE_URL + "/employees").openConnection();
        createConn.setRequestMethod("POST");
        createConn.setRequestProperty("Content-Type", "application/json");
        createConn.setDoOutput(true);
        try (OutputStream os = createConn.getOutputStream()) {
            os.write("{\"name\":\"OldName\"}".getBytes(StandardCharsets.UTF_8));
        }
        String createResponse = new String(
                createConn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        createConn.disconnect();
        System.out.println("Created: " + createResponse);

        // Extract ID
        String idStr = createResponse.split("\"id\":")[1].split(",")[0].trim();
        Long id = Long.parseLong(idStr);
        System.out.println("ID to update: " + id);

        // PUT to update
        HttpURLConnection updateConn = (HttpURLConnection)
                new URL(BASE_URL + "/employees/" + id).openConnection();
        updateConn.setRequestMethod("PUT");
        updateConn.setRequestProperty("Content-Type", "application/json");
        updateConn.setDoOutput(true);
        try (OutputStream os = updateConn.getOutputStream()) {
            os.write("{\"name\":\"NewName\"}".getBytes(StandardCharsets.UTF_8));
        }
        int updateCode = updateConn.getResponseCode();
        String updateResponse = new String(
                updateConn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        updateConn.disconnect();

        System.out.println("PUT status  : " + updateCode);
        System.out.println("PUT response: " + updateResponse);

        assertEquals(200, updateCode, "PUT should return 200");
        assertTrue(updateResponse.contains("NewName"), "Response should contain NewName");

        driver.get(BASE_URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("employeeList")));

        List<WebElement> items = driver.findElements(By.cssSelector("#employeeList li"));
        items.forEach(li -> System.out.println("  - " + li.getText()));

        boolean found = items.stream()
                .anyMatch(li -> li.getText().trim().equalsIgnoreCase("NewName"));
        assertTrue(found, "Updated name 'NewName' not found in list");

        System.out.println("✅ UPDATE Test 5 PASSED: Name updated from 'OldName' to 'NewName'.");
    }

    // ─────────────────────────────────────────
    // DELETE — Test 6: Delete employee via API
    // ─────────────────────────────────────────
    @Test
    @Order(6)
    @DisplayName("DELETE Test 6: Delete employee via DELETE API")
    void testDeleteEmployee() throws Exception {
        System.out.println("\n===== DELETE TEST 6: Delete Employee =====");

        // Create employee to delete
        HttpURLConnection createConn = (HttpURLConnection)
                new URL(BASE_URL + "/employees").openConnection();
        createConn.setRequestMethod("POST");
        createConn.setRequestProperty("Content-Type", "application/json");
        createConn.setDoOutput(true);
        try (OutputStream os = createConn.getOutputStream()) {
            os.write("{\"name\":\"ToDelete\"}".getBytes(StandardCharsets.UTF_8));
        }
        String createResponse = new String(
                createConn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        createConn.disconnect();
        System.out.println("Created: " + createResponse);

        // Extract ID
        String idStr = createResponse.split("\"id\":")[1].split(",")[0].trim();
        Long id = Long.parseLong(idStr);
        System.out.println("ID to delete: " + id);

        // DELETE
        HttpURLConnection deleteConn = (HttpURLConnection)
                new URL(BASE_URL + "/employees/" + id).openConnection();
        deleteConn.setRequestMethod("DELETE");
        int deleteCode = deleteConn.getResponseCode();
        deleteConn.disconnect();

        System.out.println("DELETE status: " + deleteCode);
        assertEquals(200, deleteCode, "DELETE should return 200");

        driver.get(BASE_URL);
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("employeeList")));

        List<WebElement> items = driver.findElements(By.cssSelector("#employeeList li"));
        items.forEach(li -> System.out.println("  - " + li.getText()));

        boolean found = items.stream()
                .anyMatch(li -> li.getText().trim().equalsIgnoreCase("ToDelete"));
        assertFalse(found, "'ToDelete' should NOT be in list after deletion");

        System.out.println("✅ DELETE Test 6 PASSED: Employee deleted and removed from list.");
    }

    @AfterAll
    static void teardown() {
        if (driver != null) driver.quit();
    }
}