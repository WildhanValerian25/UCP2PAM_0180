# UCP2PAM_0180 — TernakKU (Aplikasi Mobile Kotlin)

Aplikasi manajemen katalog hewan ternak **TernakKU** yang terhubung ke RESTful API Node.js/Express + MySQL dengan keamanan **JSON Web Token**.

| Branch | Isi |
|---|---|
| `main` | Source code aplikasi Android (Kotlin, Jetpack Compose) |
| `backend` | Source code RESTful API (Node.js, Express, Sequelize, MySQL) |

## Fitur
- **Register & Login**: authentication (email + password, bcrypt) → token JWT disimpan di DataStore
- **Authorization**: setiap request hewan otomatis membawa header `Authorization: Bearer <token>` lewat `AuthInterceptor`; jika server membalas 401/403, sesi dihapus dan user kembali ke Login
- **CRUDS Katalog Hewan**
  - Create: tambah hewan (nama, jenis, tanggal lahir via DatePicker, harga, status)
  - Read: daftar hewan & detail hewan (harga rupiah, umur otomatis)
  - Update: edit hewan (form yang sama, terisi data lama)
  - Delete: hapus dengan dialog konfirmasi
  - Search: cari berdasarkan nama/jenis/status (debounce 400 ms, `GET /hewan?q=`)
- Validasi input di aplikasi dan backend, pesan error dari server ditampilkan ke user
- Tetap login saat aplikasi dibuka ulang, tombol logout

## Arsitektur (MVVM)
```
com.example.ucp2pam_0180
├── data
│   ├── local/TokenManager.kt        # DataStore: simpan token & username
│   ├── model/                       # DTO auth & hewan
│   └── remote/                      # ApiService, RetrofitClient, AuthInterceptor
├── repository/                      # AuthRepository, HewanRepository
├── di/AppContainer.kt               # dependency injection manual
├── viewmodel/                       # Session, Login, Register, Home, Detail, Form + PenyediaViewModel
├── ui
│   ├── navigation/                  # DestinasiNavigasi + TernakNavHost (Navigation Compose)
│   ├── screen/                      # Login, Register, Home, Detail, Form
│   ├── components/                  # komponen UI bersama
│   └── theme/
├── utils/                           # ErrorHandler, Formatter
├── TernakApp.kt                     # Application class
└── MainActivity.kt
```
Alur data: **Screen → ViewModel → Repository → ApiService (Retrofit) → Backend**.

## Cara Menjalankan
1. Jalankan backend (branch `backend`): buat database `ternak`, isi `.env`, `npm install`, `npm run dev` (port 3000)
2. Buka project ini di Android Studio, tunggu Gradle sync selesai
3. Jalankan di **emulator**. Base URL default `http://10.0.2.2:3000/api/v1/` (10.0.2.2 = localhost laptop)
4. Jika memakai HP fisik, ubah `BASE_URL` di `app/build.gradle.kts` menjadi IP laptop (satu Wi-Fi), lalu sync ulang
