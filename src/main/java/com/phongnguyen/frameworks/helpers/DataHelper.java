package com.phongnguyen.frameworks.helpers;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    /**
     * Sinh tên duy nhất mới cùng tiền tố với 1 tên đã sinh bởi {@link #uniqueName(String)}:
     * "AT07 Company_1a2b3c4d_1765..." -> "AT07 Company_9f8e7d6c_1765...". Chuỗi không có hậu tố của
     * uniqueName thì được dùng nguyên làm tiền tố.
     */
    public static String renewUniqueName(String uniqueName) {
        return uniqueName(uniqueName.replaceFirst("_[0-9a-f]{8}_\\d+$", ""));
    }

    /**
     * Đọc giá trị số từ chuỗi tiền tệ đã định dạng, không phụ thuộc ký hiệu và kiểu phân cách của từng loại tiền:
     * "$1,500.00" -> 1500.00, "€1.500,00" -> 1500.00, "€45,00" -> 45.00, "25.00" -> 25.00.
     * Quy tắc: dấu '.' hoặc ',' CUỐI CÙNG mà theo sau là 1-2 chữ số là dấu thập phân, các dấu còn lại là phân cách
     * hàng nghìn.
     */
    public static BigDecimal parseAmount(String formatted) {
        String cleaned = formatted == null ? "" : formatted.replaceAll("[^0-9.,]", "");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("Không có số trong chuỗi: '" + formatted + "'");
        }
        int lastSeparator = Math.max(cleaned.lastIndexOf('.'), cleaned.lastIndexOf(','));
        int decimals = cleaned.length() - lastSeparator - 1;
        if (lastSeparator >= 0 && decimals >= 1 && decimals <= 2) {
            String integerPart = cleaned.substring(0, lastSeparator).replaceAll("[.,]", "");
            return new BigDecimal((integerPart.isEmpty() ? "0" : integerPart) + "." + cleaned.substring(lastSeparator + 1));
        }
        return new BigDecimal(cleaned.replaceAll("[.,]", ""));
    }

    /**
     * Ngày cách hôm nay {@code daysFromToday} ngày (âm = quá khứ), định dạng theo {@code pattern}
     * (vd "dd-MM-yyyy"). Dùng cho dữ liệu ngày phải luôn đúng tương đối với ngày chạy test (tương lai / quá khứ),
     * thay vì ghi cứng ngày cố định sẽ bị "cũ" theo thời gian.
     */
    public static String dateFromToday(int daysFromToday, String pattern) {
        return LocalDate.now().plusDays(daysFromToday).format(DateTimeFormatter.ofPattern(pattern));
    }
}
