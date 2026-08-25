# 🇷🇺 MedRussia Android App

A modern, high-performance Android application built with Jetpack Compose and Kotlin for Indian medical aspirants pursuing MBBS in top NMC-recognized Russian Medical Universities.

---

## ✨ Features

- 🏛️ **University Explorer**: Detailed dossiers, tuition fees, eligibility, hostel reviews, and NMC accreditation for 38+ top medical universities across Russia.
- 🧮 **6-Year Budget Calculator**: Dynamic cost breakdowns (tuition, hostel, living costs, airfare, registration, exam fees) with INR/RUB currency conversions.
- 📋 **Admission Application & KYC Tracker**: Real-time multi-stage status tracker (Form Submission → Document Verification → Admission Letter → Ministry Invitation → Visa Stamping → Departure).
- 📁 **Document Vault**: Secure biometric and academic KYC vault with checklist requirements.
- 🤖 **AI Admissions Counselor**: Real-time AI counseling powered by Gemini with guidance for university selection, NEET cutoffs, and visa processing.
- 🔐 **Authentication**: Supabase Auth integration for secure student login and registration.

---

## 🛠️ Tech Stack

- **UI Framework**: 100% Jetpack Compose (Material 3)
- **Language**: Kotlin 2.0+
- **Architecture**: MVI / MVVM with Clean Architecture
- **Backend & Database**: Supabase (PostgreSQL, Auth, Storage)
- **Image Loading**: Coil Compose
- **Async & Reactive**: Kotlin Coroutines & StateFlow
- **Dependency Management**: Gradle Version Catalogs (`libs.versions.toml`)

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug (or latest)
- JDK 17+
- Android SDK 35 (minSdk 24)

### Building the Project
```bash
# Clone the repository
git clone https://github.com/<your-username>/med-russia-android.git

# Navigate to project directory
cd med-russia-android

# Build debug APK
./gradlew assembleDebug
```

---

## 📄 License
Copyright © 2026 MedRussia. All rights reserved.
