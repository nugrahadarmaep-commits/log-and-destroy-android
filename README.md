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
# Contoh untuk server lokal emulator (default jika tidak diisi):
API_BASE_URL=http://10.0.2.2:3000/

# Atau ganti ke URL HTTPS Vercel setelah backend di-deploy:
# API_BASE_URL=https://nama-backend-anda.vercel.app/
```

---

## Checklist 5 Pengujian Keamanan Wajib (Pertemuan 13)
1. **Uji Login Salah:** Masukkan password salah → tampil pesan error, token tidak tersimpan.
2. **Uji Session Persistence:** Login sukses → tutup aplikasi dari Recent Apps → buka kembali → otomatis masuk ke dashboard catatan.
3. **Uji Encrypted Storage (Device Explorer):** Buka `/data/data/com.example.databaseapp074/shared_prefs/secure_auth_prefs.xml` → key & value tampak teracak/terenkripsi AES-256.
4. **Uji Runtime Permission Kamera:** Buka sheet *Profil & Keamanan* → tekan *Aktifkan Kamera* → tolak → muncul pesan ramah tanpa crash (dan tombol *Pengaturan* jika ditolak permanen).
5. **Uji `FLAG_SECURE`:** Ambil screenshot di Emulator → ditolak / layar hitam.

---

## Dokumentasi & Bukti Screenshot
*(Tambahkan file screenshot hasil pengujian ke folder `docs/screenshots/` sesuai nama file di bawah agar otomatis tampil di README ini.)*

| Bukti | Deskripsi | Preview |
|---|---|---|
| **1. Halaman Login / Register** | Validasi email `@`, password ≥ 6 karakter, `PasswordVisualTransformation`, toggle mata | `docs/screenshots/01-login.png` |
| **2. Dashboard Catatan & Profil** | Daftar catatan terproteksi JWT, profil user + role, tombol izin Kamera & Logout | `docs/screenshots/02-dashboard-profil.png` |
| **3. Encrypted Storage (Device Explorer)** | Bukti file `secure_auth_prefs.xml` terenkripsi AES-256 | `docs/screenshots/03-encrypted-xml.png` |
| **4. Network State (Error + Retry)** | Kondisi offline (Airplane Mode) dengan tombol **Coba Lagi** | `docs/screenshots/04-error-retry.png` |
| **5. Uji `FLAG_SECURE`** | Bukti proteksi screenshot layar sensitif | `docs/screenshots/05-flag-secure.png` |
