package com.phongnguyen.common;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;

import com.phongnguyen.pages.DashboardPage;
import com.phongnguyen.pages.LoginPage;

/**
 * Base cho các test cần đăng nhập sẵn (Customers, Projects, Tasks...).
 * Mỗi test case bắt đầu ở trang Dashboard với tài khoản admin.
 * <p>
 * LoginTest KHÔNG kế thừa class này mà kế thừa thẳng BaseTest, vì nó cần bắt đầu ở trạng thái chưa đăng nhập.
 * <p>
 * Thứ tự chạy: TestNG luôn chạy @BeforeMethod của class cha trước class con, nên
 * BaseTest.createDriver() (tạo trình duyệt) -> loginAsAdmin() (đăng nhập) -> @BeforeMethod của class test.
 */
public class BaseAuthenticatedTest extends BaseTest {

    /** Trang Dashboard sau khi đăng nhập, test dùng làm điểm xuất phát để điều hướng tiếp. */
    protected DashboardPage dashboardPage;

    @BeforeMethod
    public void loginAsAdmin() {
        LoginPage loginPage = new LoginPage();
        loginPage.openLoginPage();
        dashboardPage = loginPage.loginAsAdmin();

        // Precondition guard: không vào được Dashboard thì dừng ngay, khỏi chạy test.
        // isMenuDashboardDisplayed() tự chờ menu hiện ra, nên cũng tránh được race với redirect của login:
        // nếu mở URL khác khi request login chưa xong, redirect sẽ ghi đè và test bị kẹt ở /admin/.
        Assert.assertTrue(dashboardPage.isMenuDashboardDisplayed(),
                "Precondition fail: không đăng nhập được bằng tài khoản admin (kiểm tra EMAIL_ADMIN / PASSWORD_ADMIN).");
        Assert.assertEquals(dashboardPage.getCurrentUrl(), DashboardPage.DASHBOARD_URL,
                "Precondition fail: URL trang Dashboard không đúng.");
    }
}
