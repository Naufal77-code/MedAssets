# MedAsset-CMMS

> **Computerized Maintenance Management System (CMMS) Berbasis Android Offline-First**  
> *Manajemen Aset, Pemeliharaan Preventif, dan Kalibrasi Peralatan Elektromedis Rumah Sakit*

---

## Deskripsi Proyek

MedAsset-CMMS adalah aplikasi mobile berbasis Android yang dikembangkan untuk mengelola inventaris peralatan elektromedik di rumah sakit secara terkomputerisasi. Mengadopsi standar akreditasi KARS / JCI serta metode penilaian risiko kuantitatif Fennigkoh & Smith (1989) / WHO (2011), aplikasi ini menyediakan sistem pendukung keputusan (SPK) untuk memprioritaskan antrean perbaikan alat medis dan mengoptimalkan program pemeliharaan preventif (PM) serta kalibrasi berkala.

Aplikasi ini dirancang dengan pendekatan *Offline-First* (menggunakan Room Database lokal dan DataStore Preferences) untuk memastikan seluruh data operasional, riwayat pemeliharaan, status peminjaman alat cadangan (*real-time sync* antara beranda dan halaman cadangan), serta komunikasi darurat tetap berjalan lancar meski tanpa koneksi internet atau saat Wi-Fi rumah sakit padam.

---

## 🚀 Fitur Utama Aplikasi

### 💬 1. Halaman Riwayat Chat & Telepon (Role Perawat & Teknisi)
- **Hapus Riwayat via Swipe-to-Delete (Geser Kiri)**: Menggeser kartu chat atau riwayat telepon yang dipilih ke kiri untuk menghapus riwayat dengan pemberitahuan dialog konfirmasi:
  - *Dialog Hapus Chat*: `"Hapus pesan dengan [Nama Kontak]? Jika dihapus, pesan sebelumnya tidak dapat dipulihkan."`
  - *Dialog Hapus Telepon*: `"Hapus panggilan dengan [Nama]? Jika dihapus, panggilan sebelumnya tidak dapat dipulihkan."`
  - Dilengkapi opsi pilihan **Batal** dan **Hapus**.
- **Warna UI Search Dinamis**: Komponen pencarian (*search bar*) pada riwayat chat dan telepon berwarna netral saat belum di-klik, dan otomatis berubah menjadi **warna biru** interaktif saat di-klik / aktif.
- **Menu Riwayat Navigasi Teknisi**: Akses instan ke Riwayat Chat & Telepon langsung dari *Bottom Navigation Bar* role Teknisi untuk memudahkan navigasi.

### 👩‍⚕️ 2. Role Perawat
- **Komunikasi Darurat Instan**: Panggilan telepon darurat dan chat langsung dengan teknisi elektromedis.
- **Peminjaman & Pengembalian Alat Cadangan**: Memantau ketersediaan unit cadangan (*Siap Pakai* vs *Dipinjam*), pengajuan peminjaman, dan pengembalian unit dengan sinkronisasi status otomatis.
- **Pengaturan Aplikasi Lengkap**: Fitur Mode Gelap/Terang (*Dark/Light Mode*), Pengaturan Bahasa Aplikasi, dan Informasi Aplikasi pada layar Pengaturan Perawat.

### 👨‍💼 3. Role Admin IPSRS
- **Registrasi & Manajemen Inventaris Aset**: Pendaftaran alat medis baru beserta visualisasi gambar di folder `drawable` yang disesuaikan secara presisi dengan nama dan spesifikasi aset.
- **Sistem Pendukung Keputusan (SPK)**: Pemantauan kelas risiko alat medis (*Kritis, Tinggi, Normal*) dan prioritas perbaikan.
- **Ekspor Laporan Audit KARS/JCI**: Pembuatan rekapitulasi laporan kalibrasi dan pemeliharaan dalam format PDF atau CSV secara offline.

### 🔧 4. Role Teknisi Elektromedis / ATEM
- **Antrean SPK Prioritas Otomatis**: Urutan penanganan tiket perbaikan berdasarkan tingkat urgensi SPK ($P1 \cdot Segera$, $P2 \cdot Hari Ini$, $P3 \cdot Normal$).
- **Catat Laporan Telepon (< 10 Detik)**: Konversi laporan lisan via telepon atau chat menjadi tiket SPK resmi secara cepat.
- **Manajemen & Pemeliharaan Aset**: Pembaruan status operasional alat, pencatatan pemeliharaan preventif/korektif, serta riwayat pemeliharaan bergaris waktu (*timeline*).

