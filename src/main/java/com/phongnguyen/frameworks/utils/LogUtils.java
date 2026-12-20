package com.phongnguyen.frameworks.utils;

import java.io.File;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

import com.phongnguyen.frameworks.helpers.SystemHelper;

public class LogUtils {
    // Initialize Log4j instance
    private static final Logger logger = LogManager.getLogger(LogUtils.class);

    /**
     * Key trong ThreadContext mà log4j2.properties dùng để định tuyến log ra file riêng của từng test:
     * exports/logs/tests/${ctx:testLogName}.log. Chạy song song thì log chung (applog.log) xen kẽ nhiều luồng,
     * còn file riêng chỉ chứa log của đúng 1 test - dễ đọc và được đính kèm vào Allure.
     */
    public static final String TEST_LOG_KEY = "testLogName";
    // Phải khớp với appender.a_routing...fileName trong log4j2.properties
    private static final String TEST_LOG_FOLDER = "exports/logs/tests";

    private LogUtils() {
    }

    /** Gọi đầu mỗi test (cùng luồng chạy test) để bắt đầu ghi log ra file riêng của test đó. */
    public static void startTestLog(String testLogName) {
        ThreadContext.put(TEST_LOG_KEY, testLogName.replaceAll("[^a-zA-Z0-9._-]", "_"));
    }

    /** File log riêng của test đang chạy trên luồng hiện tại (null nếu chưa startTestLog). */
    public static File getCurrentTestLogFile() {
        String name = ThreadContext.get(TEST_LOG_KEY);
        if (name == null) {
            return null;
        }
        return new File(SystemHelper.getCurrentDir() + TEST_LOG_FOLDER + File.separator + name + ".log");
    }

    public static void endTestLog() {
        ThreadContext.remove(TEST_LOG_KEY);
    }

    // Info Level Logs
    public static void info(String message) {
        logger.info(message);
    }

    public static void info(Object object) {
        logger.info(object);
    }

    // Warn Level Logs
    public static void warn(String message) {
        logger.warn(message);
    }

    public static void warn(Object object) {
        logger.warn(object);
    }

    // Error Level Logs
    public static void error(String message) {
        logger.error(message);
    }

    public static void error(Object object) {
        logger.error(object);
    }

    // Fatal Level Logs
    public static void fatal(String message) {
        logger.fatal(message);
    }

    // Debug Level Logs
    public static void debug(String message) {
        logger.debug(message);
    }

    public static void debug(Object object) {
        logger.debug(object);
    }
}
