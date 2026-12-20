package com.example.data

import kotlinx.coroutines.flow.Flow

/**
 * Kontrak Repository Pattern MedAsset-CMMS.
 *
 * ViewModel dan Worker hanya bergantung pada interface ini, sehingga sumber data bisa ditukar:
 * - [LocalMedAssetRepository] : implementasi produksi (Room + offline-first).
 * - [FakeMedAssetRepository]  : implementasi in-memory untuk unit test & preview tanpa database.
 */
interface MedAssetRepository {

    val allAssets: Flow<List<MedicalAssetEntity>>
    val borrowRequests: Flow<List<BorrowRequestEntity>>
    val allMessages: Flow<List<ChatMessageEntity>>
    val callLogs: Flow<List<CallLogEntity>>
    val notifications: Flow<List<AppNotificationEntity>>
    val contacts: Flow<List<ContactEntity>>

    /** Mengisi dataset awal 16 aset PAIM bila database masih kosong. */
    suspend fun ensureSeeded()

    fun observeAssetByCode(code: String): Flow<MedicalAssetEntity?>
    fun observeMessagesForTechnician(technicianId: String): Flow<List<ChatMessageEntity>>
    fun observeMaintenanceLogs(assetCode: String): Flow<List<MaintenanceLogEntity>>

    /** Snapshot seluruh aset (dipakai WorkManager untuk cek jadwal kalibrasi). */
    suspend fun getAllAssetsSnapshot(): List<MedicalAssetEntity>

    suspend fun saveAsset(asset: MedicalAssetEntity)
    suspend fun updateAsset(asset: MedicalAssetEntity)
    suspend fun updateAssetStatus(
        asset: MedicalAssetEntity,
        newStatus: AssetStatus,
        note: String,
        technician: String
    )

    suspend fun submitBorrowRequest(request: BorrowRequestEntity)
    suspend fun borrowAssetUnit(
        assetCode: String,
        borrower: String,
        destination: String,
        duration: String,
        reason: String
    )
    suspend fun returnAssetUnit(assetCode: String)

    suspend fun sendMessage(message: ChatMessageEntity)
    suspend fun deleteMessage(messageId: Int)
    suspend fun deleteMessagesForTechnician(technicianId: String)
    suspend fun editMessage(messageId: Int, newText: String)
    suspend fun markTechnicianMessagesRead(technicianId: String)

    suspend fun addCallLog(log: CallLogEntity)
    suspend fun deleteCallLog(callLogId: Int)

    suspend fun addContact(contact: ContactEntity)
    suspend fun deleteContact(contactId: String)

    suspend fun markAllNotificationsRead()
    suspend fun markNotificationRead(id: String)

    /** Menyimpan notifikasi baru. Mengembalikan false bila id sudah ada (mencegah duplikasi pengingat). */
    suspend fun addNotificationIfAbsent(notification: AppNotificationEntity): Boolean

    suspend fun submitPhoneReport(
        asset: MedicalAssetEntity,
        reporterRoom: String,
        complaint: String,
        backupStatus: String,
        technicianName: String,
        photoUri: String?
    )

    suspend fun recordMaintenance(
        asset: MedicalAssetEntity,
        type: String,
        technicianName: String,
        dateLabel: String,
        description: String,
        partsReplaced: String,
        newStatus: AssetStatus,
        nextDate: String,
        frequencyMonths: Int,
        reminderEnabled: Boolean,
        photoBeforeUri: String?,
        photoAfterUri: String?
    )
}

/**
 * Logika pembentukan entitas yang sama untuk semua implementasi repository.
 * Dibuat `internal` agar detail implementasi tidak bocor ke luar modul.
 */
internal object RepositoryFactories {

    fun todayLabel(): String = System.currentTimeMillis().toIndoDateLabel()

    fun registrationLog(asset: MedicalAssetEntity) = MaintenanceLogEntity(
        assetCode = asset.code,
        title = "Registrasi Aset Baru",
        technician = "Admin IPSRS",
        dateLabel = todayLabel(),
        outcome = "Skor EM ${asset.emScore} (${asset.riskLevel.label})"
    )

    fun statusChangeLog(asset: MedicalAssetEntity, newStatus: AssetStatus, note: String, technician: String) =
        MaintenanceLogEntity(
            assetCode = asset.code,
            title = note,
            technician = technician,
            dateLabel = todayLabel(),
            outcome = newStatus.label
        )