---

## Pemetaan Arsitektur & Layer Aplikasi

Aplikasi ini dibangun menggunakan arsitektur **MVVM (Model-View-ViewModel)** dengan prinsip *Unidirectional Data Flow (UDF)* dan *Repository Pattern*. Berikut adalah rincian komponen pada setiap layer:

### 1. Database & Persistence Layer (Room & DataStore)
Bertanggung jawab atas penyimpanan lokal berbasis *Offline-First*:
- **Room Database** ([MedAssetDatabase.kt](app/src/main/java/com/example/data/MedAssetDatabase.kt)): Menyimpan tabel relasional (`medical_assets`, `borrow_requests`, `chat_messages`, `call_logs`, `app_notifications`, `maintenance_logs`) beserta *Seed Data* (15 aset PAIM + Ventilator Cadangan).
- **DataStore Preferences** ([PreferencesRepository.kt](app/src/main/java/com/example/data/PreferencesRepository.kt)): Menyimpan pengaturan preferensi pengguna, status login, mode gelap, bahasa, dan profil aktif.
- **DAO** ([MedAssetDao.kt](app/src/main/java/com/example/data/MedAssetDao.kt)): Antarmuka akses data SQL reaktif menggunakan Kotlin `Flow`.

### 2. Repository Layer
- **MedAssetRepository** ([MedAssetRepository.kt](app/src/main/java/com/example/data/MedAssetRepository.kt)): Menghubungkan antara ViewModel dengan DAO Room dan Preferences, membungkus operasi CRUD, kalkulasi skor SPK, eskalasi tiket, dan manajemen peminjaman/pengembalian alat.

### 3. ViewModel & State Management Layer
- **MedAssetViewModel** ([MedAssetViewModel.kt](app/src/main/java/com/example/ui/state/MedAssetViewModel.kt)): Mengelola *state* aplikasi secara reaktif menggunakan `StateFlow`, menangani logika bisnis (autentikasi login, pengiriman/penghapusan chat, panggilan aktif, timer panggilan, dan ekspor laporan).

### 4. UI Compose Layer (Screens & Components)
Dibangun menggunakan Jetpack Compose & Material 3, dikelompokkan berdasarkan peran (*Role*):
- **Perawat**: [BerandaPerawatScreen.kt](app/src/main/java/com/example/ui/screens/BerandaPerawatScreen.kt), [DaftarAsetCadanganScreen.kt](app/src/main/java/com/example/ui/screens/DaftarAsetCadanganScreen.kt), [AjukanPeminjamanAsetScreen.kt](app/src/main/java/com/example/ui/screens/AjukanPeminjamanAsetScreen.kt), [DaftarChatPerawatTeknisiScreen.kt](app/src/main/java/com/example/ui/screens/DaftarChatPerawatTeknisiScreen.kt), [PengaturanPerawatScreen.kt](app/src/main/java/com/example/ui/screens/PengaturanPerawatScreen.kt).
- **Admin IPSRS**: [BerandaAdminScreen.kt](app/src/main/java/com/example/ui/screens/BerandaAdminScreen.kt), [DaftarAsetAdminScreen.kt](app/src/main/java/com/example/ui/screens/DaftarAsetAdminScreen.kt), [DetailAsetScreen.kt](app/src/main/java/com/example/ui/screens/DetailAsetScreen.kt), [TambahAsetScreen.kt](app/src/main/java/com/example/ui/screens/TambahAsetScreen.kt), [EksporLaporanAuditScreen.kt](app/src/main/java/com/example/ui/screens/EksporLaporanAuditScreen.kt), [PengaturanAdminScreen.kt](app/src/main/java/com/example/ui/screens/PengaturanAdminScreen.kt).
- **Teknisi Elektromedis / ATEM**: [BerandaTeknisiScreen.kt](app/src/main/java/com/example/ui/screens/BerandaTeknisiScreen.kt), [AntreanSpkScreen.kt](app/src/main/java/com/example/ui/screens/AntreanSpkScreen.kt), [CatatLaporanTeleponScreen.kt](app/src/main/java/com/example/ui/screens/CatatLaporanTeleponScreen.kt), [DetailAsetTeknisiScreen.kt](app/src/main/java/com/example/ui/screens/DetailAsetTeknisiScreen.kt), [CatatPemeliharaanScreen.kt](app/src/main/java/com/example/ui/screens/CatatPemeliharaanScreen.kt), [JadwalPemeliharaanScreen.kt](app/src/main/java/com/example/ui/screens/JadwalPemeliharaanScreen.kt), [PengaturanTeknisiScreen.kt](app/src/main/java/com/example/ui/screens/PengaturanTeknisiScreen.kt).
- **Komunikasi & Bersama**: [ObrolanChatScreen.kt](app/src/main/java/com/example/ui/screens/ObrolanChatScreen.kt), [DaftarChatTeleponScreen.kt](app/src/main/java/com/example/ui/screens/DaftarChatTeleponScreen.kt), [PusatNotifikasiScreen.kt](app/src/main/java/com/example/ui/screens/PusatNotifikasiScreen.kt), [PanggilanAktifScreen.kt](app/src/main/java/com/example/ui/screens/PanggilanAktifScreen.kt).
- **Komponen Pendukung** ([CommonComponents.kt](app/src/main/java/com/example/ui/components/CommonComponents.kt)): Kartu saksama, *thumb* aset, tombol navigasi kontekstual, dan *Bottom Navigation Bar* dinamis per role.

