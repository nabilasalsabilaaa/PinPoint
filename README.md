# PinPoint — Aplikasi Peta dan Pelaporan Fasilitas Umum

**PinPoint** adalah aplikasi mobile Android berbasis *crowdsourcing* dan pemetaan geografis interaktif (*geo-mapping*) yang memfasilitasi masyarakat dalam melaporkan kerusakan fasilitas umum secara cepat, akurat, dan transparan, serta menghubungkan **Masyarakat (User)**, **Admin**, dan **Pemerintah (Dinas Teknis)** dalam satu ekosistem terintegrasi.

---

## Fitur Utama

- **Autentikasi & Keamanan Multi-Role**:
  - Registrasi akun baru dan pemulihan kata sandi dengan verifikasi **OTP 6 digit via Email**.
  - Normalisasi otomatis nomor telepon ke awalan `0` (mencegah duplikasi nomor format `0`, `62`, dan `+62`) serta dukungan login menggunakan email atau nomor ponsel.
  - Otorisasi berbasis peran (*Role-Based Access Control*) menggunakan **Spring Security & JWT** serta enkripsi kata sandi **BCrypt**.
- **Modul Masyarakat (User)**:
  - Pelaporan kerusakan dilengkapi multi-foto (kamera/galeri dengan koreksi rotasi EXIF otomatis), koordinat GPS otomatis & validasi titik peta, kategori dinamis, serta tingkat urgensi.
  - Penyimpanan **draf laporan lokal (*offline draft*)** otomatis apabila koneksi internet terputus.
  - Peta persebaran laporan interaktif dengan filter status perbaikan (*Semua / Belum Diperbaiki / Sudah Diperbaiki*), dukungan warga (*upvote*), timeline status 3 tahap, tampilan bukti perbaikan, dan *In-App Notification*.
- **Modul Admin**:
  - Dashboard statistik laporan, verifikasi laporan masuk (setujui atau tolak disertai alasan/catatan penolakan), pengelolaan master kategori kerusakan, serta pengelolaan status akun pengguna.
- **Modul Pemerintah (Dinas Teknis)**:
  - Dashboard laporan terverifikasi, **Peta Navigasi** dua mode (*daftar ringkas* & *floating carousel* geser disertai panduan rute lokasi), pembaruan status ke *Sedang Diproses* hingga *Selesai* dengan unggah multi-foto bukti perbaikan, serta penguncian otomatis laporan yang telah selesai.

---

## Struktur Proyek

```text
PinPoint/
├── PinPoint_frontend/    # Aplikasi Mobile Client Android (Kotlin + XML)
├── PinPoint_backend/     # Layanan REST API Server (Java 21 + Spring Boot)
├── PinPoint_database/    # Skema & data awal basis data PostgreSQL (PinPoint_database.sql)
└── PinPoint_testing/     # Suite pengujian terpusat (Unit, UI Espresso, Appium, API Pytest, dll.)
```

---

## Daftar Library & Teknologi yang Digunakan

### 1. Frontend Mobile (`PinPoint_frontend`)
| Library / Komponen | Artifact / Paket | Versi | Kegunaan |
|---|---|---|---|
| **Kotlin & Android SDK** | `com.android.application` | AGP `9.0.1`, `minSdk 24`, `targetSdk 36` | Bahasa utama & kerangka aplikasi Android (Android 7.0+) |
| **AndroidX Core KTX** | `androidx.core:core-ktx` | `1.18.0` | Ekstensi Kotlin untuk API inti Android |
| **AppCompat** | `androidx.appcompat:appcompat` | `1.7.1` | Kompatibilitas komponen UI lintas versi Android |
| **Material Components** | `com.google.android.material:material` | `1.14.0` | Komponen UI Material Design 3 (Card, TabLayout, Button, dll.) |
| **Activity & ConstraintLayout** | `androidx.activity` / `constraintlayout` | `1.13.0` / `2.2.1` | Manajemen siklus Activity, WindowInsets, & tata letak responsif |
| **Retrofit 2 & Gson** | `com.squareup.retrofit2:retrofit` & `converter-gson` | `2.9.0` | Komunikasi HTTP REST API & serialisasi JSON |
| **Glide** | `com.github.bumptech.glide:glide` | `4.16.0` | Pemuatan dan *caching* gambar/foto laporan |
| **Google Maps SDK** | `com.google.android.gms:play-services-maps` | `19.0.0` | Visualisasi peta interaktif, marker keparahan, & InfoWindow |
| **Google Location Services** | `com.google.android.gms:play-services-location` | `21.3.0` | Deteksi koordinat GPS pengguna (`FusedLocationProviderClient`) |
| **OSMDroid** | `org.osmdroid:osmdroid-android` | `6.1.18` | Dukungan peta alternatif berbasis OpenStreetMap |

