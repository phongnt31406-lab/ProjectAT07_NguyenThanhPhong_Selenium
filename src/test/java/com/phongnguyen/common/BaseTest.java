package com.phongnguyen.common;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.drivers.BrowserSlots;
import com.phongnguyen.frameworks.drivers.DriverManager;
import com.phongnguyen.frameworks.drivers.ParameterManager;
import com.phongnguyen.frameworks.helpers.VideoRecorder;
import com.phongnguyen.frameworks.utils.LogUtils;
import com.phongnguyen.listeners.TestListener;

/**
 * Vòng đời của mỗi test (chạy trên CÙNG luồng với test, nên an toàn khi chạy song song):
 * lấy slot trình duyệt -> mở log riêng -> tạo driver -> quay video -> [test] -> dừng video -> đóng driver -> trả slot.
 * Ảnh chụp cuối test / khi fail và đính kèm report do TestListener đảm nhận.
 */
@Listeners({ TestListener.class })
public class BaseTest {
    // thời gian được dùng trong log/vide -> dùng cho parallel
    private static final DateTimeFormatter LOG_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    // Số thứ tự lần chạy: phân biệt các lần chạy cùng 1 method (DataProvider nhiều dòng, chạy song song)
    private static final AtomicInteger RUN_SEQUENCE = new AtomicInteger();

    @BeforeMethod
    @Parameters({ "browser" })
    public void createDriver(@Optional("chrome") String browserName, Method method) {
        
        String testRunName = method.getDeclaringClass().getSimpleName() + "." + method.getName() + "_"
                + LocalDateTime.now().format(LOG_TIME_FORMAT) + "_" + RUN_SEQUENCE.incrementAndGet();
        LogUtils.startTestLog(testRunName);

        // Chờ tới khi còn slot: giới hạn cứng số trình duyệt mở cùng lúc (MAX_BROWSERS)
        BrowserSlots.acquire();

        // Ưu tiên: -Dbrowser (Maven) > biến môi trường > config.properties > <parameter> XML
        browserName = ParameterManager.getConfigValue("browser", browserName);
        boolean headless = Boolean.parseBoolean(ParameterManager.getHeadlessMode());
        LogUtils.info("⚙️ Test: " + testRunName + " | Browser: " + browserName + " | headless: " + headless);

        WebDriver driver;
        switch (browserName.trim().toLowerCase()) {
            case "firefox":
                driver = new FirefoxDriver(getFirefoxOptions(headless));
                break;
            case "edge":
                driver = new EdgeDriver(getEdgeOptions(headless));
                break;
            case "chrome":
                driver = new ChromeDriver(getChromeOptions(headless));
                break;
            default:
                LogUtils.warn("Browser: " + browserName + " không hợp lệ, dùng Chrome.");
                driver = new ChromeDriver(getChromeOptions(headless));
        }

        DriverManager.setDriver(driver);

        // Ở headless, maximize() co cửa sổ về 800x600, đè mất --window-size đã set lúc khởi tạo
        if (!headless) {
            DriverManager.getDriver().manage().window().maximize();
        }
        DriverManager.getDriver().manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigData.PAGE_LOAD_TIMEOUT));

        if (Boolean.parseBoolean(ConfigData.VIDEO_RECORD_ACTIVE)) {
            VideoRecorder.start(testRunName);
        }
    }

    /**
     * alwaysRun = true: kể cả khi @BeforeMethod lỗi (vd login precondition fail) vẫn phải đóng trình duyệt
     * và trả slot, nếu không chạy song song sẽ rò trình duyệt và các luồng khác chờ slot mãi.
     */
    @AfterMethod(alwaysRun = true)
    public void closeDriver(ITestResult result) {
        try {
            // Thường TestListener đã dừng video và đính kèm vào report; đây là chốt chặn cuối khi test không chạy tới
            File video = VideoRecorder.stop();
            if (video != null && result.isSuccess() && !Boolean.parseBoolean(ConfigData.VIDEO_KEEP_PASSED)) {
                video.delete();
            }
            DriverManager.quit();
        } finally {
            BrowserSlots.release();
            LogUtils.info("🏁 Kết thúc test: " + result.getName() + " | status: " + statusName(result.getStatus()));
            LogUtils.endTestLog();
        }
    }

    private static String statusName(int status) {
        switch (status) {
            case ITestResult.SUCCESS:
                return "PASSED";
            case ITestResult.FAILURE:
                return "FAILED";
            case ITestResult.SKIP:
                return "SKIPPED";
            default:
                return String.valueOf(status);
        }
    }

    private ChromeOptions getChromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", getBrowserPrefs());
        options.addArguments("--disable-extensions", "--disable-infobars", "--disable-notifications",
                "--remote-allow-origins=*");
        options.setAcceptInsecureCerts(true);
        // IGNORE: để alert tồn tại cho tới khi test chủ động xử lý. Mặc định (dismiss) thì lệnh chụp ảnh
        // của VideoRecorder chạy đúng lúc có alert sẽ tự đóng alert trước khi test kịp accept.
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        if (headless) {
            options.addArguments("--headless=new", "--window-size=" + getWindowSize(), "--disable-gpu");
        }
        return options;
    }

    private EdgeOptions getEdgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        options.setExperimentalOption("prefs", getBrowserPrefs());
        options.addArguments("--disable-extensions", "--disable-infobars", "--disable-notifications",
                "--remote-allow-origins=*");
        options.setAcceptInsecureCerts(true);
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        if (headless) {
            options.addArguments("--headless=new", "--window-size=" + getWindowSize(), "--disable-gpu");
        }
        return options;
    }

    private FirefoxOptions getFirefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        options.setUnhandledPromptBehaviour(UnexpectedAlertBehaviour.IGNORE);
        if (headless) {
            // Firefox dùng 1 gạch và nhận width/height rời nhau
            options.addArguments("-headless");
            options.addArguments("--width=" + ParameterManager.getConfigValue("window_size_x", "1920"));
            options.addArguments("--height=" + ParameterManager.getConfigValue("window_size_y", "1080"));
        }
        return options;
    }

    private Map<String, Object> getBrowserPrefs() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("profile.default_content_setting_values.notifications", 2); // Block notifications from website
        prefs.put("profile.password_manager_leak_detection", false); // Turn off change your password
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("autofill.profile_enabled", false); // Turn off Save Address popup
        return prefs;
    }

    /**
     * Ở chế độ headless thì maximize() không có tác dụng thật, phải set kích thước cửa sổ ngay lúc khởi tạo,
     * nếu không mặc định chỉ 800x600 làm element bị che.
     */
    private String getWindowSize() {
        return ParameterManager.getConfigValue("window_size_x", "1920")
                + "," + ParameterManager.getConfigValue("window_size_y", "1080");
    }
}
