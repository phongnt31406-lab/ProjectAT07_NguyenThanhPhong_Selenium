package com.phongnguyen.testcases;

import java.util.Hashtable;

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

    @Test(description = "Thêm mới Project cho customer data test và kiểm tra thông tin trên trang chi tiết Project",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifyAddNewProject(Hashtable<String, String> data) {
        // ===== Arrange =====
        String projectName = DataHelper.uniqueName(data.get("PROJECT_NAME"));
        String customer = data.get("CUSTOMER");
        String billingType = data.get("BILLING_TYPE");
        String status = data.get("STATUS");
        String startDate = data.get("START_DATE");
        String deadline = data.get("DEADLINE");
        openAddNewProjectPage();

        // ===== Act =====
        projectsPage.fillProjectName(projectName)
                .selectCustomer(customer)
                .selectBillingType(billingType)
                .selectStatus(status)
                .fillDates(startDate, deadline)
                .clickSaveButton();

        // ===== Assert =====
        // Save thành công thì chuyển sang trang chi tiết Project; khối Overview hiển thị dữ liệu đã lưu
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(projectsPage.getProjectNameOnView(), projectName, "Project Name không đúng.");
        softAssert.assertEquals(projectsPage.getCustomerOnView(), customer, "Customer không đúng.");
        softAssert.assertEquals(projectsPage.getBillingTypeOnView(), billingType, "Billing Type không đúng.");
        softAssert.assertEquals(projectsPage.getStatusOnView(), status, "Status không đúng.");
        softAssert.assertEquals(projectsPage.getStartDateOnView(), startDate, "Start Date không đúng.");
        softAssert.assertEquals(projectsPage.getDeadlineOnView(), deadline, "Deadline không đúng.");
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
}