### 2. Backend REST API (`PinPoint_backend`)
| Library / Dependency | Group & Artifact | Versi | Kegunaan |
|---|---|---|---|
| **Spring Boot Starter Web / WebMVC** | `org.springframework.boot:spring-boot-starter-web` | `4.1.1` | Pembuatan endpoint RESTful API & web server tertanam |
| **Spring Boot Data JPA** | `org.springframework.boot:spring-boot-starter-data-jpa` | `4.1.1` | ORM Hibernate untuk akses database relasional |
| **Spring Boot Security** | `org.springframework.boot:spring-boot-starter-security` | `4.1.1` | Keamanan endpoint, autentikasi RBAC, & `BCryptPasswordEncoder` |
| **Spring Boot Mail** | `org.springframework.boot:spring-boot-starter-mail` | `4.1.1` | Pengiriman email kode OTP 6 digit melalui SMTP |
| **PostgreSQL JDBC Driver** | `org.postgresql:postgresql` | Runtime (Spring Boot) | Koneksi aplikasi backend ke database PostgreSQL |
| **JJWT (Java JWT)** | `io.jsonwebtoken:jjwt-api` / `jjwt-impl` / `jjwt-jackson` | `0.11.5` | Pembuatan dan validasi token autentikasi JWT |
| **SpringBoot Dotenv** | `me.paulschwarz:springboot4-dotenv` | `5.1.0` | Pembacaan otomatis konfigurasi dari file `.env` |
| **Springdoc OpenAPI (Swagger)** | `org.springdoc:springdoc-openapi-starter-webmvc-ui` | `2.3.0` | Dokumentasi interaktif REST API melalui Swagger UI |

### 3. Pengujian / QA (`PinPoint_testing`, `src/test`, `src/androidTest`)
| Library / Tool | Versi | Kegunaan |
|---|---|---|
| **JUnit 5 (Jupiter) & Mockito** | Bawaan `spring-boot-starter-test` | Unit testing terisolasi pada service & utilitas backend |
| **JUnit 4** | `4.13.2` | Unit testing lokal model & helper pada Android |
| **AndroidX Test JUnit & Espresso Core** | `1.3.0` & `3.7.0` | UI testing & integration testing terinstrumentasi pada Android |
| **Pytest, Requests, Pytest-HTML, Python-Dotenv** | `>=8.0.0`, `>=2.31.0`, `>=4.1.1`, `>=1.0.1` | Pengujian otomatis endpoint REST API, benchmark, & laporan HTML |
| **Appium-Python-Client** | `>=4.0.0` | Functional testing *end-to-end* pada perangkat/emulator Android |

---

## Cara Instalasi

### 1. Prasyarat Sistem
Pastikan perangkat komputer Anda telah terpasang:
- **JDK 21** (Java Development Kit 21)
- **PostgreSQL** (versi 14 ke atas / PostgreSQL 18) beserta **pgAdmin** atau `psql`
- **Android Studio** (termasuk Android SDK API 36 & Android Emulator / perangkat fisik Android 7.0+)
- **Git** (dan **Python 3.10+** apabila ingin menjalankan suite pengujian API/Appium)

### 2. Clone Repositori
```bash
git clone <URL_REPOSITORI_ANDA>
cd PinPoint
```

