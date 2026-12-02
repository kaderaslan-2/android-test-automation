# 🚀 Android Studio'da Test Çalıştırma Kılavuzu

## 1️⃣ Projeyi Android Studio'da Aç

### Adım 1: Repository Klonla
```bash
git clone https://github.com/kaderaslan-2/android-test-automation.git
```

### Adım 2: Android Studio'da Aç
1. Android Studio'yu aç
2. **File → Open** seçin
3. `android-test-automation` klasörünü seç
4. **Open** tıkla
5. Gradle sync'i bekle (otomatik başlayacak)

---

## 2️⃣ Gradle Sync Yap

Android Studio açtıktan sonra:

```
1. Sağ üst köşede "Gradle" panelini aç
   (veya View → Tool Windows → Gradle)

2. gradle sync'in bitmesini bekle
   - "Syncing Gradle..." mesajı görüntülenmez
   - Sağ altta "Gradle sync successful" mesajı görmek

3. Eğer hata varsa:
   - File → Invalidate Caches → Invalidate and Restart
```

---

## 3️⃣ Android Emülatörü Ayarla

### Android Virtual Device (AVD) Oluştur

**1. AVD Manager'ı Aç:**
```
Android Studio → Tools → Device Manager
```

**2. Create Virtual Device:**
```
✓ Device: Pixel 4 (or Pixel 5)
✓ API Level: 31 (Android 12) or higher
✓ ABI: x86_64 (or ARM64 if M1/M2)
✓ RAM: 4GB min, 8GB recommended
✓ Storage: 2GB
```

**3. Emülatörü Başlat:**
```
Android Studio → Tools → Device Manager
Emülatörü seç → Play (▶) butonuna tıkla
```

**Bekleme:** Emülatör başlaması 1-2 dakika alır

---

## 4️⃣ Appium Server'ı Başlat

**Android Studio içinden terminal açın:**
```
Android Studio → View → Tool Windows → Terminal
```

**Terminal'de:**
```bash
# Appium CLI'ı global yüklediysen:
appium --port 4723

# Çıktı şöyle olmalı:
# [Appium] Welcome to Appium v2.x.x
# [Appium] Server running on http://127.0.0.1:4723
# [Appium] The server supports the following protocols: W3C WebDriver
```

**Eğer Appium yüklü değilse:**
```bash
npm install -g appium
appium driver install uiautomator2
appium --port 4723
```

---

## 5️⃣ Testleri Android Studio'dan Çalıştır

### Seçenek A: GUI ile Test Çalıştırma

**1. Project panelinde class'ı bul:**
```
app → src/test/java → com/android/test/tests
  → HotelReviewsByTravelerTypeMockTest.java
```

**2. Test method'una sağ tıkla:**
```
HotelReviewsByTravelerTypeMockTest → 
  testTravelerTypeRatingsDisplayedMock() →
    Sağ tıkla → Run (Ctrl+Shift+F10)
```

**3. Sonuç görüntülenir:**
```
Run panel'de test progress göreceksin
✓ PASSED/❌ FAILED mesajları
```

---

### Seçenek B: Terminal'de Maven ile Çalıştırma

**Android Studio Terminal'de:**
```bash
# Tüm testler
mvn test

# Spesifik test
mvn test -Dtest=HotelReviewsByTravelerTypeMockTest

# Spesifik test method
mvn test -Dtest=HotelReviewsByTravelerTypeMockTest#testTravelerTypeRatingsDisplayedMock
```

---

### Seçenek C: Gradle ile Çalıştırma

**Android Studio Gradle panel'de:**
```
Gradle → Tasks → verification → test
```

**veya Terminal'de:**
```bash
./gradlew test
```

---

## 6️⃣ Test Raporlarını Görüntüle

### JSON Rapor
```bash
# Android Studio Terminal'de:
cat reports/hotel_traveler_ratings_mock_test.json | python -m json.tool
```

### Allure Reports (GUI)
```bash
# Terminal'de:
mvn allure:serve

# Tarayıcı otomatik açılacak:
# http://localhost:4040
```

**Rapor Panelinde Görüntülenen:**
- Test Duration
- Passed/Failed Count
- Test Steps
- Screenshots/Videos (eğer varsa)
- Visual Regression Results

---

## 7️⃣ Debug Modu ile Çalıştırma