### 5. Navigation & Orchestration Layer
- **MedAssetApp** ([MedAssetApp.kt](app/src/main/java/com/example/navigation/MedAssetApp.kt)): Mengelola `NavHost`, *Route Tables*, transisi antar layar, penanganan panah kembali (*back stack*), dan visibilitas *Bottom Bar* berdasarkan role aktif.

---

## Peran & Tugas Masing-Masing Role

MedAsset-CMMS mendukung 3 peran pengguna utama dengan alur kerja dan hak akses antarmuka yang spesifik:

### 1. Perawat / Staf Ruangan (Pelapor & Pengguna Unit)
- **Komunikasi Darurat Instan**: Menghubungi Teknisi ATEM secara langsung melalui tombol *Telepon Darurat* atau *Chat Dalam Aplikasi*. Fitur swipe-to-delete memungkinkan menghapus riwayat pesan/telepon secara aman dengan dialog konfirmasi.
- **Peminjaman & Pengembalian Alat Cadangan**: Memeriksa ketersediaan alat cadangan reaktif di beranda dan halaman cadangan (*status "Siap Pakai" vs "Dipinjam"*), mengajukan peminjaman, serta mengembalikan unit dengan sinkronisasi status otomatis.
- **Pengaturan Komprehensif**: Menyesuaikan Mode Gelap/Terang, Bahasa Aplikasi, dan Informasi Versi Aplikasi pada layar Pengaturan Perawat.
- **Pusat Notifikasi Khusus**: Memantau pemberitahuan perbaikan alat selesai, status peminjaman cadangan, dan pesan darurat.

### 2. Admin IPSRS (Pengelola Inventaris & Audit)
- **Registrasi & Klasifikasi Aset**: Mendaftarkan inventaris alat medis baru dan menetapkan parameter penilaian klinis ($F, R, M$). Seluruh gambar alat medis di folder `drawable` telah disesuaikan secara presisi dengan spesifikasi nama aset.
- **Klasifikasi Risiko SPK**: Memantau dasbor ringkasan inventaris berdasarkan kelas risiko (*Kritis, Tinggi, Normal*).
- **Ekspor Laporan Audit KARS/JCI**: Menghasilkan rekap kepatuhan kalibrasi dan riwayat pemeliharaan dalam format PDF atau CSV secara instan tanpa internet (*Offline*).

### 3. Teknisi Elektromedis / ATEM (Eksekutor & Pemelihara)
- **Antrean SPK Prioritas Otomatis**: Menerima tiket perbaikan darurat yang diurutkan secara otomatis oleh sistem SPK ($P1 \cdot Segera$, $P2 \cdot Hari Ini$, $P3 \cdot Normal$).
- **Navigasi Komunikasi Praktis**: Menu Riwayat Chat/Telepon di *Bottom Navigation Bar* memudahkan teknisi mengakses riwayat komunikasi dengan cepat.
- **Catat Laporan Telepon (< 10 Detik)**: Mengubah laporan lisan perawat via telepon atau chat menjadi tiket SPK resmi.
- **Detail Aset & Ubah Status Cepat**: Mengelola status operasional secara instan (*Rusak, Dalam Perbaikan, Perlu Kalibrasi, Layak Pakai*), mencatat pemeliharaan lengkap dengan komponen diganti, serta memantau riwayat pemeliharaan bergaris waktu (*timeline*).

