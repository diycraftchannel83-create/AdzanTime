# Adzan Time

Aplikasi Android untuk membantu pengguna mengikuti jadwal salat, menerima pengingat adzan, menemukan masjid terdekat, dan mengakses fitur ibadah harian.

## Informasi Aplikasi

| Detail | Nilai |
|---|---|
| Nama aplikasi | Adzan Time |
| Package name / Application ID | `com.winsmediatama.adzantime` |
| Android namespace | `com.example` |
| Repository | `https://github.com/diycraftchannel83-create/AdzanTime` |
| Bahasa antarmuka | Inggris, Indonesia, Jepang, Korea, Melayu, Rusia, Thailand, Vietnam, Mandarin |
| Minimum Android | Android 7.0 (API 24) |
| Target SDK | API 36 |
| Compile SDK | API 36 (minor API level 1) |
| Version name | `1.0` |
| Version code | `1` |
| UI | Kotlin + Jetpack Compose |

> **Penting:** Package name untuk instalasi dan publikasi aplikasi adalah `com.winsmediatama.adzantime`. Nilai `com.example` adalah namespace kode Android, bukan package/application ID aplikasi.

## Fitur Utama

- Jadwal salat harian dengan dukungan lokasi GPS.
- Pilihan metode perhitungan waktu salat.
- Pengingat salat dan pemutaran audio adzan.
- Pengaturan pilihan suara adzan, termasuk suara Subuh dan non-Subuh.
- Arah kiblat dan kompas.
- Pencarian masjid di sekitar lokasi.
- Kalender Hijriah dan informasi hari besar Islam.
- Pengingat ibadah harian.
- Kisah para nabi dan ayat Al-Qur'an.
- Al-Qur'an 30 juz dengan teks, terjemahan, dan audio murottal.
- Ayat-ayat ruqyah dengan audio.
- Dzikir dan Ratib Al-Haddad.
- Halaman Sedekah & Infak dengan informasi legalitas yayasan, galeri pembangunan masjid, dan pembayaran QRIS.
- Pilihan tema tampilan dan beberapa bahasa antarmuka.

Ketersediaan fitur tertentu dapat bergantung pada izin perangkat, koneksi internet, dan konfigurasi aplikasi.

## Teknologi

- Kotlin
- Jetpack Compose dan Material 3
- AndroidX
- Kotlin Coroutines
- Retrofit, OkHttp, dan Moshi
- Google Play Services Location
- Google Mobile Ads
- ML Kit Translation
- Coil untuk pemuatan gambar
- Gradle Kotlin DSL

## Persyaratan Build

- Android Studio yang mendukung Android Gradle Plugin dan SDK yang digunakan proyek.
- JDK 11 atau versi yang diwajibkan oleh Gradle/Android Gradle Plugin proyek.
- Android SDK Platform API 36.
- Koneksi internet untuk mengunduh dependensi Gradle.

## Build dari Terminal

Di Linux atau macOS:

```bash
git clone https://github.com/diycraftchannel83-create/AdzanTime.git
cd AdzanTime
chmod +x gradlew
./gradlew assembleDebug
```

Di Windows PowerShell:

```powershell
git clone https://github.com/diycraftchannel83-create/AdzanTime.git
cd AdzanTime
.\gradlew.bat assembleDebug
```

APK debug biasanya dihasilkan pada:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Untuk build release, konfigurasi signing/keystore harus disediakan melalui environment atau konfigurasi build yang digunakan workflow repository. Jangan menyimpan keystore, password, token, atau file rahasia ke dalam repository.

## Google Mobile Ads

Application ID yang terpasang pada AndroidManifest:

```text
ca-app-pub-1254774552944426~7676108719
```

Gunakan konfigurasi unit iklan yang sesuai untuk masing-masing format dan pastikan kebijakan Google Play serta AdMob dipatuhi.

## Struktur Proyek

```text
AdzanTime/
├── app/
│   └── src/
│       └── main/
│           ├── java/       # Source code Kotlin
│           ├── res/        # Resources, strings, icons, layouts
│           └── AndroidManifest.xml
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Catatan Keamanan dan Privasi

- Minta izin lokasi hanya untuk fungsi yang memerlukannya, seperti jadwal salat berbasis lokasi dan pencarian masjid terdekat.
- Jangan commit file `google-services.json`, keystore, token, password, atau konfigurasi rahasia.
- Periksa izin aplikasi, konfigurasi iklan, dan kebijakan privasi sebelum merilis aplikasi ke publik.

## Repository

Source code dan riwayat perubahan tersedia di [GitHub – AdzanTime](https://github.com/diycraftchannel83-create/AdzanTime).
