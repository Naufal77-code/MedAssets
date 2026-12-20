package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class UserRole(
    val displayName: String,
    val sampleId: String,
    val loginHeading: String,
    val loginSubtitle: String,
    val idLabel: String,
    val idError: String,
    val defaultUserName: String,
    val defaultUnit: String,
    val defaultTitle: String
) {
    TEKNISI_ATEM(
        displayName = "Teknisi ATEM",
        sampleId = "ATEM-2026-014",
        loginHeading = "Masuk sebagai Teknisi ATEM",
        loginSubtitle = "Kelola antrean perbaikan prioritas SPK, terima panggilan darurat ruangan, dan catat hasil kalibrasi.",
        idLabel = "ID Teknisi ATEM atau Email",
        idError = "ID Teknisi ATEM atau email wajib diisi.",
        defaultUserName = "Budi Santoso, S.T.",
        defaultUnit = "Unit ATEM • Shift Pagi",
        defaultTitle = "Teknisi Elektromedik"
    ),
    ADMIN_IPSRS(
        displayName = "Admin IPSRS",
        sampleId = "IPSRS-ADM-01",
        loginHeading = "Masuk sebagai Admin IPSRS",
        loginSubtitle = "Daftarkan inventaris alat medis, tetapkan skor SPK, dan pantau rekap pemeliharaan rumah sakit.",
        idLabel = "ID Admin IPSRS atau Email",
        idError = "ID Admin IPSRS atau email wajib diisi.",
        defaultUserName = "Admin IPSRS",
        defaultUnit = "Instalasi Pemeliharaan Sarana Rumah Sakit",
        defaultTitle = "Pengelola Inventaris & Audit KARS"
    ),
    PERAWAT(
        displayName = "Perawat",
        sampleId = "PRW-ICU-008",
        loginHeading = "Masuk sebagai Perawat",
        loginSubtitle = "Masukkan kode aset alat medis dan laporkan kerusakan langsung dari ruangan.",
        idLabel = "ID Staf Ruangan atau Email",
        idError = "ID Staf Ruangan atau email wajib diisi.",
        defaultUserName = "Ns. Rina Kartika",
        defaultUnit = "Unit ICU",
        defaultTitle = "Perawat Ruangan"
    );

    companion object {
        fun fromName(name: String?): UserRole =
            entries.firstOrNull { it.name == name } ?: PERAWAT
    }
}

enum class AssetStatus(val label: String) {
    LAYAK("Layak Pakai"),
    RUSAK("Rusak"),
    PERBAIKAN("Dalam Perbaikan"),
    KALIBRASI("Perlu Kalibrasi");

    companion object {
        fun fromName(name: String): AssetStatus =
            entries.firstOrNull { it.name == name } ?: LAYAK
    }
}

enum class RiskLevel(val label: String, val priorityCode: String, val pmIntervalMonths: Int) {
    KRITIS("Risiko Kritis", "P1 • Segera", 3),
    TINGGI("Risiko Tinggi", "P2 • Hari Ini", 6),
    NORMAL("Risiko Normal", "P3 • Normal", 12)
}

fun computeEmScore(f: Int, r: Int, m: Int): Int = f + r + m

fun computeRiskLevel(emScore: Int): RiskLevel = when {
    emScore >= 15 -> RiskLevel.KRITIS
    emScore >= 12 -> RiskLevel.TINGGI
    else -> RiskLevel.NORMAL
}

/**
 * Extension function: mengurutkan antrean SPK sesuai aturan PAIM.
 * 1) Status Rusak didahulukan dari Dalam Perbaikan, 2) Skor EM tertinggi,
 * 3) Tie-breaker skor R (Risiko) tertinggi, 4) FIFO berdasarkan waktu laporan (updatedAt).
 */
fun List<MedicalAssetEntity>.sortedBySpkPriority(): List<MedicalAssetEntity> =
    sortedWith(
        compareByDescending<MedicalAssetEntity> { it.statusEnum == AssetStatus.RUSAK }
            .thenByDescending { it.emScore }
            .thenByDescending { it.rScore }
            .thenBy { it.updatedAt }
    )

/** Extension function: hanya alat Rusak / Dalam Perbaikan, sudah terurut prioritas SPK. */
fun List<MedicalAssetEntity>.activeRepairQueue(): List<MedicalAssetEntity> =
    filter { it.statusEnum == AssetStatus.RUSAK || it.statusEnum == AssetStatus.PERBAIKAN }
        .sortedBySpkPriority()

/** Extension function: sisa hari menuju jadwal kalibrasi (null bila tanggal tidak valid). */
fun MedicalAssetEntity.daysUntilCalibration(nowMillis: Long = System.currentTimeMillis()): Long? =
    nextCalibration.parseIndoDateOrNull()?.let { dueMillis -> daysBetween(nowMillis, dueMillis) }

