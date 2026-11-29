package com.phongnguyen.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.keywords.WebUI;

import io.qameta.allure.Step;

/**
 * Page Object cho module Projects: trang danh sách, form Add New Project và trang chi tiết (View) Project.
 * Chỉ chứa locator, hành động và getter - KHÔNG assert.
 */
public class ProjectsPage extends BasePage {

    // Locator
    private String projectPageUrl = "/admin/projects";
    private String addNewProjectPageUrl = "/admin/projects/project";

    // ===== Trang danh sách Projects =====
    private By projectsSummaryHeader = By.xpath("//span[normalize-space() = 'Projects Summary']");
    private By newProjectButton = By.xpath("//a[normalize-space()='New Project']");

    // ===== Form Add New Project =====
    private By addNewProjectHeader = By.xpath("//h4[normalize-space()='Add new project']");
    private By projectNameInput = By.id("name");
    // Customer (select#clientid) là selectpicker dạng ajax-search: option chỉ xuất hiện sau khi gõ từ khoá,
    // thao tác qua WebUI.selectPickerWithSearch("clientid", ...)
    private By startDateInput = By.id("start_date");
    private By deadlineInput = By.id("deadline");
    private By saveButton = By.cssSelector("button[type='submit'][data-form='#project_form']");

    // ===== Form Edit Project (/admin/projects/project/{id}) - dùng chung các field với form Add =====
    private By editProjectHeader = By.xpath("//h4[normalize-space()='Edit Project']");

    // ===== Trang chi tiết Project: menu "More" ở góc phải (Pin / Edit / Copy / Delete Project...) =====
    // Nút "More" không có attribute riêng, nên xác định qua menu ul.project-actions đứng ngay sau nó
    private By moreActionsButton = By
            .xpath("//ul[contains(@class,'project-actions')]/preceding-sibling::button[contains(@class,'dropdown-toggle')]");
    private By editProjectLink = By.cssSelector("ul.project-actions a[href*='/admin/projects/project/']");
    // Link xoá có class "_delete": web bật alert xác nhận (confirm) của trình duyệt trước khi xoá
    private By deleteProjectLink = By.cssSelector("ul.project-actions a._delete[href*='/admin/projects/delete/']");

    // id của DataTable danh sách Projects (trang có 2 element cùng id="projects", WebUI đã ghi rõ thẻ table)
    private String projectsTableId = "projects";

    // ===== Trang chi tiết Project (/admin/projects/view/{id}) - khối Overview =====
    // Tên project nằm trong h3 bị ẩn (class "hide"), nên đọc textContent thay vì getText()
    private By projectNameHeading = By.cssSelector("h3.project-name");
    private By overviewCustomerValue = By.cssSelector(".project-overview-customer dd");
    private By overviewBillingTypeValue = By.cssSelector(".project-overview-billing dd");
    private By overviewStatusValue = By.cssSelector(".project-overview-status dd");
    private By overviewStartDateValue = By.cssSelector(".project-overview-start-date dd");
    private By overviewDeadlineValue = By.cssSelector(".project-overview-deadline dd");

    // ===== Action: trang danh sách =====

    @Step("Open project page")
    public ProjectsPage openProjectPage() {
        WebUI.openURL(ConfigData.BASE_URL + projectPageUrl);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(projectsSummaryHeader);
        return this;
    }

