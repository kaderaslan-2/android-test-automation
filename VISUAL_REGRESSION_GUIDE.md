# 📊 Visual Regression Testing Guide - Otel Misafir Tipi Puanları

## 🎯 Nedir Visual Regression Testing?

**Visual Regression Testing (VRT)**, arayüzün tasarımındaki beklenmeyen değişiklikleri otomatik olarak algılayan bir test tekniğidir.

### Kullanım Senaryoları:

✅ **UI tasarım değişikliğini tespit et**
- CSS değişiklikleri
- Layout bozulması
- Font/renk değişikleri

✅ **Cross-browser/cross-device uyumluluğu doğrula**
- Farklı ekran boyutları
- Farklı cihazlar
- Farklı yönelimler (portrait/landscape)

✅ **Regresyon testini otomatikleştir**
- Code deploy öncesi tasarım kontrolü
- Responsive design doğrulaması
- Design spec compliance

---

## 🔄 İş Akışı

```
┌─────────────────────────────────────────────────────────────┐
│                 Visual Regression Testing Flow              │
└─────────────────────────────────────────────────────────────┘

STEP 1: BASELINE OLUŞTUR
  └─→ Test çalıştır → Screenshot al → Baseline/ kayıt et

STEP 2: KODDA DEĞİŞİKLİK YAP
  └─→ CSS/Design güncelle

STEP 3: TEST ÇALIŞTI
  └─→ Test çalıştır → Screenshot al → Actual/ kayıt et

STEP 4: KARŞILAŞTIR
  └─→ Baseline vs Actual → Pixel-level comparison

STEP 5: SONUÇ
  ├─→ ✅ PASS: >95% benzerlik (tasarım OK)
  └─→ ❌ FAIL: <95% benzerlik (tasarımda fark var)
       └─→ Diff image oluştur (kırmızı highlight)
```

---

## 🛠️ Teknik Detaylar

### Pixel-Level Karşılaştırma

```
Baseline Image: 1280x720 px
├─ Pixel(0,0): RGB(255, 100, 50)
├─ Pixel(0,1): RGB(255, 100, 51)
├─ Pixel(0,2): RGB(255, 101, 50)
└─ ... (921.600 pixel)

Actual Image: 1280x720 px
├─ Pixel(0,0): RGB(255, 100, 50)  ✅ MATCH
├─ Pixel(0,1): RGB(255, 100, 51)  ✅ MATCH
├─ Pixel(0,2): RGB(254, 101, 50)  ✅ MATCH (Tolerance: 10)
└─ ... (921.600 pixel)

SIMILARITY = Matching Pixels / Total Pixels
          = 920.000 / 921.600
          = 99.8% ✅ PASS (>95% threshold)
```

### Tolerance Parametreleri

```
Tolerance: 10 (piksel renk farkı)

Çalışır ✅                   Çalışmaz ❌
RGB(255, 100, 50)            RGB(255, 150, 50)
RGB(265, 110, 60) ❌ Hata    RGB(265, 100, 50) ✅ Tolerance içi

Benzerlik Eşiği: 95%
  - 95% = 921.120 pixel match gerekli
  - <95% = FAIL (design değişti!)
```

---

## 📱 Test Edilen Otel Feature

### Konuk Değerlendirmeleri Bölümü

```
┌─────────────────────────────────┐
│   📊 OTEL DETAYLARı             │
├─────────────────────────────────┤
│ Genel Puan: 8.5                 │  ← Overall rating
├─────────────────────────────────┤
│ 👥 Misafir Tipi Puanları        │  ← Traveler Types
│  ├─ 💑 Çiftler: 8.3             │
│  ├─ 👨‍👩‍👧‍👦 Aileler: 8.7         │
│  ├─ 🧑 Yalnız: 8.1              │
│  └─ 👫 Arkadaşlar: 8.4          │
├─────────────────────────────────┤
│ ⭐ Kategori Puanları (Max 3)    │  ← Category ratings
│  ├─ 🏠 Odalar: 8.6              │
│  ├─ 🧹 Temizlik: 8.8            │
│  └─ 📍 Konum: 8.2               │
├─────────────────────────────────┤
│ 💬 Misafir Yorumları            │  ← User comments
│  ├─ ⭐⭐⭐⭐⭐ "Harika otel!"   │
│  ├─ Kaynak: Booking.com         │
│  └─ Tarih: 2 Kasım 2024         │
└─────────────────────────────────┘
```

