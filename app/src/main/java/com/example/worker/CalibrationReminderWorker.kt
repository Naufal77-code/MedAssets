package com.example.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.AppNotificationEntity
import com.example.data.AssetStatus
import com.example.data.CalibrationAlert
import com.example.data.LocalMedAssetRepository
import com.example.data.MedAssetDatabase
import com.example.data.MedAssetRepository
import com.example.data.MedicalAssetEntity
import com.example.data.PreferencesRepository
import com.example.data.calibrationAlert
import com.example.data.daysUntilCalibration
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

data class CalibrationReminderAlert(
    val assetCode: String,
    val assetName: String,
    val room: String,
    val alertLevel: CalibrationAlert,
    val daysRemaining: Long,
    val statusUpdatedToCalibration: Boolean
)

/**
 * Evaluator domain murni untuk memeriksa jatuh tempo kalibrasi (H-30, H-7, dan Jatuh Tempo)
 * serta otomatis memperbarui status aset menjadi [AssetStatus.KALIBRASI] bila sudah melewati tanggal.
 * Dipisahkan dari Android Framework agar mudah diuji dengan [com.example.data.FakeMedAssetRepository].
 */
object CalibrationAlertEvaluator {

    suspend fun evaluate(
        repository: MedAssetRepository,
        h30Enabled: Boolean,
        h7Enabled: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): List<CalibrationReminderAlert> {
        val assets = repository.getAllAssetsSnapshot()
        val triggered = mutableListOf<CalibrationReminderAlert>()

        for (asset in assets) {
            if (!asset.reminderEnabled) continue
            val days = asset.daysUntilCalibration(nowMillis) ?: continue
            val level = asset.calibrationAlert(nowMillis)

            when (level) {
                CalibrationAlert.OVERDUE -> {
                    val shouldUpdateStatus = asset.statusEnum == AssetStatus.LAYAK
                    if (shouldUpdateStatus) {
                        repository.updateAssetStatus(
                            asset = asset,
                            newStatus = AssetStatus.KALIBRASI,
                            note = "Status otomatis diubah ke Perlu Kalibrasi (jatuh tempo ${asset.nextCalibration})",
                            technician = "Sistem WorkManager"
                        )
                    }
                    val notification = buildNotification(asset, level, days)
                    val inserted = repository.addNotificationIfAbsent(notification)
                    if (inserted || shouldUpdateStatus) {
                        triggered.add(
                            CalibrationReminderAlert(
                                assetCode = asset.code,
                                assetName = asset.name,
                                room = asset.room,
                                alertLevel = level,
                                daysRemaining = days,
                                statusUpdatedToCalibration = shouldUpdateStatus
                            )
                        )
                    }
                }

                CalibrationAlert.H7 -> {
                    if (!h7Enabled) continue
                    val notification = buildNotification(asset, level, days)
                    if (repository.addNotificationIfAbsent(notification)) {
                        triggered.add(
                            CalibrationReminderAlert(
                                assetCode = asset.code,
                                assetName = asset.name,
                                room = asset.room,
                                alertLevel = level,
                                daysRemaining = days,
                                statusUpdatedToCalibration = false
                            )
                        )
                    }
                }

                CalibrationAlert.H30 -> {
                    if (!h30Enabled) continue
                    val notification = buildNotification(asset, level, days)
                    if (repository.addNotificationIfAbsent(notification)) {
                        triggered.add(
                            CalibrationReminderAlert(
                                assetCode = asset.code,
                                assetName = asset.name,
                                room = asset.room,
                                alertLevel = level,
                                daysRemaining = days,
                                statusUpdatedToCalibration = false
                            )
                        )
                    }
                }

                CalibrationAlert.NONE -> Unit
            }
        }
        return triggered
    }

