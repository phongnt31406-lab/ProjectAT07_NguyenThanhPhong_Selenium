package com.phongnguyen.listeners;

import java.io.File;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.Status;
import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.helpers.CaptureHelper;
import com.phongnguyen.frameworks.helpers.VideoRecorder;
import com.phongnguyen.frameworks.reports.AllureManager;
import com.phongnguyen.frameworks.reports.ExtentTestManager;
import com.phongnguyen.frameworks.utils.LogUtils;

/**
 * Gom bằng chứng của từng test vào report (Allure + Extent) và ra đĩa (screenshot, video, log riêng).
 * Mọi thao tác đều theo luồng hiện tại (ThreadLocal driver / ExtentTest / Allure context) nên chạy song song an toàn.
 * <p>
 * Ảnh / video / log được đính kèm ở afterInvocation chứ không ở onTestFailure: từ TestNG 7.9+,
 * AllureTestNg.onTestFailure chạy TRƯỚC listener của project và đã đóng test case, đính kèm sau đó sẽ bị mất.
 */
public class TestListener implements ITestListener, IInvokedMethodListener {

    public String getTestName(ITestResult result) {
        String description = result.getMethod().getDescription();
        return description != null && !description.isEmpty() ? description : result.getMethod().getMethodName();
    }

    @Override
    public void onTestStart(ITestResult result) {
        LogUtils.info("🚀 Bắt đầu test case: " + result.getMethod().getQualifiedName());
        ExtentTestManager.saveToReport(getTestName(result), result.getMethod().getQualifiedName());
        ExtentTestManager.assignCategory(result.getMethod().getGroups());
    }

    /**
     * Listener KHÔNG được ném exception ra ngoài: TestNG sẽ coi như lỗi hệ thống và huỷ luôn các lần chạy khác
     * của DataProvider. Thu bằng chứng thất bại (vd trình duyệt đã bị đóng) chỉ ghi log cảnh báo.
     */
    @Override
    public void afterInvocation(IInvokedMethod method, ITestResult result) {
        try {
            if (method.isTestMethod()) {
                attachEvidence(result);
            } else if (method.isConfigurationMethod() && result.getStatus() == ITestResult.FAILURE) {
                // Precondition (vd login ở @BeforeMethod) fail: test bị SKIP, vẫn cần ảnh để biết vì sao
                AllureManager.attachScreenshot(AllureManager.SCREENSHOT_FAILED);
                CaptureHelper.captureScreenshot(result.getMethod().getMethodName());
            }
        } catch (Exception e) {
            LogUtils.warn("Không thu được đủ bằng chứng cho " + result.getMethod().getMethodName() + ": " + e);
        }
    }

    private void attachEvidence(ITestResult result) {
        boolean passed = result.getStatus() == ITestResult.SUCCESS;
        String name = result.getMethod().getMethodName();

        // 1. Ảnh trạng thái cuối cùng: đính kèm Allure cho MỌI test (cả PASS), lưu đĩa theo cấu hình
        AllureManager.attachScreenshot(passed ? AllureManager.SCREENSHOT_PASSED : AllureManager.SCREENSHOT_FAILED);
        boolean saveToDisk = passed ? Boolean.parseBoolean(ConfigData.SCREENSHOT_PASSED_STEP)
                : Boolean.parseBoolean(ConfigData.SCREENSHOT_FAILED_STEP);
        if (saveToDisk) {
            CaptureHelper.captureScreenshot(name);
        }
        if (!passed) {
            ExtentTestManager.addScreenshot(Status.FAIL, "Màn hình tại thời điểm fail");
        }

        // 2. Video: dừng quay; test FAIL thì đính kèm Allure, test PASS thì xoá nếu không cấu hình giữ lại
        File video = VideoRecorder.stop();
        if (video != null) {
            if (!passed) {
                AllureManager.attachVideo("video_cua_test", video);
                ExtentTestManager.logMessage(Status.INFO, "🎥 Video: " + video.getPath());
            } else if (!Boolean.parseBoolean(ConfigData.VIDEO_KEEP_PASSED)) {
                video.delete();
            }
        }

        // 3. Log riêng của test (chỉ log của luồng này, không lẫn luồng khác)
        AllureManager.attachLogFile("log_cua_test", LogUtils.getCurrentTestLogFile());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LogUtils.info("✅ PASSED: " + result.getMethod().getQualifiedName());
        ExtentTestManager.logMessage(Status.PASS, "✅ Test case PASSED");
        ExtentTestManager.unload();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LogUtils.error("❌ FAILED: " + result.getMethod().getQualifiedName());
        LogUtils.error("==> Nguyên nhân: " + result.getThrowable());
        ExtentTestManager.logMessage(Status.FAIL, String.valueOf(result.getThrowable()));
        ExtentTestManager.logMessage(Status.FAIL, "❌ Test case FAILED");
        ExtentTestManager.unload();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        LogUtils.warn("🟡 SKIPPED: " + result.getMethod().getQualifiedName() + " | " + result.getThrowable());
        // Skip do precondition fail thì onTestStart không được gọi: tạo test trong Extent để vẫn thấy trong report
        if (ExtentTestManager.getTest() == null) {
            ExtentTestManager.saveToReport(getTestName(result), result.getMethod().getQualifiedName());
        }
        ExtentTestManager.logMessage(Status.SKIP, "🟡 Test case SKIPPED: " + result.getThrowable());
        ExtentTestManager.unload();
    }
}
