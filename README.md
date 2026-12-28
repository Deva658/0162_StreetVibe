# StreetVibe — Aplikasi Mobile E-Commerce Pakaian Preloved

Aplikasi mobile Android berbasis **Kotlin & Jetpack Compose** dengan arsitektur **MVVM** dan navigasi terpisah (**Navigation Compose**) untuk jual beli pakaian *preloved* dan *streetwear* (7 kategori: *Celana, Baju/Kemeja, Kaos, Topi, Jaket & Outerwear, Sepatu, Tas & Aksesoris*). Aplikasi terhubung ke REST API Node.js/Express dan basis data **PostgreSQL (`streetvibe_db`)** dengan autentikasi JWT (*Access Token* & *Refresh Token*), **tanpa Room Database**.

- **Nama / NIM:** Deva Aditya Sayputra (`20240140162`)
- **Repositori Mobile:** https://github.com/Deva658/0162_StreetVibe.git
- **Repositori Backend API:** https://github.com/Deva658/0162_API_StreetVibe.git
- **Minimum OS:** Android 8.0 Oreo (`minSdk = 26`, `compileSdk = 37`, `targetSdk = 37`)

---

## 1. Status Fitur Proyek (Mobile Android)

Seluruh fitur utama dari tahap fondasi hingga transaksi dan arsip lokal *E-Receipt* telah terimplementasi dan terverifikasi pada riwayat *commit* (`484984d`–`a0ca902`) dengan antarmuka bertema **StreetVibe Dark Archive** (`ObsidianBg` `#0E0F12`, `GraphiteSurface` `#181A20`, aksen `AcidLime` `#C6F432`).

| Kategori | Fitur & Spesifikasi | Status |
| :--- | :--- | :---: |
| **Konfigurasi Proyek** | Gradle (`libs.versions.toml`, `build.gradle.kts`), `BuildConfig`, izin internet, fitur kamera opsional, `usesCleartextTraffic`, `FileProvider` (`file_paths.xml`), `strings.xml`, `dimens.xml` | Selesai |
| **Arsitektur & Navigasi** | Pola MVVM (`ContainerApp`, `PenyediaViewModel`), 12 rute navigasi terpisah tanpa `NavController` di layer `view/`, sinkronisasi lintas layar via `savedStateHandle` | Selesai |
| **Autentikasi & Validasi** | Register (validasi nama lengkap, email, no. HP digit-only 10–15 digit, password min. 8 karakter & konfirmasi, pilihan role `buyer`/`seller`), Login JWT, dialog konfirmasi Logout | Selesai |
| **Sesi & Auto-Refresh JWT** | Penyimpanan sesi atomik & *thread-safe* (`FileStorageHelper` → `streetvibe_session.json`), `AuthInterceptor`, `TokenAuthenticator`, `SharedFlow` `sessionExpiredEvents` & redirect otomatis ke Login saat token refresh ditolak, penentuan rute awal berdasarkan status login di `MainActivity` | Selesai |
| **Katalog, Search & Multi-Filter** | Grid 2 kolom produk `Tersedia`, label kategori & badge kondisi produk, pencarian kata kunci dengan pembatalan tugas (`Job`), chip filter kategori, serta *Bottom Sheet* filter ukuran, kondisi, dan rentang harga (`REQ-10`, `REQ-11`) | Selesai |
| **Detail Produk** | Tampilan foto (Coil), kategori, merek (default `"Unbranded"`), ukuran, kondisi, status, harga, deskripsi, info penjual, serta deteksi produk milik sendiri (`isOwnProduct`) agar penjual tidak membeli barangnya sendiri | Selesai |
| **Profil, Cari Penjual & Mode Seller** | Edit profil & alamat (dengan validasi nama), aktivasi mode penjual (`buyer` → `seller`) dengan pembaruan token, pencarian penjual (`SellerData` / `GET api/auth/sellers`), dan hapus akun dengan dialog konfirmasi (`DELETE api/auth/profile`) (`REQ-4`) | Selesai |
| **Etalase Seller & CRUD Produk** | Filter status (`Semua`/`Tersedia`/`Terjual`), tambah/ubah/hapus produk, validasi harga, pilih foto via galeri (`OpenDocument`) & kamera (`TakePicture` + `FileProvider`), kompresi otomatis JPEG ≤ 2 MB (`ImageCompressor`) beserta pengelolaan file sementara dan validasi format `JPG/JPEG/PNG/WEBP` (`REQ-6`) | Selesai |
| **CRUD & Pencarian Kategori** | Tambah, ubah, hapus, serta pencarian kategori dengan *debounce* (`GET api/products/categories?search=`) (`REQ-9`) | Selesai |
| **Checkout & Siklus Pesanan** | Checkout alamat, kurir (`JNE`, `J&T`, `SiCepat`, `AnterAja`, `POS Indonesia`), metode pembayaran (`Transfer Bank`, `E-Wallet`, `QRIS`, `COD`), status transaksi (`Menunggu` → `Diproses Penjual` → `Dikirim` + validasi regex `nomor_resi` → `Selesai`/`Dibatalkan`), filter/pencarian pesanan, serta hapus pesanan dibatalkan dengan konfirmasi (`REQ-12`–`REQ-14`) | Selesai |
| **Arsip File Lokal E-Receipt** | Penyimpanan, pembacaan, pencarian, dan penghapusan offline *E-Receipt* JSON terisolasi per `idUser` (`receipts/user_<idUser>/`) beserta fitur input & penyimpanan catatan lokal (`LocalEReceipt`) tanpa Room Database (`REQ-15`, `REQ-16`) | Selesai |
| **Tema StreetVibe Dark Archive** | Palet warna gelap kustom di `Color.kt` dan `Theme.kt` (`ObsidianBg`, `GraphiteSurface`, `AcidLime`, badge status `Emerald`/`Error`), diterapkan pada `HalamanHome`, `HalamanDetailProduk`, dan tema global Material 3 | Selesai |

