package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MedicalAssetEntity::class,
        BorrowRequestEntity::class,
        ChatMessageEntity::class,
        CallLogEntity::class,
        AppNotificationEntity::class,
        MaintenanceLogEntity::class,
        ContactEntity::class
    ],
    version = 7,
    exportSchema = false
)
abstract class MedAssetDatabase : RoomDatabase() {
    abstract fun medAssetDao(): MedAssetDao

    companion object {
        @Volatile
        private var INSTANCE: MedAssetDatabase? = null

        fun getInstance(context: Context): MedAssetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MedAssetDatabase::class.java,
                    "medasset_cmms.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    // Authentic hospital inventory (15 assets: 5 Kritis EM 15-20, 5 Tinggi EM 12-14, 5 Normal EM < 12)
    val initialAssets = listOf(
        MedicalAssetEntity(
            code = "AST-001", name = "Ventilator", categoryKey = "ventilator",
            serialNumber = "VNT-2026-001", brand = "Dräger", procurementYear = "2024",
            room = "ICU", roomDetail = "ICU • Bed 1", assetValue = "Rp 420 Jt",
            status = AssetStatus.RUSAK.name, fScore = 10, rScore = 5, mScore = 5,
            lastCalibration = "12 Jan 2026", nextCalibration = "12 Jan 2027",
            certificateNumber = "CAL-2026-0118", pmFrequencyMonths = 3,
            escalationTitle = "Gangguan pada sirkuit ventilasi ICU",
            escalationReporter = "Ns. Rina Kartika (ICU) • 15 menit lalu",
            escalationTechnician = "Budi Santoso, S.T. (Teknisi ATEM)",
            escalationTicket = "SPK #2408", escalationTimeLabel = "15 menit lalu"
        ),
        MedicalAssetEntity(
            code = "AST-002", name = "Mesin Anestesi", categoryKey = "ventilator",
            serialNumber = "ANS-2025-002", brand = "Dräger Fabius", procurementYear = "2025",
            room = "Ruang Operasi", roomDetail = "OK • Kamar 1", assetValue = "Rp 380 Jt",
            status = AssetStatus.LAYAK.name, fScore = 10, rScore = 5, mScore = 5,
            lastCalibration = "10 Feb 2026", nextCalibration = "10 Feb 2027",
            certificateNumber = "CAL-2026-0142", pmFrequencyMonths = 3
        ),
        MedicalAssetEntity(
            code = "AST-003", name = "Defibrillator", categoryKey = "defibrillator",
            serialNumber = "DFB-2025-003", brand = "Mindray BeneHeart", procurementYear = "2023",
            room = "IGD", roomDetail = "IGD • Resusitasi 1", assetValue = "Rp 185 Jt",
            status = AssetStatus.RUSAK.name, fScore = 10, rScore = 5, mScore = 4,
            lastCalibration = "15 Des 2025", nextCalibration = "15 Des 2026",
            certificateNumber = "CAL-2025-0841", pmFrequencyMonths = 3,
            escalationTitle = "Baterai utama tidak mengisi daya penuh",
            escalationReporter = "Ns. Agus Salim (IGD) • 1 jam lalu",
            escalationTechnician = "Ahmad Fauzi, S.T. (Teknisi ATEM)",
            escalationTicket = "SPK #2407", escalationTimeLabel = "1 jam lalu"
        ),
        MedicalAssetEntity(
            code = "AST-004", name = "Inkubator Bayi", categoryKey = "monitor",
            serialNumber = "INC-2026-004", brand = "Atom Medical", procurementYear = "2026",
            room = "NICU", roomDetail = "NICU • Box 2", assetValue = "Rp 290 Jt",
            status = AssetStatus.LAYAK.name, fScore = 10, rScore = 4, mScore = 4,
            lastCalibration = "10 Nov 2026", nextCalibration = "10 Nov 2027",
            certificateNumber = "CAL-2026-0991", pmFrequencyMonths = 3
        ),
        MedicalAssetEntity(
            code = "AST-005", name = "Infusion Pump", categoryKey = "infusion",
            serialNumber = "INF-2024-005", brand = "Terumo TE-171", procurementYear = "2024",
            room = "Rawat Inap", roomDetail = "Rawat Inap Lt. 2", assetValue = "Rp 28 Jt",
            status = AssetStatus.LAYAK.name, fScore = 9, rScore = 3, mScore = 3,
            lastCalibration = "05 Mei 2026", nextCalibration = "05 Mei 2027",
            certificateNumber = "CAL-2026-0312", pmFrequencyMonths = 3,
            isBackupAvailable = true, backupUnitsCount = 3, backupLocation = "Rawat Inap Lt. 2"
        ),
        MedicalAssetEntity(
            code = "AST-006", name = "Patient Monitor", categoryKey = "monitor",
            serialNumber = "PMN-2025-006", brand = "Philips IntelliVue", procurementYear = "2025",
            room = "ICU", roomDetail = "ICU • Bed 4", assetValue = "Rp 92 Jt",
            status = AssetStatus.PERBAIKAN.name, fScore = 7, rScore = 3, mScore = 4,
            lastCalibration = "22 Mar 2026", nextCalibration = "22 Mar 2027",
            certificateNumber = "CAL-2026-0211", pmFrequencyMonths = 6,
            escalationTitle = "Sensor SpO2 terbaca tidak stabil",
            escalationReporter = "Ns. Rina Kartika (ICU) • 2 jam lalu",
            escalationTechnician = "Arif Rohman, S.T. (Teknisi ATEM)",
            escalationTicket = "SPK #2405", escalationTimeLabel = "2 jam lalu"
        ),
        MedicalAssetEntity(
            code = "AST-007", name = "USG Diagnostik", categoryKey = "monitor",
            serialNumber = "USG-2024-007", brand = "GE Voluson", procurementYear = "2024",
            room = "Poli Kandungan", roomDetail = "Poli Obgyn • R. 3", assetValue = "Rp 320 Jt",
            status = AssetStatus.LAYAK.name, fScore = 6, rScore = 3, mScore = 4,
            lastCalibration = "14 Apr 2026", nextCalibration = "14 Apr 2027",
            certificateNumber = "CAL-2026-0288", pmFrequencyMonths = 6,
            isBackupAvailable = true, backupUnitsCount = 1, backupLocation = "Poli Jantung"
        ),
        MedicalAssetEntity(
            code = "AST-008", name = "Fetal Monitor (CTG)", categoryKey = "monitor",
            serialNumber = "CTG-2023-008", brand = "GE Healthcare", procurementYear = "2023",
            room = "Ruang Bersalin", roomDetail = "VK • Bed 1", assetValue = "Rp 58 Jt",
            status = AssetStatus.KALIBRASI.name, fScore = 7, rScore = 3, mScore = 3,
            lastCalibration = "19 Des 2025", nextCalibration = "19 Des 2026",
            certificateNumber = "CAL-2025-0902", pmFrequencyMonths = 6
        ),
        MedicalAssetEntity(
            code = "AST-009", name = "Elektrokardiograf (EKG)", categoryKey = "ecg",
            serialNumber = "ECG-2024-009", brand = "Fukuda Denshi", procurementYear = "2024",
            room = "IGD", roomDetail = "IGD • Triase", assetValue = "Rp 45 Jt",
            status = AssetStatus.KALIBRASI.name, fScore = 6, rScore = 3, mScore = 3,
            lastCalibration = "20 Des 2025", nextCalibration = "20 Des 2026",
            certificateNumber = "CAL-2025-0910", pmFrequencyMonths = 6
        ),
        MedicalAssetEntity(
            code = "AST-010", name = "Hematology Analyzer", categoryKey = "monitor",
            serialNumber = "HMT-2024-010", brand = "Sysmex", procurementYear = "2024",
            room = "Laboratorium", roomDetail = "Lab Patologi Klinis", assetValue = "Rp 210 Jt",
            status = AssetStatus.LAYAK.name, fScore = 5, rScore = 3, mScore = 4,
            lastCalibration = "18 Jun 2026", nextCalibration = "18 Jun 2027",
            certificateNumber = "CAL-2026-0422", pmFrequencyMonths = 6
        ),
        MedicalAssetEntity(
            code = "AST-011", name = "Nebulizer", categoryKey = "infusion",
            serialNumber = "NEB-2025-011", brand = "Omron NE-C28", procurementYear = "2025",
            room = "Poli Anak", roomDetail = "Poli Anak • R. 2", assetValue = "Rp 8 Jt",
            status = AssetStatus.LAYAK.name, fScore = 8, rScore = 2, mScore = 1,
            lastCalibration = "11 Jul 2026", nextCalibration = "11 Jul 2027",
            certificateNumber = "CAL-2026-0501", pmFrequencyMonths = 12
        ),
        MedicalAssetEntity(
            code = "AST-012", name = "Tensimeter Digital", categoryKey = "monitor",
            serialNumber = "TNS-2025-012", brand = "Omron HBP-1320", procurementYear = "2025",
            room = "Poli Umum", roomDetail = "Poli Umum • R. 1", assetValue = "Rp 6 Jt",
            status = AssetStatus.LAYAK.name, fScore = 6, rScore = 2, mScore = 2,
            lastCalibration = "25 Sep 2026", nextCalibration = "25 Sep 2027",
            certificateNumber = "CAL-2026-0718", pmFrequencyMonths = 12
        ),
        MedicalAssetEntity(
            code = "AST-013", name = "Centrifuge", categoryKey = "monitor",
            serialNumber = "CNT-2023-013", brand = "Eppendorf 5702", procurementYear = "2023",
            room = "Laboratorium", roomDetail = "Lab Patologi", assetValue = "Rp 31 Jt",
            status = AssetStatus.LAYAK.name, fScore = 4, rScore = 2, mScore = 3,
            lastCalibration = "17 Jun 2026", nextCalibration = "17 Jun 2027",
            certificateNumber = "CAL-2026-0419", pmFrequencyMonths = 12
        ),
        MedicalAssetEntity(
            code = "AST-014", name = "Lampu Pemeriksaan", categoryKey = "monitor",
            serialNumber = "LMP-2024-014", brand = "Surya Med", procurementYear = "2024",
            room = "Poli Umum", roomDetail = "Poli Obgyn • R. 4", assetValue = "Rp 14 Jt",
            status = AssetStatus.LAYAK.name, fScore = 2, rScore = 2, mScore = 2,
            lastCalibration = "03 Okt 2026", nextCalibration = "03 Okt 2027",
            certificateNumber = "CAL-2026-0814", pmFrequencyMonths = 12
        ),
        MedicalAssetEntity(
            code = "AST-015", name = "Timbangan Pasien Digital", categoryKey = "monitor",
            serialNumber = "TMB-2024-015", brand = "Seca 703", procurementYear = "2024",
            room = "Poli Umum", roomDetail = "Poli Umum • R. 2", assetValue = "Rp 12 Jt",
            status = AssetStatus.LAYAK.name, fScore = 2, rScore = 1, mScore = 1,
            lastCalibration = "03 Okt 2026", nextCalibration = "03 Okt 2027",
            certificateNumber = "CAL-2026-0814", pmFrequencyMonths = 12
        ),
        MedicalAssetEntity(
            code = "AST-016", name = "Ventilator Cadangan", categoryKey = "ventilator",
            serialNumber = "VNT-2025-016", brand = "Dräger Savina", procurementYear = "2025",
            room = "IGD", roomDetail = "Gudang Alat IGD", assetValue = "Rp 395 Jt",
            status = AssetStatus.LAYAK.name, fScore = 9, rScore = 4, mScore = 3,
            lastCalibration = "18 Nov 2026", nextCalibration = "18 Nov 2027",
            certificateNumber = "CAL-2026-1024", pmFrequencyMonths = 3,
            isBackupAvailable = true, backupUnitsCount = 2, backupLocation = "Gudang Alat IGD"
        )
    )

    val initialMessages = listOf(
        ChatMessageEntity(
            technicianId = "tech_budi",
            senderName = "Ns. Rina Kartika",
            isFromNurse = true,
            text = "Pak Budi, selang sirkuit ventilator ICU retak dan alarm tekanan rendah bunyi terus. Pasien sudah kami pindahkan ke unit cadangan.",
            timeLabel = "09:14",
            photoUri = "drawable://ventilator",
            isRead = true,
            assetTag = "AST-001",
            createdAt = System.currentTimeMillis() - 300_000L
        ),
        ChatMessageEntity(
            technicianId = "tech_budi",
            senderName = "Budi Santoso, S.T.",
            isFromNurse = false,
            text = "Siap Ns. Rina, laporan sudah masuk. Saya sedang ambil selang pengganti di gudang ATEM dan meluncur ke ICU sekitar 5 menit lagi.",
            timeLabel = "09:16",
            isRead = false,
            assetTag = "AST-001",
            createdAt = System.currentTimeMillis() - 180_000L
        ),
        ChatMessageEntity(
            technicianId = "tech_budi",
            senderName = "Ns. Rina Kartika",
            isFromNurse = true,
            text = "Baik Pak, ditunggu di Ruang ICU Bed 2 ya.",
            timeLabel = "09:17",
            isRead = true,
            assetTag = "AST-001",
            createdAt = System.currentTimeMillis() - 120_000L
        ),
        ChatMessageEntity(
            technicianId = "tech_arif",
            senderName = "Arif Rohman, S.T.",
            isFromNurse = false,
            text = "Syringe Pump sudah normal dan kembali ke ICU.",
            timeLabel = "Kemarin",
            isRead = true,
            assetTag = "AST-008",
            createdAt = System.currentTimeMillis() - 86_400_000L
        ),
        ChatMessageEntity(
            technicianId = "tech_ahmad",
            senderName = "Ahmad Fauzi, S.T.",
            isFromNurse = false,
            text = "Defibrillator: Baterai cadangan sudah terpasang.",
            timeLabel = "Kemarin",
            isRead = true,
            assetTag = "AST-003",
            createdAt = System.currentTimeMillis() - 96_400_000L
        )
    )

    val initialCallLogs = listOf(
        CallLogEntity(
            technicianId = "tech_budi",
            technicianName = "Budi Santoso, S.T.",
            technicianInitials = "BS",
            roleLabel = "Teknisi ATEM",
            isOutgoing = true,
            timeLabel = "Hari ini, 08:42",
            durationLabel = "01:24",
            assetTag = "AST-001",
            createdAt = System.currentTimeMillis() - 3_600_000L
        ),
        CallLogEntity(
            technicianId = "tech_ahmad",
            technicianName = "Ahmad Fauzi, S.T.",
            technicianInitials = "AF",
            roleLabel = "Teknisi ATEM",
            isOutgoing = false,
            timeLabel = "Kemarin, 16:15",
            durationLabel = "02:10",
            assetTag = "AST-003",
            createdAt = System.currentTimeMillis() - 60_000_000L
        )
    )

    val initialNotifications = listOf(
        AppNotificationEntity(
            id = "notif_1", category = "eskalasi", badgeLabel = "Risiko Kritis",
            timeLabel = "15 menit lalu",
            title = "Eskalasi Risiko: Ventilator",
            subtitleMono = "AST-001 • Ruangan ICU • EM 20",
            body = "Alat risiko tinggi dilaporkan rusak oleh Ruangan ICU. Pantau penugasan teknisi ATEM dan kesiapan unit cadangan.",
            actionLabel = "Lihat Detail", targetAssetCode = "AST-001",
            section = "today", isRead = false, sortOrder = 1
        ),
        AppNotificationEntity(
            id = "notif_2", category = "kalibrasi", badgeLabel = "Jatuh Tempo H-7",
            timeLabel = "1 jam lalu",
            title = "Kepatuhan Kalibrasi: Defibrillator",
            subtitleMono = "AST-003 • Ruangan IGD",
            body = "Sertifikat kalibrasi tahunan berakhir dalam 7 hari (15 Des 2026). Pastikan sertifikat diperbarui agar skor kepatuhan tetap 100%.",
            actionLabel = "Pantau Jadwal", targetAssetCode = "AST-003",
            section = "today", isRead = false, sortOrder = 2
        ),
        AppNotificationEntity(
            id = "notif_3", category = "audit", badgeLabel = "Audit KARS/JCI",
            timeLabel = "3 jam lalu",
            title = "Rekap Audit Bulanan Siap Diekspor",
            subtitleMono = "Periode Des 2026 • 15 Aset",
            body = "Laporan kepatuhan kalibrasi dan pemeliharaan preventif bulan ini sudah lengkap dan siap diunduh dalam format PDF/CSV.",
            actionLabel = "Buka Ekspor", targetAssetCode = null,
            section = "today", isRead = false, sortOrder = 3
        ),
        AppNotificationEntity(
            id = "notif_4", category = "inventaris", badgeLabel = "Inventaris",
            timeLabel = "Kemarin",
            title = "Penambahan Aset Baru: Inkubator Bayi",
            subtitleMono = "AST-004 • Ruang NICU",
            body = "Data aset baru telah ditambahkan ke inventaris aktif dan siap dijadwalkan untuk uji fungsi awal.",
            actionLabel = null, targetAssetCode = "AST-004",
            section = "earlier", isRead = true, sortOrder = 4
        ),
        AppNotificationEntity(
            id = "notif_5", category = "kalibrasi", badgeLabel = "Terverifikasi",
            timeLabel = "2 hari lalu",
            title = "Sertifikat Kalibrasi Diunggah: ECG Machine",
            subtitleMono = "AST-009 • Ruangan IGD",
            body = "Teknisi ATEM telah mengunggah hasil kalibrasi dan status aset diperbarui menjadi Layak Pakai.",
            actionLabel = null, targetAssetCode = "AST-009",
            section = "earlier", isRead = true, sortOrder = 5
        )
    )

    val initialMaintenanceLogs = listOf(
        MaintenanceLogEntity(
            assetCode = "AST-001",
            title = "Kalibrasi Sensor Aliran & Uji Kebocoran Sirkuit",
            technician = "Budi Santoso, S.T.",
            dateLabel = "08 Des 2026",
            outcome = "Lulus Uji",
            type = "Kalibrasi",
            description = "Dilakukan kalibrasi flow sensor oksigen dan penggantian selang sirkuit pernapasan yang retak. Semua parameter tekanan dan volume tidal berada dalam batas toleransi.",
            partsReplaced = "Selang Sirkuit Napas (1 unit)"
        ),
        MaintenanceLogEntity(
            assetCode = "AST-001",
            title = "Perbaikan Modul Baterai Cadangan",
            technician = "Arif Rohman, S.T.",
            dateLabel = "18 Okt 2026",
            outcome = "Selesai",
            type = "Korektif",
            description = "Menindaklanjuti keluhan indikator daya cadangan berkedip. Konektor baterai dibersihkan dan modul daya diuji selama 45 menit tanpa listrik utama.",
            partsReplaced = "Konektor Daya Internal"
        ),
        MaintenanceLogEntity(
            assetCode = "AST-001",
            title = "Pemeliharaan Berkala Triwulan III",
            technician = "Budi Santoso, S.T.",
            dateLabel = "05 Agu 2026",
            outcome = "Lulus Uji",
            type = "Preventif",
            description = "Pembersihan filter udara masuk, pemeriksaan katup ekspirasi, dan verifikasi akurasi sensor oksigen.",
            partsReplaced = "Filter Udara HEPA (1 pcs)"
        ),
        MaintenanceLogEntity(
            assetCode = "AST-001",
            title = "Kalibrasi Tahunan BPFK",
            technician = "Tim BPFK & ATEM",
            dateLabel = "12 Jan 2026",
            outcome = "Lulus Uji",
            type = "Kalibrasi",
            description = "Sertifikasi kalibrasi tahunan untuk akurasi volume tidal, frekuensi napas, dan keselamatan kelistrikan alat (CAL-2026-0118).",
            partsReplaced = ""
        ),
        MaintenanceLogEntity(
            assetCode = "AST-006",
            title = "Penggantian Kabel Sensor SpO2",
            technician = "Arif Rohman, S.T.",
            dateLabel = "18 Des 2026",
            outcome = "Sedang diperbaiki",
            type = "Korektif",
            description = "Pemeriksaan kabel sensor SpO2 yang tidak terbaca dan pengujian modul layar monitor ICU.",
            partsReplaced = "Kabel Sensor SpO2"
        )
    )
}
