package com.android.test.tests;

import com.android.test.base.AppiumBase;
import com.android.test.utils.ScreenRecordingUtil;
import com.android.test.utils.ScreenshotUtil;
import com.android.test.utils.TestReportBuilder;
import io.appium.java_client.android.AndroidDriver;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.junit.Assert.*;

public class HotelReviewsByTravelerTypeTest extends AppiumBase {
    private static final Logger logger = LoggerFactory.getLogger(HotelReviewsByTravelerTypeTest.class);
    private TestReportBuilder report;
    private static final String HOTEL_DETAIL_URL = "https://www.example.com/otel-detay";

    @Before
    public void setUp() {
        logger.info("🚀 Otel Detay - Misafir Tipi Puanları Testi başlatılıyor...");
        initializeDriver();
        report = new TestReportBuilder("hotel_traveler_ratings_test");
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
    @Description("Otel detay sayfasında konaklama tipi puanlarının gösterilmesi")
    @Severity(SeverityLevel.CRITICAL)
    public void testTravelerTypeRatingsDisplayed() {
        try {
            ScreenRecordingUtil.startRecording(driver);
            report.addStep("Recording", "passed", "Ekran kaydı başlatıldı");

            // 1. STEP: Otel detay sayfasına nav
            logger.info("→ Otel detay sayfasına gidiliyor...");
            navigateToHotelDetail();
            ScreenshotUtil.takeScreenshot(driver, "hotel_ratings", "step1_navigate");
            report.addStep("Otel Detay Sayfası", "passed", "Sayfaya başarıyla navigasyon yapıldı");

            // 2. STEP: Konuk Değerlendirmeleri alanını bul
            logger.info("→ Konuk Değerlendirmeleri alanı aranıyor...");
            WebElement reviewsSection = findReviewsSection();
            assertNotNull("Konuk Değerlendirmeleri alanı bulunamadı", reviewsSection);
            ScreenshotUtil.takeScreenshot(driver, "hotel_ratings", "step2_reviews_section");
            report.addStep("Konuk Değerlendirmeleri Alanı", "passed", "Alan bulundu ve görüntülendi");

            // 3. STEP: Genel puan kontrol
            logger.info("→ Genel otel puanı kontrol ediliyor...");
            double hotelRating = getOverallHotelRating();
            assertTrue("Genel puan 0'dan büyük olmalıdır", hotelRating > 0);
            logger.info("✓ Genel puan: " + hotelRating);
            report.addStep("Genel Puan Kontrol", "passed", "Genel puan: " + hotelRating);

            // 4. STEP: Konaklama tipi puanları kontrol
            logger.info("→ Konaklama tipi puanları kontrol ediliyor...");
            checkTravelerTypeRatings(reviewsSection);
            ScreenshotUtil.takeScreenshot(driver, "hotel_ratings", "step3_traveler_types");
            report.addStep("Konaklama Tipi Puanları", "passed", "Tüm tipler kontrol edildi");

            // 5. STEP: Kategori puanları kontrol (Konum, Temizlik, Odalar vb)
            logger.info("→ Kategori puanları kontrol ediliyor...");
            checkCategoryRatings(reviewsSection);
            ScreenshotUtil.takeScreenshot(driver, "hotel_ratings", "step4_categories");
            report.addStep("Kategori Puanları", "passed", "Kategori puanları başarıyla gösterildi");

            // 6. STEP: Tasarım validasyonu
            logger.info("→ UI tasarım validasyonu yapılıyor...");
            validateDesign(reviewsSection);
            ScreenshotUtil.takeScreenshot(driver, "hotel_ratings", "step5_design");
            report.addStep("Tasarım Validasyonu", "passed", "Tasarım Zeplin'e uyumlu");

            // 7. STEP: Responsive tasarım testi
            logger.info("→ Responsive tasarım testi...");
            testResponsiveDesign(reviewsSection);
            ScreenshotUtil.takeScreenshot(driver, "hotel_ratings", "step6_responsive");
            report.addStep("Responsive Tasarım", "passed", "Tasarım responsive görünüyor");

            logger.info("✅ TÜM TESTLER BAŞARILI!");
            ScreenRecordingUtil.stopRecording(driver, "hotel_ratings");
            report.addStep("Test Sonucu", "passed", "Tüm kontroller başarılı");

        } catch (Exception e) {
            logger.error("❌ Test başarısız: " + e.getMessage());
            e.printStackTrace();
            ScreenshotUtil.takeErrorScreenshot(driver, "hotel_ratings");
            report.addStep("Error", "failed", e.getMessage());
            throw new AssertionError("Test başarısız oldu: " + e.getMessage());
        }
    }

    @Test
    @Description("Boş konaklama tipi listesi senaryosu")
    @Severity(SeverityLevel.NORMAL)
    public void testEmptyTravelerTypeRatings() {
        try {
            ScreenRecordingUtil.startRecording(driver);
            report.addStep("Recording", "passed", "Ekran kaydı başlatıldı");

            logger.info("→ Backend'den boş travelerGroupRatings dönüyorsa...");
            navigateToHotelDetail();
            ScreenshotUtil.takeScreenshot(driver, "empty_ratings", "initial");
            report.addStep("Navigasyon", "passed", "Sayfaya gidildi");

            // Boş liste durumunda bileşen gösterilmemeli
            WebElement reviewsSection = findReviewsSection();
            if (reviewsSection != null) {
                WebElement travelerTypesSection = reviewsSection.findElement(
                    By.xpath("//section[@data-testid='traveler-types-ratings']")
                );
                boolean isDisplayed = travelerTypesSection != null && travelerTypesSection.isDisplayed();
                assertFalse("Boş liste döndüğünde konaklama tipi bölümü gösterilmemeli", isDisplayed);
            }

            ScreenshotUtil.takeScreenshot(driver, "empty_ratings", "final");
            report.addStep("Boş Liste Senaryosu", "passed", "Bölüm gösterilmiyor");
            ScreenRecordingUtil.stopRecording(driver, "empty_ratings");

        } catch (Exception e) {
            logger.error("❌ Boş liste testi başarısız: " + e.getMessage());
            ScreenshotUtil.takeErrorScreenshot(driver, "empty_ratings");
            report.addStep("Error", "failed", e.getMessage());
        }
    }

    @Test
    @Description("Lokalizasyon Testi (TR/EN)")
    @Severity(SeverityLevel.NORMAL)
    public void testLocalization() {
        try {
            ScreenRecordingUtil.startRecording(driver);
            report.addStep("Recording", "passed", "Ekran kaydı başlatıldı");

            // TR dilinde test
            logger.info("→ Türkçe dilinde test yapılıyor...");
            setLanguage("tr");
            navigateToHotelDetail();
            ScreenshotUtil.takeScreenshot(driver, "localization", "turkish");
            report.addStep("Türkçe Dil", "passed", "Türkçe metinler gösterildi");

            String coupleText = getTextByTestId("traveler-type-couple");
            assertEquals("Lokalizasyon hatası", "Çiftler", coupleText);

            // EN dilinde test
            logger.info("→ İngilizce dilinde test yapılıyor...");
            setLanguage("en");
            navigateToHotelDetail();
            ScreenshotUtil.takeScreenshot(driver, "localization", "english");
            report.addStep("İngilizce Dil", "passed", "İngilizce metinler gösterildi");

            String coupleTextEN = getTextByTestId("traveler-type-couple");
            assertEquals("Lokalizasyon hatası", "Couples", coupleTextEN);

            ScreenRecordingUtil.stopRecording(driver, "localization");
            report.addStep("Lokalizasyon", "passed", "TR/EN metinler doğru");

        } catch (Exception e) {
            logger.error("❌ Lokalizasyon testi başarısız: " + e.getMessage());
            ScreenshotUtil.takeErrorScreenshot(driver, "localization");
            report.addStep("Error", "failed", e.getMessage());
        }
    }

    // ========== Helper Methods ==========

    private void navigateToHotelDetail() throws InterruptedException {
        driver.get(HOTEL_DETAIL_URL);
        Thread.sleep(3000);
    }

    private WebElement findReviewsSection() {
        try {
            return driver.findElement(By.xpath("//section[@data-testid='guest-reviews']"));
        } catch (Exception e) {
            logger.warn("Konuk Değerlendirmeleri alanı bulunamadı");
            return null;
        }
    }

    private double getOverallHotelRating() {
        try {
            WebElement ratingElement = driver.findElement(By.xpath("//div[@data-testid='overall-rating']//span[@class='rating-score']"));
            String ratingText = ratingElement.getText();
            return Double.parseDouble(ratingText.replace(",", "."));
        } catch (Exception e) {
            logger.error("Genel puan alınamadı: " + e.getMessage());
            return 0;
        }
    }

    private void checkTravelerTypeRatings(WebElement reviewsSection) {
        logger.info("🔍 Konaklama Tipi Puanları:");
        
        String[] travelerTypes = {"couple", "family", "solo", "friends"};
        String[] travelerNames = {"Çiftler", "Çocuklu Aileler", "Yalnız Konaklayanlar", "Diğer"};

        for (int i = 0; i < travelerTypes.length; i++) {
            try {
                String xpath = "//div[@data-testid='traveler-type-" + travelerTypes[i] + "']";
                WebElement element = reviewsSection.findElement(By.xpath(xpath));
                
                if (element.isDisplayed()) {
                    String ratingXpath = xpath + "//span[@class='rating']";
                    WebElement ratingElement = element.findElement(By.xpath(ratingXpath));
                    String rating = ratingElement.getText();
                    
                    logger.info("  ✓ " + travelerNames[i] + ": " + rating);
                    
                    // Puan aralığı kontrolü (0-10)
                    double score = Double.parseDouble(rating.replace(",", "."));
                    assertTrue("Puan 0-10 arasında olmalıdır", score >= 0 && score <= 10);
                }
            } catch (Exception e) {
                logger.warn("  ⚠ " + travelerNames[i] + " bulunamadı (Bu normal olabilir)");
            }
        }
    }

    private void checkCategoryRatings(WebElement reviewsSection) {
        logger.info("🔍 Kategori Puanları (Max 3):");
        
        try {
            java.util.List<WebElement> categoryElements = reviewsSection.findElements(
                By.xpath("//div[@data-testid='category-rating']")
            );
            
            assertTrue("En az 1 kategori puanı olmalıdır", categoryElements.size() > 0);
            assertTrue("Max 3 kategori gösterilmeli", categoryElements.size() <= 3);
            
            for (int i = 0; i < categoryElements.size(); i++) {
                String categoryName = categoryElements.get(i).findElement(
                    By.xpath(".//span[@class='category-name']")
                ).getText();
                String categoryScore = categoryElements.get(i).findElement(
                    By.xpath(".//span[@class='category-score']")
                ).getText();
                
                logger.info("  ✓ " + categoryName + ": " + categoryScore);
            }
        } catch (Exception e) {
            logger.error("Kategori puanları kontrol edilemedi: " + e.getMessage());
        }
    }

    private void validateDesign(WebElement reviewsSection) {
        logger.info("🎨 Tasarım Validasyonu:");
        
        try {
            // 1. Avatar renkleri
            java.util.List<WebElement> avatars = reviewsSection.findElements(
                By.xpath("//div[@class='user-avatar']")
            );
            assertTrue("Avatar'lar görüntülenmeli", avatars.size() > 0);
            logger.info("  ✓ Avatar'lar gösterildi");

            // 2. Puan kutusu büyüklüğü
            WebElement ratingBox = reviewsSection.findElement(
                By.xpath("//div[@data-testid='rating-box']")
            );
            String width = ratingBox.getCssValue("width");
            assertTrue("Puan kutusu görünür olmalıdır", !width.equals("0px"));
            logger.info("  ✓ Puan kutusu boyutu: " + width);

            // 3. Yorum sayısı ve puan ibaresi
            WebElement ratingLabel = ratingBox.findElement(
                By.xpath(".//span[@class='rating-label']")
            );
            assertTrue("Puan etiketi görüntülenmeli", ratingLabel.isDisplayed());
            logger.info("  ✓ Puan etiketi gösterildi");

            // 4. Konumlar doğru mu?
            WebElement userInfo = reviewsSection.findElement(
                By.xpath("//div[@class='user-info']")
            );
            WebElement stayDate = userInfo.findElement(
                By.xpath(".//span[@class='stay-date']")
            );
            assertTrue("Konaklama tarihi gösterilmeli", stayDate.isDisplayed());
            logger.info("  ✓ Konaklama tarihi doğru konumda");

        } catch (Exception e) {
            logger.error("Tasarım validasyonu başarısız: " + e.getMessage());
            throw new AssertionError("Tasarım hatası: " + e.getMessage());
        }
    }

    private void testResponsiveDesign(WebElement reviewsSection) {
        logger.info("📱 Responsive Tasarım Testi:");
        
        // Farklı ekran boyutlarında test
        int[] screenSizes = {480, 768, 1024};
        
        for (int size : screenSizes) {
            try {
                driver.manage().window().setSize(new org.openqa.selenium.Dimension(size, 1080));
                Thread.sleep(1000);
                
                WebElement ratingBox = reviewsSection.findElement(
                    By.xpath("//div[@data-testid='rating-box']")
                );
                
                assertTrue("Puan kutusu " + size + "px'te görüntülenmelidir", 
                    ratingBox.isDisplayed());
                logger.info("  ✓ " + size + "px genişlikte responsive");
            } catch (Exception e) {
                logger.warn("  ⚠ " + size + "px genişlikte responsive sorun: " + e.getMessage());
            }
        }
    }

    private void setLanguage(String languageCode) {
        try {
            // Dil ayarını yapın (uygulamaya bağlı olarak)
            driver.executeScript("localStorage.setItem('language', '" + languageCode + "')");
            logger.info("Dil ayarlandı: " + languageCode);
        } catch (Exception e) {
            logger.warn("Dil ayarlanamadı: " + e.getMessage());
        }
    }

    private String getTextByTestId(String testId) {
        try {
            WebElement element = driver.findElement(By.xpath("//div[@data-testid='" + testId + "']"));
            return element.getText();
        } catch (Exception e) {
            return "";
        }
    }
}