### 3. Instalasi & Import Basis Data PostgreSQL
1. Buka **pgAdmin** atau terminal `psql`, lalu buat database baru (misalnya bernama `pinpoint_db`).
2. Import skema dan data awal dari berkas `PinPoint_database/PinPoint_database.sql`:
   ```bash
   psql -U postgres -d pinpoint_db -f PinPoint_database/PinPoint_database.sql
   ```

### 4. Konfigurasi Backend (`PinPoint_backend`)
Buat file `.env` di dalam folder `PinPoint_backend/` dan sesuaikan kredensial database serta SMTP email Anda:

```env
DB_URL=jdbc:postgresql://localhost:5432/pinpoint_db
DB_USERNAME=postgres
DB_PASSWORD=ISI_PASSWORD_POSTGRES_ANDA

MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=email_pengirim_otp@gmail.com
MAIL_PASSWORD=ISI_APP_PASSWORD_GMAIL_ANDA

PORT=8081
```

### 5. Konfigurasi Frontend Android (`PinPoint_frontend`)
1. Buka folder **`PinPoint_frontend`** menggunakan **Android Studio** dan tunggu proses *Gradle Sync* selesai.
2. Pastikan kunci **Google Maps API Key** sudah terpasang pada `@string/google_maps_key` (di `app/src/main/res/values/strings.xml`).
3. Sesuaikan alamat IP server backend pada `ApiClient` di `app/src/main/java/com/example/pinpoint/network/ApiService.kt`:
   - Jika menggunakan **Emulator Android Studio**: gunakan `http://10.0.2.2:8081/` (sudah otomatis didukung dalam daftar fallback `ApiClient`).
   - Jika menggunakan **HP Android Fisik**: pastikan HP dan laptop terhubung ke jaringan **Wi-Fi yang sama**, cek IPv4 laptop melalui `ipconfig`, lalu sesuaikan `BASE_URL` ke `http://<IP_LAPTOP_ANDA>:8081/`.

---

## Cara Menjalankan Aplikasi

### 1. Menjalankan Server Backend (Spring Boot)
Buka terminal / Command Prompt pada folder `PinPoint_backend`:

```cmd
cd PinPoint_backend
mvnw.cmd spring-boot:run
```
- Server akan aktif di `http://localhost:8081`.
- Dokumentasi interaktif **Swagger UI** dapat diakses melalui browser di: `http://localhost:8081/swagger-ui.html`.

### 2. Menjalankan Aplikasi Android
1. Pastikan server `PinPoint_backend` sudah menyala.
2. Buka project **`PinPoint_frontend`** di **Android Studio**.
3. Pilih perangkat tujuan (**Android Emulator** atau **HP Android fisik** dengan *USB Debugging* aktif).
4. Klik tombol **Run 'app'** (`Shift + F10`).

*(Alternatif build file `.apk` melalui CMD)*:
```cmd
cd PinPoint_frontend
gradlew.bat assembleDebug
```
File APK hasil build akan tersedia di: `PinPoint_frontend/app/build/outputs/apk/debug/app-debug.apk`.

### 3. Menjalankan Pengujian (Opsional)
Seluruh skrip dan petunjuk pengujian tersedia di dalam folder `PinPoint_testing/` yang terbagi ke dalam 7 sub-folder (`01_unit_testing` s.d. `07_compatibility_firebase_test_lab`). Contoh menjalankan API Testing menggunakan `pytest`:

```cmd
cd PinPoint_testing
pip install -r requirements.txt
copy .env.example .env
cd 04_api_testing_pytest
pytest -v
```

---

## Tim Pengembang (Kelompok 8)
Program Studi Sistem Informasi — Departemen Matematika, FMIPA, Universitas Hasanuddin (2026):
1. **Zahra Aulia Putri** (H071241025)
2. **Nabila Salsabila** (H071241023)
3. **Azizah Nurul Izzah** (H071241029)
4. **Syahrani Zakiyah Nurfaizah** (H071241042)
5. **Muhammad Fathir Syabhan** (H071241091)