---

## 2. Progress Mingguan (Weekly Progress)

Total riwayat *commit* pada *branch* `main`: **211 *commit*** (`484984d` hingga `a0ca902`).

### 📅 Inisialisasi Repositori (7 Desember 2026 — 1 *commit*)
- **Initial Commit** ( `484984d` ): Inisialisasi proyek Android Studio (`com.example.streetvibe`) dengan template Jetpack Compose dan konfigurasi dasar Gradle.

### 📅 Minggu 3 (19 Desember 2026 — 25 Desember 2026)
- **Konfigurasi Versi Pustaka (`libs.versions.toml`)** ( `164cc19` , `07cecda` , `7ccd99b` , `3245456` , `96efcec` , `66d7182` , `7bdcc77` , `66d3a76` , `b9105cc` , `d66e6c5` ): Pembaruan versi pustaka dan penambahan dependensi ViewModel Compose, Material Icons Extended, Navigation Compose, Retrofit 2, Kotlinx Serialization, OkHttp + Logging Interceptor, serta Coil Compose.
- **Konfigurasi Gradle & Plugin (`build.gradle.kts`)** ( `a3890ce` , `0732c63` , `fe3b571` , `0cb9bb1` , `087cf4f` , `c2df51c` , `11567d0` , `3740c46` ): Pembaruan `minSdk = 26`, pemasangan plugin `kotlin-serialization`, dan pendaftaran seluruh dependensi ke modul aplikasi.
- **Resource UI & `AndroidManifest.xml`** ( `20b4aae` , `69e35a6` , `8f85704` , `0bfa788` , `7988016` , `b2b4164` , `81004f8` , `899bb6c` , `0550af1` , `c3a691a` , `2e67a95` ): Penyusunan `strings.xml` (nama aplikasi, slogan, autentikasi, navigasi, 7 kategori SRS, detail produk, dan pesan umpan balik), `dimens.xml` (*padding*, *spacing*, radius, elevasi, ukuran komponen, dan tipografi), serta izin akses internet dan `usesCleartextTraffic` beserta nama kelas aplikasi.
- **Pembuatan Kerangka Awal `viewmodel/`, `view/`, Navigasi & App** ( `9cce8f6` , `c3cff54` , `38b5f29` , `29dce5c` , `c33d98a` , `db34530` , `5228c23` , `759eecb` , `ca48af2` , `d7ce913` ): Penyiapan berkas awal ViewModel (`Auth`, `Home`, `DetailProduk`, `PenyediaViewModel`), halaman (`Login`, `Register`, `Home`, `DetailProduk`), `PetaNavigasi`, dan `StreetVibeApp`.
- **Pembuatan Kerangka Awal `modeldata/`, `apiservice/`, `repositori/` & `route/`** ( `810a82f` , `6fc07c9` , `c9b1ae2` , `92300cd` , `6c0cb35` , `435f29c` , `c188b1d` , `1340502` , `9ec32dc` , `dc6ade6` , `e78a56f` , `8196af9` , `74dc5d4` ): Penyiapan berkas awal model data (`AuthModels`, `ProductModels`), `AuthInterceptor`, `StreetVibeApiService`, penyimpanan lokal (`FileStorageHelper`), repositori (`AuthRepository`, `ProductRepository`, `ContainerApp`), dan kelima berkas rute navigasi.
- **Implementasi Model Data, Jaringan, Sesi & Repositori** ( `21b6274` , `d27c9d3` , `b3c8b71` , `6b2feb2` , `385bb79` , `00b1c24` , `4161b86` , `3e1d844` ): Implementasi `AuthInterceptor` & `TokenAuthenticator` (auto-refresh JWT), model data autentikasi & produk (`CategoryData`, `ProductData`), antarmuka `StreetVibeApiService`, `FileStorageHelper` (`streetvibe_session.json`), `AuthRepository`, `ProductRepository`, serta `DefaultContainerApp`.
- **Implementasi Rute & Navigasi Terpisah (`uicontroller/`)** ( `278d02b` , `018e057` , `dd455e1` , `d36848f` , `3f69cf5` , `96088cf` ): Implementasi antarmuka `DestinasiNavigasi`, objek rute `Login`, `Register`, `Home`, `DetailProduk` (dengan argumen `idProduk`), serta pusat navigasi `PetaNavigasi.kt`.
- **Implementasi ViewModel & Dependency Injection (`viewmodel/`)** ( `9a4d60c` , `8c2287b` , `6dd4ef3` , `6bb89c0` ): Implementasi `AuthViewModel`, `HomeViewModel`, `DetailProdukViewModel`, serta inisialisasi terpusat di `PenyediaViewModel`.
- **Implementasi Antarmuka Jetpack Compose (`view/`)** ( `0316a17` , `2078be8` , `4d626cd` , `9aee214` ): Implementasi `HalamanDetailProduk`, `HalamanHome`, `HalamanLogin`, dan `HalamanRegister` memakai `strings.xml`, `dimens.xml`, dan Coil tanpa `NavController` di layer `view/`.
- **Inisialisasi `StreetVibeApp` & Refaktorisasi `MainActivity`** ( `55b0924` , `65e8d9c` ): Inisialisasi `ContainerApp` di `StreetVibeApp.onCreate` dan penyesuaian `MainActivity` untuk menentukan rute awal berdasarkan status autentikasi pengguna.
- **Dokumentasi Awal (`README.md`)** ( `8a6c5c7` ): Penambahan berkas dokumentasi progres awal repositori (`README.md`).