### Tasarım Kontrolü Yapılan Alanlar

| Alan | Kontrol | Beklenen |
|------|---------|----------|
| **Traveler Types** | Görünürlük | >0 element görünür |
| | Layout | Responsive (480-1024px) |
| | Puan Format | DD,D (örn: 8,3) |
| **Category Ratings** | Max Count | ≤ 3 element |
| | Görünürlük | Boş ise hidden |
| **Text Labels** | Lokalizasyon | TR/EN doğru |
| **Colors/Fonts** | Visual Match | %95+ benzerlik |

---

## 🚀 Çalıştırma

### 1️⃣ Baseline Oluştur (İlk Çalıştırma)

```bash
# Önce emülatörü ve Appium'u başlat
emulator -avd Pixel_4_API_31 &
appium --port 4723 &

# Test çalıştır
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# Baseline'lar oluştu
ls -la reports/baselines/
# hotel_traveler_types_design.png
# hotel_responsive_480px.png
# hotel_responsive_768px.png
# hotel_responsive_1024px.png
```

### 2️⃣ Tasarımda Değişiklik Yap

```bash
# Örneğin: CSS'te puan kutusunun boyutu değişti
# App kodu güncelle
# Recompile et
mvn clean install
```

### 3️⃣ Testleri Tekrar Çalıştır

```bash
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# ÇIKTI:
# ✅ testTravelerTypeRatingsDesignCompliance - PASSED
#    Visual regression testi geçti: Similarity: 96.2% (890100 matching / 921600 total pixels)
```

### 4️⃣ Raporları Görüntüle

```bash
# Allure raporları
mvn allure:serve

# Diff görselleri
ls -la reports/diff/
# hotel_traveler_types_design_diff.png  <- Farkları gösteren red/green

# Actual screenshots
ls -la reports/actual/
# hotel_traveler_types_design.png

# Screenshot comparison
open reports/baseline/hotel_traveler_types_design.png
open reports/actual/hotel_traveler_types_design.png
open reports/diff/hotel_traveler_types_design_diff.png
```

---

## 📊 Rapor Örneği

### JSON Report
```json
{
  "testName": "hotel_traveler_types_design",
  "steps": [
    {
      "name": "VisualRegression",
      "status": "passed",
      "message": "Visual regression testi geçti: Similarity: 96.2% (890100 matching / 921600 total pixels)"
    }
  ],
  "visualResults": [
    {
      "testName": "hotel_traveler_types_design",
      "passed": true,
      "similarity": 0.962,
      "matchingPixels": 890100,
      "totalPixels": 921600,
      "diffImage": "reports/diff/hotel_traveler_types_design_diff.png",
      "baselineImage": "reports/baselines/hotel_traveler_types_design.png",
      "actualImage": "reports/actual/hotel_traveler_types_design.png"
    }
  ]
}
```

### Allure Report
```
Test: testTravelerTypeRatingsDesignCompliance
├─ Status: ✅ PASSED
├─ Duration: 12.5s
├─ Attachments:
│  ├─ screenshots/hotel_traveler_types.png
│  ├─ diff/hotel_traveler_types_design_diff.png
│  └─ videos/hotel_traveler_types_design_success.mp4
└─ Steps:
   ├─ Recording → PASSED
   ├─ Navigation → PASSED
   ├─ Verification → PASSED
   ├─ Validation → PASSED
   ├─ Screenshot → PASSED
   ├─ VisualRegression → PASSED
   ├─ CategoryRatings → PASSED
   ├─ ResponsiveDesign → PASSED
   └─ Recording (stop) → PASSED
```

---

## 🔄 Baseline Güncelleme

