package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Implementasi konkret #1 dari [MedAssetRepository]: sumber data lokal Room (offline-first).
 * Semua operasi tulis berjalan sebagai suspend function lewat [MedAssetDao].
 */
class LocalMedAssetRepository(
    private val dao: MedAssetDao
) : MedAssetRepository {

    companion object {
        private val seedMutex = Mutex()
    }

    override val allAssets: Flow<List<MedicalAssetEntity>> = dao.observeAllAssets()
    override val borrowRequests: Flow<List<BorrowRequestEntity>> = dao.observeBorrowRequests()
    override val allMessages: Flow<List<ChatMessageEntity>> = dao.observeAllMessages()
    override val callLogs: Flow<List<CallLogEntity>> = dao.observeCallLogs()
    override val notifications: Flow<List<AppNotificationEntity>> = dao.observeNotifications()
    override val contacts: Flow<List<ContactEntity>> = dao.observeContacts()

    override suspend fun ensureSeeded() {
        seedMutex.withLock {
            if (dao.getAssetCount() < SeedData.initialAssets.size) {
                dao.insertAssets(SeedData.initialAssets)
                dao.insertMessages(SeedData.initialMessages)
                dao.insertCallLogs(SeedData.initialCallLogs)
                dao.insertNotifications(SeedData.initialNotifications)
                dao.insertMaintenanceLogs(SeedData.initialMaintenanceLogs)
            }
        }
    }

    override fun observeAssetByCode(code: String): Flow<MedicalAssetEntity?> = dao.observeAssetByCode(code)

    override fun observeMessagesForTechnician(technicianId: String): Flow<List<ChatMessageEntity>> =
        dao.observeMessagesForTechnician(technicianId)

    override fun observeMaintenanceLogs(assetCode: String): Flow<List<MaintenanceLogEntity>> =
        dao.observeMaintenanceLogs(assetCode)

    override suspend fun getAllAssetsSnapshot(): List<MedicalAssetEntity> = dao.getAllAssets()

    override suspend fun saveAsset(asset: MedicalAssetEntity) {
        dao.insertAsset(asset)
        dao.insertMaintenanceLog(RepositoryFactories.registrationLog(asset))
    }

    override suspend fun updateAsset(asset: MedicalAssetEntity) {
        dao.updateAsset(asset.copy(updatedAt = System.currentTimeMillis()))
    }

    override suspend fun updateAssetStatus(
        asset: MedicalAssetEntity,
        newStatus: AssetStatus,
        note: String,
        technician: String
    ) {
        dao.updateAsset(asset.copy(status = newStatus.name, updatedAt = System.currentTimeMillis()))
        dao.insertMaintenanceLog(RepositoryFactories.statusChangeLog(asset, newStatus, note, technician))
    }

    override suspend fun submitBorrowRequest(request: BorrowRequestEntity) {
        dao.insertBorrowRequest(request)
    }

    override suspend fun borrowAssetUnit(
        assetCode: String,
        borrower: String,
        destination: String,
        duration: String,
        reason: String
    ) {
        val asset = dao.getAssetByCode(assetCode) ?: return
        dao.updateAsset(
            asset.copy(
                backupUnitsCount = (asset.backupUnitsCount - 1).coerceAtLeast(0),
                isBackupAvailable = true,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.insertBorrowRequest(
            BorrowRequestEntity(
                assetCode = asset.code,
                assetName = asset.name,
                borrowerName = borrower,
                destinationRoom = destination,
                estimatedDuration = duration,
                clinicalReason = reason
            )
        )
        dao.insertNotification(RepositoryFactories.borrowNotification(asset, borrower, destination, duration))
    }

    override suspend fun returnAssetUnit(assetCode: String) {
        val asset = dao.getAssetByCode(assetCode) ?: return
        dao.updateAsset(
            asset.copy(
                backupUnitsCount = asset.backupUnitsCount + 1,
                isBackupAvailable = true,
                updatedAt = System.currentTimeMillis()
            )
        )
        dao.deleteBorrowRequestsForAsset(assetCode)
        dao.insertNotification(RepositoryFactories.returnNotification(asset))
    }

    override suspend fun sendMessage(message: ChatMessageEntity) = dao.insertMessage(message)

    override suspend fun deleteMessage(messageId: Int) = dao.deleteMessage(messageId)

    override suspend fun deleteMessagesForTechnician(technicianId: String) =
        dao.deleteMessagesForTechnician(technicianId)

    override suspend fun editMessage(messageId: Int, newText: String) = dao.updateMessageText(messageId, newText)

    override suspend fun markTechnicianMessagesRead(technicianId: String) =
        dao.markTechnicianMessagesRead(technicianId)

    override suspend fun addCallLog(log: CallLogEntity) = dao.insertCallLog(log)

    override suspend fun deleteCallLog(callLogId: Int) = dao.deleteCallLog(callLogId)

    override suspend fun addContact(contact: ContactEntity) = dao.insertContact(contact)

    override suspend fun deleteContact(contactId: String) = dao.deleteContact(contactId)

    override suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    override suspend fun markNotificationRead(id: String) = dao.markNotificationRead(id)

    override suspend fun addNotificationIfAbsent(notification: AppNotificationEntity): Boolean {
        if (dao.countNotificationById(notification.id) > 0) return false
        dao.insertNotification(notification)
        return true
    }

    override suspend fun submitPhoneReport(
        asset: MedicalAssetEntity,
        reporterRoom: String,
        complaint: String,
        backupStatus: String,
        technicianName: String,
        photoUri: String?
    ) {
        val ticket = RepositoryFactories.newTicketNumber()
        dao.updateAsset(
            RepositoryFactories.phoneReportAsset(
                asset, reporterRoom, complaint, backupStatus, technicianName, photoUri, ticket
            )
        )
        dao.insertNotification(
            RepositoryFactories.phoneReportNotification(asset, reporterRoom, complaint, backupStatus, ticket)
        )
    }

    override suspend fun recordMaintenance(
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
            RepositoryFactories.maintenanceLog(
                asset, type, technicianName, dateLabel, description, partsReplaced,
                newStatus, photoBeforeUri, photoAfterUri
            )
        )
        dao.updateAsset(
            RepositoryFactories.maintainedAsset(
                asset, type, dateLabel, newStatus, nextDate, frequencyMonths, reminderEnabled
            )
        )
    }
}
