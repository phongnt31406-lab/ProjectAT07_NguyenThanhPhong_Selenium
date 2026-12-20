package com.phongnguyen.frameworks.drivers;

import java.util.concurrent.Semaphore;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.utils.LogUtils;

/**
 * Giới hạn CỨNG số trình duyệt mở đồng thời trên toàn bộ lần chạy.
 * <p>
 * TestNG có nhiều pool luồng lồng nhau (parallel tests -> methods, DataProvider parallel chạy pool riêng),
 * nên thread-count trong XML không chặn được tổng số trình duyệt. Mỗi luồng phải lấy 1 "slot" trước khi
 * mở trình duyệt và trả slot sau khi đóng. Hết slot thì luồng chờ, không mở thêm.
 */
public class BrowserSlots {

    private static final Semaphore SLOTS = new Semaphore(Math.max(1, ConfigData.MAX_BROWSERS), true);
    private static final ThreadLocal<Boolean> HOLDING = ThreadLocal.withInitial(() -> false);

    private BrowserSlots() {
    }

    public static void acquire() {
        if (HOLDING.get()) {
            return;
        }
        try {
            SLOTS.acquire();
            HOLDING.set(true);
            LogUtils.info("Lấy slot trình duyệt (còn trống " + SLOTS.availablePermits() + "/" + ConfigData.MAX_BROWSERS + ")");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Bị ngắt khi chờ slot trình duyệt", e);
        }
    }

    public static void release() {
        if (HOLDING.get()) {
            HOLDING.remove();
            SLOTS.release();
        }
    }
}
