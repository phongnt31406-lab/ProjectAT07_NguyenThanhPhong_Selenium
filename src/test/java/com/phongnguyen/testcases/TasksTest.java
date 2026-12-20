package com.phongnguyen.testcases;

import java.math.BigDecimal;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.phongnguyen.common.BaseAuthenticatedTest;
import com.phongnguyen.dataproviders.DataProviderFactory;
import com.phongnguyen.models.tasks.TaskData;
import com.phongnguyen.pages.TasksPage;

/**
 * Kế thừa BaseAuthenticatedTest: mỗi test đã được đăng nhập admin và đứng ở
 * Dashboard trước khi chạy.
 * <p>
 * Data test lấy từ sheet "Tasks" trong crm_data.xlsx, mỗi test case một dòng
 * theo cột TEST_CASE_NAME, chuyển thành model TaskData (xem DataProviderFactory.dataTasks):
 * subject đã được sinh duy nhất, ngày tương đối (START_AFTER_DAYS / DUE_AFTER_DAYS) đã quy ra ngày thật.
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

        /** Tạo task chỉ với Subject (+ Start/Due Date nếu dòng data có) để làm tiền điều kiện. */
        private void createTask(TaskData task) {
                openAddNewTaskPage();
                tasksPage.fillSubject(task.subject());
                if (!task.startDate().isBlank()) {
                        tasksPage.fillDates(task.startDate(), task.dueDate());
                }
                tasksPage.clickSaveTaskButton(task.subject());
        }

        /** Tạo task có Start Date ở tương lai (trạng thái Not Started) và kiểm tra tiền điều kiện. */
        private void createNotStartedTask(TaskData task) {
                createTask(task);
                Assert.assertEquals(tasksPage.getStatusOnView(), "Not Started",
                                "Tiền điều kiện: task mới tạo với Start Date ở tương lai (" + task.startDate()
                                                + ") phải ở trạng thái Not Started.");
        }

        @Test(description = "Thêm mới Task Related To Project data test với đầy đủ thông tin và kiểm tra trên modal chi tiết task", dataProvider = "data_tasks", dataProviderClass = DataProviderFactory.class)
        public void verifyAddNewTask(TaskData task) {
                // ===== Arrange =====
                tasksPage.openTasksPage()
                                .clickNewTaskButton();

                // ===== Act =====
                tasksPage.fillSubject(task.subject())
                                .fillHourlyRate(task.hourlyRate())
                                .fillDates(task.startDate(), task.dueDate())
                                .selectPriority(task.priority())
                                .selectRelatedProject(task.project())
                                // Không chọn Assignees: lỗi của ứng dụng - khi Related To là Project, option
                                // Assignees bị dựng sai
                                // ("AssigneesProject Manager"), click vào không chọn được nên task luôn lưu với
                                // "No assignees".
                                .addTags(task.tags())
                                .fillDescription(task.description())
                                .clickSaveTaskButton(task.subject());

                // ===== Assert =====
                // Save thành công thì modal chi tiết task mở ra, hiển thị dữ liệu đã lưu
                SoftAssert softAssert = new SoftAssert();
                softAssert.assertEquals(tasksPage.getTaskNameOnView(), task.subject(), "Subject không đúng.");
                // Related hiển thị dạng "#{id} - {tên project} - {customer}"
                softAssert.assertTrue(tasksPage.getRelatedTextOnView().contains(" - " + task.project() + " - "),
                                "Related To phải là project '" + task.project() + "', thực tế: "
                                                + tasksPage.getRelatedTextOnView());
                softAssert.assertTrue(tasksPage.getRelatedLinkOnView().contains("/admin/projects/view/"),
                                "Related To phải là link tới trang Project, thực tế: "
                                                + tasksPage.getRelatedLinkOnView());
                softAssert.assertEquals(tasksPage.getHourlyRateOnView().compareTo(new BigDecimal(task.hourlyRate())),
                                0, "Hourly Rate phải bằng " + task.hourlyRate() + ", thực tế: "
                                                + tasksPage.getHourlyRateOnView());
                softAssert.assertEquals(tasksPage.getStartDateOnView(), task.startDate(), "Start Date không đúng.");
                softAssert.assertEquals(tasksPage.getDueDateOnView(), task.dueDate(), "Due Date không đúng.");
                softAssert.assertEquals(tasksPage.getPriorityOnView(), task.priority(), "Priority không đúng.");
                softAssert.assertEquals(tasksPage.getTagsOnView(), task.tags(), "Tags không đúng.");
                softAssert.assertEquals(tasksPage.getDescriptionOnView(), task.description(),
                                "Description không đúng.");
                softAssert.assertAll();
        }

        @Test(description = "Trạng thái Task - Scenario 1: thêm mới Task có Start Date ở tương lai thì task được tạo"
                        + " với trạng thái Not Started", dataProvider = "data_tasks", dataProviderClass = DataProviderFactory.class)
        public void verifyAddTaskWithFutureStartDateIsNotStarted(TaskData task) {
                // ===== Arrange =====
                openAddNewTaskPage();

                // ===== Act =====
                tasksPage.fillSubject(task.subject())
                                .fillDates(task.startDate(), task.dueDate())
                                .selectPriority(task.priority())
                                .clickSaveTaskButton(task.subject());

                // ===== Assert =====
                // Trạng thái hiển thị ở 2 chỗ trên modal chi tiết: nhãn cạnh tên task và dòng Status trong Task Info
                SoftAssert softAssert = new SoftAssert();
                softAssert.assertEquals(tasksPage.getTaskNameOnView(), task.subject(), "Subject không đúng.");
                softAssert.assertEquals(tasksPage.getStartDateOnView(), task.startDate(), "Start Date không đúng.");
                softAssert.assertEquals(tasksPage.getDueDateOnView(), task.dueDate(), "Due Date không đúng.");
                softAssert.assertEquals(tasksPage.getStatusLabelOnView(), task.expectedStatus(),
                                "Task có Start Date ở tương lai (" + task.startDate() + ") thì nhãn trạng thái phải là '"
                                                + task.expectedStatus() + "'.");
                softAssert.assertEquals(tasksPage.getStatusOnView(), task.expectedStatus(),
                                "Task có Start Date ở tương lai (" + task.startDate()
                                                + ") thì Status trong Task Info phải là '" + task.expectedStatus() + "'.");
                softAssert.assertAll();
        }

        @Test(description = "Trạng thái Task - Scenario 2: bấm Start Timer trên task Not Started thì trạng thái"
                        + " chuyển sang In Progress", dataProvider = "data_tasks", dataProviderClass = DataProviderFactory.class)
        public void verifyStartTimerChangesStatusToInProgress(TaskData task) {
                // ===== Arrange =====
                createNotStartedTask(task);

                try {
                        // ===== Act =====
                        tasksPage.clickStartTimer();

                        // ===== Assert =====
                        SoftAssert softAssert = new SoftAssert();
                        softAssert.assertEquals(tasksPage.getStatusLabelOnView(), task.expectedStatus(),
                                        "Sau khi Start Timer, nhãn trạng thái phải là '" + task.expectedStatus() + "'.");
                        softAssert.assertEquals(tasksPage.getStatusOnView(), task.expectedStatus(),
                                        "Sau khi Start Timer, Status trong Task Info phải là '" + task.expectedStatus()
                                                        + "'.");
                        softAssert.assertTrue(tasksPage.isStopTimerDisplayed(),
                                        "Sau khi Start Timer, nút phải chuyển thành 'Stop Timer'.");
                        softAssert.assertAll();
                } finally {
                        // Dọn dẹp: dừng timer để không để timer chạy mãi trên tài khoản admin dùng chung
                        tasksPage.stopTimerIfRunning();
                }
        }

        @Test(description = "Trạng thái Task - Scenario 3: bấm Mark as complete trên task In Progress thì trạng thái"
                        + " chuyển sang Complete", dataProvider = "data_tasks", dataProviderClass = DataProviderFactory.class)
        public void verifyMarkCompleteChangesStatusToComplete(TaskData task) {
                // ===== Arrange =====
                // Tiền điều kiện: task In Progress = task Not Started rồi bấm Start Timer
                createNotStartedTask(task);
                tasksPage.clickStartTimer();
                Assert.assertEquals(tasksPage.getStatusOnView(), "In Progress",
                                "Tiền điều kiện: sau khi Start Timer task phải ở trạng thái In Progress.");

                try {
                        // ===== Act =====
                        tasksPage.clickMarkAsComplete();

                        // ===== Assert =====
                        SoftAssert softAssert = new SoftAssert();
                        softAssert.assertEquals(tasksPage.getStatusLabelOnView(), task.expectedStatus(),
                                        "Sau khi Mark as complete, nhãn trạng thái phải là '" + task.expectedStatus()
                                                        + "'.");
                        softAssert.assertEquals(tasksPage.getStatusOnView(), task.expectedStatus(),
                                        "Sau khi Mark as complete, Status trong Task Info phải là '"
                                                        + task.expectedStatus() + "'.");
                        // Hệ thống tự dừng timer đang chạy khi task Complete
                        softAssert.assertFalse(tasksPage.isStopTimerDisplayed(),
                                        "Sau khi Mark as complete, timer phải tự dừng (không còn nút 'Stop Timer').");
                        softAssert.assertAll();
                } finally {
                        // Phòng khi Mark as complete lỗi: không để timer chạy mãi trên tài khoản admin dùng chung
                        tasksPage.stopTimerIfRunning();
                }
        }

        @Test(description = "Sửa Subject của Task và kiểm tra tên mới trên modal chi tiết task", dataProvider = "data_tasks", dataProviderClass = DataProviderFactory.class)
        public void verifyEditTask(TaskData task) {
                // ===== Arrange =====
                TaskData editedTask = task.withNewSubject();
                createTask(task);

                // ===== Act =====
                tasksPage.clickEdiTasksPage()
                                .fillSubject(editedTask.subject())
                                .clickSaveTaskButton(editedTask.subject());

                // ===== Assert =====
                Assert.assertEquals(tasksPage.getTaskNameOnView(), editedTask.subject(),
                                "Subject sau khi sửa không đúng.");
        }

        @Test(description = "Xoá Task từ menu Actions và kiểm tra task không còn trong danh sách", dataProvider = "data_tasks", dataProviderClass = DataProviderFactory.class)
        public void verifyDeleteTask(TaskData task) {
                // ===== Arrange =====
                createTask(task);

                // ===== Act =====
                tasksPage.clickDeleteTasksPage()
                                .verifyNavigateToTasksPage()
                                .searchTask(task.subject());

                // ===== Assert =====
                Assert.assertFalse(tasksPage.isTaskInList(task.subject()),
                                "Task '" + task.subject() + "' vẫn còn trong danh sách sau khi xoá.");
        }
}
