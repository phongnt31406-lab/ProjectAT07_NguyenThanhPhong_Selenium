package com.phongnguyen.listeners;

import java.util.List;

import org.testng.IAlterSuiteListener;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.xml.XmlSuite;
import org.testng.xml.XmlSuite.ParallelMode;
import org.testng.xml.XmlTest;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.drivers.ParameterManager;
import com.phongnguyen.frameworks.helpers.PropertiesHelper;
import com.phongnguyen.frameworks.reports.ExtentReportManager;
import com.phongnguyen.frameworks.utils.LogUtils;

/**
 * Listener cấp suite, đăng ký qua META-INF/services/org.testng.ITestNGListener nên áp dụng cho MỌI suite XML
 * (kể cả chạy 1 class từ IDE).
 * <ul>
 * <li>alter(): áp cấu hình chạy song song từ config.properties cho toàn bộ project - PARALLEL_MODE,
 * THREAD_COUNT, DATAPROVIDER_THREAD_COUNT (ghi đè được bằng -Dparallel_mode=..., -Dthread_count=...).
 * Giá trị trong suite XML chỉ là mặc định.</li>
 * <li>onFinish(): ghi Extent report một lần khi hết suite.</li>
 * </ul>
 * Số trình duyệt mở cùng lúc còn bị chặn cứng bởi MAX_BROWSERS (BrowserSlots), vì TestNG có nhiều pool luồng
 * lồng nhau (tests -> methods, DataProvider) nên tổng số luồng có thể vượt THREAD_COUNT.
 */
public class SuiteListener implements IAlterSuiteListener, ISuiteListener {

    @Override
    public void alter(List<XmlSuite> suites) {
        // Nạp config một lần, trước khi có luồng test nào chạy
        PropertiesHelper.loadAllFiles();

        String parallelValue = ParameterManager.getConfigValue("parallel_mode", "");
        int threadCount = getInt("thread_count");
        int dataProviderThreadCount = getInt("dataprovider_thread_count");

        for (XmlSuite suite : suites) {
            if (!parallelValue.isEmpty()) {
                suite.setParallel(ParallelMode.getValidParallel(parallelValue));
            }
            if (threadCount > 0) {
                suite.setThreadCount(threadCount);
                // <test> có khai báo thread-count riêng thì cũng theo config cho thống nhất
                for (XmlTest test : suite.getTests()) {
                    if (test.getParallel() != null && test.getParallel().isParallel()) {
                        test.setThreadCount(threadCount);
                    }
                }
            }
            if (dataProviderThreadCount > 0) {
                suite.setDataProviderThreadCount(dataProviderThreadCount);
            }
            LogUtils.info("⚙️ Suite '" + suite.getName() + "': parallel = " + suite.getParallel()
                    + ", thread-count = " + suite.getThreadCount()
                    + ", data-provider-thread-count = " + suite.getDataProviderThreadCount()
                    + ", MAX_BROWSERS = " + ConfigData.MAX_BROWSERS);
        }
    }

    @Override
    public void onStart(ISuite suite) {
        LogUtils.info("⏰ Bắt đầu suite: " + suite.getName() + " | env = " + ParameterManager.getEnv()
                + " | url = " + ConfigData.BASE_URL);
    }

    @Override
    public void onFinish(ISuite suite) {
        ExtentReportManager.flush();
        LogUtils.info("⏰ Kết thúc suite: " + suite.getName());
    }

    private static int getInt(String key) {
        try {
            return Integer.parseInt(ParameterManager.getConfigValue(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
