package com.phongnguyen.pages;

import java.util.List;

import org.openqa.selenium.By;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.keywords.WebUI;

import io.qameta.allure.Step;

/**
 * Page Object cho trang Login.
 * Chỉ chứa locator, hành động và hàm lấy dữ liệu (getter) - KHÔNG assert.
 * Việc kiểm tra đúng/sai do class Test đảm nhận.
 */
public class LoginPage extends BasePage {

    // Dữ liệu mong đợi của trang, test dùng để so sánh
    public static final String LOGIN_URL = ConfigData.LOGIN_URL;
    public static final String LOGIN_PAGE_TITLE = "Perfex CRM | Anh Tester Demo - Login";
    public static final String LOGIN_PAGE_HEADER_TEXT = "Login";
    public static final String MSG_INVALID_EMAIL_OR_PASSWORD = "Invalid email or password";
    public static final String MSG_INVALID_EMAIL_FORMAT = "The Email Address field must contain a valid email address.";

    // Khai báo các element dạng đối tượng By (phương thức tìm kiếm)
    private By loginHeader = By.xpath("//h1[normalize-space()='Login']");
    private By emailInput = By.xpath("//input[@id='email']");
    private By passwordInput = By.xpath("//input[@id='password']");
    private By loginButton = By.xpath("//button[normalize-space()='Login']");
    // Mọi thông báo lỗi đều cùng class "alert alert-danger", chỉ khác nhau ở nội dung chữ.
    // Có thể hiện NHIỀU thông báo cùng lúc (vd bỏ trống cả Email lẫn Password), nên đọc dạng danh sách.
    private By errorMessages = By.cssSelector(".alert-danger");
    private By emailRequiredMessage = By.xpath("//div[normalize-space()='The Email Address field is required.']");
    private By passwordRequiredMessage = By.xpath("//div[normalize-space()='The Password field is required.']");

    // ===== Action =====

    @Step("Mở trang Login")
    public void openLoginPage() {
        WebUI.openURL(LOGIN_URL);
        WebUI.waitForPageLoaded();
    }

    @Step("Đăng nhập với email: {0}")
    public DashboardPage loginCRM(String email, String password) {
        setEmail(email);
        setPassword(password);
        clickLoginButton();
        return new DashboardPage();
    }

    /**
     * Đăng nhập bằng tài khoản admin cấu hình sẵn (EMAIL_ADMIN / PASSWORD_ADMIN).
     * Test cần thử email/password khác (login sai...) thì vẫn dùng loginCRM(email, password).
     */
    public DashboardPage loginAsAdmin() {
        return loginCRM(ConfigData.EMAIL_ADMIN, ConfigData.PASSWORD_ADMIN);
    }

    private void setEmail(String email) {
        WebUI.setText(emailInput, email);
    }

    private void setPassword(String password) {
        WebUI.setText(passwordInput, password);
    }

    private void clickLoginButton() {
        WebUI.clickElement(loginButton);
    }

    // ===== getter data for test assert =====

    public String getLoginPageTitle() {
        return WebUI.getPageTitle();
    }

    public String getHeaderLoginPage() {
        return WebUI.getElementText(loginHeader);
    }

    public boolean isErrorMessageDisplayed() {
        return WebUI.isElementVisible(errorMessages);
    }

    /** Nội dung của TẤT CẢ thông báo lỗi đang hiển thị (đã trim). Chờ ít nhất 1 thông báo hiện ra rồi mới đọc. */
    public List<String> getErrorMessageTexts() {
        WebUI.waitForElementVisible(errorMessages);
        return WebUI.getAllElementsText(errorMessages);
    }

    public boolean isEmailRequiredMessageDisplayed() {
        return WebUI.isElementVisible(emailRequiredMessage);
    }

    public boolean isPasswordRequiredMessageDisplayed() {
        return WebUI.isElementVisible(passwordRequiredMessage);
    }

    /**
     * Ô email có type="email" nên trình duyệt tự kiểm tra định dạng (HTML5 validation).
     * Email như "admin@" bị trình duyệt chặn ngay, form KHÔNG được gửi lên server,
     * nên không có thông báo lỗi trên trang để đọc - phải hỏi trạng thái hợp lệ của chính ô input.
     */
    public boolean isEmailInputValid() {
        return (Boolean) WebUI.executeJS("return arguments[0].validity.valid;", WebUI.getWebElement(emailInput));
    }

    /** Thông báo của trình duyệt cho ô email (rỗng nếu hợp lệ). Nội dung phụ thuộc ngôn ngữ trình duyệt. */
    public String getEmailValidationMessage() {
        Object message = WebUI.executeJS("return arguments[0].validationMessage;", WebUI.getWebElement(emailInput));
        return message == null ? "" : message.toString();
    }

    public String getCurrentUrl() {
        return WebUI.getCurrentURL();
    }

    /** Form login hiển thị đủ ô Email, ô Password và nút Login. */
    public boolean isLoginFormDisplayed() {
        return WebUI.isElementVisible(emailInput)
                && WebUI.isElementVisible(passwordInput)
                && WebUI.isElementVisible(loginButton);
    }
}
