# StreetVibe — Aplikasi Mobile E-Commerce Pakaian Preloved

Aplikasi mobile Android berbasis **Kotlin & Jetpack Compose** dengan arsitektur **MVVM** dan navigasi terpisah (**Navigation Compose**) untuk jual beli pakaian *preloved* dan *streetwear* (7 kategori: *Celana, Baju/Kemeja, Kaos, Topi, Jaket & Outerwear, Sepatu, Tas & Aksesoris*). Aplikasi terhubung ke REST API Node.js/Express dan basis data **PostgreSQL (`streetvibe_db`)** dengan autentikasi JWT (*Access Token* & *Refresh Token*), **tanpa Room Database**.

- **Nama / NIM:** Deva Aditya Sayputra (`20240140162`)
- **Repositori Mobile:** https://github.com/Deva658/0162_StreetVibe.git
- **Repositori Backend API:** https://github.com/Deva658/0162_API_StreetVibe.git
- **Minimum OS:** Android 8.0 Oreo (`minSdk = 26`)

---

## 1. Status Fitur Proyek (Mobile Android)

Saat ini pengembangan aplikasi mobile berada pada **Milestone 50% Pertama** (fondasi proyek, autentikasi dasar, sesi token lokal, navigasi terpisah, katalog 7 kategori, dan detail produk telah terintegrasi dan berjalan di emulator).

| Kategori | Fitur & Spesifikasi | Status |
| :--- | :--- | :---: |
| **Konfigurasi Proyek** | Gradle (`libs.versions.toml`, `build.gradle.kts`), izin internet & *cleartext*, `strings.xml`, `dimens.xml` | Selesai |
| **Arsitektur & Navigasi** | Pola MVVM (`ContainerApp`, `PenyediaViewModel`) & navigasi terpisah tanpa `NavController` di layer `view/` | Selesai |
| **Autentikasi Dasar** | Register (validasi email & password min. 8 karakter, pilihan role `buyer`/`seller`), Login JWT, Logout | Selesai |
| **Sesi & Auto-Refresh JWT** | Penyimpanan sesi lokal (`FileStorageHelper` → `streetvibe_session.json`), `AuthInterceptor`, `TokenAuthenticator` | Selesai |
| **Katalog & 7 Kategori** | Grid katalog produk `Tersedia` dan chip filter 7 kategori resmi SRS dari REST API | Selesai |
| **Detail Produk** | Tampilan foto (Coil), kategori, merek, ukuran, kondisi, status, harga, deskripsi, dan info penjual | Selesai |
| **Validasi Lanjutan & Dialog** | Filter digit-only nomor HP, konfirmasi kata sandi, *inline error* per kolom, pop-up konfirmasi Logout | Tahap Berikutnya |
| **Search & Multi-Filter** | Pencarian kata kunci serta filter ukuran, tingkat kondisi, dan rentang harga (`REQ-10`, `REQ-11`) | Tahap Berikutnya |
| **Profil & Mode Seller** | Edit profil, alamat pengiriman, dan aktivasi mode penjual (`buyer` → `seller`) (`REQ-4`) | Tahap Berikutnya |
| **Etalase Seller & CRUD** | Tambah/ubah/hapus produk, upload foto maks. 2 MB (`multipart/form-data`), CRUD kategori (`REQ-6`, `REQ-9`) | Tahap Berikutnya |
| **Checkout & Siklus Pesanan** | Checkout alamat/kurir/pembayaran, penguncian `Terjual`, input `nomor_resi`, konfirmasi `Selesai` (`REQ-12`–`REQ-14`) | Tahap Berikutnya |
| **Arsip File Lokal E-Receipt** | Penyimpanan dan pembacaan offline bukti transaksi digital (*E-Receipt*) tanpa Room Database (`REQ-15`, `REQ-16`) | Tahap Berikutnya |

---

## 2. Progress Mingguan (Weekly Progress)

Total riwayat repositori saat ini: **77 *commit*** di *branch* `main` (terakhir pada `65e8d9c`).

### 📅 Inisialisasi Repositori (7 Desember 2026 — 1 *commit*)
- **Initial Commit** ( `484984d` ): Inisialisasi proyek Android Studio (`com.example.streetvibe`) dengan template Jetpack Compose dan konfigurasi dasar Gradle.

