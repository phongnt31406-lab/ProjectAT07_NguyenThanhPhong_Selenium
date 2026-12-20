package com.phongnguyen.models.projects;

import java.util.List;
import java.util.Map;

import com.phongnguyen.frameworks.helpers.DataHelper;
import com.phongnguyen.models.common.ExcelValues;

/**
 * Dữ liệu form Project. Dùng chung cho:
 * <ul>
 * <li>sheet "Projects" của crm_data.xlsx (ProjectsTest, mỗi dòng 1 test case theo cột TEST_CASE_NAME,
 * Customer là customer data test có sẵn trên hệ thống - cột CUSTOMER),</li>
 * <li>sheet "Project" của file E2E (không có cột CUSTOMER / MEMBER nên 2 field đó rỗng: customer là customer
 * vừa tạo ở bước trước trong cùng luồng E2E).</li>
 * </ul>
 * Tên project được TẠO thật trên hệ thống nên được sinh duy nhất (xem {@link ExcelValues#uniqueOrBlank}).
 */
public record ProjectData(String name, String customer, String billingType, String rate, String status,
        String startDate, String deadline, String estimatedHours, String member, List<String> tags,
        String description) {

    public static ProjectData fromExcel(Map<String, String> row) {
        return new ProjectData(
                ExcelValues.uniqueOrBlank(row, "PROJECT_NAME"),
                ExcelValues.text(row, "CUSTOMER"),
                ExcelValues.text(row, "BILLING_TYPE"),
                ExcelValues.text(row, "RATE"),
                ExcelValues.text(row, "STATUS"),
                ExcelValues.text(row, "START_DATE"),
                ExcelValues.text(row, "DEADLINE"),
                ExcelValues.text(row, "ESTIMATED_HOURS"),
                ExcelValues.text(row, "MEMBER"),
                ExcelValues.splitTags(row, "TAGS"),
                ExcelValues.text(row, "DESCRIPTION"));
    }

    /**
     * Bản sao với tên project duy nhất MỚI cùng tiền tố (vd để test sửa tên: tên cũ dùng tạo project,
     * tên mới dùng khi sửa). Các field khác giữ nguyên.
     */
    public ProjectData withNewName() {
        return new ProjectData(DataHelper.renewUniqueName(name), customer, billingType, rate, status, startDate,
                deadline, estimatedHours, member, tags, description);
    }

    @Override
    public String toString() {
        return "Project[" + name + "]";
    }
}
