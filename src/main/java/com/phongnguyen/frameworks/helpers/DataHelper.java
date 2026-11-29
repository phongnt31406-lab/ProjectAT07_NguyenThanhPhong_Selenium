package com.phongnguyen.frameworks.helpers;

import java.util.UUID;

public class DataHelper {

    private DataHelper() {
    }

    /**
     * Tạo giá trị duy nhất dạng: prefix_uuid8_timestamp, ví dụ "AT07 Company_3f9a1c2e_1795846056923".
     * <p>
     * Chỉ dùng timestamp thì khi chạy parallel, hai luồng chạy cùng một mili-giây sẽ ra cùng một tên.
     * Thêm 8 ký tự UUID ngẫu nhiên để không trùng; giữ timestamp để dễ đọc và lọc theo thời điểm chạy.
     *
     * @param prefix Phần tên cố định, thường lấy từ file Excel (vd "AT07 Company")
     */
    public static String uniqueName(String prefix) {
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return prefix + "_" + uuid + "_" + System.currentTimeMillis();
    }
}
