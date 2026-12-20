package com.phongnguyen.frameworks.constants;

import com.phongnguyen.frameworks.drivers.ParameterManager;

/**
 * Hằng số cấu hình của framework, đọc từ file properties (src/test/resources/configs).
 * Mọi giá trị đi qua ParameterManager nên ghi đè được theo thứ tự:
 * -DKEY (Maven) > biến môi trường > config.properties / {env}.properties > default.
 */
public class ConfigData {
    // Class chỉ chứa hằng số: chặn tạo đối tượng bằng new ConfigData().
    // Việc chặn ghi đè giá trị do từ khoá final trên từng field đảm nhận.
    private ConfigData() {
    }

    // ===== Ứng dụng =====
    public static final String BASE_URL = ParameterManager.getConfigValue("BASE_URL", "https://crm.anhtester.com");
    public static final String LOGIN_URL = BASE_URL + ParameterManager.getConfigValue("LOGIN_PATH", "/admin/authentication");

    // Tài khoản admin: KHÔNG viết cứng trong code
    public static final String EMAIL_ADMIN = ParameterManager.getConfigValue("EMAIL_ADMIN", "");
    public static final String PASSWORD_ADMIN = ParameterManager.getConfigValue("PASSWORD_ADMIN", "");

    // File JSON trung gian để chia sẻ dữ liệu giữa các test case (Customer -> Project)
    public static final String CUSTOMER_DATA_FILE = "customer_data.json";
    public static final String KEY_CUSTOMER_NAME = "customerName";
    public static final String PROJECT_DATA_FILE = "project_data.json";
    public static final String KEY_PROJECT_NAME = "projectName";

    // ===== Test data (Excel) =====
    public static final String EXCEL_PATH_CRM_DATA = ParameterManager.getConfigValue("EXCEL_PATH_CRM_DATA", "");
    public static final String EXCEL_PATH_CRM_DATA_CUSTOMER = ParameterManager.getConfigValue("EXCEL_PATH_CRM_DATA_CUSTOMER", "");
    public static final String EXCEL_PATH_E2E_DATA = ParameterManager.getConfigValue("EXCEL_PATH_E2E_DATA",
            "src/test/resources/testdata/e2e/E2E_CustomerProjectTask.xlsx");

    // ===== Timeout (giây) =====
    public static final int EXPLICIT_WAIT_TIMEOUT = getInt("EXPLICIT_WAIT_TIMEOUT", 10);
    public static final int PAGE_LOAD_TIMEOUT = getInt("PAGE_LOAD_TIMEOUT", 30);
    // Thời gian chờ kết quả cho MỖI lần gõ từ khoá vào ô search ajax (dropdown Customer, Related To...)
    public static final int AJAX_SEARCH_TIMEOUT = getInt("AJAX_SEARCH_TIMEOUT", 10);

    // ===== Parallel =====
    // Giới hạn CỨNG số trình duyệt mở cùng lúc trên toàn bộ lần chạy (xem BrowserSlots)
    public static final int MAX_BROWSERS = getInt("MAX_BROWSERS", 3);

    // ===== Report / Log / Evidence =====
    public static final String EXTENT_REPORT_PATH = ParameterManager.getConfigValue("EXTENT_REPORT_PATH",
            "exports/reports/extentreport/extentreport.html");
    public static final String SCREENSHOT_PATH = ParameterManager.getConfigValue("SCREENSHOT_PATH", "exports/screenshots");
    public static final String VIDEO_RECORD_PATH = ParameterManager.getConfigValue("VIDEO_RECORD_PATH", "exports/videorecords");

    public static final String SCREENSHOT_PASSED_STEP = ParameterManager.getConfigValue("SCREENSHOT_PASSED_STEP", "false");
    public static final String SCREENSHOT_FAILED_STEP = ParameterManager.getConfigValue("SCREENSHOT_FAILED_STEP", "true");
    public static final String SCREENSHOT_ALL_STEPS = ParameterManager.getConfigValue("SCREENSHOT_ALL_STEPS", "false");

    public static final String VIDEO_RECORD_ACTIVE = ParameterManager.getConfigValue("VIDEO_RECORD_ACTIVE", "false");
    // Giữ lại video của test PASS hay chỉ giữ video của test FAIL (tiết kiệm dung lượng)
    public static final String VIDEO_KEEP_PASSED = ParameterManager.getConfigValue("VIDEO_KEEP_PASSED", "false");
    public static final int VIDEO_FPS = getInt("VIDEO_FPS", 2);
    // Tỉ lệ thu nhỏ khung hình (0.5 = một nửa kích thước cửa sổ trình duyệt)
    public static final double VIDEO_SCALE = Double.parseDouble(ParameterManager.getConfigValue("VIDEO_SCALE", "0.5"));

    private static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(ParameterManager.getConfigValue(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
