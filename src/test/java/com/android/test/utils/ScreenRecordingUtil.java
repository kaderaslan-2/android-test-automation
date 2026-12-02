package com.android.test.utils;

import io.appium.java_client.android.AndroidDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenRecordingUtil {
    private static final Logger logger = LoggerFactory.getLogger(ScreenRecordingUtil.class);
    private static final String VIDEOS_DIR = "reports/videos/";
    private static boolean recordingStarted = false;

    static {
        new File(VIDEOS_DIR).mkdirs();
    }

    public static void startRecording(AndroidDriver driver) {
        try {
            driver.startRecordingScreen();
            recordingStarted = true;
            logger.info("🎥 Ekran kaydı başlatıldı");
        } catch (Exception e) {
            logger.error("✗ Ekran kaydı başlatılamadı: " + e.getMessage());
        }
    }

    public static void stopRecording(AndroidDriver driver, String testName) {
        try {
            if (!recordingStarted) {
                logger.warn("⚠ Kayıt başlatılmamış");
                return;
            }

            String videoBase64 = driver.stopRecordingScreen();
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
            String filename = testName + "_" + timestamp + ".mp4";
            String filepath = VIDEOS_DIR + filename;

            byte[] videoBytes = java.util.Base64.getDecoder().decode(videoBase64);
            Files.write(Paths.get(filepath), videoBytes);

            recordingStarted = false;
            logger.info("✓ Video kaydedildi: " + filepath);
        } catch (Exception e) {
            logger.error("✗ Video kaydedilirken hata: " + e.getMessage());
        }
    }
}
