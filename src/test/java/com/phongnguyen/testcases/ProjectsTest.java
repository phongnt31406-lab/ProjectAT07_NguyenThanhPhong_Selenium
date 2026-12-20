package com.phongnguyen.testcases;

import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.phongnguyen.common.BaseAuthenticatedTest;
import com.phongnguyen.dataproviders.DataProviderFactory;
import com.phongnguyen.models.projects.ProjectData;
import com.phongnguyen.pages.ProjectsPage;

/**
 * Kế thừa BaseAuthenticatedTest: mỗi test đã được đăng nhập admin và đứng ở Dashboard trước khi chạy.
 * <p>
 * Data test lấy từ sheet "Projects" trong crm_data.xlsx, mỗi test case một dòng theo cột TEST_CASE_NAME,
 * được DataProviderFactory.dataProjects chuyển thành model {@link ProjectData}. Tên project (được TẠO thật trên
 * hệ thống) đã được sinh duy nhất trong model, nên chạy lại hoặc chạy parallel không bị trùng.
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

    /** Precondition dùng chung: tạo project mới chỉ với field bắt buộc (Name + Customer), các field khác mặc định. */
    private void createProjectWithRequiredFields(String projectName, String customer) {
        openAddNewProjectPage();
        projectsPage.fillProjectName(projectName)
                .selectCustomer(customer)
                .clickSaveButton();
    }

    @Test(description = "Thêm mới Project với đầy đủ thông tin (Customer, Billing Type, Rate, Status, ngày, Estimated Hours,"
            + " Members, Tags, Description) và kiểm tra trên trang chi tiết Project",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifyAddNewProject(ProjectData project) {
        // ===== Arrange =====
        openAddNewProjectPage();

        // ===== Act =====
        projectsPage.fillProjectName(project.name())
                .selectCustomer(project.customer())
                // Chọn Billing Type trước: ô Rate hiển thị theo Billing Type
                .selectBillingType(project.billingType())
                .fillRate(project.rate())
                .fillEstimatedHours(project.estimatedHours())
                .selectStatus(project.status())
                .fillDates(project.startDate(), project.deadline())
                .addMember(project.member())
                .addTags(project.tags())
                .fillDescription(project.description())
                .clickSaveButton();

        // ===== Assert =====
        // Save thành công thì chuyển sang trang chi tiết Project; khối Overview hiển thị dữ liệu đã lưu
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(projectsPage.getProjectNameOnView(), project.name(), "Project Name không đúng.");
        softAssert.assertEquals(projectsPage.getCustomerOnView(), project.customer(), "Customer không đúng.");
        softAssert.assertEquals(projectsPage.getBillingTypeOnView(), project.billingType(), "Billing Type không đúng.");
        // So theo giá trị số: trang hiển thị kèm ký hiệu tiền, vd "$50.00"
        softAssert.assertEquals(projectsPage.getRateValueOnView().compareTo(new BigDecimal(project.rate())), 0,
                "Rate phải bằng " + project.rate() + " nhưng trang hiển thị " + projectsPage.getRateValueOnView() + ".");
        softAssert.assertEquals(projectsPage.getStatusOnView(), project.status(), "Status không đúng.");
        softAssert.assertEquals(projectsPage.getStartDateOnView(), project.startDate(), "Start Date không đúng.");
        softAssert.assertEquals(projectsPage.getDeadlineOnView(), project.deadline(), "Deadline không đúng.");
        // Trang hiển thị Estimated Hours dạng giờ:phút, data Excel là số giờ nguyên
        softAssert.assertEquals(projectsPage.getEstimatedHoursOnView(), project.estimatedHours() + ":00",
                "Estimated Hours không đúng.");
        softAssert.assertTrue(projectsPage.getMembersOnView().contains(project.member()),
                "Members phải có '" + project.member() + "', thực tế: " + projectsPage.getMembersOnView());
        softAssert.assertEquals(projectsPage.getTagsOnView(), project.tags(), "Tags không đúng.");
        softAssert.assertEquals(projectsPage.getDescriptionOnView(), project.description(), "Description không đúng.");
        softAssert.assertAll();
    }

    @Test(description = "Sửa Project (đổi tên, Billing Type, Status, Start Date, Deadline) và kiểm tra trên trang chi tiết",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifyEditProject(ProjectData project) {
        // ===== Arrange =====
        // Tên cũ và tên mới cùng tiền tố trong Excel nhưng là 2 giá trị duy nhất khác nhau
        ProjectData edited = project.withNewName();
        // Precondition: tạo project MỚI chỉ với field bắt buộc, để sửa mà không đụng tới dữ liệu có sẵn trên hệ thống
        createProjectWithRequiredFields(project.name(), project.customer());

        // ===== Act =====
        projectsPage.clickEditProjectFromMoreMenu()
                .fillProjectName(edited.name())
                .selectBillingType(edited.billingType())
                .selectStatus(edited.status())
                .fillDates(edited.startDate(), edited.deadline())
                .clickSaveButton();

        // ===== Assert =====
        // Save xong quay về trang chi tiết Project; khối Overview hiển thị dữ liệu đã lưu
        SoftAssert softAssert = new SoftAssert();
        softAssert.assertEquals(projectsPage.getProjectNameOnView(), edited.name(),
                "Project Name phải được đổi sang tên mới.");
        softAssert.assertNotEquals(projectsPage.getProjectNameOnView(), project.name(),
                "Project Name vẫn còn tên cũ, chưa được cập nhật.");
        softAssert.assertEquals(projectsPage.getCustomerOnView(), project.customer(),
                "Customer không được thay đổi khi Edit.");
        softAssert.assertEquals(projectsPage.getBillingTypeOnView(), edited.billingType(), "Billing Type không đúng.");
        softAssert.assertEquals(projectsPage.getStatusOnView(), edited.status(), "Status không đúng.");
        softAssert.assertEquals(projectsPage.getStartDateOnView(), edited.startDate(), "Start Date không đúng.");
        softAssert.assertEquals(projectsPage.getDeadlineOnView(), edited.deadline(), "Deadline không đúng.");
        softAssert.assertAll();
    }

    @Test(description = "Xoá Project từ menu More, xác nhận OK và search lại để chắc chắn project đã bị xoá",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifyDeleteProject(ProjectData project) {
        // ===== Arrange =====
        // Tên DUY NHẤT (sinh trong model): nếu một lần chạy trước fail giữa chừng (chưa xoá được), project cũ
        // cùng tên vẫn còn và lần search sau sẽ thấy nó -> test fail sai
        // Precondition: tạo project mới để có cái mà xoá
        createProjectWithRequiredFields(project.name(), project.customer());

        // ===== Act =====
        projectsPage.clickDeleteProjectFromMoreMenu()
                // Sau khi xoá web không tự về danh sách, nên chủ động mở trang danh sách rồi search lại
                .openProjectPage()
                .searchProject(project.name());

        // ===== Assert =====
        Assert.assertFalse(projectsPage.isProjectInList(project.name()),
                "Project '" + project.name() + "' vẫn còn trong danh sách sau khi xoá.");
        Assert.assertTrue(projectsPage.isProjectTableEmpty(),
                "Search tên project vừa xoá nhưng bảng không báo 'No matching records found'.");
    }

    @Test(description = "Search Project theo tên ở trang danh sách Projects",
            dataProvider = "data_projects", dataProviderClass = DataProviderFactory.class)
    public void verifySearchProject(ProjectData project) {
        // ===== Arrange =====
        // Tên duy nhất: hệ thống demo có nhiều project, tên duy nhất đảm bảo kết quả search
        // chỉ có đúng project do test này tạo ra
        // Precondition: tạo project để có dữ liệu search, rồi mở trang danh sách
        createProjectWithRequiredFields(project.name(), project.customer());
        projectsPage.openProjectPage();

        // ===== Act =====
        projectsPage.searchProject(project.name());

        // ===== Assert =====
        Assert.assertEquals(projectsPage.getProjectResultCount(), 1,
                "Search tên duy nhất phải ra đúng 1 project.");
        Assert.assertTrue(projectsPage.isProjectInList(project.name()),
                "Project '" + project.name() + "' phải hiển thị trong kết quả search.");
    }
}