### 📅 Minggu 3 (19 Dsember 2026 - 25 Desember 2026)
- **Konfigurasi Versi Pustaka (`libs.versions.toml`)** ( `164cc19` , `07cecda` , `7ccd99b` , `3245456` , `96efcec` , `66d7182` , `7bdcc77` , `66d3a76` , `b9105cc` , `d66e6c5` ): Pembaruan versi pustaka dan penambahan dependensi ViewModel Compose, Material Icons Extended, Navigation Compose, Retrofit 2, Kotlinx Serialization, OkHttp + Logging Interceptor, serta Coil Compose.
- **Konfigurasi Gradle & Plugin (`build.gradle.kts`)** ( `a3890ce` , `0732c63` , `fe3b571` , `0cb9bb1` , `087cf4f` , `c2df51c` , `11567d0` , `3740c46` ): Pembaruan `minSdk = 26`, pemasangan plugin `kotlin-serialization`, dan pendaftaran seluruh dependensi ke modul aplikasi.
- **Resource UI & `AndroidManifest.xml`** ( `20b4aae` , `69e35a6` , `8f85704` , `0bfa788` , `7988016` , `b2b4164` , `81004f8` , `899bb6c` , `0550af1` , `c3a691a` , `2e67a95` ): Penyusunan `strings.xml` (nama aplikasi, slogan, autentikasi, navigasi, 7 kategori SRS, detail produk, dan pesan umpan balik), `dimens.xml` (*padding*, *spacing*, radius, elevasi, ukuran komponen, dan tipografi), serta izin akses internet dan `usesCleartextTraffic` beserta nama kelas aplikasi.
- **Pembuatan Kerangka Awal `viewmodel/`, `view/`, Navigasi & App** ( `9cce8f6` , `c3cff54` , `38b5f29` , `29dce5c` , `c33d98a` , `db34530` , `5228c23` , `759eecb` , `ca48af2` , `d7ce913` ): Penyiapan berkas awal ViewModel (`Auth`, `Home`, `DetailProduk`, `PenyediaViewModel`), halaman (`Login`, `Register`, `Home`, `DetailProduk`), `PetaNavigasi`, dan `StreetVibeApp`.
- **Pembuatan Kerangka Awal `modeldata/`, `apiservice/`, `repositori/` & `route/`** ( `810a82f` , `6fc07c9` , `c9b1ae2` , `92300cd` , `6c0cb35` , `435f29c` , `c188b1d` , `1340502` , `9ec32dc` , `dc6ade6` , `e78a56f` , `8196af9` , `74dc5d4` ): Penyiapan berkas awal model data (`AuthModels`, `ProductModels`), `AuthInterceptor`, penyimpanan lokal (`FileStorageHelper`), repositori (`AuthRepository`, `ProductRepository`, `ContainerApp`), dan kelima berkas rute navigasi.
- **Implementasi Model Data, Jaringan, Sesi & Repositori** ( `21b6274` , `d27c9d3` , `b3c8b71` , `6b2feb2` , `385bb79` , `00b1c24` , `4161b86` , `3e1d844` ): Implementasi `AuthInterceptor` & `TokenAuthenticator` (auto-refresh JWT), model data autentikasi & produk (`CategoryData`, `ProductData`), antarmuka `StreetVibeApiService`, `FileStorageHelper` (`streetvibe_session.json`), `AuthRepository`, `ProductRepository`, serta `DefaultContainerApp`.
- **Implementasi Rute & Navigasi Terpisah (`uicontroller/`)** ( `278d02b` , `018e057` , `dd455e1` , `d36848f` , `3f69cf5` , `96088cf` ): Implementasi antarmuka `DestinasiNavigasi`, objek rute `Login`, `Register`, `Home`, `DetailProduk` (dengan argumen `idProduk`), serta pusat navigasi `PetaNavigasi.kt`.
- **Implementasi ViewModel & Dependency Injection (`viewmodel/`)** ( `9a4d60c` , `8c2287b` , `6dd4ef3` , `6bb89c0` ): Implementasi `AuthViewModel`, `HomeViewModel`, `DetailProdukViewModel`, serta inisialisasi terpusat di `PenyediaViewModel`.
- **Implementasi Antarmuka Jetpack Compose (`view/`)** ( `0316a17` , `2078be8` , `4d626cd` , `9aee214` ): Implementasi `HalamanDetailProduk`, `HalamanHome`, `HalamanLogin`, dan `HalamanRegister` memakai `strings.xml`, `dimens.xml`, dan Coil tanpa `NavController` di layer `view/`.
- **Inisialisasi `StreetVibeApp` & Refaktorisasi `MainActivity`** ( `55b0924` , `65e8d9c` ): Inisialisasi `ContainerApp` di `StreetVibeApp.onCreate` dan penyesuaian `MainActivity` untuk menentukan rute awal berdasarkan status login pengguna.

---

## 3. Struktur Proyek (`com.example.streetvibe`)

```text
com.example.streetvibe/
├── StreetVibeApp.kt
├── MainActivity.kt
├── apiservice/        # AuthInterceptor, TokenAuthenticator, StreetVibeApiService
├── modeldata/         # AuthModels, ProductModels, (TransactionModels untuk tahap berikutnya)
├── repositori/        # ContainerApp, FileStorageHelper, AuthRepository, ProductRepository
├── uicontroller/
│   ├── PetaNavigasi.kt
│   └── route/         # DestinasiNavigasi, Login, Register, Home, DetailProduk
├── view/              # HalamanLogin, HalamanRegister, HalamanHome, HalamanDetailProduk
├── viewmodel/
│   ├── provider/      # PenyediaViewModel
│   └── AuthViewModel, HomeViewModel, DetailProdukViewModel
└── ui/theme/
