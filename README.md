# Log & Destroy — Aplikasi Android Native (Pertemuan 11, 12 & 13)

- **Nama:** Darma Nugraha Esa Pramana
- **NIM:** `241080200074`
- **Package Name:** `com.example.databaseapp074` *(3 digit NIM terakhir: `074`)*
- **Repository Backend:** [log-and-destroy-api](https://github.com/nugrahadarmaep-commits/log-and-destroy-api)

Aplikasi Android native berbasis **Kotlin & Jetpack Compose (Material 3)** yang menggabungkan fondasi penyimpanan lokal (**Pertemuan 11**), konsumsi REST API + Network State (**Pertemuan 12**), serta lapisan keamanan **Authentication, Authorization, Token, Permission, Privacy & Data Protection** (**Pertemuan 13**).

---

## Tech Stack
- **UI & Architecture:** Kotlin `2.2.10`, Jetpack Compose (Material 3, Edge-to-Edge), UDF/MVVM (`ViewModel` + `StateFlow`)
- **Networking & Serialization:** Retrofit `2.11.0`, OkHttp `4.12.0`, `kotlinx.serialization` `1.8.0`, Coroutines `1.11.0`
- **Security & Auth (Pertemuan 13):**
  - `androidx.security:security-crypto:1.1.0-alpha06` (`EncryptedSharedPreferences` AES-256 + Android Keystore `MasterKey`)
  - OkHttp `AuthInterceptor` (injeksi otomatis `Authorization: Bearer <token>`, mengecualikan `/auth/login` & `/auth/register`)
  - Penanganan `401 Unauthorized` otomatis (`clearToken()` → kembali ke halaman Login)
  - `WindowManager.LayoutParams.FLAG_SECURE` di `MainActivity` (anti-screenshot & sembunyikan preview Recent Apps)
  - `network_security_config.xml` (`cleartextTrafficPermitted="false"` secara global; HTTP hanya untuk host dev lokal)
  - Runtime Permission `CAMERA` via `rememberLauncherForActivityResult` + graceful denial & tombol *Pengaturan* jika ditolak permanen
  - Zero `Log.d()` leak untuk password/JWT token & pemisahan konfigurasi `API_BASE_URL` lewat `local.properties` + `BuildConfig`
- **Local Preferences:** Preferences DataStore `1.1.1` (nama tampilan & saklar pratinjau isi)
- **Backend API:** Bun + ElysiaJS + `@elysiajs/jwt` + Argon2id + Drizzle ORM + Supabase PostgreSQL

---

## Struktur Utama (`com.example.databaseapp074`)
```text
com.example.databaseapp074/
├── MainActivity.kt              # FLAG_SECURE + Edge-to-Edge + Auth Gate
├── security/
│   └── TokenManager.kt          # EncryptedSharedPreferences (AES-256, secure_auth_prefs.xml)
├── darmanew/
│   ├── AuthDto.kt               # LoginRequest, RegisterRequest, AuthResponseDto, UserProfileDto
│   ├── AuthApiService.kt        # POST /auth/register, POST /auth/login, GET /auth/me
│   ├── AuthInterceptor.kt       # Injeksi otomatis Bearer JWT
│   ├── AuthRepository.kt        # Register, Login, Cek Sesi, Logout, Handling 401
│   ├── CatatanDto.kt            # @Serializable DTO catatan
│   ├── CatatanApiService.kt     # CRUD /catatan terproteksi JWT
│   ├── RetrofitClient.kt        # OkHttp + AuthInterceptor + kotlinx.serialization
│   ├── CatatanRepository.kt     # Result<T>, IOException, HttpException (401 -> SessionExpired)
│   └── PengaturanDataStore.kt   # Preferensi lokal non-sensitif
└── ui/
    ├── AuthUiState.kt           # sealed interface (Loading, Unauthenticated, Authenticated, Error)
    ├── AuthViewModel.kt         # Manajemen sesi & auto-login
    ├── AuthScreen.kt            # Form Login & Register (validasi @, >= 6 char, toggle mata)
    ├── CatatanUiState.kt        # sealed interface CatatanNetworkState (Loading, Success, Error)
    ├── CatatanEvent.kt          # Event UDF layar utama
    ├── CatatanViemModel.kt      # CRUD catatan + propagasi 401 SessionExpired
    ├── CatatanScreen.kt         # Dashboard catatan, Profil, Runtime Permission Kamera, Logout
    └── theme/                   # Material 3 Editorial Slate Palette
```

---

## Konfigurasi `API_BASE_URL` (Slide 5 — Tanpa Hardcode di Git)
Tambahkan baris berikut di file `local.properties` (file ini diabaikan oleh `.gitignore`):
```properties
# Default jika tidak diisi (backend lokal emulator):
API_BASE_URL=http://10.0.2.2:3000/

# Atau isi URL HTTPS jika backend sudah di-deploy:
# API_BASE_URL=https://nama-backend-anda.vercel.app/
```

---

## Hasil 5 Pengujian Keamanan Wajib (Emulator `Pixel_API_35`)

| No | Skenario Uji | Hasil |
|---|---|---|
| **1** | **Login Salah** (password salah) | **Lulus** — banner *"Email atau password salah"* tampil dan `jwt_token` tidak tersimpan (`secure_auth_prefs.xml` hanya berisi 2 keyset internal). |
| **2** | **Session Persistence** (tutup paksa / reboot emulator) | **Lulus** — saat dibuka ulang, aplikasi langsung masuk ke Dashboard dengan 3 catatan dari Supabase tanpa meminta login ulang. |
| **3** | **Encrypted Storage (`AES-256`)** | **Lulus** — `secure_auth_prefs.xml` berisi 3 entri terenkripsi (`AES256_SIV` untuk key, `AES256_GCM` untuk value); tidak ada JWT plaintext (`eyJ...`). |
| **4** | **Runtime Permission Kamera (Ditolak)** | **Lulus** — pesan ramah *"Izin kamera ditolak. Fitur catatan tetap berjalan normal tanpa kamera."* tampil tanpa crash. |
| **5** | **`FLAG_SECURE`** (Anti-Screenshot) | **Lulus** — `screencap` saat UI login aktif menghasilkan layar hitam penuh (terblokir oleh sistem Android). |

> **Catatan transparan:** Screenshot visual UI (`01-login`, `01b-login-error`, `02-dashboard`, `02-dashboard-profil`, `02b-camera-denied`, `04-error-retry`) diambil dari aplikasi asli yang berjalan di `Pixel_API_35` sebelum `FLAG_SECURE` diaktifkan kembali pada build final. Screenshot `05-flag-secure.png` diambil saat `FLAG_SECURE` aktif di `MainActivity.kt`.

---

## Dokumentasi & Bukti Screenshot

### 1. Halaman Login & Uji Login Salah
| Login Bersih | Login Salah (Error Banner) |
|---|---|
| ![Halaman Login](docs/screenshots/01-login.png) | ![Login Salah](docs/screenshots/01b-login-error.png) |

### 2. Dashboard Catatan (Supabase + JWT) & Sheet Profil / Izin Kamera
| Dashboard Catatan | Sheet Profil & Keamanan | Izin Kamera Ditolak (Graceful) |
|---|---|---|
| ![Dashboard Catatan](docs/screenshots/02-dashboard.png) | ![Profil & Keamanan](docs/screenshots/02-dashboard-profil.png) | ![Kamera Ditolak](docs/screenshots/02b-camera-denied.png) |

### 3. Bukti File XML Terenkripsi AES-256 (`secure_auth_prefs.xml`)
*(Isi asli diekstrak dari `/data/data/com.example.databaseapp074/shared_prefs/secure_auth_prefs.xml` pada emulator `Pixel_API_35` menggunakan `adb shell run-as com.example.databaseapp074 cat shared_prefs/secure_auth_prefs.xml`.)*

![Encrypted XML](docs/screenshots/03-encrypted-xml.png)

### 4. Network State Offline (Airplane Mode + Tombol Coba Lagi) & Uji `FLAG_SECURE`
| Offline Error + Retry (Airplane Mode) | `FLAG_SECURE` Aktif (Screenshot Diblokir) |
|---|---|
| ![Offline Error + Retry](docs/screenshots/04-error-retry.png) | ![FLAG_SECURE](docs/screenshots/05-flag-secure.png) |