---

## Model Sistem Pendukung Keputusan (SPK)

Perhitungan prioritas pemeliharaan mengacu pada formula Fennigkoh & Smith (1989):
$$\text{EM} = F (\text{Fungsi Klinis: } 1\text{--}10) + R (\text{Risiko Fisik: } 1\text{--}5) + M (\text{Kebutuhan Pemeliharaan: } 1\text{--}5)$$

| Rentang Skor EM | Kelas Risiko | Prioritas Teknisi | Interval PM |
| :--- | :--- | :--- | :--- |
| $\text{EM} \ge 15$ | **Risiko Kritis** | **P1 • Segera** | Setiap 3 Bulan |
| $12 \le \text{EM} \le 14$ | **Risiko Tinggi** | **P2 • Hari Ini** | Setiap 6 Bulan |
| $\text{EM} < 12$ | **Risiko Normal** | **P3 • Normal** | Setiap 12 Bulan |

*Aturan Tie-Breaker Antrean:* Jika beberapa alat rusak bersamaan, diurutkan berdasarkan: (1) Skor EM tertinggi (DESC), (2) Risiko Fisik $R$ tertinggi (DESC), (3) Waktu pelaporan paling awal / FIFO (ASC).

---

## Video Demo Aplikasi

Tonton demo lengkap penggunaan aplikasi **MedAsset-CMMS** pada tautan berikut:  
**[Link Youtube Demonya](https://youtu.be/9iTs1oy7FPY?si=WnjfQH-gPx8BDY_p)**

---

## Tampilan Aplikasi (Screenshots)

### 1. Halaman Login
![Halaman Login](docs/screenshots/loginMedAsset.jpeg)

### 2. Role Perawat
| Beranda Perawat | Alat Cadangan |
| :---: | :---: |
| ![Dashboard Perawat](docs/screenshots/DashboardPerawat.jpeg) | ![Alat Cadangan](docs/screenshots/AlatCadanganPerawat.jpeg) |

| Chat Darurat | Pesan Chat | Panggilan Aktif |
| :---: | :---: | :---: |
| ![Chat Perawat](docs/screenshots/ChatPerawat.jpeg) | ![Chat Perawat Pesan](docs/screenshots/ChatPerawatPesan.jpeg) | ![Call Perawat](docs/screenshots/CallPerawat.jpeg) |

### 3. Role Admin IPSRS
| Beranda Admin | Daftar Aset | Ekspor Laporan Audit |
| :---: | :---: | :---: |
| ![Dashboard Admin](docs/screenshots/DashboardAdmin.jpeg) | ![Daftar Aset Admin](docs/screenshots/DaftarAsetAdmin.jpeg) | ![Ekspor Laporan](docs/screenshots/EksporLaporanAdmin.jpeg) |

### 4. Role Teknisi ATEM
| Beranda Teknisi | Daftar Aset | Catat Laporan |
| :---: | :---: | :---: |
| ![Dashboard Teknisi](docs/screenshots/DashboardTeknisi.jpeg) | ![Daftar Aset Teknisi](docs/screenshots/DaftarAsetTeknisi.jpeg) | ![Catat Laporan](docs/screenshots/CatetLaporanTeknisi.jpeg) |

---

## Tim Pengembang

| Nama Lengkap | NIM | Role / Tugas |
| :--- | :--- | :--- |
| Naufal Ahmad fauzi | 24523168 | Data/API |
| Dianta Arya Zaki Hanif | 24523159 | Testing |
| Eka Septy Pricilia | 24523221 | UI/Compose |
| Hilmy Andrian Saputra | 24523014 | Dokumentasi |
| Muhammad Farhan Yusuf Azizi | 24523129 | ViewModel |

---
*Dikembangkan untuk Final Project Pengembangan Aplikasi Informatika Medis (PAIM) & Pemrograman Aplikasi Bergerak (PAB).*
