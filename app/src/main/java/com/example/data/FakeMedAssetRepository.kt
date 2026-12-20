package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicInteger

/**
 * Implementasi konkret #2 dari [MedAssetRepository]: penyimpanan in-memory berbasis [MutableStateFlow].
 * Digunakan untuk unit testing (tanpa Room/SQLite) dan Compose preview terisolasi.
 */
class FakeMedAssetRepository(
    initialAssets: List<MedicalAssetEntity> = SeedData.initialAssets,
    initialMessages: List<ChatMessageEntity> = SeedData.initialMessages,
    initialCallLogs: List<CallLogEntity> = SeedData.initialCallLogs,
    initialNotifications: List<AppNotificationEntity> = SeedData.initialNotifications,
    initialMaintenanceLogs: List<MaintenanceLogEntity> = SeedData.initialMaintenanceLogs,
    initialContacts: List<ContactEntity> = emptyList()
) : MedAssetRepository {

    private val nextId = AtomicInteger(1000)

    private val _assets = MutableStateFlow(initialAssets)
    private val _borrowRequests = MutableStateFlow<List<BorrowRequestEntity>>(emptyList())
    private val _messages = MutableStateFlow(initialMessages)
    private val _callLogs = MutableStateFlow(initialCallLogs)
    private val _notifications = MutableStateFlow(initialNotifications)
    private val _maintenanceLogs = MutableStateFlow(initialMaintenanceLogs)
    private val _contacts = MutableStateFlow(initialContacts)

    override val allAssets: Flow<List<MedicalAssetEntity>> = _assets.map { list ->
        list.sortedWith(
            compareByDescending<MedicalAssetEntity> { it.emScore }
                .thenByDescending { it.rScore }
                .thenBy { it.code }
        )
    }

    override val borrowRequests: Flow<List<BorrowRequestEntity>> = _borrowRequests.asStateFlow()
    override val allMessages: Flow<List<ChatMessageEntity>> = _messages.asStateFlow()
    override val callLogs: Flow<List<CallLogEntity>> = _callLogs.asStateFlow()
    override val notifications: Flow<List<AppNotificationEntity>> = _notifications.asStateFlow()
    override val contacts: Flow<List<ContactEntity>> = _contacts.asStateFlow()

    override suspend fun ensureSeeded() {
        if (_assets.value.size < SeedData.initialAssets.size) {
            _assets.value = SeedData.initialAssets
            _messages.value = SeedData.initialMessages
            _callLogs.value = SeedData.initialCallLogs
            _notifications.value = SeedData.initialNotifications
            _maintenanceLogs.value = SeedData.initialMaintenanceLogs
        }
    }

    override fun observeAssetByCode(code: String): Flow<MedicalAssetEntity?> =
        _assets.map { list -> list.firstOrNull { it.code == code } }

    override fun observeMessagesForTechnician(technicianId: String): Flow<List<ChatMessageEntity>> =
        _messages.map { list -> list.filter { it.technicianId == technicianId }.sortedBy { it.createdAt } }

    override fun observeMaintenanceLogs(assetCode: String): Flow<List<MaintenanceLogEntity>> =
        _maintenanceLogs.map { list -> list.filter { it.assetCode == assetCode }.sortedByDescending { it.id } }

    override suspend fun getAllAssetsSnapshot(): List<MedicalAssetEntity> = _assets.value

    override suspend fun saveAsset(asset: MedicalAssetEntity) {
        _assets.update { list -> list.filterNot { it.code == asset.code } + asset }
        appendLog(RepositoryFactories.registrationLog(asset))
    }

    override suspend fun updateAsset(asset: MedicalAssetEntity) {
        val updated = asset.copy(updatedAt = System.currentTimeMillis())
        _assets.update { list -> list.map { if (it.code == updated.code) updated else it } }
    }

    override suspend fun updateAssetStatus(
        asset: MedicalAssetEntity,
        newStatus: AssetStatus,
        note: String,
        technician: String
    ) {
        updateAsset(asset.copy(status = newStatus.name))
        appendLog(RepositoryFactories.statusChangeLog(asset, newStatus, note, technician))
    }

    override suspend fun submitBorrowRequest(request: BorrowRequestEntity) {
        val withId = if (request.id == 0) request.copy(id = nextId.incrementAndGet()) else request
        _borrowRequests.update { list -> listOf(withId) + list }
    }

    override suspend fun borrowAssetUnit(
        assetCode: String,
        borrower: String,
        destination: String,
        duration: String,
        reason: String
    ) {
        val asset = _assets.value.firstOrNull { it.code == assetCode } ?: return
        updateAsset(
            asset.copy(
                backupUnitsCount = (asset.backupUnitsCount - 1).coerceAtLeast(0),
                isBackupAvailable = true
            )
        )
        submitBorrowRequest(
            BorrowRequestEntity(
                assetCode = asset.code,
                assetName = asset.name,
                borrowerName = borrower,
                destinationRoom = destination,
                estimatedDuration = duration,
                clinicalReason = reason
            )
        )
        addNotificationIfAbsent(RepositoryFactories.borrowNotification(asset, borrower, destination, duration))
    }

    override suspend fun returnAssetUnit(assetCode: String) {
        val asset = _assets.value.firstOrNull { it.code == assetCode } ?: return
        updateAsset(
            asset.copy(
                backupUnitsCount = asset.backupUnitsCount + 1,
                isBackupAvailable = true
            )
        )
        _borrowRequests.update { list -> list.filterNot { it.assetCode == assetCode } }
        addNotificationIfAbsent(RepositoryFactories.returnNotification(asset))
    }

    override suspend fun sendMessage(message: ChatMessageEntity) {
        val withId = if (message.id == 0) message.copy(id = nextId.incrementAndGet()) else message
        _messages.update { list -> list + withId }
    }

    override suspend fun deleteMessage(messageId: Int) {
        _messages.update { list -> list.filterNot { it.id == messageId } }
    }

    override suspend fun deleteMessagesForTechnician(technicianId: String) {
        _messages.update { list -> list.filterNot { it.technicianId == technicianId } }
    }

    override suspend fun editMessage(messageId: Int, newText: String) {
        _messages.update { list ->
            list.map { if (it.id == messageId) it.copy(text = newText, isEdited = true) else it }
        }
    }

    override suspend fun markTechnicianMessagesRead(technicianId: String) {
        _messages.update { list ->
            list.map { if (it.technicianId == technicianId) it.copy(isRead = true) else it }
        }
    }

    override suspend fun addCallLog(log: CallLogEntity) {
        val withId = if (log.id == 0) log.copy(id = nextId.incrementAndGet()) else log
        _callLogs.update { list -> listOf(withId) + list }
    }

    override suspend fun deleteCallLog(callLogId: Int) {
        _callLogs.update { list -> list.filterNot { it.id == callLogId } }
    }

    override suspend fun addContact(contact: ContactEntity) {
        _contacts.update { list -> listOf(contact) + list.filterNot { it.id == contact.id } }
    }

    override suspend fun deleteContact(contactId: String) {
        _contacts.update { list -> list.filterNot { it.id == contactId } }
    }

    override suspend fun markAllNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(isRead = true) } }
    }

    override suspend fun markNotificationRead(id: String) {
        _notifications.update { list -> list.map { if (it.id == id) it.copy(isRead = true) else it } }
    }

    override suspend fun addNotificationIfAbsent(notification: AppNotificationEntity): Boolean {
        if (_notifications.value.any { it.id == notification.id }) return false
        _notifications.update { list -> listOf(notification) + list }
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
        updateAsset(
            RepositoryFactories.phoneReportAsset(
                asset, reporterRoom, complaint, backupStatus, technicianName, photoUri, ticket
            )
        )
        addNotificationIfAbsent(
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
        appendLog(
            RepositoryFactories.maintenanceLog(
                asset, type, technicianName, dateLabel, description, partsReplaced,
                newStatus, photoBeforeUri, photoAfterUri
            )
        )
        updateAsset(
            RepositoryFactories.maintainedAsset(
                asset, type, dateLabel, newStatus, nextDate, frequencyMonths, reminderEnabled
            )
        )
    }

    private fun appendLog(log: MaintenanceLogEntity) {
        val withId = if (log.id == 0) log.copy(id = nextId.incrementAndGet()) else log
        _maintenanceLogs.update { list -> listOf(withId) + list }
    }
}
