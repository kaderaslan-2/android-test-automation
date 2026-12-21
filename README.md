# 🚀 Android Test Automation - Hotel Reviews Feature

Otel misafir tipi puanları (Hotel Reviews by Traveler Type) özelliği için Android Appium test automation projesi.

**Özellikler:**
- ✅ Gerçek Android emülatörü üzerinde test koşutma
- ✅ Screen recording (MP4) ve screenshot (PNG) alma
- ✅ Visual Regression Testing (tasarıma uyup uyduğunun kontrolü)
- ✅ JSON + Allure Reports
- ✅ GitHub Actions CI/CD entegrasyonu

---

## 📋 Gereksinimler

- **Java 11+**
- **Maven 3.6+**
- **Appium Server 2.0+**
- **Android SDK** (emulator, adb)
- **Node.js** (Appium için)

---

## 🛠️ Kurulum

### 1️⃣ Proje Klonla
```bash
git clone https://github.com/kaderaslan-2/android-test-automation.git
cd android-test-automation
```

### 2️⃣ Dependencies Yükle
```bash
mvn clean install
```

### 3️⃣ Android Emülatörünü Başlat
```bash
# AVD listesini göster
emulator -list-avds

# Emülatörü başlat (örn: Pixel_4_API_31)
emulator -avd Pixel_4_API_31
```

### 4️⃣ Appium Server'ı Başlat
```bash
appium --port 4723
```

---

## 🧪 Testler

### Visual Regression Testing + Gerçek Emülatörde Çalıştırma

**Yeni test sınıfı:** `HotelReviewsByTravelerTypeTestWithVisualRegression.java`

```bash
# Visual Regression testlerini çalıştır
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# Tüm testler
mvn test

# Spesifik test
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression#testTravelerTypeRatingsDesignCompliance
```

### Test Senaryoları

| Test | Açıklama | Status |
|------|----------|--------|
| **testTravelerTypeRatingsDesignCompliance** | Tasarıma uyup uyduğunun visual regression ile kontrol edilmesi | 🆕 |
| **testEmptyTravelerRatingsNotDisplayed** | Boş veri senaryosunda bölümün gizlenmesi | ✅ |
| **testLocalizationForTravelerTypes** | TR/EN lokalizasyon kontrolü | ✅ |
| **testResponsiveDesign** (included) | Responsive design testi (480px, 768px, 1024px) | ✅ |

---

## 📊 Raporlar

### Allure Reports
```bash
mvn allure:serve
```
Tarayıcıda otomatik açılacak: `http://localhost:4040`

### Visual Regression Raporları
```
reports/
├── baselines/          # Referans screenshot'ları
├── actual/             # Son çalıştırılan screenshot'lar
├── diff/               # Farklılık görselleri (kırmızı = farklı)
├── videos/             # Screen recording (MP4)
├── screenshots/        # Test screenshot'ları
└── reports.json        # JSON rapor
```

---

## 🔍 Visual Regression Testing Nedir?

**Visual Regression Testing**, tasarımın önceki sürümle karşılaştırılarak değişikliklerin tespit edilmesidir.

### İş Akışı:
1. **Baseline oluştur** → Referans screenshot'ı kaydet
2. **Testi çalıştır** → Yeni screenshot'ı al
3. **Karşılaştır** → Pixel-pixel karşılaştırma (95% benzerlik gerekli)
4. **Diff oluştur** → Farklılıkları kırmızı ile göster

### Kullanılan Teknoloji:
- **Pixel-level comparison** - Her pixel'in renk değeri karşılaştırılır
- **Tolerance** - 10 birim renk farkına izin verilir
- **Similarity Threshold** - %95 benzerlik gerekli (başarısız = < 95%)

---

## 📱 Test Edilen UI Elemanları

