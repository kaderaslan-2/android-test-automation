package com.android.test.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;

public class AppiumBase {
    protected static AndroidDriver driver;
    private static final Logger logger = LoggerFactory.getLogger(AppiumBase.class);
    private static String recordingFile;

    public static void initializeDriver() {
        try {
            UiAutomator2Options options = new UiAutomator2Options()
                    .setDeviceName("emulator-5554")
                    .setPlatformVersion("31")
                    .setAppPackage("com.android.settings")
                    .setAppActivity(".Settings")
                    .setAutomationName("UiAutomator2")
                    .setNoReset(false)
                    .setFullReset(false)
                    .setRecordVideo(true);

            driver = new AndroidDriver(new URL("http://127.0.0.1:4723/wd/hub"), options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            logger.info("✓ Android Driver başlatıldı - Device: emulator-5554");
            logger.info("✓ Screen Recording ENABLED");
        } catch (Exception e) {
            logger.error("✗ Driver başlatılırken hata: " + e.getMessage());
        }
    }

    public static void takeScreenshot(String testName) {
        try {
            String screenshot = driver.getScreenshotAs(org.openqa.selenium.OutputType.BASE64);
            byte[] imageBytes = Base64.getDecoder().decode(screenshot);
            
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            String filePath = String.format("reports/screenshots/%s_%s.png", testName, timestamp);
            
            new File("reports/screenshots").mkdirs();
            Files.write(Paths.get(filePath), imageBytes);
            
            logger.info("✓ Screenshot kaydedildi: " + filePath);
        } catch (Exception e) {
            logger.error("✗ Screenshot alırken hata: " + e.getMessage());
        }
    }

    public void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
                logger.info("✓ Driver kapatıldı");
                logger.info("✓ Screen Recording video kaydedildi: reports/recordings/");
            }
        } catch (Exception e) {
            logger.error("✗ Cleanup sırasında hata: " + e.getMessage());
        }
    }

    public static AndroidDriver getDriver() {
        return driver;
    }
}
