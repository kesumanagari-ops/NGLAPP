# NGL Lite - Anonymous Q&A App

Aplikasi Android berbasis Kotlin yang mereplikasi konsep "NGL: anonymous q&a". 

Proyek ini dikembangkan untuk memenuhi Tugas Besar / Ujian Akhir Semester (UAS) Mata Kuliah Aplikasi Mobile 2.

## 👤 Identitas Pengembang
* **Nama:** [IKesuma Nagari Pia Wangsa Paliwan]
* **NIM:** [2304411708]
* **Kelas:** [5K RPL 3]
* **Prodi:** Informatika - Universitas Cokroaminoto Palopo

## 📱 Deskripsi Aplikasi
* **Nama Aplikasi:** NGL Lite
* **Aplikasi Rujukan:** NGL (q&a anonim) - [Link Play Store](https://play.google.com/store/apps/details?id=com.nglreactnative)
* **NGL Lite** adalah aplikasi pengirim pesan rahasia (anonymous). Pengguna dapat menerima pesan dari orang tak dikenal, membacanya dalam tampilan inbox yang interaktif, serta memiliki kontrol penuh untuk mengelola pesan tersebut (termasuk mengedit typo atau menghapus pesan spam). 

## 🛠️ Teknologi & Tools
* **Bahasa:** Kotlin
* **IDE:** Android Studio (Ladybug / Koala)
* **Database:** Firebase Realtime Database
* **Otentikasi:** Firebase Authentication (Email & Password)
* **Minimum SDK:** Android 7.0 (Nougat)

## ✅ Fitur & Checklist Ujian (CRUD + Fragment)
Aplikasi ini telah memenuhi seluruh kriteria kelulusan UAS:

### 1. Otentikasi User (Firebase Auth)
- [x] Login & Register aman menggunakan Email.
- [x] Auto-login (sesi tersimpan) jika user belum logout.

### 2. Database & CRUD (Create, Read, Update, Delete)
- [x] **Create (Input):** Mengirim pesan rahasia baru via halaman *Send Message*.
- [x] **Read (Tampil):** Menampilkan daftar pesan di *Inbox* dengan warna kartu acak (Orange, Pink, Purple).
- [x] **Update (Edit):** Fitur untuk mengoreksi isi pesan (Typo/Moderasi) langsung dari kartu pesan.
- [x] **Delete (Hapus):** Menghapus pesan yang tidak diinginkan dari database.

### 3. Komponen Android
- [x] **Fragment:** Halaman **Profil User** dibuat menggunakan Fragment.
- [x] **Intent:** Navigasi antar Activity (Login -> Home -> Send -> Profile).
- [x] **RecyclerView:** List pesan yang responsif dan mulus.
- [x] **Notification:** Notifikasi lokal muncul saat pesan berhasil terkirim.

## 📸 Screenshots
Berikut adalah dokumentasi tampilan aplikasi:

|          Login Activity          |            Inbox (Home)            | Kirim Pesan |
|:--------------------------------:|:----------------------------------:|:---:|
| ![Login](screenshots/loginn.png) | ![Home](screenshots/dashboard.png) | ![Send](screenshots/send.png) |
|        *(Halaman Login)*         |           *(List Pesan)*           | *(Form Kirim)* |

|        Edit Pesan (CRUD)        |         Profil (Fragment)          |           Notifikasi            |
|:-------------------------------:|:----------------------------------:|:-------------------------------:|
| ![Edit](screenshots/update.png) | ![Profile](screenshots/profil.png) | ![Notif](screenshots/notif.png) |
|         *(Fitur Edit)*          |         *(Halaman Profil)*         |     *(Bukti Notif Muncul)*      |

*(Catatan: Semua gambar tersimpan di folder 'screenshots')*

## 🚀 Cara Menjalankan Aplikasi
1.  **Clone** repository ini ke laptop Anda:
    ```bash
    git clone https://github.com/kesumanagari-ops/NGLAPP.git
    ```
2.  Buka project di **Android Studio**.
3.  Pastikan file `google-services.json` (Firebase) sudah terhubung.
4.  **Sync Gradle** dan jalankan (**Run**) pada Emulator atau HP Fisik.

---
**Copyright © 2026 [Kesuma Nagari Pia Wangsa Paliwan]. All Rights Reserved.**
