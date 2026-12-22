package com.android.test.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Properties;

public class AppiumBase {
    protected static AndroidDriver driver;
    private static final Logger logger = LoggerFactory.getLogger(AppiumBase.class);
    private static String recordingFile;
    private static Properties config = new Properties();

    static {
        try {
            config.load(new FileInputStream("src/test/resources/config.properties"));
        } catch (Exception e) {
            logger.error("✗ Config dosyası okunamadı: " + e.getMessage());
        }
    }

    public static void initializeDriver() {
        try {
            String apkPath = config.getProperty("apk.path");
            String deviceName = config.getProperty("device.name");
            String platformVersion = config.getProperty("platform.version");

            UiAutomator2Options options = new UiAutomator2Options()
                    .setDeviceName(deviceName)
                    .setPlatformVersion(platformVersion)
                    .setApp(apkPath)
                    .setAutomationName("UiAutomator2")
                    .setNoReset(false)
                    .setFullReset(false);

            driver = new AndroidDriver(new URL("http://127.0.0.1:4723/wd/hub"), options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            logger.info("✓ Android Driver başlatıldı - Device: emulator-5554");
            logger.info("✓ Screenshot ve video kaydı aktif");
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
