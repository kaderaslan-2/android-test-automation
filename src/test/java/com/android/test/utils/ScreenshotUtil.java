package com.android.test.utils;

import io.appium.java_client.android.AndroidDriver;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.OutputType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotUtil {
    private static final Logger logger = LoggerFactory.getLogger(ScreenshotUtil.class);
    private static final String SCREENSHOTS_DIR = "reports/screenshots/";

    static {
        new File(SCREENSHOTS_DIR).mkdirs();
    }

    public static void takeScreenshot(AndroidDriver driver, String testName, String stepName) {
        try {
            File screenshot = driver.getScreenshotAs(OutputType.FILE);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HHmmss"));
            String filename = testName + "_" + stepName + "_" + timestamp + ".png";
            String filepath = SCREENSHOTS_DIR + filename;

            FileUtils.copyFile(screenshot, new File(filepath));
            logger.info("✓ Screenshot kaydedildi: " + filepath);
        } catch (Exception e) {
            logger.error("✗ Screenshot alınırken hata: " + e.getMessage());
        }
    }

    public static void takeErrorScreenshot(AndroidDriver driver, String testName) {
        takeScreenshot(driver, testName, "error");
    }
}