    @Step("Verify navigate to project page")
    public ProjectsPage verifyNavigateToProjectPage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForCurrentURLContains(projectPageUrl);
        return this;
    }

    @Step("Click to Add new project button")
    public ProjectsPage clickNewProjectButton() {
        WebUI.clickElement(newProjectButton);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(addNewProjectHeader);
        return this;
    }

    @Step("Verify navigate to add new project page")
    public ProjectsPage verifyNavigateToAddNewProjectPage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(projectNameInput);
        WebUI.waitForCurrentURLContains(addNewProjectPageUrl);
        return this;
    }

    // ===== Action: form Add New Project =====

    @Step("Nhập Project Name: {0}")
    public ProjectsPage fillProjectName(String projectName) {
        WebUI.setText(projectNameInput, projectName);
        return this;
    }

    @Step("Gõ '{0}' vào ô search và chọn Customer")
    public ProjectsPage selectCustomer(String customerName) {
        WebUI.selectPickerWithSearch("clientid", customerName);
        return this;
    }

    @Step("Chọn Billing Type: {0}")
    public ProjectsPage selectBillingType(String billingType) {
        WebUI.selectPickerWithoutSearch("billing_type", billingType);
        return this;
    }

    @Step("Chọn Status: {0}")
    public ProjectsPage selectStatus(String status) {
        WebUI.selectPickerWithoutSearch("status", status);
        return this;
    }

    /**
     * Nhập Start Date / Deadline theo định dạng ngày của hệ thống (demo đang dùng d-m-Y, vd "01-12-2026").
     * Gõ thẳng vào ô thay vì bấm trên lịch: setText() đã xoá giá trị mặc định (ngày hôm nay) trước khi gõ.
     * Sau khi gõ, click vào ô Project Name để đóng popup lịch, tránh popup che các field bên dưới.
     */
    @Step("Nhập Start Date: {0}, Deadline: {1}")
    public ProjectsPage fillDates(String startDate, String deadline) {
        WebUI.setText(startDateInput, startDate);
        WebUI.setText(deadlineInput, deadline);
        WebUI.clickElement(projectNameInput);
        return this;
    }

    /** Save và chờ chuyển sang trang chi tiết project vừa tạo (/admin/projects/view/{id}). */
    @Step("Click Save và chờ trang chi tiết Project")
    public ProjectsPage clickSaveButton() {
        WebUI.clickElement(saveButton);
        waitForProjectViewPage();
        return this;
    }

    /** Trên trang chi tiết Project: mở menu "More" rồi chọn "Edit Project", chờ form Edit hiển thị. */
    @Step("Mở form Edit Project từ menu More")
    public ProjectsPage clickEditProjectFromMoreMenu() {
        WebUI.clickElement(moreActionsButton);
        WebUI.clickElement(editProjectLink);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(editProjectHeader);
        WebUI.waitForElementVisible(projectNameInput);
        return this;
    }

    /**
     * Trên trang chi tiết Project: mở menu "More", chọn "Delete Project", bấm OK trên alert xác nhận của trình duyệt
     * và CHỜ request xoá xử lý xong.
     * <p>
     * Xử lý alert ngay sau click: khi alert đang mở, mọi lệnh khác lên trang đều lỗi.
     * Không chờ theo trang đích: sau khi xoá, web KHÔNG về danh sách mà quay lại URL của project vừa xoá
     * (hiện "Something went wrong. Try again"). Vì vậy chờ trang chi tiết CŨ bị thay đi là đủ biết đã xoá xong.
     */
    @Step("Xoá Project từ menu More và xác nhận OK")
    public ProjectsPage clickDeleteProjectFromMoreMenu() {
        WebElement oldOverview = WebUI.getWebElement(overviewCustomerValue);
        WebUI.clickElement(moreActionsButton);
        WebUI.clickElement(deleteProjectLink);
        WebUI.acceptAlert();
        WebUI.waitForStalenessOf(oldOverview);
        WebUI.waitForPageLoaded();
        return this;
    }

    /** Gõ từ khoá vào ô Search của bảng Projects và CHỜ bảng lọc xong (xem WebUI.searchDataTable). */
    @Step("Search project: {0}")
    public ProjectsPage searchProject(String keyword) {
        WebUI.searchDataTable(projectsTableId, keyword);
        return this;
    }

    @Step("Chờ trang chi tiết Project hiển thị")
    public ProjectsPage waitForProjectViewPage() {
        WebUI.waitForCurrentURLMatches(".*/admin/projects/view/\\d+.*");
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(overviewCustomerValue);
        return this;
    }

    // ===== Getter data for test assert =====

    /** Có project tên ĐÚNG BẰNG projectName trong bảng Projects đang hiển thị không. Gọi sau searchProject(). */
    public boolean isProjectInList(String projectName) {
        return WebUI.isLinkInDataTable(projectsTableId, projectName);
    }

    /** Bảng Projects đang hiện ô "No matching records found" (không có kết quả). */
    public boolean isProjectTableEmpty() {
        return WebUI.isDataTableEmpty(projectsTableId);
    }

    /** Tên project trên trang chi tiết. h3 bị ẩn nên đọc textContent thay vì getText(). */
    public String getProjectNameOnView() {
        WebUI.waitForElementPresent(projectNameHeading);
        Object name = WebUI.executeJS("return arguments[0].textContent;", WebUI.getWebElement(projectNameHeading));
        return name == null ? "" : name.toString().trim();
    }

    public String getCustomerOnView() {
        return WebUI.getElementText(overviewCustomerValue).trim();
    }

    public String getBillingTypeOnView() {
        return WebUI.getElementText(overviewBillingTypeValue).trim();
    }

    public String getStatusOnView() {
        return WebUI.getElementText(overviewStatusValue).trim();
    }

    public String getStartDateOnView() {
        return WebUI.getElementText(overviewStartDateValue).trim();
    }

    public String getDeadlineOnView() {
        return WebUI.getElementText(overviewDeadlineValue).trim();
    }
}
