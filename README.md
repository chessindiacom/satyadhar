# Satyadhar — Swasth Bharat Public Health Super-App

**Shuddh Aahar • Daily Yoga • Swasth Bharat • 100% Free**

Satyadhar is an open-source, 100% free, offline-first native Android application built with **Kotlin & Jetpack Compose** for every Indian household—requiring zero paid APIs and zero hardcoded secret keys.

## Key Capabilities
- **Pro-Grade Hardware Step Counter**: Foreground health service (`TYPE_STEP_COUNTER`) with height-calibrated stride length, reboot-safe baseline offset (`BootCompletedReceiver`), and Play Services `IN_VEHICLE` motorbike/scooter vibration filtering.
- **5-Layer Zero-Dead-End Indian Food Truth Scanner**: Bundled Indian pantry database (`assets/indian_pantry_top250.json`), multi-account Google Sheets failover, Open Food/Products/Beauty Facts `.org` waterfall, Product Name Search (`in.openfoodfacts.org`), and 1-tap CameraX + ML Kit OCR back-label scanning with Torch, Tap-to-Focus, and 1x/2x Zoom.
- **Truth Score (0–100), NOVA Level (1–4) & 85+ INS/E-Number Decoder**: Translates label risks into 7 Indian languages (Hindi, English, Bengali, Marathi, Tamil, Telugu, Gujarati) with native Text-to-Speech read-out, 14-digit FSSAI license extraction + FoSCoS verification link, and automatic Desi Clean Swaps.
- **Multi-Member Family Profile Switcher**: Instant switching between **Self**, **Kids**, and **Parents (Diabetes/BP)** with tailored red-flag alert strictness.
- **Automatic Sleep Tracker & GPS Bike Riding / Cycling Tracker**: Play Services Sleep API overnight capture + morning quick-confirm, plus GPS cycling workouts with `< 25m` accuracy drift filter, MET calories, and motorbike commute separation.
- **FSSAI DART Kitchen Adulteration Lab**: Offline 2-minute home tests for Milk, Paneer, Honey, Haldi, Chili Powder, Ghee, Tea Leaves, and Sugar.
- **Indian Thali Nutrition (60+ Desi Foods), Water Tracker & 7-Day Swasthya Score**: Track protein, calories, water glasses, and share your weekly Swasthya report card on WhatsApp.
- **Animated Yoga Studio + 12-Step Surya Namaskar & Visual Pranayama Pacer**: Animated Compose Canvas poses, voice coaching, YouTube guides, and glowing tricolor breathing pacer for Anulom Vilom, Bhramari, and Kapalbhati.

## Multi-Account Zero-Cost Backend
Paste optional free Google Apps Script Web App URLs into `app/src/main/java/com/example/data/SatyadharConfig.kt` (`USERS_API`, `CONTENT_API`, `SCANNER_APIS`). Without URLs, every module works offline immediately.

## Build & Review Snapshot
```bash
gradle assembleDebug
python3 scripts/export_code_for_review.py
```

Licensed under **GNU GPL v3.0**.