/** Tahap pengingat kalibrasi sesuai spesifikasi: H-30, H-7, dan jatuh tempo. */
enum class CalibrationAlert(val label: String) {
    OVERDUE("Jatuh Tempo"),
    H7("H-7"),
    H30("H-30"),
    NONE("Aman")
}

/** Extension function: menentukan tahap pengingat kalibrasi sebuah aset. */
fun MedicalAssetEntity.calibrationAlert(nowMillis: Long = System.currentTimeMillis()): CalibrationAlert {
    val days = daysUntilCalibration(nowMillis) ?: return CalibrationAlert.NONE
    return when {
        days <= 0 -> CalibrationAlert.OVERDUE
        days <= 7 -> CalibrationAlert.H7
        days <= 30 -> CalibrationAlert.H30
        else -> CalibrationAlert.NONE
    }
}

@DrawableRes
fun resolveAssetDrawable(imageKey: String): Int {
    val k = imageKey.trim().lowercase()
    return when {
        k.contains("mesin anestesi") || k.contains("anestesi") -> R.drawable.img_mesin_anestesi
        k.contains("ventilator") -> R.drawable.img_ventilator_1797666887821
        k.contains("defibrillator") || k.contains("defib") -> R.drawable.img_defibrillator_1797666888738
        k.contains("inkubator") -> R.drawable.img_inkubator_bayi
        k.contains("infusion") || k.contains("infus") || k.contains("syringe") -> R.drawable.img_infusion_pump_1797666888357
        k.contains("nebulizer") -> R.drawable.img_nebulizer
        k.contains("usg") -> R.drawable.img_usg_diagnostik
        k.contains("fetal") || k.contains("ctg") -> R.drawable.img_fetal_monitor
        k.contains("ecg") || k.contains("ekg") || k.contains("elektrokardiograf") -> R.drawable.img_ecg_machine_1797666888721
        k.contains("hematology") || k.contains("analyzer") -> R.drawable.img_hematology_analyzer
        k.contains("tensimeter") -> R.drawable.img_tensimeter_digital
        k.contains("centrifuge") -> R.drawable.img_centrifuge
        k.contains("lampu") -> R.drawable.img_lampu_pemeriksaan
        k.contains("timbangan") -> R.drawable.img_timbangan_pasien_digital
        k.contains("patient monitor") || k.contains("monitor") -> R.drawable.img_patient_monitor_1797666888411
        else -> R.drawable.img_patient_monitor_1797666888411
    }
}

data class HospitalTechnician(
    val id: String,
    val name: String,
    val initials: String,
    val roleLabel: String,
    val extension: String,
    val phone: String,
    val shift: String,
    val isOnline: Boolean
)

val defaultTechnicians = listOf(
    HospitalTechnician(
        id = "tech_budi",
        name = "Budi Santoso, S.T.",
        initials = "BS",
        roleLabel = "Teknisi ATEM",
        extension = "Ext. 204",
        phone = "0812-3456-7890",
        shift = "Shift Pagi",
        isOnline = true
    ),
    HospitalTechnician(
        id = "tech_arif",
        name = "Arif Rohman, S.T.",
        initials = "AR",
        roleLabel = "Teknisi ATEM",
        extension = "Ext. 205",
        phone = "0812-3456-7891",
        shift = "Shift Siang",
        isOnline = true
    ),
    HospitalTechnician(
        id = "tech_ahmad",
        name = "Ahmad Fauzi, S.T.",
        initials = "AF",
        roleLabel = "Teknisi ATEM",
        extension = "Ext. 206",
        phone = "0812-3456-7892",
        shift = "Shift Malam",
        isOnline = false
    )
)

/**
 * Kontak Perawat / Ruangan yang ditampilkan pada layar Chat & Telepon khusus Teknisi ATEM.
 * [threadKey] dipetakan ke ID thread Room yang sama dengan sisi Perawat agar percakapan 2 arah tetap sinkron.
 */
data class HospitalNurseContact(
    val id: String,
    val name: String,
    val initials: String,
    val unit: String,
    val extension: String,
    val phone: String,
    val shift: String,
    val threadKey: String,
    val isOnline: Boolean
)

val defaultNurseContacts = listOf(
    HospitalNurseContact(
        id = "nurse_rina",
        name = "Ns. Rina Kartika",
        initials = "RK",
        unit = "Unit ICU",
        extension = "Ext. 101",
        phone = "0812-3456-7801",
        shift = "Shift Pagi",
        threadKey = "tech_budi",
        isOnline = true
    ),
    HospitalNurseContact(
        id = "nurse_dewi",
        name = "Ns. Dewi Lestari",
        initials = "DL",
        unit = "Unit IGD",
        extension = "Ext. 102",
        phone = "0812-3456-7802",
        shift = "Shift Pagi",
        threadKey = "tech_arif",
        isOnline = true
    ),
    HospitalNurseContact(
        id = "nurse_hendra",
        name = "Ns. Hendra Wijaya",
        initials = "HW",
        unit = "Rawat Inap Lt. 2",
        extension = "Ext. 108",
        phone = "0812-3456-7803",
        shift = "Shift Siang",
        threadKey = "tech_ahmad",
        isOnline = false
    )
)