### 📅 Minggu 4 (27 Desember 2026 - 28 Desember 2026 — 133 *commit*)

**27 Desember 2026 (91 *commit*)**
- **Resource UI (`strings.xml`, `dimens.xml`)** ( `0c4c5a6` , `495aadf` , `b4a9cef` , `8f1b7e7` , `3e07462` , `ba7e9dc` , `b91b06b` , `efbbd56` , `cd55ec7` , `8c61481` , `97543a3` ): Penambahan string validasi lanjutan & dialog konfirmasi, pencarian & multi-filter, profil & mode penjual, etalase seller & pengelolaan kategori/foto, checkout & transaksi, *E-Receipt*, validasi nama lengkap, serta dimensi gambar dan elemen UI.
- **Model Data, Endpoint API, Penyimpanan Lokal & Repositori** ( `302a29d` , `6714713` , `c4ef097` , `36445bd` , `2b865d5` , `e28d7bc` , `ffd3a17` , `463d583` , `5effd03` , `c346144` , `5742a6d` ): Penambahan `UpdateProfileResponse`, model kategori/mutasi produk, model transaksi & *E-Receipt*, endpoint CRUD kategori dan transaksi di `StreetVibeApiService`, fungsi simpan/ambil/hapus *E-Receipt* lokal, fungsi perbarui profil, CRUD kategori & produk, `TransactionRepository`, serta registrasi ke `ContainerApp` dan pembaruan timeout `OkHttpClient`.
- **Validasi Lanjutan Autentikasi, Search & Multi-Filter Home** ( `5f8dfa6` , `fb9dbc4` , `7cda53b` , `f3b0cc6` , `ae9c0a7` , `a16b6ac` , `47f02ca` ): Penambahan state & validasi form login/registrasi (termasuk validasi nama lengkap), refaktor `HalamanLogin` dan `HalamanRegister`, pengelolaan state filter/pencarian di `HomeViewModel`, peningkatan `HalamanHome` (search, filter, kartu produk), serta integrasi `HomeViewModel` dan penanganan logout di `PetaNavigasi`.
- **Profil Pengguna & Aktivasi Mode Seller** ( `4219fc9` , `5e73aa5` , `0bf070f` , `3db8145` , `f516ba1` , `00c2262` , `88ec497` , `d21aa6a` , `8c095ef` ): Penambahan rute `DestinasiProfil`, implementasi `ProfileViewModel` (termasuk validasi nama) dan `HalamanProfil`, registrasi di `PenyediaViewModel`, serta navigasi & sinkronisasi status profil di `HalamanHome`.
- **Etalase Seller, Form Produk & Kelola Kategori** ( `7d12a70` , `1344934` , `1114b04` , `0b97d3d` , `fb4c00f` , `8d51a00` , `ef5756c` , `8b28b64` , `2272822` , `7e44abf` , `7fa8347` , `617ef48` , `13e978e` , `5bdf42d` , `e277b44` , `6447a45` , `bfa8400` , `952261e` , `fa3cd6b` , `3cd8ce7` , `c4313be` ): Penambahan rute `DestinasiEtalaseSeller`, `DestinasiFormProduk`, `DestinasiKelolaKategori`; implementasi `SellerProductsViewModel`, `FormProdukViewModel`, `CategoryViewModel`, `HalamanEtalaseSeller`, `HalamanFormProduk` (unggah gambar, validasi, & pemilih media `OpenDocument`), `HalamanKelolaKategori` (tambah/edit/hapus); registrasi ViewModel di `PenyediaViewModel`; serta integrasi navigasi di `PetaNavigasi`.
- **Checkout, Riwayat/Detail Transaksi & Arsip E-Receipt Lokal** ( `0dd9c19` , `7f92a6c` , `bd446ec` , `3585984` , `0b224f7` , `9004555` , `9c1a3b6` , `d7063d1` , `05e2a6e` , `305cd99` , `19b1200` , `7cdeb8d` , `b49490d` , `7ef641f` , `a13e903` , `eea488d` , `3c63ea8` , `44056e4` , `bd3885e` , `06fefed` , `4c1ae59` , `8faaa05` , `eab882f` , `2831eb1` , `f25855f` , `47f1e36` , `b62fed0` , `487bdca` , `637fdf5` , `75cd058` , `3f7ce3e` ): Penambahan rute `DestinasiCheckout`, `DestinasiRiwayatTransaksi`, `DestinasiDetailTransaksi`, `DestinasiEReceipt`; implementasi `CheckoutViewModel`, `TransactionListViewModel`, `DetailTransaksiViewModel`, `EReceiptViewModel`, beserta keempat halamannya; registrasi di `PenyediaViewModel` & `PetaNavigasi`; penyesuaian status fleksibel `diproses` / `Diproses Penjual`; konsistensi data pembeli; serta refaktor isolasi penyimpanan *E-Receipt* per pengguna dan penanganan error file.
- **Penyesuaian Awal `MainActivity`** ( `8a8c05f` ): Pengaturan sementara tujuan awal ke `DestinasiLogin` dan pembersihan sesi saat inisialisasi `MainActivity` *(kemudian diperbarui kembali pada commit `f1d167e`)*.

