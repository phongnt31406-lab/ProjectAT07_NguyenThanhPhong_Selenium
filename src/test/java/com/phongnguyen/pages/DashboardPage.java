package com.phongnguyen.pages;

import org.openqa.selenium.By;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.keywords.WebUI;

import io.qameta.allure.Step;

/**
 * Page Object cho trang Dashboard.
 * Chỉ chứa locator, hành động và getter - KHÔNG assert.
 */
public class DashboardPage extends BasePage {

    // Dữ liệu mong đợi của trang, test dùng để so sánh
    public static final String DASHBOARD_URL = ConfigData.BASE_URL + "/admin/";

    // Khai báo các element dạng đối tượng By (phương thức tìm kiếm)
    private By dashboardMenuItem = By.xpath("//li[contains(@class,'menu-item-dashboard')]");

    /**
     * Chờ đăng nhập xong và vào hẳn Dashboard. Phải chờ trước khi mở URL khác: nếu request login chưa xong,
     * redirect của nó sẽ ghi đè trang vừa mở.
     */
    @Step("Chờ trang Dashboard hiển thị")
    public DashboardPage waitForDashboardPage() {
        WebUI.waitForElementVisible(dashboardMenuItem);
        WebUI.waitForCurrentURLMatches(".*/admin/?$");
        return this;
    }

    // ===== Lấy dữ liệu (getter) cho test assert =====

    /**
     * Chờ tối đa theo timeout mặc định, trả về true nếu menu Dashboard hiển thị.
     */
    public boolean isMenuDashboardDisplayed() {
        return WebUI.isElementVisible(dashboardMenuItem);
    }

    public String getCurrentUrl() {
        return WebUI.getCurrentURL();
    }

}