data class AppPreferences(
    val isLoggedIn: Boolean = false,
    val role: UserRole = UserRole.PERAWAT,
    val staffId: String = "PRW-ICU-008",
    val nurseName: String = "Ns. Rina Kartika",
    val nurseUnit: String = "Unit ICU",
    val nurseDutyStatus: String = "Aktif",
    val nurseRepairNotif: Boolean = true,
    val nurseOfflineCache: Boolean = true,
    val adminName: String = "Admin IPSRS",
    val adminJobTitle: String = "Pengelola Inventaris & Audit KARS",
    val adminAuditReminder: Boolean = true,
    val adminCalibrationAlert: Boolean = true,
    val adminCriticalEscalation: Boolean = true,
    val adminOfflineSync: Boolean = true,
    val techName: String = "Budi Santoso, S.T.",
    val techJobTitle: String = "Teknisi Pemeliharaan Alat Medis",
    val techUnit: String = "Instalasi Pemeliharaan Sarana Rumah Sakit",
    val techHospital: String = "RS Medika Sejahtera",
    val techNip: String = "ATEM-2026-014",
    val techPhone: String = "0812-3456-7890",
    val techEmail: String = "budi.atem@rsmedika.co.id",
    val techPhotoUri: String? = null,
    val techCalH30: Boolean = true,
    val techCalH7: Boolean = true,
    val techPmNotif: Boolean = true,
    val techNurseChatNotif: Boolean = true,
    val techP1Notif: Boolean = true,
    val darkMode: Boolean = false,
    val language: String = "Bahasa Indonesia"
)

object HospitalOptions {
    val units = listOf(
        "ICU", "NICU", "IGD", "Ruang Operasi", "Rawat Inap",
        "Ruang Bersalin", "Poli Kandungan", "Poli Anak",
        "Poli Jantung", "Poli Umum", "Laboratorium", "HCU"
    )

    val nurseUnits = listOf(
        "Unit ICU" to "ICU (Intensive Care Unit)",
        "Unit NICU" to "NICU (Neonatal Intensive Care Unit)",
        "Unit IGD" to "IGD (Instalasi Gawat Darurat)",
        "Ruang Operasi" to "Ruang Operasi",
        "Rawat Inap" to "Rawat Inap",
        "Ruang Bersalin" to "Ruang Bersalin",
        "Poliklinik" to "Poliklinik",
        "Laboratorium" to "Laboratorium"
    )

    val fOptions = listOf(
        10 to "10 — Life Support (Ventilator, Defibrillator)",
        9 to "9 — Bedah & Intensif (Infusion Pump)",
        8 to "8 — Terapi Fisik (Nebulizer)",
        7 to "7 — Pemantauan Intensif (Patient Monitor, CTG)",
        6 to "6 — Pemantauan Umum (EKG, Tensimeter, USG)",
        5 to "5 — Analitik Lab (Hematology Analyzer)",
        4 to "4 — Aksesoris Lab (Centrifuge)",
        3 to "3 — Komputer Medis",
        2 to "2 — Terkait Pasien (Lampu Periksa, Timbangan)",
        1 to "1 — Penunjang Non-Kritis"
    )

    val rOptions = listOf(
        5 to "5 — Kematian pasien",
        4 to "4 — Cedera pasien / operator",
        3 to "3 — Terapi atau diagnosis tidak tepat",
        2 to "2 — Ketidaknyamanan ringan",
        1 to "1 — Tidak ada risiko signifikan"
    )

    val mOptions = listOf(
        5 to "5 — Ekstensif (kalibrasi ketat)",
        4 to "4 — Di atas rata-rata (kalibrasi tahunan wajib)",
        3 to "3 — Rata-rata (verifikasi kinerja)",
        2 to "2 — Di bawah rata-rata (inspeksi visual)",
        1 to "1 — Minimal"
    )

    val years = listOf("2026", "2025", "2024", "2023", "2022")

    val borrowDestinations = listOf(
        "ICU - Bed 1 (Pengganti AST-001)",
        "ICU - Bed 3",
        "IGD - Resusitasi 2",
        "HCU - Bed 4",
        "Rawat Inap Lt. 2"
    )

    val borrowDurations = listOf(
        "Sampai perbaikan AST-001 selesai",
        "1 Shift (8 Jam)",
        "24 Jam",
        "3 Hari"
    )

    val auditPeriods = listOf(
        "Desember 2026" to "Bulan Ini (Desember 2026)",
        "November 2026" to "Bulan Lalu (November 2026)",
        "Okt–Des 2026" to "Triwulan IV (Okt–Des 2026)",
        "Tahun 2026" to "Tahun Berjalan (2026)"
    )
}
