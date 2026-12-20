package com.phongnguyen.models.common;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import com.phongnguyen.frameworks.helpers.DataHelper;

/**
 * Hàm dùng chung để chuyển 1 dòng Excel (Map tên cột -> giá trị) thành model.
 * Dòng Excel có thể thiếu cột (vd file E2E không có cột GROUP), nên mọi giá trị đều đọc qua {@link #text}.
 */
public final class ExcelValues {

    private ExcelValues() {
    }

    /** Giá trị của cột, cột không có hoặc ô trống thì trả về chuỗi rỗng (không bao giờ null). */
    public static String text(Map<String, String> row, String column) {
        String value = row.get(column);
        return value == null ? "" : value;
    }

    /**
     * Giá trị được TẠO thật trên hệ thống (tên company, group, project...): Excel chỉ chứa tiền tố,
     * ghép thêm UUID + timestamp để chạy lại / chạy song song không trùng. Ô trống thì giữ rỗng
     * (test case đó không dùng field này).
     */
    public static String uniqueOrBlank(Map<String, String> row, String column) {
        String prefix = text(row, column);
        return prefix.isBlank() ? "" : DataHelper.uniqueName(prefix);
    }

    /** Excel lưu nhiều tag trong 1 ô, phân cách bằng dấu phẩy. */
    public static List<String> splitTags(Map<String, String> row, String column) {
        String value = text(row, column);
        return value.isBlank() ? List.of()
                : Arrays.stream(value.split(",")).map(String::trim).filter(tag -> !tag.isEmpty()).toList();
    }
}