    fun borrowNotification(asset: MedicalAssetEntity, borrower: String, destination: String, duration: String) =
        AppNotificationEntity(
            id = "notif_borrow_${System.currentTimeMillis()}",
            category = "inventaris",
            badgeLabel = "Peminjaman Alat",
            timeLabel = "Hari ini",
            title = "Peminjaman: ${asset.name}",
            subtitleMono = "${asset.code} • Ke $destination",
            body = "$borrower meminjam 1 unit ${asset.name} ke $destination ($duration).",
            actionLabel = "Lihat Detail",
            targetAssetCode = asset.code,
            section = "today",
            isRead = false,
            sortOrder = 0
        )

    fun returnNotification(asset: MedicalAssetEntity) = AppNotificationEntity(
        id = "notif_return_${System.currentTimeMillis()}",
        category = "inventaris",
        badgeLabel = "Pengembalian Alat",
        timeLabel = "Hari ini",
        title = "Pengembalian: ${asset.name}",
        subtitleMono = "${asset.code} • Kembali ke ${asset.backupLocation.ifBlank { asset.room }}",
        body = "1 unit ${asset.name} telah dikembalikan dan status kembali Siap Pakai.",
        actionLabel = "Lihat Detail",
        targetAssetCode = asset.code,
        section = "today",
        isRead = false,
        sortOrder = 0
    )

    fun newTicketNumber(): String = "SPK #${2409 + (System.currentTimeMillis() % 90)}"

    fun phoneReportAsset(
        asset: MedicalAssetEntity,
        reporterRoom: String,
        complaint: String,
        backupStatus: String,
        technicianName: String,
        photoUri: String?,
        ticket: String
    ) = asset.copy(
        status = AssetStatus.RUSAK.name,
        escalationTitle = "$complaint ($backupStatus)",
        escalationReporter = "Laporan Telepon • $reporterRoom",
        escalationTechnician = technicianName,
        escalationTicket = ticket,
        escalationTimeLabel = "Baru saja",
        photoUri = photoUri ?: asset.photoUri,
        updatedAt = System.currentTimeMillis()
    )

    fun phoneReportNotification(
        asset: MedicalAssetEntity,
        reporterRoom: String,
        complaint: String,
        backupStatus: String,
        ticket: String
    ) = AppNotificationEntity(
        id = "notif_${System.currentTimeMillis()}",
        category = "eskalasi",
        badgeLabel = "SPK ${asset.riskLevel.priorityCode}",
        timeLabel = "Hari ini",
        title = "${asset.name} Rusak: Ruangan $reporterRoom",
        subtitleMono = "${asset.code} • $ticket",
        body = "Keluhan dicatat via telepon: \"$complaint\" ($backupStatus).",
        actionLabel = "Tangani Sekarang",
        targetAssetCode = asset.code,
        section = "today",
        isRead = false,
        sortOrder = 0
    )

    fun maintenanceLog(
        asset: MedicalAssetEntity,
        type: String,
        technicianName: String,
        dateLabel: String,
        description: String,
        partsReplaced: String,
        newStatus: AssetStatus,
        photoBeforeUri: String?,
        photoAfterUri: String?
    ) = MaintenanceLogEntity(
        assetCode = asset.code,
        title = description.ifBlank { "$type ${asset.name}" },
        technician = technicianName,
        dateLabel = dateLabel,
        outcome = if (newStatus == AssetStatus.LAYAK) "Lulus Uji" else newStatus.label,
        type = type,
        description = description.ifBlank { "Pemeriksaan dan tindakan $type telah dilakukan sesuai SOP." },
        partsReplaced = partsReplaced,
        photoBeforeUri = photoBeforeUri,
        photoAfterUri = photoAfterUri
    )

    fun maintainedAsset(
        asset: MedicalAssetEntity,
        type: String,
        dateLabel: String,
        newStatus: AssetStatus,
        nextDate: String,
        frequencyMonths: Int,
        reminderEnabled: Boolean
    ) = asset.copy(
        status = newStatus.name,
        lastCalibration = if (type == "Kalibrasi") dateLabel else asset.lastCalibration,
        nextCalibration = nextDate.ifBlank { asset.nextCalibration },
        pmFrequencyMonths = frequencyMonths,
        reminderEnabled = reminderEnabled,
        escalationTitle = if (newStatus == AssetStatus.LAYAK) "" else asset.escalationTitle,
        updatedAt = System.currentTimeMillis()
    )
}
