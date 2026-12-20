package com.phongnguyen.frameworks.helpers;

import static org.monte.media.VideoFormatKeys.DepthKey;
import static org.monte.media.VideoFormatKeys.ENCODING_AVI_MJPG;
import static org.monte.media.VideoFormatKeys.EncodingKey;
import static org.monte.media.VideoFormatKeys.FrameRateKey;
import static org.monte.media.VideoFormatKeys.HeightKey;
import static org.monte.media.VideoFormatKeys.MediaTypeKey;
import static org.monte.media.VideoFormatKeys.QualityKey;
import static org.monte.media.VideoFormatKeys.WidthKey;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.imageio.ImageIO;

import org.monte.media.Format;
import org.monte.media.FormatKeys.MediaType;
import org.monte.media.avi.AVIWriter;
import org.monte.media.math.Rational;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import com.phongnguyen.frameworks.constants.ConfigData;
import com.phongnguyen.frameworks.drivers.DriverManager;
import com.phongnguyen.frameworks.utils.LogUtils;

/**
 * Quay video trình duyệt của TỪNG LUỒNG test, an toàn khi chạy song song và chạy được cả headless.
 * <p>
 * Khác với quay màn hình desktop (Monte ScreenRecorder): khi chạy song song nhiều trình duyệt chồng lên nhau,
 * video desktop không cho biết test nào đang làm gì. Ở đây mỗi luồng có 1 recorder riêng (ThreadLocal),
 * chụp ảnh từ CHÍNH driver của luồng đó theo nhịp VIDEO_FPS rồi ghi thành file AVI (MJPG).
 * <p>
 * Lưu ý: driver cần unhandledPromptBehaviour = IGNORE, nếu không lệnh chụp ảnh lúc đang có alert
 * sẽ khiến trình duyệt tự đóng alert trước khi test kịp xử lý (xem BaseTest).
 */
public class VideoRecorder {

    private static final ThreadLocal<VideoRecorder> CURRENT = new ThreadLocal<>();
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

    private final WebDriver driver;
    private final File file;
    private final int fps;
    private final ScheduledExecutorService scheduler;
    private final long startMillis = System.currentTimeMillis();

    // Chỉ được truy cập từ luồng của scheduler (và lúc close sau khi scheduler đã dừng hẳn)
    private AVIWriter writer;
    private int track;
    private int width;
    private int height;
    private long lastFrameIndex = -1;

    private VideoRecorder(WebDriver driver, File file, int fps) {
        this.driver = driver;
        this.file = file;
        this.fps = Math.max(1, fps);
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "video-" + file.getName());
            thread.setDaemon(true);
            return thread;
        });
    }

    /** Bắt đầu quay trình duyệt của luồng hiện tại. Không có driver thì bỏ qua. */
    public static void start(String videoName) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            return;
        }
        stop();
        File folder = new File(SystemHelper.getCurrentDir() + ConfigData.VIDEO_RECORD_PATH);
        folder.mkdirs();
        File file = new File(folder, sanitize(videoName) + "_" + LocalDateTime.now().format(TIME_FORMAT) + ".avi");

        VideoRecorder recorder = new VideoRecorder(driver, file, ConfigData.VIDEO_FPS);
        CURRENT.set(recorder);
        recorder.scheduler.scheduleAtFixedRate(recorder::captureFrame, 0, 1000L / recorder.fps, TimeUnit.MILLISECONDS);
        LogUtils.info("🎥 Bắt đầu quay video: " + file.getName());
    }

    /**
     * Dừng quay của luồng hiện tại và đóng file.
     *
     * @return file video, hoặc null nếu không quay / chưa có khung hình nào
     */
    public static File stop() {
        VideoRecorder recorder = CURRENT.get();
        CURRENT.remove();
        if (recorder == null) {
            return null;
        }
        return recorder.finish();
    }

    public static boolean isRecording() {
        return CURRENT.get() != null;
    }

    private File finish() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        if (writer == null) {
            return null;
        }
        try {
            writer.close();
            LogUtils.info("🎥 Đã lưu video: " + file.getPath());
            return file;
        } catch (IOException e) {
            LogUtils.warn("Không đóng được file video " + file.getName() + ": " + e.getMessage());
            return null;
        }
    }

    private void captureFrame() {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(png));
            if (source == null) {
                return;
            }
            if (writer == null) {
                openWriter(source);
            }
            // Thời lượng của khung = số nhịp đã trôi qua, để video chạy đúng thời gian thực
            // kể cả khi có lần chụp bị chậm hoặc bị bỏ qua (trang đang tải, đang có alert...)
            long frameIndex = (System.currentTimeMillis() - startMillis) * fps / 1000;
            long duration = Math.max(1, frameIndex - lastFrameIndex);
            lastFrameIndex = Math.max(frameIndex, lastFrameIndex + 1);
            writer.write(track, scale(source), duration);
        } catch (Exception e) {
            // Chụp hụt 1 khung (đang chuyển trang, có alert, driver vừa đóng...) thì bỏ qua khung đó
            LogUtils.debug("Bỏ qua 1 khung hình video: " + e.getMessage());
        }
    }

    private void openWriter(BufferedImage firstFrame) throws IOException {
        double scale = ConfigData.VIDEO_SCALE <= 0 ? 1 : ConfigData.VIDEO_SCALE;
        // MJPG cần kích thước chẵn
        width = Math.max(2, ((int) (firstFrame.getWidth() * scale)) & ~1);
        height = Math.max(2, ((int) (firstFrame.getHeight() * scale)) & ~1);
        writer = new AVIWriter(file);
        track = writer.addTrack(new Format(MediaTypeKey, MediaType.VIDEO, EncodingKey, ENCODING_AVI_MJPG,
                FrameRateKey, new Rational(fps, 1), WidthKey, width, HeightKey, height, DepthKey, 24,
                QualityKey, 0.7f));
    }

    /** Vẽ khung hình về đúng kích thước cố định của video (kích thước cửa sổ có thể đổi giữa chừng). */
    private BufferedImage scale(BufferedImage source) {
        BufferedImage frame = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = frame.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        graphics.drawImage(source, 0, 0, width, height, null);
        graphics.dispose();
        return frame;
    }

    private static String sanitize(String name) {
        return name == null ? "video" : name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
