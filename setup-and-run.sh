#!/bin/bash
# Android Emulator ve Appium Kurulumu & Test Çalıştırma Script

set -e

echo "================================"
echo "Android Test Automation Setup"
echo "================================"

PROJECT_DIR="/root/android-test-automation"
cd "$PROJECT_DIR"

# 1. Maven ile dependencies'i indir
echo "📦 Maven dependencies indiriliyor..."
mvn clean install -q

# 2. Test Rapor dizinlerini oluştur
echo "📁 Rapor dizinleri oluşturuluyor..."
mkdir -p reports/baselines
mkdir -p reports/actual
mkdir -p reports/diff
mkdir -p reports/videos
mkdir -p reports/screenshots

echo "✅ Kurulum tamamlandı!"
echo ""
echo "================================"
echo "Test Çalıştırma Komutu"
echo "================================"
echo ""
echo "🔹 Tüm testler:"
echo "   mvn test"
echo ""
echo "🔹 Visual Regression testleri:"
echo "   mvn test -Dtest=HotelReviewsByTravelerTypeTestWithVisualRegression"
echo ""
echo "🔹 Orijinal testler:"
echo "   mvn test -Dtest=HotelReviewsByTravelerTypeTest"
echo ""
echo "🔹 Allure rapor görüntüleme:"
echo "   mvn allure:serve"
echo ""
