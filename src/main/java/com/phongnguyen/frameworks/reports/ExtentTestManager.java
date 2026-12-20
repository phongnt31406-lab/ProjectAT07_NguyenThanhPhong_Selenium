package com.phongnguyen.frameworks.reports;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.phongnguyen.frameworks.drivers.DriverManager;

/**
 * Giữ ExtentTest theo luồng (ThreadLocal) để chạy song song không ghi log nhầm sang test của luồng khác.
 */
public class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    private ExtentTestManager() {
    }

    public static ExtentTest getTest() {
        return extentTest.get();
    }

    public static synchronized ExtentTest saveToReport(String testName, String desc) {
        ExtentTest test = ExtentReportManager.getExtentReports().createTest(testName, desc);
        extentTest.set(test);
        return test;
    }

    public static void assignCategory(String... categories) {
        if (getTest() != null && categories.length > 0) {
            getTest().assignCategory(categories);
        }
    }

    public static void addScreenshot(String message) {
        addScreenshot(Status.INFO, message);
    }

    public static void addScreenshot(Status status, String message) {
        WebDriver driver = DriverManager.getDriver();
        if (getTest() == null || driver == null) {
            return;
        }
        try {
            String base64Image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
            getTest().log(status, message, MediaEntityBuilder.createScreenCaptureFromBase64String(base64Image).build());
        } catch (Exception e) {
            // Trình duyệt đã đóng / crash: vẫn ghi message, không để lỗi chụp ảnh làm hỏng lượt chạy
            getTest().log(status, message + " (không chụp được ảnh: " + e.getClass().getSimpleName() + ")");
        }
    }

    public static void logMessage(String message) {
        logMessage(Status.INFO, message);
    }

    public static void logMessage(Status status, String message) {
        if (getTest() != null) {
            getTest().log(status, message);
        }
    }

    public static void unload() {
        extentTest.remove();
    }
}
