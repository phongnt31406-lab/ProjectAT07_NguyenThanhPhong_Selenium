package com.phongnguyen.pages;

import java.math.BigDecimal;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.helpers.DataHelper;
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
    // Bảng danh sách Tasks - chỉ có ở trang danh sách, dùng để nhận biết đã vào trang.
    // (Website đã bỏ tiêu đề "Tasks Summary". Trang có 2 element cùng id="tasks" nên ghi rõ thẻ table.)
    private By tasksTable = By.cssSelector("table#tasks");
    private By newTaskButton = By.xpath("//a[normalize-space()='New Task']");

    // ===== Modal "Add New Task" (#_task_modal) =====
    private By addTaskModalTitle = By.xpath("//div[@id='_task_modal']//h4[normalize-space()='Add New Task']");
    private By subjectInput = By.cssSelector("#_task_modal #name");
    private By hourlyRateInput = By.cssSelector("#_task_modal #hourly_rate");
    private By startDateInput = By.cssSelector("#_task_modal #startdate");
    private By dueDateInput = By.cssSelector("#_task_modal #duedate");
    private By saveTaskButton = By.cssSelector("#_task_modal button[type='submit']");
    // Related To trên form (select gốc bị selectpicker ẩn). Mở modal từ trang Project thì đã chọn sẵn project đó.
    private By relatedToIdSelect = By.cssSelector("#_task_modal select[name='rel_id']");
    // Textarea Description của task (TinyMCE khởi tạo khi click). Phải giới hạn trong #_task_modal:
    // trang chi tiết Project có thêm 1 textarea id="description" khác (form Milestone) đứng trước.
    private By descriptionTextarea = By.cssSelector("#_task_modal textarea#description");
    private By descriptionEditorFrame = By.id("description_ifr");

    // ===== Modal chi tiết task (#task-modal) =====
    // Tiêu đề = tên task + nhãn trạng thái (<span class="label">), nên tên task là
    // text node đầu tiên của h4
    private By taskViewTitle = By.cssSelector("#task-modal h4.modal-title");
    // Nhãn trạng thái cạnh tên task trên tiêu đề modal (vd "Not Started", "In Progress")
    private By taskViewStatusLabel = By.cssSelector("#task-modal h4.modal-title span.label");
    // Dòng "Related: <a>#id - project - customer</a>" nằm trong khối task-single-related-wrapper
    private By relatedLink = By.cssSelector("#task-modal .task-single-related-wrapper a");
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

    // ===== Modal chi tiết task: Timer =====
    // Nút "Start Timer" gọi timer_action(this, <taskId>). Khi timer đang chạy, nút đổi thành "Stop Timer"
    // (onclick="return false;", mở popover Note) nên selector theo onclick chỉ khớp nút Start.
    private By startTimerButton = By.cssSelector("#task-modal a[onclick^='timer_action(']");
    private By stopTimerButton = By.xpath("//div[@id='task-modal']//a[normalize-space()='Stop Timer']");
    // Nút Save trong popover "Note" của Stop Timer: timer_action(this, <taskId>, <timerId>)
    private By stopTimerSaveButton = By.cssSelector("div.popover button[onclick^='timer_action(']");

    // ===== Modal chi tiết task: Mark as complete =====
    // Nút tick xanh "Mark as complete"; bấm xong web thay bằng nút "Unmark as complete" (id khác)
    private By markCompleteButton = By.id("task-single-mark-complete-btn");
    private By unmarkCompleteButton = By.id("task-single-unmark-complete-btn");

    // ===== Modal chi tiết Task: nút "..." mở popover Actions (Edit / Copy / Delete) =====
    // Nút không có id; class có thể thêm bớt (vd text-muted) nên chỉ bám 2 class trigger + manual-popover
    private By moreActionsButton = By.cssSelector("#task-modal a.trigger.manual-popover");
    // Popover Bootstrap được gắn vào DOM khi mở (id tự sinh dạng popover123456 nên không dùng id)
    private By actionPopOver = By.cssSelector("div.popover");
    private By editTaskLink = By.cssSelector("div.popover a[onclick^='edit_task(']");
    // Modal Edit dùng lại #_task_modal, tiêu đề h4#myModalLabel = "Edit Task <tên task>"
    private By headerEditModel = By.cssSelector("#_task_modal #myModalLabel");

    // Link xoá có class "_delete": web bật alert xác nhận (confirm) của trình duyệt trước khi xoá
    private By deleteTaskLink = By.cssSelector("div.popover a.task-delete[href*='/admin/tasks/delete_task/']");

    // id của DataTable danh sách Tasks (trang có 2 element cùng id="tasks", WebUI đã ghi rõ thẻ table)
    private String tasksTableId = "tasks";

    // ===== Action: trang danh sách =====

    @Step("Mở trang danh sách Tasks")
    public TasksPage openTasksPage() {
        WebUI.openURL(ConfigData.BASE_URL + tasksPageUrl);
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(tasksTable);
        return this;
    }

    @Step("Click New Task và chờ modal Add New Task hiển thị")
    public TasksPage clickNewTaskButton() {
        WebUI.clickElement(newTaskButton);
        return waitForAddTaskModal();
    }

    @Step("Chờ modal Add New Task hiển thị")
    public TasksPage waitForAddTaskModal() {
        WebUI.waitForElementVisible(addTaskModalTitle);
        WebUI.waitForElementVisible(subjectInput);
        return this;
    }

    @Step("Verify navigate to Tasks page")
    public TasksPage verifyNavigateToTasksPage() {
        WebUI.waitForPageLoaded();
        WebUI.waitForElementVisible(tasksTable);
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

    /**
     * Click textarea Description TRONG modal task để khởi tạo TinyMCE (nếu chưa có), rồi nhập nội dung.
     * Không để WebUI tự click theo id="description": trang chi tiết Project có textarea khác trùng id.
     */
    @Step("Nhập Description: {0}")
    public TasksPage fillDescription(String description) {
        if (WebUI.getWebElements(descriptionEditorFrame).isEmpty()) {
            WebUI.clickElement(descriptionTextarea);
        }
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
        WebUI.clickElement(deleteTaskLink);
        WebUI.acceptAlert();
        WebUI.waitForPageLoaded();
        return this;
    }

    /** Bấm Start Timer trên modal chi tiết task và chờ nút chuyển thành Stop Timer (timer đã chạy). */
    @Step("Click Start Timer trên modal chi tiết task")
    public TasksPage clickStartTimer() {
        WebUI.clickElement(startTimerButton);
        WebUI.waitForElementVisible(stopTimerButton);
        return this;
    }

    /**
     * Dừng timer nếu đang chạy: Stop Timer mở popover Note, bấm Save để lưu timesheet,
     * rồi chờ nút trở lại Start Timer. Dùng để dọn dẹp, không để timer chạy mãi trên tài khoản dùng chung.
     */
    @Step("Dừng timer của task (nếu đang chạy)")
    public TasksPage stopTimerIfRunning() {
        if (isStopTimerDisplayed()) {
            WebUI.clickElement(stopTimerButton);
            WebUI.clickElement(stopTimerSaveButton);
            WebUI.waitForElementVisible(startTimerButton);
        }
        return this;
    }

    /** Bấm Mark as complete và chờ nút đổi thành Unmark as complete (đã lưu trạng thái Complete). */
    @Step("Click Mark as complete trên modal chi tiết task")
    public TasksPage clickMarkAsComplete() {
        WebUI.clickElement(markCompleteButton);
        WebUI.waitForElementVisible(unmarkCompleteButton);
        return this;
    }

    public boolean isStopTimerDisplayed() {
        List<WebElement> buttons = WebUI.getWebElements(stopTimerButton);
        return !buttons.isEmpty() && buttons.get(0).isDisplayed();
    }

    /**
     * Từ modal chi tiết task, mở trang chi tiết Project mà task đang gắn (link Related).
     * Mở theo href thay vì click: không phụ thuộc link mở tab mới hay không.
     */
    @Step("Mở trang chi tiết Project từ link Related của Task")
    public ProjectsPage openRelatedProject() {
        WebUI.openURL(getRelatedLinkOnView());
        return new ProjectsPage().waitForProjectViewPage();
    }

    // Action search
    @Step("Search task: {0}")
    public TasksPage searchTask(String keyword) {
        WebUI.searchDataTable(tasksTableId, keyword);
        return this;
    }

    // ===== Getter trạng thái form Add New Task =====

    /**
     * Ô Hourly Rate có đang hiển thị không. Mở modal từ trang Project thì ô bị ẩn (div.task-hours.hide):
     * giá trị tính theo Billing Type của project, người dùng không nhập được.
     */
    public boolean isHourlyRateDisplayed() {
        return WebUI.getWebElement(hourlyRateInput).isDisplayed();
    }

    /** Text option Related To đang chọn trên form, dạng "#{id} - {tên project} - {customer}". */
    public String getSelectedRelatedOnForm() {
        return WebUI.getSelectedOptionsText(relatedToIdSelect);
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

    /** Nhãn trạng thái trên tiêu đề modal chi tiết task. */
    public String getStatusLabelOnView() {
        return WebUI.getElementText(taskViewStatusLabel).trim();
    }

    public String getPriorityOnView() {
        return WebUI.getElementText(priorityValue).trim();
    }

    /** Giá trị số của Hourly Rate (trang hiển thị dạng "25.00"). */
    public BigDecimal getHourlyRateOnView() {
        return DataHelper.parseAmount(WebUI.getElementText(hourlyRateValue));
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
