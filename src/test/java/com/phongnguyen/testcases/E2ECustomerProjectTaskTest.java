package com.phongnguyen.testcases;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.phongnguyen.common.BaseTest;
import com.phongnguyen.dataproviders.DataProviderFactory;
import com.phongnguyen.frameworks.reports.ExtentTestManager;
import com.phongnguyen.frameworks.utils.LogUtils;
import com.phongnguyen.models.customers.CustomerData;
import com.phongnguyen.models.e2e.E2EScenario;
import com.phongnguyen.models.projects.ProjectData;
import com.phongnguyen.models.tasks.TaskData;
import com.phongnguyen.pages.CustomersPage;
import com.phongnguyen.pages.LoginPage;
import com.phongnguyen.pages.ProjectsPage;
import com.phongnguyen.pages.TasksPage;

import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Story;

/**
 * E2E xuyên module: Login Admin > Add Customer > Add Project cho Customer đó > Add Task cho Project đó.
 * Project được tạo từ tab Projects trên trang Profile của Customer, Task được tạo bằng nút New Task trên trang
 * chi tiết Project: đi theo đúng đường người dùng làm, Customer / Related To đã được chọn sẵn.
 * <p>
 * Kế thừa BaseTest (KHÔNG phải BaseAuthenticatedTest) vì đăng nhập là bước đầu của luồng nghiệp vụ.
 * Data lấy từ file EXCEL_PATH_E2E_DATA (sheet Scenario / Customer / Project / Task nối qua TC_ID), mỗi scenario
 * RUN = Y là 1 lần chạy, các scenario chạy song song. Tên Customer / Project / Task được sinh duy nhất cho từng
 * lần chạy nên luồng này độc lập, không phụ thuộc dữ liệu có sẵn hay test khác.
 * <p>
 * AAA: Arrange (dữ liệu + trang Login) -> Act (cả luồng nghiệp vụ) -> Assert (đi NGƯỢC chuỗi liên kết
 * Task -> Project -> Customer, kiểm tra từng bản ghi đã lưu đúng và gắn đúng với nhau).
 */
@Epic("CRM")
@Feature("E2E - Customer > Project > Task")
@Owner("AT07 Nguyen Thanh Phong")
public class E2ECustomerProjectTaskTest extends BaseTest {

    private static final String BILLING_PROJECT_HOURS = "Project Hours";
    // Giá trị mặc định của ô Hourly Rate trên form task (value="0")
    private static final String DEFAULT_TASK_HOURLY_RATE = "0";

