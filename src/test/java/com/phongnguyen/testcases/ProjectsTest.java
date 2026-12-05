package com.phongnguyen.testcases;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.phongnguyen.common.BaseAuthenticatedTest;
import com.phongnguyen.dataproviders.DataProviderFactory;
import com.phongnguyen.frameworks.helpers.DataHelper;
import com.phongnguyen.pages.ProjectsPage;

/**
 * Kế thừa BaseAuthenticatedTest: mỗi test đã được đăng nhập admin và đứng ở Dashboard trước khi chạy.
 * <p>
 * Data test lấy từ sheet "Projects" trong crm_data.xlsx, mỗi test case một dòng theo cột TEST_CASE_NAME
 * (xem DataProviderFactory.dataProjects). Tên project được TẠO trên hệ thống nên Excel chỉ chứa phần tên cố định,
 * test ghép thêm UUID + timestamp bằng DataHelper.uniqueName().
 * Customer dùng customer data test có sẵn trên hệ thống (cột CUSTOMER).
 */
public class ProjectsTest extends BaseAuthenticatedTest {
    private ProjectsPage projectsPage;

    @BeforeMethod
    public void beforeMethod() {
        projectsPage = new ProjectsPage();
    }

    /** Precondition dùng chung: mở form Add New Project (đã đăng nhập sẵn). */
    private void openAddNewProjectPage() {
        projectsPage.openProjectPage()
                .clickNewProjectButton()
                .verifyNavigateToAddNewProjectPage();
    }

