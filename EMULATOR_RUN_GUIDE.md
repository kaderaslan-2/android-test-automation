# 🚀 Gerçek Emülatörde Test Çalıştırma Kılavuzu

Bu kılavuz, otel misafir tipi puanları feature testlerini Android emülatöründe çalıştırmak için adım adım talimatlar sağlar.

---

## 📋 Ön Koşullar Kontrol Listesi

Testleri çalıştırmadan önce aşağıdakilerin kurulu olduğunu kontrol edin:

```bash
# Java kontrolü
java -version
# Output: openjdk version "11.0.33" or higher

# Maven kontrolü
mvn -version
# Output: Apache Maven 3.6+ or higher

# Android SDK kontrolü
emulator -version
# Output: Android emulator version X.X.X

# Node.js kontrolü (Appium için)
node -v
# Output: v14+ or higher

# npm kontrolü
npm -v
# Output: 6+ or higher
```

Eksik olanlar varsa, kurulum talimatlarını kontrol edin: [`SETUP.md`](./SETUP.md)

---

## 🛠️ 1. ADIM: Ortamı Hazırla

### 1.1 Repository'yi Klonla ve Setup Yap

```bash
# Klonla
git clone https://github.com/kaderaslan-2/android-test-automation.git
cd android-test-automation

# Dependencies yükle
mvn clean install -q

# Rapor dizinlerini oluştur
mkdir -p reports/{baselines,actual,diff,videos,screenshots}
```

### 1.2 Appium Server'ı Yükle

```bash
# Appium CLI'ı yükle (global)
npm install -g appium

# Appium Android sürücüsünü yükle
appium driver install uiautomator2

# Versiyonları kontrol et
appium --version
appium driver list
```

### 1.3 Android Emülatörü Ayarla

```bash
# Android Studio'da AVD oluştur veya:
emulator -list-avds

# Eğer AVD yoksa:
# 1. Android Studio açın
# 2. AVD Manager'ı açın (Tools → Device Manager)
# 3. Create Virtual Device seçin
# 4. Pixel 4 (or similar) seçin
# 5. Android 12 (API 31+) seçin
# 6. Bitir'e tıklayın
```

---

## 🚀 2. ADIM: Servisleri Başlat

Testleri çalıştırmak için **üç terminal** gereklidir:

### Terminal 1: Android Emülatörünü Başlat

```bash
# Emülatörü başlat (emulator-5554 olarak görünür)
emulator -avd Pixel_4_API_31

# Başlatıldığını kontrol et (farklı terminal'de):
adb devices
# Output:
# List of attached devices
# emulator-5554            device
```

**Bekleme:** Emülatör başlaması 1-2 dakika alabilir. Android logo gösterinceye kadar bekleyin.

### Terminal 2: Appium Server'ı Başlat

```bash
# Appium server başlat (port 4723'te)
appium --port 4723

# Başlatıldığını kontrol et:
# Output:
# [Appium] Server running on http://127.0.0.1:4723
# [Appium] The server supports the following protocols: W3C WebDriver
```

**Bekleme:** "Server running" mesajını görinceye kadar bekleyin.

### Terminal 3: Testleri Çalıştır

```bash
cd /path/to/android-test-automation

# 1. BASELINE OLUŞTUR (İlk çalıştırma)
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# 2. RAPORLARI KONTROL ET
ls -la reports/baselines/
# hotel_traveler_types_design.png
# hotel_responsive_480px.png
# ...
```

---

## 📊 3. ADIM: Test Sonuçlarını Kontrol Et

### 3.1 Allure Reports Görüntüle

```bash
# Allure report sunucusunu başlat
mvn allure:serve

# Tarayıcıda otomatik açılacak: http://localhost:4040

# Test detaylarını gözlemle:
# - Test duration
# - Screenshots ve videos
# - Test steps
# - Visual regression sonuçları
```

### 3.2 Raporları Dosya Sisteminde Kontrol Et

```bash
# Oluşturulan dosyaları listele
ls -la reports/

# Baselines (referans görseller)
ls -la reports/baselines/
# hotel_traveler_types_design.png (1280x720)
# hotel_responsive_480px.png
# hotel_responsive_768px.png
# hotel_responsive_1024px.png

# Actual screenshots
ls -la reports/actual/

# Diff images (farklılık görselleri)
ls -la reports/diff/

# Screen recordings
ls -la reports/videos/
# hotel_traveler_types_design_success.mp4

# JSON reports
cat reports/reports.json | jq
```

### 3.3 Görselleri Karşılaştır

```bash
# macOS
open reports/baselines/hotel_traveler_types_design.png
open reports/actual/hotel_traveler_types_design.png
open reports/diff/hotel_traveler_types_design_diff.png

# Linux
eog reports/baselines/hotel_traveler_types_design.png
eog reports/actual/hotel_traveler_types_design.png
eog reports/diff/hotel_traveler_types_design_diff.png

# Windows
start reports/baselines/hotel_traveler_types_design.png
start reports/actual/hotel_traveler_types_design.png
start reports/diff/hotel_traveler_types_design_diff.png
```

---

## 🔄 4. ADIM: Tasarım Değişikliği Yap ve Tekrar Test Et

