package com.phongnguyen.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.keywords.WebUI;

import io.qameta.allure.Step;

/**
 * Page Object cho module Tasks: trang danh sách, modal "Add new task" và modal
 * chi tiết task.
 * Chỉ chứa locator, hành động và getter - KHÔNG assert.
 * <p>
 * Task KHÔNG có trang riêng: bấm "New Task" mở modal #_task_modal; Save xong
 * modal đóng và mở modal chi tiết
 * #task-modal ngay trên trang danh sách (URL không đổi).
 */
public class TasksPage extends BasePage {

    private String tasksPageUrl = "/admin/tasks";

    // ===== Trang danh sách Tasks =====
    private By tasksSummaryHeader = By.xpath("//span[normalize-space()='Tasks Summary']");
    private By newTaskButton = By.xpath("//a[normalize-space()='New Task']");
    private By taskSummaryHeader = By.xpath("//span[normalize-space()='Tasks Summary']");

    // ===== Modal "Add new task" (#_task_modal) =====
    private By addTaskModalTitle = By.xpath("//div[@id='_task_modal']//h4[normalize-space()='Add new task']");
    private By subjectInput = By.cssSelector("#_task_modal #name");
    private By hourlyRateInput = By.cssSelector("#_task_modal #hourly_rate");
    private By startDateInput = By.cssSelector("#_task_modal #startdate");
    private By dueDateInput = By.cssSelector("#_task_modal #duedate");
    private By saveTaskButton = By.cssSelector("#_task_modal button[type='submit']");

    // ===== Modal chi tiết task (#task-modal) =====
    // Tiêu đề = tên task + nhãn trạng thái (<span class="label">), nên tên task là
    // text node đầu tiên của h4
    private By taskViewTitle = By.cssSelector("#task-modal h4.modal-title");
    private By relatedLink = By.xpath("//div[@id='task-modal']//h4[starts-with(normalize-space(),'Related:')]/a");
    private By statusValue = By.cssSelector("#task-modal .task-info-status .trigger");
    private By priorityValue = By.cssSelector("#task-modal .task-info-priority .trigger");
    private By hourlyRateValue = By.cssSelector("#task-modal .task-info-hourly-rate span");
    // Start/Due Date hiển thị trong ô input sửa nhanh, giá trị nằm ở thuộc tính
    // value
    private By startDateValue = By.cssSelector("#task-modal #task-single-startdate");
    private By dueDateValue = By.cssSelector("#task-modal #task-single-duedate");
    // Tags trên modal chi tiết là ô sửa nhanh <input id="taskTags"
    // value="tag1,tag2">, đọc qua WebUI.getTagItValues
    private String taskTagsInputId = "taskTags";
    private By descriptionValue = By.cssSelector("#task-modal #task_view_description");

    // ===== Trang chi tiết Task: menu "More" ở góc phải (Pin / Edit / Copy / Delete
    // Project...) =====

    // đứng ngay sau nó
    private By moreActionsButton = By.xpath("//a[@class='trigger manual-popover mright5']");
    private By actionPopOver = By.xpath("//div[@class='popover-inner']");

    private By editTaskLink = By
            .xpath("//div[@class='popover-content']//ul//li//a[@href='#'][normalize-space()='Edit']");
    private By headerEditModel = By.id("myModalLabel");

    // Link xoá có class "_delete": web bật alert xác nhận (confirm) của trình duyệt
    // trước khi xoá
    private By deleteProjectLink = By
            .xpath("//div[@class='popover-content']//a[@class='_delete task-delete'][normalize-space()='Delete']");

    // id của DataTable danh sách Projects (trang có 2 element cùng id="projects",
    // WebUI đã ghi rõ thẻ table)
    private String tasksTableId = "tasks";

    // ===== Action: trang danh sách =====

    @Step("Mở trang danh sách Tasks")
    public TasksPage openTasksPage() {
        WebUI.openURL(ConfigData.BASE_URL + tasksPageUrl);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(tasksSummaryHeader);
        return this;
    }

    @Step("Click New Task và chờ modal Add new task hiển thị")
    public TasksPage clickNewTaskButton() {
        WebUI.clickElement(newTaskButton);
        WebUI.waitForElementVisible(addTaskModalTitle);
        WebUI.waitForElementVisible(subjectInput);
        return this;
    }

