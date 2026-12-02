# Android Test Automation (Java)

Appium + JUnit + Allure Reports ile Android uygulamalarının otomatik test edilmesi, ekran kaydı ve rapor oluşturma sistemi.

## 🎯 Özellikler

- 📱 Appium + Java Client
- 🧪 JUnit 4 Test Framework
- 📊 Allure Reports
- 🎥 Ekran Kaydı (MP4)
- 📸 Screenshot (PNG)
- 📈 JSON Test Reports
- ⚙️ GitHub Actions CI/CD

## 🛠️ Teknolojiler

- **Language**: Java 11+
- **Build**: Maven
- **Testing**: JUnit 4
- **Mobile**: Appium + UiAutomator2
- **Reporting**: Allure Reports
- **CI/CD**: GitHub Actions

## 📋 Gereksinimler

- Java 11+
- Maven 3.6+
- Appium
- Android SDK
- Emülatör

## 🚀 Kurulum

```bash
mvn clean install
```

## 🧪 Testleri Çalıştırma

```bash
# Tüm testleri çalıştır
mvn test

# Belirli test class'ını çalıştır
mvn test -Dtest=AndroidExampleTest

# Allure raporu oluştur
mvn allure:report

# Allure raporu görüntüle
mvn allure:serve
```

## 📂 Proje Yapısı

```
src/test/java/com/android/test/
├── base/
│   └── AppiumBase.java           # Appium setup
├── tests/
│   └── AndroidExampleTest.java   # Örnek testler
└── utils/
    ├── ScreenRecordingUtil.java  # Video kaydı
    ├── ScreenshotUtil.java       # Screenshot
    └── TestReportBuilder.java    # JSON rapor
```

## 📊 Raporlar

- `target/allure-results/` - Allure rapor verileri
- `reports/screenshots/` - Test screenshot'ları
- `reports/videos/` - Video kayıtları
- `reports/` - JSON test raporları

## 🔗 Allure Reports

```bash
# Allure raporu görüntüle (tarayıcıda)
mvn allure:serve
```

## 🚀 GitHub Actions

Push yaptığında otomatik olarak:
1. Java environment setup
2. Android emulator başlatma
3. Appium server başlatma
4. JUnit testleri çalıştırma
5. Allure raporu oluşturma
6. Artifacts'e yükleme
7. PR'ye yorum yapma

## 📝 Yeni Test Yazma

```java
public class MyTest extends AppiumBase {
    private TestReportBuilder report;

    @Before
    public void setUp() {
        initializeDriver();
        report = new TestReportBuilder("my_test");
    }

    @Test
    @Description("Test açıklaması")
    @Severity(SeverityLevel.CRITICAL)
    public void myTestCase() {
        try {
            ScreenRecordingUtil.startRecording(driver);
            ScreenshotUtil.takeScreenshot(driver, "test", "step1");
            
            // Test logic
            
            ScreenRecordingUtil.stopRecording(driver, "test");
        } catch (Exception e) {
            ScreenshotUtil.takeErrorScreenshot(driver, "test");
            throw e;
        }
    }
}
```