**28 Desember 2026 (42 *commit*)**
- **Tema *StreetVibe Dark Archive* & Penyesuaian UI Awal** ( `118e9d9` , `c06ec78` , `e36baeb` , `7e68a29` ): Penambahan palet warna *StreetVibe Dark Archive* di `Color.kt`, pembaruan tema gelap di `Theme.kt`, penyesuaian warna dan logika tombol beli di `HalamanDetailProduk`, serta penambahan ikon bulat header dan penyesuaian warna di `HalamanHome`.
- **Logika Kepemilikan Produk & Validasi Format Resi** ( `7caee7d` , `ae5327d` , `b67cf6d` , `680cb90` ): Injeksi `AuthRepository` dan deteksi produk milik sendiri (`isOwnProduct`) pada `DetailProdukViewModel`, validasi regex format `nomor_resi` di `DetailTransaksiViewModel`, serta string tombol produk milik sendiri & pesan kesalahan validasi resi di `strings.xml`.
- **Kamera, *FileProvider*, `BuildConfig` & Kompresi Gambar** ( `5cdef86` , `8d52c93` , `ba23a38` , `4326d54` , `8c30eb5` , `e3789b1` , `08625b3` , `415363b` ): Pembuatan dan penyempurnaan `ImageCompressor.kt` (kompresi JPEG ≤ 2 MB dan pengelolaan file sementara), konfigurasi izin kamera opsional & `FileProvider` di `AndroidManifest.xml`, penambahan `res/xml/file_paths.xml`, dukungan `BuildConfig` di `app/build.gradle.kts`, serta integrasi pengambilan foto kamera/galeri, validasi format, dan status kompresi di `FormProdukViewModel` & `HalamanFormProduk`.
- **Keamanan Sesi JWT & Redirect Sesi Kedaluwarsa** ( `7e7184a` , `f752cdb` , `188bd88` , `ed04df9` , `f1d167e` ): Perbaikan *token refresh* & callback sesi kedaluwarsa di `AuthInterceptor.kt`, `SharedFlow` `sessionExpiredEvents` & pembaruan *logging interceptor* di `ContainerApp.kt`, penyimpanan sesi atomik & *thread-safe* di `FileStorageHelper.kt`, *auto-redirect* ke halaman Login saat *refresh token* ditolak di `PetaNavigasi.kt`, serta pembaruan `MainActivity.kt` untuk menentukan tujuan awal berdasarkan status login pengguna.
- **Pencarian Penjual & Hapus Akun** ( `e239fe9` , `53148ae` , `2d74def` , `4a122d1` , `af6633b` ): Penambahan model `SellerData` (`AuthModels.kt`), fungsi pencarian penjual & hapus akun di `AuthRepository.kt`, endpoint penjual, hapus akun, serta parameter pencarian kategori & transaksi di `StreetVibeApiService.kt`, serta dialog pencarian penjual & konfirmasi hapus akun di `ProfileViewModel.kt` dan `HalamanProfil.kt`.
- **Pencarian Kategori, Validasi Produk & Peningkatan Katalog** ( `ff19a9b` , `4503310` , `87ca148` , `160ebed` , `ae3e0c1` , `e6f9801` , `ddb558b` , `ef7eed1` ): Pembaruan teks & komentar `strings.xml`, penambahan label kategori, penyesuaian offset, badge kondisi & tampilan gambar di `HalamanHome.kt`, pembatalan tugas pencarian & perbaikan `loadProducts` di `HomeViewModel.kt`, nilai default `"Unbranded"` pada `ProductModels.kt`, parameter pencarian kategori & validasi harga di `ProductRepository.kt`, serta pencarian kategori dengan *debounce* di `CategoryViewModel.kt` dan `HalamanKelolaKategori.kt`.
- **Pencarian/Hapus Pesanan & Catatan Lokal *E-Receipt*** ( `d2f4911` , `730e4ce` , `8b499c0` , `3f30de3` , `18a1b29` , `da68cb4` , `214e82f` ): Atribut catatan default di `TransactionModels.kt`, fitur pencarian & penghapusan pesanan beserta dialog konfirmasi (`TransactionRepository.kt`, `TransactionListViewModel.kt`, `HalamanRiwayatTransaksi.kt`), serta input, penyimpanan, dan pembaruan catatan lokal `LocalEReceipt` (`DetailTransaksiViewModel.kt`, `EReceiptViewModel.kt`, `HalamanEReceipt.kt`).
- **Sinkronisasi *Branch* Remote** ( `a0ca902` ): Penggabungan perubahan dari `origin/main` (*merge commit*).

