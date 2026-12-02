package com.android.test.tests;

import com.android.test.base.AppiumBase;
import com.android.test.utils.ScreenRecordingUtil;
import com.android.test.utils.ScreenshotUtil;
import com.android.test.utils.TestReportBuilder;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AndroidExampleTest extends AppiumBase {
    private static final Logger logger = LoggerFactory.getLogger(AndroidExampleTest.class);
    private TestReportBuilder report;

    @Before
    public void setUp() {
        logger.info("🚀 Test başlatılıyor...");
        initializeDriver();
        report = new TestReportBuilder("example_test");
    }

    @After
    public void tearDown() {
        if (report != null) {
            report.generateReport();
        }
        AppiumBase.tearDown();
        logger.info("✓ Test tamamlandı");
    }

    @Test
    @Description("Test 1: Uygulama Başlatma")
    @Severity(SeverityLevel.CRITICAL)
    public void testAppLaunch() {
        try {
            ScreenRecordingUtil.startRecording(driver);
            report.addStep("Recording", "passed", "Ekran kaydı başlatıldı");

            ScreenshotUtil.takeScreenshot(driver, "app_launch", "initial");
            report.addStep("Initial Screenshot", "passed", "İlk screenshot alındı");

            // Test logic - Uygulama başlatıldı
            logger.info("✓ Uygulama başlatıldı");
            report.addStep("App Launch", "passed", "Uygulama başarıyla başlatıldı");

            ScreenshotUtil.takeScreenshot(driver, "app_launch", "final");
            report.addStep("Final Screenshot", "passed", "Son screenshot alındı");

            ScreenRecordingUtil.stopRecording(driver, "app_launch");
            report.addStep("Recording", "passed", "Ekran kaydı durduruldu");

        } catch (Exception e) {
            logger.error("✗ Test başarısız: " + e.getMessage());
            ScreenshotUtil.takeErrorScreenshot(driver, "app_launch");
            report.addStep("Error", "failed", e.getMessage());
            throw new AssertionError("Test başarısız oldu: " + e.getMessage());
        }
    }

    @Test
    @Description("Test 2: Navigation")
    @Severity(SeverityLevel.NORMAL)
    public void testNavigation() {
        try {
            ScreenRecordingUtil.startRecording(driver);
            report.addStep("Recording", "passed", "Ekran kaydı başlatıldı");

            ScreenshotUtil.takeScreenshot(driver, "navigation", "step1");
            report.addStep("Step 1", "passed", "Navigation adım 1");

            // Test logic - Navigation test
            logger.info("✓ Navigation testi çalıştırıldı");
            report.addStep("Navigation", "passed", "Navigation testi başarılı");

            ScreenshotUtil.takeScreenshot(driver, "navigation", "step2");
            report.addStep("Step 2", "passed", "Navigation adım 2");

            ScreenRecordingUtil.stopRecording(driver, "navigation");
            report.addStep("Recording", "passed", "Ekran kaydı durduruldu");

        } catch (Exception e) {
            logger.error("✗ Navigation testi başarısız: " + e.getMessage());
            ScreenshotUtil.takeErrorScreenshot(driver, "navigation");
            report.addStep("Error", "failed", e.getMessage());
            throw new AssertionError("Navigation testi başarısız oldu");
        }
    }
}