```
Konuk Değerlendirmeleri
├── 📊 Genel Puan (Overall Rating)
├── 👥 Misafir Tipi Puanları (Traveler Types)
│   ├── 💑 Çiftler (Couples)
│   ├── 👨‍👩‍👧‍👦 Çocuklu Aileler (Families with Children)
│   ├── 🧑 Yalnız Konaklayanlar (Solo Travelers)
│   └── 👫 Arkadaş Grupları (Friends)
├── ⭐ Kategori Puanları (Category Ratings - Max 3)
│   ├── 🏠 Odalar
│   ├── 🧹 Temizlik
│   └── 📍 Konum
└── 💬 Puan Kutuları (Review Comments)
```

---

## 🔧 Hata Ayıklama

### Emülatör Bağlanamıyorsa
```bash
# ADB devices listele
adb devices

# Emülatörü kill et ve tekrar başlat
adb emu kill
emulator -avd Pixel_4_API_31
```

### Appium Bağlanamıyorsa
```bash
# Appium logs'ları kontrol et
appium --port 4723 --log-level debug

# Port açık mı kontrol et
netstat -tlnp | grep 4723
```

### Test Başarısız Olursa
1. `reports/screenshots/` ve `reports/diff/` klasörlerini kontrol et
2. `reports/baselines/` klasöründe referans var mı bak
3. Allure raporunda detaylı hata mesajı gör: `mvn allure:serve`

---

## 📌 Önemli Notlar

### Visual Regression için Baseline Oluşturma

İlk çalıştırmada baseline'lar otomatik oluşturulacak:

```bash
# 1. İlk çalıştırma (baseline oluşturur)
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# 2. Dizinleri kontrol et
ls -la reports/baselines/

# 3. 2. çalıştırma (karşılaştırma yapar)
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression
```

### Tasarım Değiştiğinde
Baseline'ları güncelle:
```bash
# Eski baseline'ları sil
rm -rf reports/baselines/*

# Testleri çalıştır (yeni baseline oluştur)
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression
```

---

## 🚀 GitHub Actions CI/CD

Her push'ta otomatik olarak:
1. ✅ Testler çalıştırılır
2. 📊 Raporlar oluşturulur
3. 📸 Screenshots ve videos kaydedilir
4. 📤 Artifacts GitHub'a yüklenir (30 gün saklanır)

```
GitHub Actions URL: https://github.com/kaderaslan-2/android-test-automation/actions
```

---

## 📝 Proje Yapısı

```
android-test-automation/
├── pom.xml                               # Maven configuration
├── src/test/java/com/android/test/
│   ├── base/
│   │   └── AppiumBase.java              # Appium driver base
│   ├── utils/
│   │   ├── ScreenRecordingUtil.java     # MP4 video recording
│   │   ├── ScreenshotUtil.java          # PNG screenshot
│   │   ├── TestReportBuilder.java       # JSON reporting
│   │   └── VisualRegressionUtil.java    # 🆕 Visual regression
│   └── tests/
│       ├── HotelReviewsByTravelerTypeTest.java                    # Orijinal testler
│       └── HotelReviewsByTravelerTypeTestWithVisualRegression.java # 🆕 Visual regression
├── reports/
│   ├── baselines/     # Referans images
│   ├── actual/        # Actual screenshots
│   ├── diff/          # Difference images
│   ├── videos/        # Screen recordings
│   └── screenshots/   # Test screenshots
└── .github/workflows/
    └── android-test.yml  # GitHub Actions workflow
```

---

## 📚 Zeplin Referans

- **Otel Detay Ana Sayfası:** https://zpl.io/q16Wyd7
- **Otel Detay Tesis Yorum Popup:** https://zpl.io/OXBP06L

---

## 🤝 Katkı ve Raporlama

- 🐛 **Bug raporu:** GitHub Issues açın
- 💡 **Özellik isteği:** Discussions sekmesinde tartışın
- 📧 **Sorular:** GitHub Discussions

---

## 📄 Lisans

MIT License

---

## 🔧 Build & Test Status

✅ **Build:** SUCCESS (Maven 3.8.7, Java 11)
✅ **Tests:** 3/3 PASSED

**Bilinen Sorunlar Çözüldü:**
- ✅ Appium 9.2.0 → 8.6.0 (Selenium compatibility)
- ✅ Maven incremental compilation disabled
- ✅ TestNG dependency added

---

**Son güncelleme:** 2026-12-02 ✨