### Senaryo: Puan kutusunun boyutu değiştirildi

```bash
# 1. Uygulama kodunda değişikliği yap (örneğin size = 300px → 400px)

# 2. Recompile et
mvn clean install -q

# 3. Testleri tekrar çalıştır
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# 4. Sonuç:
# testTravelerTypeRatingsDesignCompliance - PASSED/FAILED
#   Visual regression testi: Similarity: 94.2% < 95%
```

### Eğer Test FAIL Olursa

```bash
# 1. Diff görseline bak
open reports/diff/hotel_traveler_types_design_diff.png
# Kırmızı alanlar = farklı alanlar

# 2. Intentional mi kontrol et
#    a. Evet → Baseline'ı güncelle
#    b. Hayır → Hata var, düzelt

# Baseline güncelleme:
rm -rf reports/baselines/*
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# 3. GitHub'a push et
git add reports/baselines/
git commit -m "Update visual regression baselines after design changes"
git push
```

---

## 📱 5. ADIM: Responsive Design Testi

Farklı ekran boyutlarında test etmek için:

### 5.1 Emülatörün Ekran Boyutunu Değiştir

```bash
# Mevcut boyutu kontrol et
adb shell wm size

# Yeni boyutu ayarla (480p)
adb shell wm size 480x800

# Test çalıştır
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# Başka boyut (768p)
adb shell wm size 768x1024
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# Orijinal boyuta geri dön
adb shell wm size reset
```

### 5.2 Yönlendirme Değiştir

```bash
# Portrait (dikey)
adb shell settings put global user_rotation 0

# Landscape (yatay)
adb shell settings put global user_rotation 1

# Test çalıştır
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression
```

---

## 🔍 6. ADIM: Hata Ayıklama

### Emülatör Bağlanamıyor

```bash
# 1. Emülatör çalışıyor mu kontrol et
adb devices

# 2. Bağlanamıyorsa, restart et
adb emu kill
emulator -avd Pixel_4_API_31

# 3. adb server'ı restart et
adb kill-server
adb devices
```

### Appium Bağlanamıyor

```bash
# 1. Port açık mı kontrol et
netstat -tlnp | grep 4723
# output: tcp ... 127.0.0.1:4723 LISTEN

# 2. Appium server'ı terminate et ve restart et
pkill appium
appium --port 4723

# 3. Logs'ları debug modunda kontrol et
appium --port 4723 --log-level debug
```

### Test Timeout Oluyor

```bash
# 1. Implicit wait'i arttır (AppiumBase.java)
# driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(30));

# 2. Element bulunmuyor:
# XPath'i emülatörde inspect et
adb shell dumpsys window windows | grep -i "focused"

# 3. UI Automator ile inspect et
uiautomatorviewer
# Emülatöre bağlan, element select et
```

---

## 📊 Beklenen Çıktı

### Test Başarılı (PASS)

```
Running com.android.test.tests.HotelReviewsByTravelerTypeTestWithVisualRegression
Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 45.23s

[INFO] BUILD SUCCESS

Logs:
✓ Konuk Değerlendirmeleri bölümü bulundu
✓ Konaklama tipi puanları bulundu: 4 adet
✓ Tüm konaklama tiplerinin puanları geçerlidir
✓ Visual regression testi geçti: Similarity: 96.2% (890100 matching / 921600 total pixels)
✓ Kategori puanları doğru sayıda gösterilmektedir: 3
✓ Responsive design testi başarılı
```

### Test Başarısız (FAIL)

```
Tests run: 3, Failures: 1, Errors: 0, Skipped: 0, Time elapsed: 45.23s

FAILURES:
testTravelerTypeRatingsDesignCompliance:
  Visual regression testi başarısız: Similarity: 85.0% < 95% threshold
  Diff image: reports/diff/hotel_traveler_types_design_diff.png
```

---

## 📋 Hızlı Referans Komutlar

```bash
# Tüm setup
git clone https://github.com/kaderaslan-2/android-test-automation.git
cd android-test-automation
mvn clean install -q
mkdir -p reports/{baselines,actual,diff,videos,screenshots}

# Servisleri başlat (3 terminal)
# Terminal 1:
emulator -avd Pixel_4_API_31

# Terminal 2:
appium --port 4723

# Terminal 3:
cd android-test-automation
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# Raporları görüntüle
mvn allure:serve

# Baseline güncelle
rm -rf reports/baselines/*
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression

# Tekil test çalıştır
mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression#testTravelerTypeRatingsDesignCompliance

# Clean up
rm -rf reports/actual reports/diff reports/videos
```

---

## 🎓 Takip Eden Adımlar

Testler çalıştıktan sonra:

1. ✅ Baseline'ları Git repo'ya commit et
2. ✅ CI/CD pipeline'ında otomatik çalıştırmayı etkinleştir
3. ✅ PRlara "Visual Regression" check'i ekle
4. ✅ Slack/Email'e test sonucu bildirim gönder
5. ✅ Daha fazla test scenario'su ekle

---

**Son Güncelleme:** 2026-12-02  
**Versiyon:** 1.0 ✨
