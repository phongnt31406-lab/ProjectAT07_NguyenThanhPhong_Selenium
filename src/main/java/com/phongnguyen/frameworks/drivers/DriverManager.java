package com.phongnguyen.frameworks.drivers;

import org.openqa.selenium.WebDriver;

/**
 * Giữ WebDriver theo từng luồng (ThreadLocal): chạy song song mỗi luồng có trình duyệt riêng.
 */
public class DriverManager {

    private static final ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        return driver.get();
    }

    public static void setDriver(WebDriver driver) {
        DriverManager.driver.set(driver);
    }

    /**
     * Đóng trình duyệt của luồng hiện tại và xoá khỏi ThreadLocal.
     * An toàn khi gọi lúc driver chưa được tạo (vd @BeforeMethod lỗi giữa chừng).
     */
    public static void quit() {
        WebDriver current = driver.get();
        try {
            if (current != null) {
                current.quit();
            }
        } finally {
            driver.remove();
        }
    }
}
