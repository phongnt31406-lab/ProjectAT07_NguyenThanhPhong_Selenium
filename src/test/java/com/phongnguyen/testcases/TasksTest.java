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
import com.phongnguyen.pages.TasksPage;

/**
 * Kế thừa BaseAuthenticatedTest: mỗi test đã được đăng nhập admin và đứng ở
 * Dashboard trước khi chạy.
 * <p>
 * Data test lấy từ sheet "Tasks" trong crm_data.xlsx, mỗi test case một dòng
 * theo cột TEST_CASE_NAME
 * (xem DataProviderFactory.dataTasks). Subject được TẠO trên hệ thống nên Excel
 * chỉ chứa phần tên cố định,
 * test ghép thêm UUID + timestamp bằng DataHelper.uniqueName().
 * Related To dùng project data test có sẵn trên hệ thống (cột PROJECT).
 */
public class TasksTest extends BaseAuthenticatedTest {
        private TasksPage tasksPage;

        @BeforeMethod
        public void beforeMethod() {
                tasksPage = new TasksPage();
        }

        private void openAddNewTaskPage() {
                tasksPage.openTasksPage()
                                .clickNewTaskButton()
                                .verifyNavigateToAddNewTaskPage();
        }

        @Test(description = "Thêm mới Task Related To Project data test với đầy đủ thông tin và kiểm tra trên modal chi tiết task", dataProvider = "data_tasks", dataProviderClass = DataProviderFactory.class)
        public void verifyAddNewTask(Hashtable<String, String> data) {
                // ===== Arrange =====
                String subject = DataHelper.uniqueName(data.get("SUBJECT"));
                String hourlyRate = data.get("HOURLY_RATE");
                String startDate = data.get("START_DATE");
                String dueDate = data.get("DUE_DATE");
                String priority = data.get("PRIORITY");
                String project = data.get("PROJECT");
                // Excel lưu nhiều tag trong 1 ô, phân cách bằng dấu phẩy
                List<String> tags = Arrays.asList(data.get("TAGS").split(","));
                String description = data.get("DESCRIPTION");
                tasksPage.openTasksPage()
                                .clickNewTaskButton();

                // ===== Act =====
                tasksPage.fillSubject(subject)
                                .fillHourlyRate(hourlyRate)
                                .fillDates(startDate, dueDate)
                                .selectPriority(priority)
                                .selectRelatedProject(project)
                                // Không chọn Assignees: lỗi của ứng dụng - khi Related To là Project, option
                                // Assignees bị dựng sai
                                // ("AssigneesProject Manager"), click vào không chọn được nên task luôn lưu với
                                // "No assignees".
                                .addTags(tags)
                                .fillDescription(description)
                                .clickSaveTaskButton(subject);

                // ===== Assert =====
                // Save thành công thì modal chi tiết task mở ra, hiển thị dữ liệu đã lưu
                SoftAssert softAssert = new SoftAssert();
                softAssert.assertEquals(tasksPage.getTaskNameOnView(), subject, "Subject không đúng.");
                // Related hiển thị dạng "#{id} - {tên project} - {customer}"
                softAssert.assertTrue(tasksPage.getRelatedTextOnView().contains(" - " + project + " - "),
                                "Related To phải là project '" + project + "', thực tế: "
                                                + tasksPage.getRelatedTextOnView());
                softAssert.assertTrue(tasksPage.getRelatedLinkOnView().contains("/admin/projects/view/"),
                                "Related To phải là link tới trang Project, thực tế: "
                                                + tasksPage.getRelatedLinkOnView());
                softAssert.assertEquals(tasksPage.getHourlyRateOnView().compareTo(new BigDecimal(hourlyRate)), 0,
                                "Hourly Rate phải bằng " + hourlyRate + ", thực tế: "
                                                + tasksPage.getHourlyRateOnView());
                softAssert.assertEquals(tasksPage.getStartDateOnView(), startDate, "Start Date không đúng.");
                softAssert.assertEquals(tasksPage.getDueDateOnView(), dueDate, "Due Date không đúng.");
                softAssert.assertEquals(tasksPage.getPriorityOnView(), priority, "Priority không đúng.");
                softAssert.assertEquals(tasksPage.getTagsOnView(), tags, "Tags không đúng.");
                softAssert.assertEquals(tasksPage.getDescriptionOnView(), description, "Description không đúng.");
                softAssert.assertAll();
        }

        @Test
        public void verifyEditTask() {
                // ===== Arrange =====
                openAddNewTaskPage();
                tasksPage.fillSubject("task phongN").clickSaveTaskButton().waitForTaskViewPage();

                // ===== Action =====
                tasksPage.clickEdiTasksPage().fillSubject("edit subject phongn").clickSaveTaskButton();

                // ===== Assert =====
                SoftAssert softAssert = new SoftAssert();
                softAssert.assertEquals(tasksPage.getTaskNameOnView(), "edit subject phongn", "Subject không đúng.");

        }

        @Test
        public void verifyDeleteTask() {
                // ===== Arrange =====
                openAddNewTaskPage();
                tasksPage.fillSubject("task phongN").clickSaveTaskButton().waitForTaskViewPage();

                // ===== Action =====
                tasksPage.clickDeleteTasksPage().verifyNavigateToTasksPage().searchTask("task phongN");

                // ===== Assert =====

                Assert.assertFalse(tasksPage.isTaskInList("task phongN"),
                                "Task '" + "task phongN" + "' vẫn còn trong danh sách sau khi xoá.");
                // Assert.assertTrue(tasksPage.isTaskInList("task phongN"),
                // "Search tên project vừa xoá nhưng bảng không báo 'No matching records found'.
                // -> Delete failed");

        }
}
