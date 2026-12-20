package com.phongnguyen.frameworks.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.phongnguyen.frameworks.constants.ConfigData;

/**
 * Một ExtentReports duy nhất cho cả lần chạy. Reporter chỉ gắn 1 lần (gắn nhiều lần sẽ ghi đè lẫn nhau).
 */
public class ExtentReportManager {

    private static final ExtentReports extentReports = createExtentReports();

    private ExtentReportManager() {
    }

    private static ExtentReports createExtentReports() {
        ExtentReports reports = new ExtentReports();
        ExtentSparkReporter reporter = new ExtentSparkReporter(ConfigData.EXTENT_REPORT_PATH);
        reporter.config().setReportName("CRM Automation Report | AT07 Nguyen Thanh Phong");
        reporter.config().setDocumentTitle("CRM Automation Report");
        reports.attachReporter(reporter);
        reports.setSystemInfo("Framework", "Selenium Java + TestNG");
        reports.setSystemInfo("Application", ConfigData.BASE_URL);
        reports.setSystemInfo("Author", "AT07 Nguyen Thanh Phong");
        return reports;
    }

    public static ExtentReports getExtentReports() {
        return extentReports;
    }

    /** Ghi report ra file. Synchronized vì nhiều luồng có thể kết thúc cùng lúc. */
    public static synchronized void flush() {
        extentReports.flush();
    }
}
