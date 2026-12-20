package com.phongnguyen.pages;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.helpers.DataHelper;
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
    // Bảng danh sách Projects - chỉ có ở trang danh sách, dùng để nhận biết đã vào trang.
    // (Website đã bỏ tiêu đề "Projects Summary", thay bằng dãy nút lọc theo trạng thái.)
    private By projectsTable = By.cssSelector("table#projects");
    private By newProjectButton = By.xpath("//a[normalize-space()='New Project']");

    // ===== Form Add New Project =====
    private By addNewProjectHeader = By.xpath("//h4[normalize-space()='Add New Project']");
    private By projectNameInput = By.id("name");
    // Customer (select#clientid) là selectpicker dạng ajax-search: option chỉ xuất hiện sau khi gõ từ khoá,
    // thao tác qua WebUI.selectPickerWithSearch("clientid", ...)
    // Ô Rate hiển thị theo Billing Type: Fixed Rate -> Total Rate, Project Hours -> Rate Per Hour, Task Hours -> không có.
    // Trang có 2 element cùng id="project_cost" (div bọc ngoài + input) nên ghi rõ thẻ input.
    private By totalRateInput = By.cssSelector("input#project_cost");
    private By ratePerHourInput = By.cssSelector("input#project_rate_per_hour");
    private By estimatedHoursInput = By.id("estimated_hours");
    // Members (selectpicker multiple). Trên trang chi tiết cũng có select cùng id (modal thêm thành viên)
    // đang chọn sẵn danh sách thành viên hiện tại -> dùng chung để đọc Members.
    private By membersSelect = By.id("project_members[]");
    private By startDateInput = By.id("start_date");
    private By deadlineInput = By.id("deadline");
    private By saveButton = By.cssSelector("button[type='submit'][data-form='#project_form']");

    // ===== Form Edit Project (/admin/projects/project/{id}) - dùng chung các field với form Add =====
    private By editProjectHeader = By.xpath("//h4[normalize-space()='Edit Project']");

    // Customer đang chọn trên form (select gốc bị selectpicker ẩn đi)
    private By customerSelect = By.id("clientid");

    // ===== Trang chi tiết Project: nút New Task ở góc phải =====
    // Gọi new_task_from_relation(..., 'project', {id}): mở modal Add New Task với Related To = project này
    private By newTaskButton = By.cssSelector("a[onclick*='new_task_from_relation']");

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
    private By overviewCustomerLink = By.cssSelector(".project-overview-customer dd a");
    private By overviewBillingTypeValue = By.cssSelector(".project-overview-billing dd");
    private By overviewStatusValue = By.cssSelector(".project-overview-status dd");
    private By overviewStartDateValue = By.cssSelector(".project-overview-start-date dd");
    private By overviewDeadlineValue = By.cssSelector(".project-overview-deadline dd");
    // Total Rate / Rate Per Hour (tuỳ Billing Type), hiển thị kèm ký hiệu tiền, vd "$50.00"
    private By overviewRateValue = By.cssSelector(".project-overview-amount dd");
    private By overviewEstimatedHoursValue = By.cssSelector(".project-overview-estimated-hours dd");
    private By overviewDescriptionValue = By.cssSelector(".project-overview-description dd");
    // Tags hiển thị dạng nhãn: <div class="tags-labels"><span class="label label-tag"><span class="tag">AT07</span>...
    // Project không có tags thì khối này không được render (danh sách rỗng).
    private By overviewTagItems = By.cssSelector(".project-overview-tags .tags-labels span.tag");

    // ===== Action: trang danh sách =====

    @Step("Open project page")
    public ProjectsPage openProjectPage() {
        WebUI.openURL(ConfigData.BASE_URL + projectPageUrl);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(projectsTable);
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

    @Step("Chờ form Add New Project hiển thị")
    public ProjectsPage waitForAddNewProjectPage() {
        WebUI.waitForCurrentURLContains(addNewProjectPageUrl);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(addNewProjectHeader);
        WebUI.waitForElementVisible(projectNameInput);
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
     * Nhập Rate vào đúng ô đang hiển thị theo Billing Type: Total Rate (Fixed Rate) hoặc Rate Per Hour (Project Hours).
     * Phải chọn Billing Type TRƯỚC khi gọi hàm này. Task Hours không có ô Rate.
     */
    @Step("Nhập Rate: {0}")
    public ProjectsPage fillRate(String rate) {
        By visibleRateInput = WebUI.getWebElement(totalRateInput).isDisplayed() ? totalRateInput : ratePerHourInput;
        WebUI.setText(visibleRateInput, rate);
        return this;
    }

    @Step("Nhập Estimated Hours: {0}")
    public ProjectsPage fillEstimatedHours(String estimatedHours) {
        WebUI.setText(estimatedHoursInput, estimatedHours);
        return this;
    }

    /** Thêm 1 thành viên (giữ nguyên thành viên mặc định là user đang đăng nhập). */
    @Step("Thêm Member: {0}")
    public ProjectsPage addMember(String memberName) {
        WebUI.selectPickerMultiWithSearch("project_members[]", memberName);
        return this;
    }

    @Step("Thêm Tags: {0}")
    public ProjectsPage addTags(List<String> tags) {
        WebUI.addTagsToTagIt("tags", tags);
        return this;
    }

    @Step("Nhập Description: {0}")
    public ProjectsPage fillDescription(String description) {
        WebUI.setTinyMceText("description", description);
        return this;
    }

    /**
     * Nhập Start Date / Deadline theo định dạng ngày của hệ thống (demo đang dùng d-m-Y, vd "01-12-2026").
     * Gõ thẳng vào ô thay vì bấm trên lịch: setText() đã xoá giá trị mặc định (ngày hôm nay) trước khi gõ.
     * Sau khi gõ: nhấn TAB để rời ô (popup lịch xdsoft đóng khi mất focus; phím ESC không đóng được),
     * rồi chờ chắc chắn không còn popup nào che các field bên dưới (Status, Members...).
     */
    @Step("Nhập Start Date: {0}, Deadline: {1}")
    public ProjectsPage fillDates(String startDate, String deadline) {
        WebUI.setText(startDateInput, startDate);
        WebUI.setText(deadlineInput, deadline);
        WebUI.getWebElement(deadlineInput).sendKeys(Keys.TAB);
        WebUI.waitForDateTimePickerClosed(projectNameInput);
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

    /** Trên trang chi tiết Project: bấm New Task, mở modal Add New Task đã chọn sẵn Related To = project này. */
    @Step("Bấm New Task trên trang chi tiết Project")
    public TasksPage clickNewTaskOnProject() {
        WebUI.clickElement(newTaskButton);
        return new TasksPage().waitForAddTaskModal();
    }

    /** Từ trang chi tiết Project, mở trang Profile của Customer sở hữu project (link ở khối Overview). */
    @Step("Mở trang Profile của Customer từ khối Overview của Project")
    public CustomersPage openCustomerOfProject() {
        WebUI.openURL(WebUI.getElementAttribute(overviewCustomerLink, "href"));
        return new CustomersPage().waitForCustomerProfilePage();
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

    /** Số project đang hiển thị trong bảng (trang hiện tại), 0 khi không có kết quả. Gọi sau searchProject(). */
    public int getProjectResultCount() {
        return WebUI.getDataTableRowCount(projectsTableId);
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

    /** Customer đang được chọn trên form Add/Edit Project. */
    public String getSelectedCustomerOnForm() {
        return WebUI.getSelectedOptionsText(customerSelect);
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

    /**
     * Giá trị SỐ của Total Rate / Rate Per Hour trên trang chi tiết.
     * Trang hiển thị theo định dạng tiền tệ của customer (vd USD "$1,250.00", EUR "€45,00"),
     * nên parse bằng DataHelper.parseAmount để test so sánh theo giá trị, không phụ thuộc loại tiền.
     */
    public BigDecimal getRateValueOnView() {
        return DataHelper.parseAmount(WebUI.getElementText(overviewRateValue));
    }

    /** Estimated Hours trên trang chi tiết, hiển thị dạng giờ:phút, vd "40:00". */
    public String getEstimatedHoursOnView() {
        return WebUI.getElementText(overviewEstimatedHoursValue).trim();
    }

    public String getDescriptionOnView() {
        return WebUI.getElementText(overviewDescriptionValue).trim();
    }

    /** Danh sách tags trong khối Overview của trang chi tiết, theo thứ tự hiển thị. */
    public List<String> getTagsOnView() {
        return WebUI.getWebElements(overviewTagItems).stream().map(tag -> tag.getText().trim()).toList();
    }

    /** Danh sách thành viên của project (đọc từ select Members ẩn trên trang chi tiết). */
    public List<String> getMembersOnView() {
        return Arrays.asList(WebUI.getSelectedOptionsText(membersSelect).split(", "));
    }
}