Tasarım intentionally değiştiğinde baseline'ları güncelle:

```bash
# 1. Eski baseline'ları temizle
rm -rf reports/baselines/*

# 2. Testleri çalıştır (yeni baseline oluştur)
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# 3. Yeni baseline'ları kontrol et
ls -la reports/baselines/

# 4. Git'e commit et
git add reports/baselines/
git commit -m "Update visual regression baselines after design changes"
```

---

## ⚙️ Konfigürasyon

### VisualRegressionUtil.java Parametreleri

```java
// Similarity eşiğini değiştir
private static final double SIMILARITY_THRESHOLD = 0.95; // 95%

// Tolerance'ı artır (daha az hassas)
private static final int TOLERANCE = 10; // 0-255 RGB aralığında

// Renk toleransı hesaplaması
private static boolean pixelsMatch(int pixel1, int pixel2, int tolerance) {
    int r1 = (pixel1 >> 16) & 0xFF;
    int g1 = (pixel1 >> 8) & 0xFF;
    int b1 = pixel1 & 0xFF;

    int r2 = (pixel2 >> 16) & 0xFF;
    int g2 = (pixel2 >> 8) & 0xFF;
    int b2 = pixel2 & 0xFF;

    // tolerance içinde mi?
    return Math.abs(r1 - r2) <= tolerance &&
           Math.abs(g1 - g2) <= tolerance &&
           Math.abs(b1 - b2) <= tolerance;
}
```

---

## 🐛 Sorun Giderme

### Test FAIL oluyor

**Durum:** "Similarity: 85% < 95% threshold"

**Çözüm:**
1. `reports/diff/` klasörüne bak
2. Kırmızı alanları gözlemle
3. Intentional mi?
   - **Evet:** Baseline'ı güncelle
   - **Hayır:** Bug mi kontrol et

```bash
# Diff görseli aç
open reports/diff/hotel_traveler_types_design_diff.png

# Baseline vs Actual karşılaştır
diff reports/baselines/hotel_traveler_types_design.png reports/actual/hotel_traveler_types_design.png
```

### Screenshot Alınamıyor

**Durum:** "Failed to read images"

**Çözüm:**
```bash
# 1. Emülatör çalışıyor mu?
adb devices
# device-id  device

# 2. Appium çalışıyor mu?
curl http://127.0.0.1:4723/wd/hub/status

# 3. Reports klasörü yazılabilir mi?
ls -ld reports/
# drwxr-xr-x  ... reports
```

### Responsive Test Başarısız

**Durum:** "Traveler type section visible at width 768 - FALSE"

**Çözüm:**
```bash
# Emülatörün ekran boyutu kontrol et
adb shell wm size

# Ayarla
adb shell wm size 768x1024

# Testleri tekrar çalıştır
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression
```

---

## 📚 Best Practices

### ✅ DO's

- ✅ Baseline'ları git'te saklayın
- ✅ PR açarken diff görselleri kontrol edin
- ✅ Tolerance'ı ihtiyaca göre ayarlayın
- ✅ Screenshot'ları detaylı isimle kaydedin
- ✅ Responsive testler için çoklu breakpoint kullanın

### ❌ DON'Ts

- ❌ Baseline'ları manuel olarak edit meyin
- ❌ Tolerance'ı çok yüksek ayarlamayın (testi işe yaramaz hale getirir)
- ❌ Screenshot almadan başarısız test rapor etmeyin
- ❌ Boş tolerance'ta (tolerance=0) hassas arayüzler test etmeyin
- ❌ Animated UI elemanları test etmeyin (hareket ettiğinden diff oluşur)

---

## 🎓 Öğrenme Kaynakları

- **Visual Regression Testing:** https://www.lambdatest.com/blog/visual-regression-testing/
- **Pixel-Perfect Testing:** https://www.browserstack.com/blog/pixel-perfect-testing/
- **Responsive Testing:** https://www.smashingmagazine.com/2015/11/modern-responsive-web-design-flow/

---

**Son Güncelleme:** 2026-12-02 | **Versiyon:** 1.0 ✨
