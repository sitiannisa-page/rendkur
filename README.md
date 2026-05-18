# RunTracker — Panduan Setup

## Persyaratan
- Android Studio Ladybug (2024.2.1) atau lebih baru
- JDK 17
- Akun Appwrite (gratis di cloud.appwrite.io)
- Google Maps API Key

---

## 1. Setup Appwrite

### Buat Project
1. Buka https://cloud.appwrite.io
2. Klik **Create Project** → beri nama "RunTracker"
3. Catat **Project ID**

### Tambahkan Platform Android
1. Masuk ke project → **Add Platform** → Android
2. Isi package name: `com.runtracker`
3. Ikuti langkah SHA-1 jika perlu

### Buat Database
1. Klik **Databases** → **Create Database**
2. Nama: `RunTrackerDB` → catat **Database ID**

### Buat Collection "runs"
1. Di dalam database → **Create Collection** → nama: `runs`
2. Catat **Collection ID**
3. Tambahkan attribute berikut (semua required kecuali yang ada `?`):

| Attribute       | Type    | Size  |
|----------------|---------|-------|
| userId          | String  | 255   |
| title           | String  | 100   |
| startTime       | Integer | -     |
| endTime         | Integer | -     |
| durationSeconds | Integer | -     |
| distanceMeters  | Float   | -     |
| avgPaceMinPerKm | Float   | -     |
| avgSpeedKmh     | Float   | -     |
| calories        | Integer | -     |
| routePoints     | String  | 65535 |

4. **Permissions** → Add Rule:
   - Role: `Users` → Read ✓, Create ✓, Update ✓, Delete ✓

### Buat Storage Bucket "profile-photos"
1. Klik **Storage** → **Create Bucket**
2. Nama: `profile-photos` → catat **Bucket ID**
3. **Permissions** → Users: Read, Create, Update, Delete

---

## 2. Setup Google Maps API

1. Buka https://console.cloud.google.com
2. Buat project baru atau pilih existing
3. Enable **Maps SDK for Android**
4. Buat API Key → restrict ke Android apps dengan package `com.runtracker`
5. Buat file `app/src/main/res/values/google_maps_api.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="google_maps_key">ISI_API_KEY_GOOGLE_MAPS_KAMU_DISINI</string>
    <string name="app_name">RunTracker</string>
</resources>
```

---

## 3. Isi BuildConfig di build.gradle.kts

```kotlin
buildConfigField("String", "APPWRITE_ENDPOINT", "\"https://cloud.appwrite.io/v1\"")
buildConfigField("String", "APPWRITE_PROJECT_ID", "\"ISI_PROJECT_ID_KAMU\"")
buildConfigField("String", "APPWRITE_DATABASE_ID", "\"ISI_DATABASE_ID_KAMU\"")
buildConfigField("String", "APPWRITE_RUN_COLLECTION_ID", "\"runs\"")
buildConfigField("String", "APPWRITE_PROFILE_BUCKET_ID", "\"profile-photos\"")
```

---

## 4. Tambahkan Dependency Accompanist (untuk permission)

Di `build.gradle.kts` tambahkan:
```kotlin
implementation("com.google.accompanist:accompanist-permissions:0.34.0")
```

---

## 5. Jalankan!

```bash
./gradlew assembleDebug
```

---

## Struktur Project

```
com.runtracker/
├── data/
│   ├── model/         → Models.kt (User, RunSession, dll)
│   ├── remote/        → AppwriteClient.kt
│   ├── repository/    → AuthRepository.kt, RunRepository.kt
│   └── room/          → RunTrackerDatabase.kt (cache lokal)
├── di/                → AppModule.kt (Hilt)
├── navigation/        → Screen.kt
├── service/           → LocationTrackingService.kt (GPS foreground)
├── ui/screens/
│   ├── auth/          → LoginScreen, RegisterScreen, AuthViewModel
│   ├── dashboard/     → DashboardScreen, DashboardViewModel
│   ├── tracker/       → RunTrackerScreen, TrackingViewModel
│   └── profile/       → ProfileScreen, ProfileViewModel
├── MainActivity.kt    → NavGraph + BottomNav
└── RunTrackerApp.kt   → Application class
```

## Fitur Utama
- ✅ Login / Register via Appwrite Auth
- ✅ GPS Tracking real-time dengan Google Maps
- ✅ Foreground Service (tracking saat layar mati)
- ✅ Simpan history lari ke Appwrite Database
- ✅ Cache lokal dengan Room (offline-first)
- ✅ Upload foto profil ke Appwrite Storage
- ✅ Stats dashboard (jarak, durasi, pace, kalori)
- ✅ Jetpack Compose + Hilt DI
- ✅ 4 halaman: Login, Dashboard, Tracker, Profile
