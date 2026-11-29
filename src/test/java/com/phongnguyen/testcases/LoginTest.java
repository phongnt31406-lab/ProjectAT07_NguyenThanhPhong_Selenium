package com.phongnguyen.testcases;

import java.util.Hashtable;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.phongnguyen.common.BaseTest;
import com.phongnguyen.dataproviders.DataProviderFactory;
import com.phongnguyen.pages.DashboardPage;
import com.phongnguyen.pages.LoginPage;

/**
 * Kế thừa BaseTest (KHÔNG phải BaseAuthenticatedTest): mỗi test phải bắt đầu ở trạng thái chưa đăng nhập.
 * <p>
 * Data test lấy từ sheet "Login" trong crm_data.xlsx, mỗi test case một dòng theo cột TEST_CASE_NAME
 * (xem DataProviderFactory.dataLogin). Ô để trống trong Excel được đọc thành chuỗi rỗng,
 * dùng cho các case bỏ trống Email / Password.
 */
public class LoginTest extends BaseTest {
    private LoginPage loginPage;
    private DashboardPage dashboardPage;

    @BeforeMethod
    public void beforeMethod() {
        loginPage = new LoginPage();
    }

    /** Precondition dùng chung: mở trang Login và chắc chắn form đã hiển thị đúng trước khi thao tác. */
    private void openLoginPage() {
        loginPage.openLoginPage();
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Precondition fail: URL trang Login không đúng.");
        Assert.assertEquals(loginPage.getHeaderLoginPage(), LoginPage.LOGIN_PAGE_HEADER_TEXT,
                "Precondition fail: header trang Login không đúng.");
        Assert.assertTrue(loginPage.isLoginFormDisplayed(),
                "Precondition fail: form Login không hiển thị.");
    }

    @Test(description = "Đăng nhập thành công với email và password đúng",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginSuccess(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL");
        String password = data.get("PASSWORD");
        openLoginPage();

        // ===== Act =====
        dashboardPage = loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertTrue(dashboardPage.isMenuDashboardDisplayed(),
                "Fail. The Dashboard menu is not displayed.");
        Assert.assertEquals(dashboardPage.getCurrentUrl(), DashboardPage.DASHBOARD_URL,
                "Fail. The Dashboard page URL not match.");
    }

    @Test(description = "Đăng nhập thất bại với email đúng định dạng nhưng không tồn tại trong hệ thống",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginFailedwithInvalidEmail(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL");
        String password = data.get("PASSWORD");
        openLoginPage();

        // ===== Act =====
        loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Fail. The error message is not displayed.");
        // So sánh cả danh sách: phải có ĐÚNG 1 thông báo và đúng nội dung mong đợi
        Assert.assertEquals(loginPage.getErrorMessageTexts(), List.of(LoginPage.MSG_INVALID_EMAIL_OR_PASSWORD),
                "Fail. The error message content not match.");
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Fail. Should stay on the Login page.");
    }

    @Test(description = "Đăng nhập thất bại với password sai",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginFailedwithInvalidPassword(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL");
        String password = data.get("PASSWORD");
        openLoginPage();

        // ===== Act =====
        loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Fail. The error message is not displayed.");
        // So sánh cả danh sách: phải có ĐÚNG 1 thông báo và đúng nội dung mong đợi
        Assert.assertEquals(loginPage.getErrorMessageTexts(), List.of(LoginPage.MSG_INVALID_EMAIL_OR_PASSWORD),
                "Fail. The error message content not match.");
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Fail. Should stay on the Login page.");
    }

    @Test(description = "Đăng nhập thất bại khi bỏ trống Email",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginFailedwithEmailNull(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL"); // trống trong Excel
        String password = data.get("PASSWORD");
        openLoginPage();

        // ===== Act =====
        loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertTrue(loginPage.isEmailRequiredMessageDisplayed(),
                "Fail. The required Email message is not displayed.");
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Fail. Should stay on the Login page.");
    }

    @Test(description = "Đăng nhập thất bại khi bỏ trống cả Email và Password",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginFailedwithEmailandPassNull(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL"); // trống trong Excel
        String password = data.get("PASSWORD"); // trống trong Excel
        openLoginPage();

        // ===== Act =====
        loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertTrue(loginPage.isEmailRequiredMessageDisplayed(),
                "Fail. The required Email message is not displayed.");
        Assert.assertTrue(loginPage.isPasswordRequiredMessageDisplayed(),
                "Fail. The required Password message is not displayed.");
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Fail. Should stay on the Login page.");
    }

    @Test(description = "Đăng nhập thất bại với email sai định dạng mà trình duyệt cho qua (vd admin@example), server báo lỗi",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginFailedwithEmailFormatInvalid(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL");
        String password = data.get("PASSWORD");
        openLoginPage();

        // ===== Act =====
        loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertTrue(loginPage.isErrorMessageDisplayed(),
                "Fail. The error message is not displayed.");
        // So sánh cả danh sách: phải có ĐÚNG 1 thông báo và đúng nội dung mong đợi
        Assert.assertEquals(loginPage.getErrorMessageTexts(), List.of(LoginPage.MSG_INVALID_EMAIL_FORMAT),
                "Fail. The error message content not match.");
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Fail. Should stay on the Login page.");
    }

    @Test(description = "Đăng nhập thất bại khi bỏ trống Password",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginFailedwithPasswordNull(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL");
        String password = data.get("PASSWORD"); // trống trong Excel
        openLoginPage();

        // ===== Act =====
        loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertTrue(loginPage.isPasswordRequiredMessageDisplayed(),
                "Fail. The required Password message is not displayed.");
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Fail. Should stay on the Login page.");
    }

    @Test(description = "Đăng nhập thất bại với email thiếu tên miền (vd admin@), trình duyệt chặn bằng HTML5 validation",
            dataProvider = "data_login", dataProviderClass = DataProviderFactory.class)
    public void verifyLoginFailedwithEmailMissingDomain(Hashtable<String, String> data) {
        // ===== Arrange =====
        String email = data.get("EMAIL");
        String password = data.get("PASSWORD");
        openLoginPage();

        // ===== Act =====
        // Ô email type="email" nên trình duyệt chặn ngay, form không được gửi lên server
        loginPage.loginCRM(email, password);

        // ===== Assert =====
        Assert.assertFalse(loginPage.isEmailInputValid(),
                "Fail. The browser should mark the email input as invalid.");
        // Không so sánh nội dung thông báo vì nó đổi theo ngôn ngữ của trình duyệt, chỉ cần có thông báo
        Assert.assertFalse(loginPage.getEmailValidationMessage().isEmpty(),
                "Fail. The browser validation message is not shown.");
        Assert.assertEquals(loginPage.getCurrentUrl(), LoginPage.LOGIN_URL,
                "Fail. Should stay on the Login page.");
    }
}