    @Test(description = "E2E: Admin tạo Customer, tạo Project cho Customer đó và tạo Task cho Project đó",
            dataProvider = "data_e2e", dataProviderClass = DataProviderFactory.class, groups = { "e2e", "regression" })
    @Story("Tạo dữ liệu liên kết xuyên module Customers - Projects - Tasks")
    @Description("Đăng nhập bằng tài khoản Admin, thêm mới Customer; từ tab Projects của Customer đó bấm New Project "
            + "để tạo Project; trên trang Project vừa tạo bấm New Task để tạo Task. Kỳ vọng: form New Project / New "
            + "Task chọn sẵn đúng Customer / Project; Task hiển thị đúng dữ liệu và liên kết tới đúng Project; Project "
            + "thuộc đúng Customer; Customer lưu đúng thông tin đã nhập.")
    public void testCreateCustomerProjectTaskFlow(E2EScenario scenario, CustomerData customer, ProjectData project,
            TaskData task) {
        LoginPage loginPage = new LoginPage();
        CustomersPage customersPage = new CustomersPage();
        ProjectsPage projectsPage = new ProjectsPage();
        TasksPage tasksPage = new TasksPage();

        // Giá trị đọc được giữa chừng ở bước Act, dùng cho phần Assert
        AtomicReference<String> customerPrefilledOnProjectForm = new AtomicReference<>();
        AtomicReference<String> relatedPrefilledOnTaskForm = new AtomicReference<>();
        AtomicBoolean hourlyRateEditable = new AtomicBoolean();

        // ===== Arrange =====
        Allure.step("Arrange: Chuẩn bị dữ liệu " + scenario + " và mở trang Login", () -> {
            labelReport(scenario);
            LogUtils.info("E2E " + scenario + " | " + customer + " | " + project + " | " + task);
            loginPage.openLoginPage();
        });

        // ===== Act =====
        Allure.step("Act: Đăng nhập bằng tài khoản Admin", () -> {
            loginPage.loginAsAdmin().waitForDashboardPage();
        });

        Allure.step("Act: Thêm mới Customer '" + customer.company() + "'", () -> {
            customersPage.openCustomerPage()
                    .clickNewCustomerButton()
                    .fillCustomerDetails(customer.company(), customer.vat(), customer.phone(), customer.website())
                    .selectDefaultCurrency(customer.currency())
                    .selectDefaultLanguage(customer.language())
                    .fillCustomerAddress(customer.address().street(), customer.address().city(),
                            customer.address().state(), customer.address().zip())
                    .selectCountry(customer.address().country())
                    .clickSaveButton()
                    .waitForCustomerProfilePage();
        });

        Allure.step("Act: Từ tab Projects của Customer vừa tạo, thêm mới Project '" + project.name() + "'", () -> {
            // New Project trong tab Projects của Profile mở form đã chọn sẵn Customer, không cần chọn lại
            customersPage.openProjectsTab().clickNewProjectForCustomer();
            customerPrefilledOnProjectForm.set(projectsPage.getSelectedCustomerOnForm());
            projectsPage.fillProjectName(project.name())
                    // Chọn Billing Type trước: ô Rate hiển thị theo Billing Type
                    .selectBillingType(project.billingType())
                    .fillRate(project.rate())
                    .fillEstimatedHours(project.estimatedHours())
                    .selectStatus(project.status())
                    .fillDates(project.startDate(), project.deadline())
                    .addTags(project.tags())
                    .fillDescription(project.description())
                    .clickSaveButton();
        });

        Allure.step("Act: Trên trang Project vừa tạo, thêm mới Task '" + task.subject() + "'", () -> {
            // New Task trên trang Project mở modal đã chọn sẵn Related To = project này, không cần chọn lại
            projectsPage.clickNewTaskOnProject();
            relatedPrefilledOnTaskForm.set(tasksPage.getSelectedRelatedOnForm());
            tasksPage.fillSubject(task.subject());
            // Ô Hourly Rate bị ẩn khi Related To là project (rate tính theo Billing Type) -> chỉ nhập khi hiển thị
            hourlyRateEditable.set(tasksPage.isHourlyRateDisplayed());
            if (hourlyRateEditable.get()) {
                tasksPage.fillHourlyRate(task.hourlyRate());
            }
            tasksPage.fillDates(task.startDate(), task.dueDate())
                    .selectPriority(task.priority())
                    .addTags(task.tags())
                    .fillDescription(task.description())
                    .clickSaveTaskButton(task.subject());
        });

        // ===== Assert =====
        Allure.step("Assert: Form New Project / New Task mở từ trang cha đã chọn sẵn đúng Customer / Project", () -> {
            SoftAssert softAssert = new SoftAssert();
            softAssert.assertEquals(customerPrefilledOnProjectForm.get(), customer.company(),
                    "Form New Project mở từ tab Projects phải chọn sẵn customer vừa tạo.");
            softAssert.assertTrue(relatedPrefilledOnTaskForm.get().contains(" - " + project.name() + " "),
                    "Form New Task mở từ trang Project phải chọn sẵn Related To = project vừa tạo, thực tế: "
                            + relatedPrefilledOnTaskForm.get());
            softAssert.assertAll();
        });

        // Business rule của CRM: Task Related To project có Billing Type "Project Hours" thì Hourly Rate của task
        // lấy theo Rate Per Hour của project; các Billing Type khác giữ giá trị ô Hourly Rate (mặc định 0 khi ô bị ẩn).
        String expectedTaskHourlyRate = BILLING_PROJECT_HOURS.equals(project.billingType()) ? project.rate()
                : hourlyRateEditable.get() ? task.hourlyRate() : DEFAULT_TASK_HOURLY_RATE;
        Allure.step("Assert: Task được lưu đúng dữ liệu và Related To đúng Project của Customer vừa tạo", () -> {
            SoftAssert softAssert = new SoftAssert();
            softAssert.assertEquals(tasksPage.getTaskNameOnView(), task.subject(), "Task Subject không đúng.");
            // Related hiển thị dạng "#{id} - {tên project} - {tên customer}"
            String related = tasksPage.getRelatedTextOnView();
            softAssert.assertTrue(related.contains(" - " + project.name() + " - "),
                    "Task phải Related To project '" + project.name() + "', thực tế: " + related);
            softAssert.assertTrue(related.endsWith(" - " + customer.company()),
                    "Project của Task phải thuộc customer '" + customer.company() + "', thực tế: " + related);
            softAssert.assertEquals(tasksPage.getHourlyRateOnView().compareTo(new BigDecimal(expectedTaskHourlyRate)),
                    0, "Hourly Rate phải bằng " + expectedTaskHourlyRate + " (Billing Type project: "
                            + project.billingType() + "), thực tế: " + tasksPage.getHourlyRateOnView());
            softAssert.assertEquals(tasksPage.getStartDateOnView(), task.startDate(), "Task Start Date không đúng.");
            softAssert.assertEquals(tasksPage.getDueDateOnView(), task.dueDate(), "Task Due Date không đúng.");
            softAssert.assertEquals(tasksPage.getPriorityOnView(), task.priority(), "Task Priority không đúng.");
            softAssert.assertEquals(tasksPage.getTagsOnView(), task.tags(), "Task Tags không đúng.");
            softAssert.assertEquals(tasksPage.getDescriptionOnView(), task.description(),
                    "Task Description không đúng.");
            softAssert.assertAll();
        });

        Allure.step("Assert: Project (mở từ link Related của Task) được lưu đúng và thuộc Customer vừa tạo", () -> {
            tasksPage.openRelatedProject();
            SoftAssert softAssert = new SoftAssert();
            softAssert.assertEquals(projectsPage.getProjectNameOnView(), project.name(), "Project Name không đúng.");
            softAssert.assertEquals(projectsPage.getCustomerOnView(), customer.company(),
                    "Project phải thuộc customer vừa tạo.");
            softAssert.assertEquals(projectsPage.getBillingTypeOnView(), project.billingType(),
                    "Billing Type không đúng.");
            // So theo giá trị số: trang hiển thị kèm ký hiệu tiền, vd "$1,500.00"
            softAssert.assertEquals(projectsPage.getRateValueOnView().compareTo(new BigDecimal(project.rate())), 0,
                    "Rate phải bằng " + project.rate() + ", thực tế: " + projectsPage.getRateValueOnView());
            softAssert.assertEquals(projectsPage.getStatusOnView(), project.status(), "Project Status không đúng.");
            softAssert.assertEquals(projectsPage.getStartDateOnView(), project.startDate(),
                    "Project Start Date không đúng.");
            softAssert.assertEquals(projectsPage.getDeadlineOnView(), project.deadline(), "Deadline không đúng.");
            // Trang hiển thị Estimated Hours dạng giờ:phút, data Excel là số giờ nguyên
            softAssert.assertEquals(projectsPage.getEstimatedHoursOnView(), project.estimatedHours() + ":00",
                    "Estimated Hours không đúng.");
            softAssert.assertEquals(projectsPage.getTagsOnView(), project.tags(), "Project Tags không đúng.");
            softAssert.assertEquals(projectsPage.getDescriptionOnView(), project.description(),
                    "Project Description không đúng.");
            softAssert.assertAll();
        });

        Allure.step("Assert: Customer (mở từ Project) được lưu đúng thông tin đã nhập", () -> {
            projectsPage.openCustomerOfProject().clickCustomerDetailsTab();
            SoftAssert softAssert = new SoftAssert();
            softAssert.assertEquals(customersPage.getCompany(), customer.company(), "Company không đúng.");
            softAssert.assertEquals(customersPage.getVatNumber(), customer.vat(), "VAT Number không đúng.");
            softAssert.assertEquals(customersPage.getPhone(), customer.phone(), "Phone không đúng.");
            softAssert.assertEquals(customersPage.getWebsite(), customer.website(), "Website không đúng.");
            softAssert.assertEquals(customersPage.getSelectedCurrency(), customer.currency(), "Currency không đúng.");
            softAssert.assertEquals(customersPage.getSelectedLanguage(), customer.language(), "Language không đúng.");
            softAssert.assertEquals(customersPage.getAddress(), customer.address().street(), "Address không đúng.");
            softAssert.assertEquals(customersPage.getCity(), customer.address().city(), "City không đúng.");
            softAssert.assertEquals(customersPage.getState(), customer.address().state(), "State không đúng.");
            softAssert.assertEquals(customersPage.getZipCode(), customer.address().zip(), "Zip Code không đúng.");
            softAssert.assertEquals(customersPage.getSelectedCountry(), customer.address().country(),
                    "Country không đúng.");
            softAssert.assertAll();
        });
    }

    /** Gắn TC ID, severity (từ Excel) và tên scenario vào Allure / Extent để truy vết ngược về test case. */
    private void labelReport(E2EScenario scenario) {
        Allure.label("testId", scenario.tcId());
        Allure.label("severity", scenario.severity().toLowerCase());
        Allure.label("tag", "e2e");
        Allure.getLifecycle().updateTestCase(testResult -> testResult
                .setName("E2E: Tạo Customer > Project > Task liên kết với nhau | " + scenario));
        ExtentTestManager.logMessage("Scenario: " + scenario + " | Severity: " + scenario.severity());
    }
}
