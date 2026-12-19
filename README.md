# MedAsset-CMMS

> **Computerized Maintenance Management System (CMMS) Berbasis Android Offline-First**  
> *Manajemen Aset, Pemeliharaan Preventif, dan Kalibrasi Peralatan Elektromedis Rumah Sakit*

---

## Deskripsi Proyek

MedAsset-CMMS adalah aplikasi mobile berbasis Android yang dikembangkan untuk mengelola inventaris peralatan elektromedik di rumah sakit secara terkomputerisasi. Mengadopsi standar akreditasi KARS / JCI serta metode penilaian risiko kuantitatif Fennigkoh & Smith (1989) / WHO (2011), aplikasi ini menyediakan sistem pendukung keputusan (SPK) untuk memprioritaskan antrean perbaikan alat medis dan mengoptimalkan program pemeliharaan preventif (PM) serta kalibrasi berkala.

Aplikasi ini dirancang dengan pendekatan Offline-First (menggunakan Room Database lokal dan DataStore Preferences) untuk memastikan seluruh data operasional, riwayat pemeliharaan, dan komunikasi darurat tetap berjalan lancar meski tanpa koneksi internet atau saat Wi-Fi rumah sakit padam.

---

## Pemetaan Arsitektur & Layer Aplikasi

Aplikasi ini dibangun menggunakan arsitektur **MVVM (Model-View-ViewModel)** dengan prinsip *Unidirectional Data Flow (UDF)* dan *Repository Pattern*. Berikut adalah rincian komponen pada setiap layer:

### 1. Database & Persistence Layer (Room & DataStore)
Bertanggung jawab atas penyimpanan lokal berbasis *Offline-First*:
- **Room Database** ([MedAssetDatabase.kt](app/src/main/java/com/example/data/MedAssetDatabase.kt)): Menyimpan tabel relasional (`medical_assets`, `borrow_requests`, `chat_messages`, `call_logs`, `app_notifications`, `maintenance_logs`) beserta *Seed Data* (15 aset PAIM + Ventilator Cadangan).
- **DataStore Preferences** ([PreferencesRepository.kt](app/src/main/java/com/example/data/PreferencesRepository.kt)): Menyimpan pengaturan preferensi pengguna, status login, mode gelap, dan profil aktif.
- **DAO** ([MedAssetDao.kt](app/src/main/java/com/example/data/MedAssetDao.kt)): Antarmuka akses data SQL reaktif menggunakan Kotlin `Flow`.

### 2. Repository Layer
- **MedAssetRepository** ([MedAssetRepository.kt](app/src/main/java/com/example/data/MedAssetRepository.kt)): Menghubungkan antara ViewModel dengan DAO Room dan Preferences, membungkus operasi CRUD, kalkulasi skor SPK, eskalasi tiket, dan manajemen peminjaman/pengembalian alat.

### 3. ViewModel & State Management Layer
- **MedAssetViewModel** ([MedAssetViewModel.kt](app/src/main/java/com/example/ui/state/MedAssetViewModel.kt)): Mengelola *state* aplikasi secara reaktif menggunakan `StateFlow`, menangani logika bisnis (autentikasi login, pengiriman chat, panggilan aktif, timer panggilan, dan ekspor laporan).