Eğer test başarısız olursa debug'ı aç:

**1. Test method'da breakpoint koy:**
```
HotelReviewsByTravelerTypeMockTest.java:50
(gri bölüme tıkla sol tarafta)
```

**2. Debug modu ile çalıştır:**
```
Test method → Sağ tıkla → Debug (Ctrl+Shift+D)
```

**3. Debug panel'de:**
```
Variables: değişkenleri gözlemle
Call Stack: çağrı sırasını takip et
Console: log mesajlarını oku
```

---

## 8️⃣ Troubleshooting

### Emülatör Başlamıyor
```bash
# Terminal'de:
adb devices

# Emülatör gösterilmiyorsa:
# 1. AVD Manager'da emülatörü seç
# 2. Play (▶) butonuna tıkla
# 3. 2-3 dakika bekle
```

### Appium Bağlanamıyor
```bash
# Terminal'de port kontrol et:
netstat -tlnp | grep 4723

# Eğer port busy ise:
lsof -i :4723
kill -9 <PID>

# Appium'u tekrar başlat:
appium --port 4723
```

### Test Başarısız
```bash
# 1. Logs'ları oku (Android Studio Run panel)
# 2. Screenshots kontrol et: reports/screenshots/
# 3. Reports klassörünü temizle:
rm -rf reports/

# 4. Test tekrar çalıştır
mvn test
```

### Gradle Sync Hatası
```bash
# Terminal'de (Android Studio Terminal):
./gradlew --refresh-dependencies clean build

# veya Android Studio:
File → Invalidate Caches → Invalidate and Restart
```

---

## 🎯 Hızlı Başlangıç (3 adım)

**Terminal 1: Emülatör başlat**
```bash
emulator -avd Pixel_4_API_31
```

**Terminal 2: Appium başlat**
```bash
appium --port 4723
```

**Terminal 3 (Android Studio): Testleri çalıştır**
```bash
mvn test -Dtest=HotelReviewsByTravelerTypeMockTest
```

**Rapor Görüntüle:**
```bash
mvn allure:serve
```

---

## 📱 Ekran Görüntüsü Örnekleri

### Android Studio Layout
```
┌─────────────────────────────────────────────┐
│ Project Panel    │        Editor            │
├──────────────────┼─────────────────────────┤
│ ├─ src/test/java │  Test Method çalıştırma│
│ │ └─ com/android │  Logs ve Results        │
│ │    └─ tests    │                         │
│ │      ├─ Hotel..│  F10: Run               │
│ │      └─ tests  │  Shift+F10: Debug       │
├──────────────────┼─────────────────────────┤
│      Gradle      │        Run              │
│      Terminal    │      Console            │
└──────────────────┴─────────────────────────┘
```

---

## ✅ Başarılı Çalıştırmanın İşaretleri

```
✓ Emülatör: Android logo + home screen görünüyor
✓ Appium: "Server running on http://127.0.0.1:4723"
✓ Test: "Tests run: 3, Failures: 0, Errors: 0"
✓ Rapor: "BUILD SUCCESS" mesajı
```

---

## 🔥 Önerilen Workflow

### Her Gün Başlangıç:
```bash
# Terminal 1: Emülatör başlat
emulator -avd Pixel_4_API_31

# Terminal 2: Appium başlat  
appium --port 4723

# Terminal 3: Testleri çalıştır
cd android-test-automation
mvn test

# Raporları gözlemle
mvn allure:serve
```

### Kod Değişikliği Yaptıktan Sonra:
```bash
# 1. Compile et
mvn clean compile

# 2. Test çalıştır
mvn test

# 3. Rapor gözlemle
mvn allure:serve
```

### Git'e Push Etmeden Önce:
```bash
# Full test suite çalıştır
mvn clean test allure:serve

# Tüm testler passed mi kontrol et
# Raporları gözlemle
# Commit et
git add .
git commit -m "..."
git push
```

---

## 📚 İlgili Linkler

- **Android Studio Setup:** https://developer.android.com/studio
- **Appium Setup:** https://appium.io/docs/en/latest/
- **Maven Guide:** https://maven.apache.org/guides/
- **Allure Reports:** https://docs.qameta.io/allure/

---

**Son Güncelleme:** 2026-12-02  
**Versiyon:** 1.0
