package com.phongnguyen.frameworks.helpers;

import static org.monte.media.FormatKeys.EncodingKey;
import static org.monte.media.FormatKeys.FrameRateKey;
import static org.monte.media.FormatKeys.KeyFrameIntervalKey;
import static org.monte.media.FormatKeys.MIME_AVI;
import static org.monte.media.FormatKeys.MediaTypeKey;
import static org.monte.media.FormatKeys.MimeTypeKey;
import static org.monte.media.VideoFormatKeys.CompressorNameKey;
import static org.monte.media.VideoFormatKeys.DepthKey;
import static org.monte.media.VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE;
import static org.monte.media.VideoFormatKeys.QualityKey;

import java.awt.AWTException;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Toolkit;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import org.monte.media.Format;
import org.monte.media.FormatKeys.MediaType;
import org.monte.media.Registry;
import org.monte.media.math.Rational;
import org.monte.screenrecorder.ScreenRecorder;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.io.FileHandler;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.drivers.DriverManager;
import com.phongnguyen.frameworks.utils.LogUtils;

/**
 * Chụp screenshot ra file, và quay video TOÀN MÀN HÌNH DESKTOP bằng Monte (startRecord/stopRecord).
 * <p>
 * Quay desktop chỉ hợp khi chạy tuần tự, có giao diện: chạy song song thì các trình duyệt chồng lên nhau trong
 * cùng 1 video, headless thì video đen. Framework dùng VideoRecorder (quay theo từng driver) thay thế.
 */
public class CaptureHelper extends ScreenRecorder {

    // Record with Monte Media library
    public static ScreenRecorder screenRecorder;
    public String name;

    // Hàm xây dựng
    public CaptureHelper(GraphicsConfiguration cfg, Rectangle captureArea, Format fileFormat, Format screenFormat,
            Format mouseFormat, Format audioFormat, File movieFolder, String name) throws IOException, AWTException {
        super(cfg, captureArea, fileFormat, screenFormat, mouseFormat, audioFormat, movieFolder);
        this.name = name;
    }

    // Hàm này bắt buộc để ghi đè custom lại hàm trong thư viên viết sẵn
    @Override
    protected File createMovieFile(Format fileFormat) throws IOException {

        if (!movieFolder.exists()) {
            movieFolder.mkdirs();
        } else if (!movieFolder.isDirectory()) {
            throw new IOException("\"" + movieFolder + "\" is not a directory.");
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH-mm-ss");
        return new File(movieFolder,
                name + "-" + dateFormat.format(new Date()) + "." + Registry.getInstance().getExtension(fileFormat));
    }

    // Start record video
    public static void startRecord(String methodName) {
        // Tạo thư mục để lưu file video vào
        File file = new File(SystemHelper.getCurrentDir() + ConfigData.VIDEO_RECORD_PATH);
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int width = screenSize.width;
        int height = screenSize.height;

        Rectangle captureSize = new Rectangle(0, 0, width, height);

        GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice()
                .getDefaultConfiguration();
        try {
            screenRecorder = new CaptureHelper(gc, captureSize,
                    new Format(MediaTypeKey, MediaType.FILE, MimeTypeKey, MIME_AVI),
                    new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
                            CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE, DepthKey, 24, FrameRateKey,
                            Rational.valueOf(15), QualityKey, 1.0f, KeyFrameIntervalKey, 15 * 60),
                    new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, "black", FrameRateKey, Rational.valueOf(30)),
                    null, file, methodName);
            screenRecorder.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (AWTException e) {
            throw new RuntimeException(e);
        }
    }

    // Stop record video
    public static void stopRecord() {
        try {
            screenRecorder.stop();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // DateTimeFormatter thread-safe (SimpleDateFormat static thì KHÔNG an toàn khi chạy song song).
    // Có cả mili-giây để 2 luồng chụp cùng giây không ghi đè file của nhau.
    private static final DateTimeFormatter SCREENSHOT_TIME_FORMAT = DateTimeFormatter
            .ofPattern("dd-MM-yyyy HH-mm-ss-SSS");

    /**
     * Chụp trình duyệt của luồng hiện tại, lưu vào SCREENSHOT_PATH.
     *
     * @return file ảnh đã lưu, hoặc null nếu không chụp được
     */
    public static File captureScreenshot(String screenshotName) {
        if (DriverManager.getDriver() == null) {
            return null;
        }
        try {
            File source = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.FILE);
            File theDir = new File(SystemHelper.getCurrentDir() + ConfigData.SCREENSHOT_PATH);
            theDir.mkdirs();
            File target = new File(theDir,
                    screenshotName + "_" + LocalDateTime.now().format(SCREENSHOT_TIME_FORMAT) + ".png");
            FileHandler.copy(source, target);
            LogUtils.info("📸 Screenshot: " + target.getPath() + " | URL: " + DriverManager.getDriver().getCurrentUrl());
            return target;
        } catch (Exception e) {
            LogUtils.warn("Không chụp được screenshot '" + screenshotName + "': " + e.getMessage());
            return null;
        }
    }

}