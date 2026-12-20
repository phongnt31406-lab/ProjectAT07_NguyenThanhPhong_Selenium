package com.phongnguyen.frameworks.reports;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.phongnguyen.frameworks.drivers.DriverManager;
import com.phongnguyen.frameworks.utils.LogUtils;

import io.qameta.allure.Allure;

/**
 * Đính kèm bằng chứng (ảnh, log, video) vào test case Allure đang chạy trên luồng hiện tại.
 * Allure giữ test case theo luồng nên gọi song song từ nhiều luồng vẫn gắn đúng test.
 */
public class AllureManager {

    public static final String SCREENSHOT_PASSED = "trang_thai_cuoi_cua_test";
    public static final String SCREENSHOT_FAILED = "trang_thai_khi_that_bai";

    private AllureManager() {
    }

    /** Chụp trình duyệt của luồng hiện tại và đính kèm vào Allure. */
    public static void attachScreenshot(String name) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            return;
        }
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), "png");
        } catch (Exception e) {
            LogUtils.warn("Không chụp được ảnh cho Allure: " + e.getMessage());
        }
    }

    public static void attachText(String name, String content) {
        Allure.addAttachment(name, "text/plain", content == null ? "" : content, "txt");
    }

    /** Đính kèm file log riêng của test (xem LogUtils.getCurrentTestLogFile). */
    public static void attachLogFile(String name, File logFile) {
        if (logFile == null || !logFile.exists()) {
            return;
        }
        try {
            // Không dùng Files.readString: gặp byte không hợp lệ UTF-8 là ném lỗi và mất cả file log
            attachText(name, new String(Files.readAllBytes(logFile.toPath()), StandardCharsets.UTF_8));
        } catch (IOException e) {
            LogUtils.warn("Không đọc được file log " + logFile + ": " + e.getMessage());
        }
    }

    /** Đính kèm file video .avi (trình duyệt không phát trực tiếp AVI, Allure cho tải về để xem). */
    public static void attachVideo(String name, File video) {
        if (video == null || !video.exists()) {
            return;
        }
        try (InputStream in = Files.newInputStream(video.toPath())) {
            Allure.addAttachment(name, "video/x-msvideo", in, "avi");
        } catch (IOException e) {
            LogUtils.warn("Không đính kèm được video " + video + ": " + e.getMessage());
        }
    }
}
