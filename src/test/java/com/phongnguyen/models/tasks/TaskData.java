package com.phongnguyen.models.tasks;

import java.util.List;
import java.util.Map;

import com.phongnguyen.frameworks.helpers.DataHelper;
import com.phongnguyen.models.common.ExcelValues;

/**
 * Dữ liệu form Task. Dùng chung cho:
 * <ul>
 * <li>sheet "Tasks" của crm_data.xlsx (TasksTest, mỗi dòng 1 test case theo cột TEST_CASE_NAME, Related To là
 * project data test có sẵn trên hệ thống - cột PROJECT),</li>
 * <li>sheet "Task" của file E2E (không có cột PROJECT / EXPECTED_STATUS nên 2 field đó rỗng: task được gắn với
 * project tạo ở bước trước trong cùng luồng E2E).</li>
 * </ul>
 * Subject được TẠO thật trên hệ thống nên được sinh duy nhất (xem {@link ExcelValues#uniqueOrBlank}).
 * <p>
 * Start / Due Date: cột START_AFTER_DAYS / DUE_AFTER_DAYS (số ngày tính từ hôm nay) được ưu tiên hơn
 * START_DATE / DUE_DATE (ngày cố định), để test cần ngày tương lai luôn đúng mỗi khi chạy.
 */
public record TaskData(String subject, String project, String hourlyRate, String startDate, String dueDate,
        String priority, List<String> tags, String description, String expectedStatus) {

    /** Định dạng ngày đang cài trên hệ thống CRM demo (d-m-Y). */
    public static final String CRM_DATE_FORMAT = "dd-MM-yyyy";

    public static TaskData fromExcel(Map<String, String> row) {
        return new TaskData(
                ExcelValues.uniqueOrBlank(row, "SUBJECT"),
                ExcelValues.text(row, "PROJECT"),
                ExcelValues.text(row, "HOURLY_RATE"),
                dateOrDaysFromToday(row, "START_DATE", "START_AFTER_DAYS"),
                dateOrDaysFromToday(row, "DUE_DATE", "DUE_AFTER_DAYS"),
                ExcelValues.text(row, "PRIORITY"),
                ExcelValues.splitTags(row, "TAGS"),
                ExcelValues.text(row, "DESCRIPTION"),
                ExcelValues.text(row, "EXPECTED_STATUS"));
    }

    /**
     * Bản sao với subject duy nhất MỚI cùng tiền tố (vd để test sửa tên: tên cũ dùng tạo task,
     * tên mới dùng khi sửa). Các field khác giữ nguyên.
     */
    public TaskData withNewSubject() {
        return new TaskData(DataHelper.renewUniqueName(subject), project, hourlyRate, startDate, dueDate, priority,
                tags, description, expectedStatus);
    }

    private static String dateOrDaysFromToday(Map<String, String> row, String dateColumn, String daysColumn) {
        String days = ExcelValues.text(row, daysColumn).trim();
        return days.isEmpty() ? ExcelValues.text(row, dateColumn)
                : DataHelper.dateFromToday(Integer.parseInt(days), CRM_DATE_FORMAT);
    }

    @Override
    public String toString() {
        return "Task[" + subject + "]";
    }
}