    @Step("Verify navigate to Tasks page")
    public TasksPage verifyNavigateToTasksPage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(taskSummaryHeader);
        WebUI.waitForCurrentURLContains(tasksPageUrl);
        return this;
    }

    // ===== Action: modal Add new task =====

    @Step("Verify navigate to add new task page")
    public TasksPage verifyNavigateToAddNewTaskPage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(addTaskModalTitle);
        WebUI.waitForCurrentURLContains(tasksPageUrl);
        return this;
    }

    @Step("Nhập Subject: {0}")
    public TasksPage fillSubject(String subject) {
        WebUI.setText(subjectInput, subject);
        return this;
    }

    @Step("Nhập Hourly Rate: {0}")
    public TasksPage fillHourlyRate(String hourlyRate) {
        WebUI.setText(hourlyRateInput, hourlyRate);
        return this;
    }

    /**
     * Nhập Start Date / Due Date theo định dạng ngày của hệ thống (demo: d-m-Y).
     * setText() xoá giá trị mặc định trước.
     * Nhấn TAB rời ô để đóng popup lịch xdsoft, rồi chờ chắc chắn không còn popup
     * che field bên dưới.
     */
    @Step("Nhập Start Date: {0}, Due Date: {1}")
    public TasksPage fillDates(String startDate, String dueDate) {
        WebUI.setText(startDateInput, startDate);
        WebUI.setText(dueDateInput, dueDate);
        WebUI.getWebElement(dueDateInput).sendKeys(Keys.TAB);
        WebUI.waitForDateTimePickerClosed(subjectInput);
        return this;
    }

    @Step("Chọn Priority: {0}")
    public TasksPage selectPriority(String priority) {
        WebUI.selectPickerWithoutSearch("priority", priority);
        return this;
    }

    /**
     * Related To = Project, rồi gõ tìm và chọn project.
     * Option project hiển thị dạng "#{id} - {tên project} - {customer}", nên chọn
     * option CHỨA " - {tên project} - "
     * (có cả 2 dấu gạch hai bên để không khớp nhầm project khác có tên chứa tên
     * này).
     */
    @Step("Chọn Related To = Project: {0}")
    public TasksPage selectRelatedProject(String projectName) {
        WebUI.selectPickerWithoutSearch("rel_type", "Project");
        WebUI.selectPickerWithSearchContaining("rel_id", projectName, " - " + projectName + " - ");
        return this;
    }

    @Step("Thêm Tags: {0}")
    public TasksPage addTags(List<String> tags) {
        WebUI.addTagsToTagIt("tags", tags);
        return this;
    }

    @Step("Nhập Description: {0}")
    public TasksPage fillDescription(String description) {
        WebUI.setTinyMceText("description", description);
        return this;
    }

    /** Save và chờ modal chi tiết của task vừa tạo hiển thị đúng tên task. */
    @Step("Click Save và chờ modal chi tiết task")
    public TasksPage clickSaveTaskButton(String subject) {
        WebUI.clickElement(saveTaskButton);
        WebUI.waitForElementVisible(taskViewTitle);
        WebUI.retryUntil(_driver -> subject.equals(getTaskNameOnView()));
        return this;
    }

    @Step("Click Save và chờ modal chi tiết task")
    public TasksPage clickSaveTaskButton() {
        WebUI.clickElement(saveTaskButton);
        WebUI.waitForElementVisible(taskViewTitle);
        // waitForTaskViewPage();
        return this;
    }

    @Step("Chờ trang chi tiết Tasks hiển thị")
    public TasksPage waitForTaskViewPage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(taskViewTitle);
        return this;
    }

    @Step("Click more action button ")
    public TasksPage clickMoreActionButton() {
        WebUI.clickElement(moreActionsButton);
        WebUI.waitForElementVisible(actionPopOver);
        return this;
    }

    @Step("Click edit from more action popover")
    public TasksPage clickEdiTasksPage() {
        WebUI.waitForPageLoaded();
        clickMoreActionButton();

        WebUI.clickElement(editTaskLink);
        WebUI.waitForElementVisible(headerEditModel);
        return this;
    }

    // Action delete from popover menu

    @Step("Click Delete from more action popover")
    public TasksPage clickDeleteTasksPage() {

        WebUI.waitForPageLoaded();
        clickMoreActionButton();
        WebUI.clickElement(deleteProjectLink);
        WebUI.acceptAlert();
        WebUI.waitForPageLoaded();
        return this;
    }

    // Action search
    @Step("Search task: {0}")
    public TasksPage searchTask(String keyword) {
        WebUI.searchDataTable(tasksTableId, keyword);
        return this;
    }

    // ===== Getter data for test assert (modal chi tiết task) =====

    /**
     * Tên task: text node đầu tiên của tiêu đề (bỏ phần nhãn trạng thái phía sau).
     */
    public String getTaskNameOnView() {
        Object name = WebUI.executeJS("return arguments[0].childNodes[0].textContent.trim();",
                WebUI.getWebElement(taskViewTitle));
        return name == null ? "" : name.toString();
    }

    /** Text đầy đủ của link Related, dạng "#{id} - {tên project} - {customer}". */
    public String getRelatedTextOnView() {
        return WebUI.getElementText(relatedLink).trim();
    }

    public String getRelatedLinkOnView() {
        return WebUI.getElementAttribute(relatedLink, "href");
    }

    public String getStatusOnView() {
        return WebUI.getElementText(statusValue).trim();
    }

    public String getPriorityOnView() {
        return WebUI.getElementText(priorityValue).trim();
    }

    /** Giá trị số của Hourly Rate (trang hiển thị dạng "25.00"). */
    public BigDecimal getHourlyRateOnView() {
        return new BigDecimal(WebUI.getElementText(hourlyRateValue).replaceAll("[^0-9.]", ""));
    }

    public String getStartDateOnView() {
        return WebUI.getElementValue(startDateValue).trim();
    }

    public String getDueDateOnView() {
        return WebUI.getElementValue(dueDateValue).trim();
    }

    public List<String> getTagsOnView() {
        return WebUI.getTagItValues(taskTagsInputId);
    }

    public String getDescriptionOnView() {
        return WebUI.getElementText(descriptionValue).trim();
    }

    /**
     * Có task tên ĐÚNG BẰNG taskname trong bảng tasks đang hiển thị không.
     * Gọi sau searcTask().
     */
    public boolean isTaskInList(String taskName) {
        return WebUI.isLinkInDataTable(tasksTableId, taskName);
    }

    public boolean isProjectTableEmpty() {
        return WebUI.isDataTableEmpty(tasksTableId);
    }
}