    private fun buildNotification(
        asset: MedicalAssetEntity,
        level: CalibrationAlert,
        daysRemaining: Long
    ): AppNotificationEntity {
        val idKey = "cal_${level.name.lowercase()}_${asset.code}_${asset.nextCalibration.replace(" ", "_")}"
        val title = when (level) {
            CalibrationAlert.OVERDUE -> "Kalibrasi Jatuh Tempo: ${asset.name}"
            CalibrationAlert.H7 -> "Pengingat H-7 Kalibrasi: ${asset.name}"
            CalibrationAlert.H30 -> "Pengingat H-30 Kalibrasi: ${asset.name}"
            CalibrationAlert.NONE -> asset.name
        }
        val body = when (level) {
            CalibrationAlert.OVERDUE ->
                "${asset.name} (${asset.code}) di ${asset.room} melewati jadwal kalibrasi (${asset.nextCalibration}). Status otomatis diperbarui ke Perlu Kalibrasi."
            CalibrationAlert.H7 ->
                "Tersisa $daysRemaining hari menuju jadwal kalibrasi (${asset.nextCalibration}) untuk ${asset.name} di ${asset.room}."
            CalibrationAlert.H30 ->
                "Jadwal kalibrasi ${asset.name} (${asset.room}) jatuh dalam $daysRemaining hari (${asset.nextCalibration}). Siapkan koordinasi BPFK."
            CalibrationAlert.NONE -> ""
        }
        return AppNotificationEntity(
            id = idKey,
            category = "kalibrasi",
            badgeLabel = "Kalibrasi ${level.label}",
            timeLabel = "Hari ini",
            title = title,
            subtitleMono = "${asset.code} • ${asset.room} • ${asset.nextCalibration}",
            body = body,
            actionLabel = "Lihat Aset",
            targetAssetCode = asset.code,
            section = "today",
            isRead = false,
            sortOrder = if (level == CalibrationAlert.OVERDUE) 0 else 1
        )
    }
}

/**
 * Helper notifikasi sistem Android (NotificationChannel + NotificationCompat) dengan pengecekan
 * runtime permission [Manifest.permission.POST_NOTIFICATIONS] untuk Android 13+.
 */
object CalibrationNotificationHelper {
    const val CHANNEL_ID = "medasset_calibration_reminders"
    private const val CHANNEL_NAME = "Pengingat Kalibrasi & PM"
    private const val CHANNEL_DESC = "Notifikasi jatuh tempo kalibrasi H-30, H-7, dan status Perlu Kalibrasi"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = CHANNEL_DESC
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun postAlerts(context: Context, alerts: List<CalibrationReminderAlert>) {
        if (alerts.isEmpty()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val summaryTitle = if (alerts.size == 1) {
            val item = alerts.first()
            "Kalibrasi ${item.alertLevel.label}: ${item.assetName}"
        } else {
            "${alerts.size} Alat Medis Perlu Perhatian Kalibrasi"
        }

        val summaryBody = alerts.take(3).joinToString(" • ") { item ->
            val statusText = if (item.daysRemaining <= 0) "Jatuh tempo" else "H-${item.daysRemaining}"
            "${item.assetCode} ${item.assetName} ($statusText)"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(summaryTitle)
            .setContentText(summaryBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summaryBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_CALIBRATION, notification)
        } catch (_: SecurityException) {
            // Izin notifikasi dicabut saat runtime; diabaikan dengan aman.
        }
    }

    private const val NOTIFICATION_ID_CALIBRATION = 202601
}

/**
 * WorkManager [CoroutineWorker] yang berjalan di background secara berkala untuk mengecek
 * jatuh tempo kalibrasi seluruh aset medis, memperbarui status di Room, dan mengirim notifikasi.
 */
class CalibrationReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val db = MedAssetDatabase.getInstance(applicationContext)
            val repository: MedAssetRepository = LocalMedAssetRepository(db.medAssetDao())
            val prefs = PreferencesRepository(applicationContext).preferences.first()

            repository.ensureSeeded()
            val alerts = CalibrationAlertEvaluator.evaluate(
                repository = repository,
                h30Enabled = prefs.techCalH30 || prefs.adminCalibrationAlert,
                h7Enabled = prefs.techCalH7 || prefs.adminCalibrationAlert
            )
            CalibrationNotificationHelper.postAlerts(applicationContext, alerts)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}

/**
 * Penjadwal WorkManager untuk pemeriksaan kalibrasi berkala (setiap 12 jam) dan pengecekan instan.
 */
object CalibrationWorkScheduler {
    private const val PERIODIC_WORK_NAME = "medasset_calibration_periodic_check"
    private const val IMMEDIATE_WORK_NAME = "medasset_calibration_immediate_check"

    fun schedulePeriodicCheck(context: Context) {
        CalibrationNotificationHelper.ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<CalibrationReminderWorker>(
            12, TimeUnit.HOURS
        ).build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun runImmediateCheck(context: Context) {
        CalibrationNotificationHelper.ensureChannel(context)
        val request = OneTimeWorkRequestBuilder<CalibrationReminderWorker>().build()
        WorkManager.getInstance(context).enqueueUniqueWork(
            IMMEDIATE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
