# Log & Destroy (Android) — Tugas Pemrograman Mobile Pertemuan 12

Aplikasi Android native berbasis **Kotlin & Jetpack Compose (Material 3)** yang menerapkan konsumsi **REST API**, JSON Serialization, dan **Network State Management** (`Loading`, `Success`, `Error` + Retry).

## Tech Stack
- **UI:** Jetpack Compose (Material 3, Edge-to-Edge)
- **Arsitektur:** UDF / MVVM (`UI → ViewModel → Repository → Retrofit ApiService`)
- **Networking:** Retrofit 2, OkHttp, `kotlinx.serialization`, Coroutines
- **Network State:** `sealed interface CatatanNetworkState` (`Loading`, `Success`, `Error`) + tombol **Coba Lagi** & **Refresh**
- **Preferensi Lokal:** Preferences DataStore (`namaPengguna`, `tampilkanIsi`)
- **Backend API:** [log-and-destroy-api](https://github.com/nugrahadarmaep-commits/log-and-destroy-api) (Bun + ElysiaJS + Drizzle ORM + Supabase PostgreSQL)

## Konfigurasi Base URL
Atur `API_BASE_URL` di `app/build.gradle.kts`:
```kotlin
buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:3000/\"")
```
*(Ganti ke URL HTTPS Vercel setelah backend di-deploy, wajib diakhiri `/`).*

## Skenario Pengujian Pertemuan 12
1. **Loading:** Indikator memuat tampil saat aplikasi dibuka atau tombol Refresh ditekan.
2. **Success:** Daftar catatan tampil dari Supabase dan mendukung CRUD (`GET`, `POST`, `PUT`, `DELETE`).
3. **Error + Retry:** Aktifkan Airplane Mode → muncul tampilan error ramah + tombol **Coba Lagi** tanpa crash.