---

## 3. Struktur Proyek (`com.example.streetvibe`)

```text
com.example.streetvibe/
├── StreetVibeApp.kt
├── MainActivity.kt
├── apiservice/
│   ├── AuthInterceptor.kt         # AuthInterceptor & TokenAuthenticator (auto-refresh JWT)
│   └── StreetVibeApiService.kt    # Endpoint Auth, Sellers, Kategori, Produk, Transaksi
├── modeldata/
│   ├── AuthModels.kt              # Register, Login, Refresh, Profile, SellerData
│   ├── ProductModels.kt           # CategoryData, ProductData, Category/Product response
│   └── TransactionModels.kt       # Transaction request/response, EReceiptData, LocalEReceipt
├── repositori/
│   ├── ContainerApp.kt            # DefaultContainerApp, OkHttp, Retrofit, sessionExpiredEvents
│   ├── FileStorageHelper.kt       # Sesi atomik JWT & arsip E-Receipt terisolasi per idUser
│   ├── ImageCompressor.kt         # Kompresi JPEG otomatis <= 2 MB + file sementara
│   ├── AuthRepository.kt
│   ├── ProductRepository.kt
│   └── TransactionRepository.kt
├── uicontroller/
│   ├── PetaNavigasi.kt            # HostNavigasi, auto-redirect 401/403, refresh savedStateHandle
│   └── route/
│       ├── DestinasiNavigasi.kt
│       ├── DestinasiLogin.kt
│       ├── DestinasiRegister.kt
│       ├── DestinasiHome.kt
│       ├── DestinasiProfil.kt
│       ├── DestinasiEtalaseSeller.kt
│       ├── DestinasiFormProduk.kt
│       ├── DestinasiKelolaKategori.kt
│       ├── DestinasiDetailProduk.kt
│       ├── DestinasiCheckout.kt
│       ├── DestinasiRiwayatTransaksi.kt
│       ├── DestinasiDetailTransaksi.kt
│       └── DestinasiEReceipt.kt
├── view/
│   ├── HalamanLogin.kt
│   ├── HalamanRegister.kt
│   ├── HalamanHome.kt
│   ├── HalamanProfil.kt
│   ├── HalamanEtalaseSeller.kt
│   ├── HalamanFormProduk.kt
│   ├── HalamanKelolaKategori.kt
│   ├── HalamanDetailProduk.kt
│   ├── HalamanCheckout.kt
│   ├── HalamanRiwayatTransaksi.kt
│   ├── HalamanDetailTransaksi.kt
│   └── HalamanEReceipt.kt
├── viewmodel/
│   ├── provider/
│   │   └── PenyediaViewModel.kt
│   ├── AuthViewModel.kt
│   ├── HomeViewModel.kt
│   ├── DetailProdukViewModel.kt
│   ├── ProfileViewModel.kt
│   ├── SellerProductsViewModel.kt
│   ├── FormProdukViewModel.kt
│   ├── CategoryViewModel.kt
│   ├── CheckoutViewModel.kt
│   ├── TransactionListViewModel.kt
│   ├── DetailTransaksiViewModel.kt
│   └── EReceiptViewModel.kt
└── ui/theme/
    ├── Color.kt                   # Palet StreetVibe Dark Archive
    ├── Theme.kt                   # StreetvibeTheme (DarkColorScheme)
    └── Type.kt
```

Resource pendukung utama:
- `app/src/main/AndroidManifest.xml` (izin `INTERNET`, fitur kamera opsional, `usesCleartextTraffic`, dan `FileProvider`)
- `app/src/main/res/xml/file_paths.xml` (konfigurasi path kamera untuk `FileProvider`)
- `app/src/main/res/values/` (`strings.xml`, `dimens.xml`, `colors.xml`, `themes.xml`)

---

## 4. Konfigurasi Menjalankan Proyek

1. Pastikan server REST API **StreetVibe Backend** (`0162_API_StreetVibe`) berjalan di port `3000`.
2. URL dasar emulator default berada di `ContainerApp.kt`:
   ```kotlin
   override val baseUrl: String = "[http://10.0.2.2:3000/](http://10.0.2.2:3000/)"
   ```
   Jika dijalankan di perangkat fisik, ganti dengan alamat IP lokal komputer dalam jaringan Wi-Fi yang sama.
3. Buka proyek di Android Studio, lakukan *Gradle Sync*, lalu jalankan di emulator atau perangkat dengan minimal Android 8.0 (`minSdk = 26`).
