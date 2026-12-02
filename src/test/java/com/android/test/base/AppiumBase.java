package com.android.test.base;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.net.URL;
import java.time.Duration;

public class AppiumBase {
    protected static AndroidDriver driver;
    private static AppiumDriverLocalService service;
    private static final Logger logger = LoggerFactory.getLogger(AppiumBase.class);

    public static void startAppiumServer() {
        try {
            AppiumServiceBuilder builder = new AppiumServiceBuilder()
                    .withAppiumJS(new File("/usr/local/bin/appium"))
                    .withIPAddress("127.0.0.1")
                    .usingPort(4723);

            service = builder.build();
            service.start();
            logger.info("✓ Appium Server başlatıldı: http://127.0.0.1:4723");
        } catch (Exception e) {
            logger.error("✗ Appium Server başlatılırken hata: " + e.getMessage());
        }
    }

    public static void initializeDriver() {
        try {
            UiAutomator2Options options = new UiAutomator2Options()
                    .setDeviceName("emulator-5554")
                    .setPlatformVersion("31")
                    .setAppPackage("com.android.systemui")
                    .setAppActivity(".Keyguard")
                    .setAutomationName("UiAutomator2")
                    .setNoReset(false)
                    .setFullReset(false)
                    .setScreenRecordingOptions(
                            new UiAutomator2Options.ScreenRecordingOptions()
                                    .withVideoQuality("high")
                                    .withVideoFps(30)
                                    .withVideoCodec("mpeg4")
                                    .withVideoSize("1280x720")
                    );

            driver = new AndroidDriver(new URL("http://127.0.0.1:4723/wd/hub"), options);
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
            logger.info("✓ Android Driver başlatıldı - Device: emulator-5554");
        } catch (Exception e) {
            logger.error("✗ Driver başlatılırken hata: " + e.getMessage());
        }
    }

    public static void tearDown() {
        try {
            if (driver != null) {
                driver.quit();
                logger.info("✓ Driver kapatıldı");
            }
            if (service != null && service.isRunning()) {
                service.stop();
                logger.info("✓ Appium Server durduruldu");
            }
        } catch (Exception e) {
            logger.error("✗ Cleanup sırasında hata: " + e.getMessage());
        }
    }

    public static AndroidDriver getDriver() {
        return driver;
    }
}
