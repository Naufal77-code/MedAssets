package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

// Deklarasi singleton DataStore di level top-file agar tidak terjadi error duplikasi instance
private val Context.medAssetDataStore by preferencesDataStore(name = "medasset_prefs")

class PreferencesRepository(context: Context) {

    // Menyimpan applicationContext agar aman dari kebocoran memori Activity
    private val appContext = context.applicationContext

    // Kumpulan seluruh key Preferences DataStore yang dikelompokkan dalam satu object
    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val ROLE = stringPreferencesKey("user_role")
        val STAFF_ID = stringPreferencesKey("staff_id")
        val NURSE_NAME = stringPreferencesKey("nurse_name")
        val NURSE_UNIT = stringPreferencesKey("nurse_unit")
        val NURSE_DUTY_STATUS = stringPreferencesKey("nurse_duty_status")
        val NURSE_REPAIR_NOTIF = booleanPreferencesKey("nurse_repair_notif")
        val NURSE_OFFLINE_CACHE = booleanPreferencesKey("nurse_offline_cache")
        val ADMIN_NAME = stringPreferencesKey("admin_name")
        val ADMIN_JOB_TITLE = stringPreferencesKey("admin_job_title")
        val ADMIN_AUDIT_REMINDER = booleanPreferencesKey("admin_audit_reminder")
        val ADMIN_CAL_ALERT = booleanPreferencesKey("admin_cal_alert")
        val ADMIN_CRITICAL_ESC = booleanPreferencesKey("admin_critical_esc")
        val ADMIN_OFFLINE_SYNC = booleanPreferencesKey("admin_offline_sync")
        val TECH_NAME = stringPreferencesKey("tech_name")
        val TECH_JOB_TITLE = stringPreferencesKey("tech_job_title")
        val TECH_UNIT = stringPreferencesKey("tech_unit")
        val TECH_HOSPITAL = stringPreferencesKey("tech_hospital")
        val TECH_NIP = stringPreferencesKey("tech_nip")
        val TECH_PHONE = stringPreferencesKey("tech_phone")
        val TECH_EMAIL = stringPreferencesKey("tech_email")
        val TECH_PHOTO_URI = stringPreferencesKey("tech_photo_uri")
        val TECH_CAL_H30 = booleanPreferencesKey("tech_cal_h30")
        val TECH_CAL_H7 = booleanPreferencesKey("tech_cal_h7")
        val TECH_PM_NOTIF = booleanPreferencesKey("tech_pm_notif")
        val TECH_NURSE_CHAT_NOTIF = booleanPreferencesKey("tech_nurse_chat_notif")
        val TECH_P1_NOTIF = booleanPreferencesKey("tech_p1_notif")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
    }

    // Flow reaktif yang memetakan key-value DataStore menjadi data class AppPreferences
    val preferences: Flow<AppPreferences> = appContext.medAssetDataStore.data
        // Menangani IOException (misal file rusak) dengan memancarkan emptyPreferences()
        .catch { e ->
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        // Mengubah setiap nilai Preferences menjadi objek AppPreferences dengan fallback default
        .map { p ->
            AppPreferences(
                isLoggedIn = p[Keys.IS_LOGGED_IN] ?: false,
                role = UserRole.fromName(p[Keys.ROLE]),
                staffId = p[Keys.STAFF_ID] ?: "PRW-ICU-008",
                nurseName = p[Keys.NURSE_NAME] ?: "Ns. Rina Kartika",
                nurseUnit = p[Keys.NURSE_UNIT] ?: "Unit ICU",
                nurseDutyStatus = p[Keys.NURSE_DUTY_STATUS] ?: "Aktif",
                nurseRepairNotif = p[Keys.NURSE_REPAIR_NOTIF] ?: true,
                nurseOfflineCache = p[Keys.NURSE_OFFLINE_CACHE] ?: true,
                adminName = p[Keys.ADMIN_NAME] ?: "Admin IPSRS",
                adminJobTitle = p[Keys.ADMIN_JOB_TITLE] ?: "Pengelola Inventaris & Audit KARS",
                adminAuditReminder = p[Keys.ADMIN_AUDIT_REMINDER] ?: true,
                adminCalibrationAlert = p[Keys.ADMIN_CAL_ALERT] ?: true,
                adminCriticalEscalation = p[Keys.ADMIN_CRITICAL_ESC] ?: true,
                adminOfflineSync = p[Keys.ADMIN_OFFLINE_SYNC] ?: true,
                techName = p[Keys.TECH_NAME] ?: "Budi Santoso, S.T.",
                techJobTitle = p[Keys.TECH_JOB_TITLE] ?: "Teknisi Pemeliharaan Alat Medis",
                techUnit = p[Keys.TECH_UNIT] ?: "Instalasi Pemeliharaan Sarana Rumah Sakit",
                techHospital = p[Keys.TECH_HOSPITAL] ?: "RS Medika Sejahtera",
                techNip = p[Keys.TECH_NIP] ?: "ATEM-2026-014",
                techPhone = p[Keys.TECH_PHONE] ?: "0812-3456-7890",
                techEmail = p[Keys.TECH_EMAIL] ?: "budi.atem@rsmedika.co.id",
                techPhotoUri = p[Keys.TECH_PHOTO_URI],
                techCalH30 = p[Keys.TECH_CAL_H30] ?: true,
                techCalH7 = p[Keys.TECH_CAL_H7] ?: true,
                techPmNotif = p[Keys.TECH_PM_NOTIF] ?: true,
                techNurseChatNotif = p[Keys.TECH_NURSE_CHAT_NOTIF] ?: true,
                techP1Notif = p[Keys.TECH_P1_NOTIF] ?: true,
                darkMode = p[Keys.DARK_MODE] ?: false,
                language = p[Keys.LANGUAGE] ?: "Bahasa Indonesia"
            )
        }

    // Helper internal untuk menghindari pengulangan blok .edit {} pada fungsi toggle boolean
    private suspend fun updateFlag(key: Preferences.Key<Boolean>, enabled: Boolean) {
        appContext.medAssetDataStore.edit { p -> p[key] = enabled }
    }

    // Menyimpan status login, role aktif, dan ID staf ke DataStore
    suspend fun login(role: UserRole, staffId: String) {
        appContext.medAssetDataStore.edit { p ->
            p[Keys.IS_LOGGED_IN] = true
            p[Keys.ROLE] = role.name
            p[Keys.STAFF_ID] = staffId
        }
    }

    // Mengubah status login menjadi false saat pengguna keluar
    suspend fun logout() {
        updateFlag(Keys.IS_LOGGED_IN, false)
    }

    // Memperbarui nama, ID staf, dan status tugas perawat
    suspend fun updateNurseProfile(name: String, staffId: String, status: String) {
        appContext.medAssetDataStore.edit { p ->
            p[Keys.NURSE_NAME] = name
            p[Keys.STAFF_ID] = staffId
            p[Keys.NURSE_DUTY_STATUS] = status
        }
    }

    // Menyimpan ruangan tugas utama perawat
    suspend fun updateNurseUnit(unit: String) {
        appContext.medAssetDataStore.edit { p -> p[Keys.NURSE_UNIT] = unit }
    }

    // Fungsi-fungsi toggle pengaturan perawat menggunakan helper updateFlag
    suspend fun setNurseRepairNotif(enabled: Boolean) = updateFlag(Keys.NURSE_REPAIR_NOTIF, enabled)

    suspend fun setNurseOfflineCache(enabled: Boolean) = updateFlag(Keys.NURSE_OFFLINE_CACHE, enabled)

    // Memperbarui nama dan jabatan Admin IPSRS
    suspend fun updateAdminProfile(name: String, title: String) {
        appContext.medAssetDataStore.edit { p ->
            p[Keys.ADMIN_NAME] = name
            p[Keys.ADMIN_JOB_TITLE] = title
        }
    }

    // Fungsi-fungsi toggle pengaturan Admin IPSRS menggunakan helper updateFlag
    suspend fun setAdminAuditReminder(enabled: Boolean) = updateFlag(Keys.ADMIN_AUDIT_REMINDER, enabled)

    suspend fun setAdminCalibrationAlert(enabled: Boolean) = updateFlag(Keys.ADMIN_CAL_ALERT, enabled)

    suspend fun setAdminCriticalEscalation(enabled: Boolean) = updateFlag(Keys.ADMIN_CRITICAL_ESC, enabled)

    suspend fun setAdminOfflineSync(enabled: Boolean) = updateFlag(Keys.ADMIN_OFFLINE_SYNC, enabled)

    // Toggle preferensi mode gelap global
    suspend fun setDarkMode(enabled: Boolean) = updateFlag(Keys.DARK_MODE, enabled)

    // Menyimpan preferensi bahasa aplikasi
    suspend fun setLanguage(language: String) {
        appContext.medAssetDataStore.edit { p -> p[Keys.LANGUAGE] = language }
    }

    // Memperbarui seluruh data profil teknisi (foto hanya ditimpa jika photoUri tidak null)
    suspend fun updateTechProfile(
        name: String,
        jobTitle: String,
        unit: String,
        hospital: String,
        nip: String,
        phone: String,
        email: String,
        photoUri: String?
    ) {
        appContext.medAssetDataStore.edit { p ->
            p[Keys.TECH_NAME] = name
            p[Keys.TECH_JOB_TITLE] = jobTitle
            p[Keys.TECH_UNIT] = unit
            p[Keys.TECH_HOSPITAL] = hospital
            p[Keys.TECH_NIP] = nip
            p[Keys.TECH_PHONE] = phone
            p[Keys.TECH_EMAIL] = email
            if (photoUri != null) {
                p[Keys.TECH_PHOTO_URI] = photoUri
            }
        }
    }

    // Fungsi-fungsi toggle notifikasi khusus Teknisi ATEM
    suspend fun setTechCalH30(enabled: Boolean) = updateFlag(Keys.TECH_CAL_H30, enabled)

    suspend fun setTechCalH7(enabled: Boolean) = updateFlag(Keys.TECH_CAL_H7, enabled)

    suspend fun setTechPmNotif(enabled: Boolean) = updateFlag(Keys.TECH_PM_NOTIF, enabled)

    suspend fun setTechNurseChatNotif(enabled: Boolean) = updateFlag(Keys.TECH_NURSE_CHAT_NOTIF, enabled)

    suspend fun setTechP1Notif(enabled: Boolean) = updateFlag(Keys.TECH_P1_NOTIF, enabled)
}
