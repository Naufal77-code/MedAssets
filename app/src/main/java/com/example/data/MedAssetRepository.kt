package com.example.data

import kotlinx.coroutines.flow.Flow

class MedAssetRepository(
    private val dao: MedAssetDao,
    val preferences: PreferencesRepository
) {
    val allAssets: Flow<List<MedicalAssetEntity>> = dao.observeAllAssets()
    val borrowRequests: Flow<List<BorrowRequestEntity>> = dao.observeBorrowRequests()
    val allMessages: Flow<List<ChatMessageEntity>> = dao.observeAllMessages()
    val callLogs: Flow<List<CallLogEntity>> = dao.observeCallLogs()
    val notifications: Flow<List<AppNotificationEntity>> = dao.observeNotifications()

    suspend fun ensureSeeded() {
        if (dao.getAssetCount() < 16) {
            dao.insertAssets(SeedData.initialAssets)
            dao.insertMessages(SeedData.initialMessages)
            dao.insertCallLogs(SeedData.initialCallLogs)
            dao.insertNotifications(SeedData.initialNotifications)
            dao.insertMaintenanceLogs(SeedData.initialMaintenanceLogs)
        }
    }

    fun observeAssetByCode(code: String): Flow<MedicalAssetEntity?> = dao.observeAssetByCode(code)

    fun observeMessagesForTechnician(technicianId: String): Flow<List<ChatMessageEntity>> =
        dao.observeMessagesForTechnician(technicianId)

    fun observeMaintenanceLogs(assetCode: String): Flow<List<MaintenanceLogEntity>> =
        dao.observeMaintenanceLogs(assetCode)

    suspend fun saveAsset(asset: MedicalAssetEntity) {
        dao.insertAsset(asset)
        dao.insertMaintenanceLog(
            MaintenanceLogEntity(
                assetCode = asset.code,
                title = "Registrasi Aset Baru",
                technician = "Admin IPSRS",
                dateLabel = "18 Des 2026",
                outcome = "Skor EM ${asset.emScore} (${asset.riskLevel.label})"
            )
        )
    }

    suspend fun updateAsset(asset: MedicalAssetEntity) {
        dao.updateAsset(asset.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateAssetStatus(asset: MedicalAssetEntity, newStatus: AssetStatus, note: String) {
        dao.updateAsset(asset.copy(status = newStatus.name, updatedAt = System.currentTimeMillis()))
        dao.insertMaintenanceLog(
            MaintenanceLogEntity(
                assetCode = asset.code,
                title = note,
                technician = "Budi Santoso, S.T.",
                dateLabel = "18 Des 2026",
                outcome = newStatus.label
            )
        )
    }

    suspend fun submitBorrowRequest(request: BorrowRequestEntity) {
        dao.insertBorrowRequest(request)
    }

    suspend fun borrowAssetUnit(
        assetCode: String,
        borrower: String,
        destination: String,
        duration: String,
        reason: String
    ) {
        val asset = dao.getAssetByCode(assetCode) ?: return
        val newCount = (asset.backupUnitsCount - 1).coerceAtLeast(0)
        val updatedAsset = asset.copy(
            backupUnitsCount = newCount,
            isBackupAvailable = true,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateAsset(updatedAsset)
        dao.insertBorrowRequest(
            BorrowRequestEntity(
                assetCode = asset.code,
                assetName = asset.name,
                borrowerName = borrower,
                destinationRoom = destination,
                estimatedDuration = duration,
                clinicalReason = reason,
                createdAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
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
        )
    }

    suspend fun returnAssetUnit(assetCode: String) {
        val asset = dao.getAssetByCode(assetCode) ?: return
        val newCount = asset.backupUnitsCount + 1
        val updatedAsset = asset.copy(
            backupUnitsCount = newCount,
            isBackupAvailable = true,
            updatedAt = System.currentTimeMillis()
        )
        dao.updateAsset(updatedAsset)
        dao.deleteBorrowRequestsForAsset(assetCode)
        dao.insertNotification(
            AppNotificationEntity(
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
        )
    }

    suspend fun sendMessage(message: ChatMessageEntity) {
        dao.insertMessage(message)
    }

    suspend fun deleteMessage(messageId: Int) {
        dao.deleteMessage(messageId)
    }

    suspend fun editMessage(messageId: Int, newText: String) {
        dao.updateMessageText(messageId, newText)
    }

    suspend fun markTechnicianMessagesRead(technicianId: String) {
        dao.markTechnicianMessagesRead(technicianId)
    }

    suspend fun addCallLog(log: CallLogEntity) {
        dao.insertCallLog(log)
    }

    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun submitPhoneReport(
        asset: MedicalAssetEntity,
        reporterRoom: String,
        complaint: String,
        backupStatus: String,
        technicianName: String,
        photoUri: String?
    ) {
        val ticket = "SPK #${2409 + (System.currentTimeMillis() % 90)}"
        val priority = asset.riskLevel.priorityCode
        dao.updateAsset(
            asset.copy(
                status = AssetStatus.RUSAK.name,
                escalationTitle = "$complaint ($backupStatus)",
                escalationReporter = "Laporan Telepon • $reporterRoom",
                escalationTechnician = technicianName,
                escalationTicket = ticket,
                escalationTimeLabel = "15 menit lalu",
                photoUri = photoUri ?: asset.photoUri,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            AppNotificationEntity(
                id = "notif_${System.currentTimeMillis()}",
                category = "eskalasi",
                badgeLabel = "SPK $priority",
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
        )
    }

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
    ) {
        dao.insertMaintenanceLog(
            MaintenanceLogEntity(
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
        )
        dao.updateAsset(
            asset.copy(
                status = newStatus.name,
                lastCalibration = if (type == "Kalibrasi") dateLabel else asset.lastCalibration,
                nextCalibration = nextDate.ifBlank { asset.nextCalibration },
                pmFrequencyMonths = frequencyMonths,
                reminderEnabled = reminderEnabled,
                escalationTitle = if (newStatus == AssetStatus.LAYAK) "" else asset.escalationTitle,
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