    @Test(description = "Thêm mới Project với đầy đủ thông tin (Customer, Billing Type, Rate, Status, ngày, Estimated Hours,"
            + " Members, Tags, Description) và kiểm tra trên trang chi tiết Project",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifyAddNewProject(Hashtable<String, String> data) {
        // ===== Arrange =====
        String projectName = DataHelper.uniqueName(data.get("PROJECT_NAME"));
        String customer = data.get("CUSTOMER");
        String billingType = data.get("BILLING_TYPE");
        String rate = data.get("RATE");
        String status = data.get("STATUS");
        String startDate = data.get("START_DATE");
        String deadline = data.get("DEADLINE");
        String estimatedHours = data.get("ESTIMATED_HOURS");
        String member = data.get("MEMBER");
        // Excel lưu nhiều tag trong 1 ô, phân cách bằng dấu phẩy
        List<String> tags = Arrays.asList(data.get("TAGS").split(","));
        String description = data.get("DESCRIPTION");
        openAddNewProjectPage();

        // ===== Act =====
        projectsPage.fillProjectName(projectName)
                .selectCustomer(customer)
                // Chọn Billing Type trước: ô Rate hiển thị theo Billing Type
                .selectBillingType(billingType)
                .fillRate(rate)
                .fillEstimatedHours(estimatedHours)
                .selectStatus(status)
                .fillDates(startDate, deadline)
                .addMember(member)
                .addTags(tags)
                .fillDescription(description)
                .clickSaveButton();

        // ===== Assert =====
        // Save thành công thì chuyển sang trang chi tiết Project; khối Overview hiển thị dữ liệu đã lưu
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(projectsPage.getProjectNameOnView(), projectName, "Project Name không đúng.");
        softAssert.assertEquals(projectsPage.getCustomerOnView(), customer, "Customer không đúng.");
        softAssert.assertEquals(projectsPage.getBillingTypeOnView(), billingType, "Billing Type không đúng.");
        // So theo giá trị số: trang hiển thị kèm ký hiệu tiền, vd "$50.00"
        softAssert.assertEquals(projectsPage.getRateValueOnView().compareTo(new BigDecimal(rate)), 0,
                "Rate phải bằng " + rate + " nhưng trang hiển thị " + projectsPage.getRateValueOnView() + ".");
        softAssert.assertEquals(projectsPage.getStatusOnView(), status, "Status không đúng.");
        softAssert.assertEquals(projectsPage.getStartDateOnView(), startDate, "Start Date không đúng.");
        softAssert.assertEquals(projectsPage.getDeadlineOnView(), deadline, "Deadline không đúng.");
        // Trang hiển thị Estimated Hours dạng giờ:phút, data Excel là số giờ nguyên
        softAssert.assertEquals(projectsPage.getEstimatedHoursOnView(), estimatedHours + ":00",
                "Estimated Hours không đúng.");
        softAssert.assertTrue(projectsPage.getMembersOnView().contains(member),
                "Members phải có '" + member + "', thực tế: " + projectsPage.getMembersOnView());
        softAssert.assertEquals(projectsPage.getTagsOnView(), tags, "Tags không đúng.");
        softAssert.assertEquals(projectsPage.getDescriptionOnView(), description, "Description không đúng.");
        softAssert.assertAll();
    }

    @Test(description = "Sửa Project (đổi tên, Billing Type, Status, Start Date, Deadline) và kiểm tra trên trang chi tiết",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifyEditProject(Hashtable<String, String> data) {
        // ===== Arrange =====
        // Tên cũ và tên mới đều sinh từ cùng prefix trong Excel nhưng là 2 giá trị duy nhất khác nhau
        String originalProjectName = DataHelper.uniqueName(data.get("PROJECT_NAME"));
        String editedProjectName = DataHelper.uniqueName(data.get("PROJECT_NAME"));
        String customer = data.get("CUSTOMER");
        String billingType = data.get("BILLING_TYPE");
        String status = data.get("STATUS");
        String startDate = data.get("START_DATE");
        String deadline = data.get("DEADLINE");

        // Precondition: tạo project MỚI chỉ với field bắt buộc (Billing Type, Status, Start Date để mặc định),
        // để sửa mà không đụng tới dữ liệu có sẵn trên hệ thống
        openAddNewProjectPage();
        projectsPage.fillProjectName(originalProjectName)
                .selectCustomer(customer)
                .clickSaveButton();

        // ===== Act =====
        projectsPage.clickEditProjectFromMoreMenu()
                .fillProjectName(editedProjectName)
                .selectBillingType(billingType)
                .selectStatus(status)
                .fillDates(startDate, deadline)
                .clickSaveButton();

        // ===== Assert =====
        // Save xong quay về trang chi tiết Project; khối Overview hiển thị dữ liệu đã lưu
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(projectsPage.getProjectNameOnView(), editedProjectName,
                "Project Name phải được đổi sang tên mới.");
        softAssert.assertNotEquals(projectsPage.getProjectNameOnView(), originalProjectName,
                "Project Name vẫn còn tên cũ, chưa được cập nhật.");
        softAssert.assertEquals(projectsPage.getCustomerOnView(), customer, "Customer không được thay đổi khi Edit.");
        softAssert.assertEquals(projectsPage.getBillingTypeOnView(), billingType, "Billing Type không đúng.");
        softAssert.assertEquals(projectsPage.getStatusOnView(), status, "Status không đúng.");
        softAssert.assertEquals(projectsPage.getStartDateOnView(), startDate, "Start Date không đúng.");
        softAssert.assertEquals(projectsPage.getDeadlineOnView(), deadline, "Deadline không đúng.");
        softAssert.assertAll();
    }

    @Test(description = "Xoá Project từ menu More, xác nhận OK và search lại để chắc chắn project đã bị xoá",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifyDeleteProject(Hashtable<String, String> data) {
        // ===== Arrange =====
        // Tên phải DUY NHẤT: nếu một lần chạy trước fail giữa chừng (chưa xoá được), project cũ cùng tên
        // vẫn còn và lần search sau sẽ thấy nó -> test fail sai
        String projectName = DataHelper.uniqueName(data.get("PROJECT_NAME"));
        String customer = data.get("CUSTOMER");

        // Precondition: tạo project mới để có cái mà xoá
        openAddNewProjectPage();
        projectsPage.fillProjectName(projectName)
                .selectCustomer(customer)
                .clickSaveButton();

        // ===== Act =====
        projectsPage.clickDeleteProjectFromMoreMenu()
                // Sau khi xoá web không tự về danh sách, nên chủ động mở trang danh sách rồi search lại
                .openProjectPage()
                .searchProject(projectName);

        // ===== Assert =====
        Assert.assertFalse(projectsPage.isProjectInList(projectName),
                "Project '" + projectName + "' vẫn còn trong danh sách sau khi xoá.");
        Assert.assertTrue(projectsPage.isProjectTableEmpty(),
                "Search tên project vừa xoá nhưng bảng không báo 'No matching records found'.");
    }

    @Test(description = "Search Project theo tên ở trang danh sách Projects",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifySearchProject(Hashtable<String, String> data) {
        // ===== Arrange =====
        // Tên duy nhất: hệ thống demo có hàng nghìn project, tên duy nhất đảm bảo kết quả search
        // chỉ có đúng project do test này tạo ra
        String projectName = DataHelper.uniqueName(data.get("PROJECT_NAME"));
        String customer = data.get("CUSTOMER");

        // Precondition: tạo project để có dữ liệu search, rồi mở trang danh sách
        openAddNewProjectPage();
        projectsPage.fillProjectName(projectName)
                .selectCustomer(customer)
                .clickSaveButton()
                .openProjectPage();

        // ===== Act =====
        projectsPage.searchProject(projectName);

        // ===== Assert =====
        Assert.assertEquals(projectsPage.getProjectResultCount(), 1,
                "Search tên duy nhất phải ra đúng 1 project.");
        Assert.assertTrue(projectsPage.isProjectInList(projectName),
                "Project '" + projectName + "' phải hiển thị trong kết quả search.");
    }
}