### 4. UI Compose Layer (Screens & Components)
Dibangun menggunakan Jetpack Compose & Material 3, dikelompokkan berdasarkan peran (*Role*):
- **Perawat**: [BerandaPerawatScreen.kt](app/src/main/java/com/example/ui/screens/BerandaPerawatScreen.kt), [DaftarAsetCadanganScreen.kt](app/src/main/java/com/example/ui/screens/DaftarAsetCadanganScreen.kt), [AjukanPeminjamanAsetScreen.kt](app/src/main/java/com/example/ui/screens/AjukanPeminjamanAsetScreen.kt).
- **Admin IPSRS**: [BerandaAdminScreen.kt](app/src/main/java/com/example/ui/screens/BerandaAdminScreen.kt), [DaftarAsetAdminScreen.kt](app/src/main/java/com/example/ui/screens/DaftarAsetAdminScreen.kt), [DetailAsetScreen.kt](app/src/main/java/com/example/ui/screens/DetailAsetScreen.kt), [TambahAsetScreen.kt](app/src/main/java/com/example/ui/screens/TambahAsetScreen.kt), [EksporLaporanAuditScreen.kt](app/src/main/java/com/example/ui/screens/EksporLaporanAuditScreen.kt).
- **Teknisi ATEM**: [BerandaTeknisiScreen.kt](app/src/main/java/com/example/ui/screens/BerandaTeknisiScreen.kt), [AntreanSpkScreen.kt](app/src/main/java/com/example/ui/screens/AntreanSpkScreen.kt), [CatatLaporanTeleponScreen.kt](app/src/main/java/com/example/ui/screens/CatatLaporanTeleponScreen.kt), [DetailAsetTeknisiScreen.kt](app/src/main/java/com/example/ui/screens/DetailAsetTeknisiScreen.kt), [CatatPemeliharaanScreen.kt](app/src/main/java/com/example/ui/screens/CatatPemeliharaanScreen.kt), [JadwalPemeliharaanScreen.kt](app/src/main/java/com/example/ui/screens/JadwalPemeliharaanScreen.kt).
- **Komunikasi & Bersama**: [ObrolanChatScreen.kt](app/src/main/java/com/example/ui/screens/ObrolanChatScreen.kt), [PusatNotifikasiScreen.kt](app/src/main/java/com/example/ui/screens/PusatNotifikasiScreen.kt), [PanggilanAktifScreen.kt](app/src/main/java/com/example/ui/screens/PanggilanAktifScreen.kt).
- **Komponen Pendukung** ([CommonComponents.kt](app/src/main/java/com/example/ui/components/CommonComponents.kt)): Kartu saksama, thumb aset, dan *Bottom Navigation Bar*.

### 5. Navigation & Orchestration Layer
- **MedAssetApp** ([MedAssetApp.kt](app/src/main/java/com/example/navigation/MedAssetApp.kt)): Mengelola `NavHost`, *Route Tables*, transisi antar layar, dan visibilitas *Bottom Bar* berdasarkan role aktif.

---

## Peran & Tugas Masing-Masing Role

MedAsset-CMMS mendukung 3 peran pengguna utama dengan alur kerja dan hak akses antarmuka yang spesifik:

### 1. Perawat / Staf Ruangan (Pelapor & Pengguna Unit)
- **Komunikasi Darurat Instan**: Menghubungi Teknisi ATEM secara langsung melalui tombol *Telepon Darurat* atau *Chat Dalam Aplikasi* tanpa perlu mengisi formulir panjang.
- **Peminjaman Alat Cadangan**: Memeriksa ketersediaan alat cadangan siap pakai di ruangan lain, mengajukan peminjaman (*Ajukan Peminjaman Aset*), serta mengembalikan unit jika sudah selesai.
- **Pusat Notifikasi Khusus**: Memantau pemberitahuan perbaikan alat selesai (*Selesai*), status peminjaman cadangan, dan pesan darurat dari teknisi.

### 2. Admin IPSRS (Pengelola Inventaris & Audit)
- **Registrasi & Klasifikasi Aset**: Mendaftarkan inventaris alat medis baru dan menetapkan parameter penilaian klinis ($F, R, M$).
- **Klasifikasi Risiko SPK**: Memantau dasbor ringkasan inventaris berdasarkan kelas risiko (*Kritis, Tinggi, Normal*).
- **Ekspor Laporan Audit KARS/JCI**: Menghasilkan rekap kepatuhan kalibrasi dan riwayat pemeliharaan dalam format PDF atau CSV secara instan tanpa internet.

### 3. Teknisi Elektromedis / ATEM (Eksekutor & Pemelihara)
- **Antrean SPK Prioritas Otomatis**: Menerima tiket perbaikan darurat yang diurutkan secara otomatis oleh sistem SPK ($P1 \cdot Segera$, $P2 \cdot Hari Ini$, $P3 \cdot Normal$).
- **Catat Laporan Telepon (< 10 Detik)**: Mengubah laporan lisan perawat via telepon atau chat menjadi tiket SPK resmi.
- **Radar PM & Checklist Kalibrasi**: Memantau jadwal jatuh tempo kalibrasi (pengingat H-30 dan H-7) serta mencatat hasil pemeliharaan preventif/korektif lengkap dengan dokumentasi foto sebelum & sesudah.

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
*Dikembangkan untuk Final Project Pengembangan Aplikasi Informatika Medis (PAIM) & Pemrograman Aplikasi Bergerak (PAB) 2026.*
