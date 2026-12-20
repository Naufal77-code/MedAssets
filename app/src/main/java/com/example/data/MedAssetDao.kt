package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedAssetDao {

    @Query("SELECT * FROM medical_assets ORDER BY (fScore + rScore + mScore) DESC, rScore DESC, code ASC")
    fun observeAllAssets(): Flow<List<MedicalAssetEntity>>

    @Query("SELECT COUNT(*) FROM medical_assets")
    suspend fun getAssetCount(): Int

    @Query("SELECT * FROM medical_assets")
    suspend fun getAllAssets(): List<MedicalAssetEntity>

    @Query("SELECT * FROM medical_assets WHERE code = :code LIMIT 1")
    fun observeAssetByCode(code: String): Flow<MedicalAssetEntity?>

    @Query("SELECT * FROM medical_assets WHERE code = :code LIMIT 1")
    suspend fun getAssetByCode(code: String): MedicalAssetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssets(assets: List<MedicalAssetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAsset(asset: MedicalAssetEntity)

    @Update
    suspend fun updateAsset(asset: MedicalAssetEntity)

    @Query("SELECT * FROM borrow_requests ORDER BY createdAt DESC")
    fun observeBorrowRequests(): Flow<List<BorrowRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBorrowRequest(request: BorrowRequestEntity)

    @Query("DELETE FROM borrow_requests WHERE assetCode = :assetCode")
    suspend fun deleteBorrowRequestsForAsset(assetCode: String)

    @Query("SELECT * FROM chat_messages ORDER BY createdAt ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages WHERE technicianId = :technicianId ORDER BY createdAt ASC")
    fun observeMessagesForTechnician(technicianId: String): Flow<List<ChatMessageEntity>>

    @Query("DELETE FROM chat_messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: Int)

    @Query("DELETE FROM chat_messages WHERE technicianId = :technicianId")
    suspend fun deleteMessagesForTechnician(technicianId: String)

    @Query("UPDATE chat_messages SET text = :newText, isEdited = 1 WHERE id = :messageId")
    suspend fun updateMessageText(messageId: Int, newText: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("UPDATE chat_messages SET isRead = 1 WHERE technicianId = :technicianId")
    suspend fun markTechnicianMessagesRead(technicianId: String)

    @Query("SELECT * FROM call_logs ORDER BY createdAt DESC")
    fun observeCallLogs(): Flow<List<CallLogEntity>>

    @Query("DELETE FROM call_logs WHERE id = :callLogId")
    suspend fun deleteCallLog(callLogId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLogs(logs: List<CallLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(log: CallLogEntity)

    @Query("SELECT * FROM app_notifications ORDER BY sortOrder ASC")
    fun observeNotifications(): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<AppNotificationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity)

    @Query("SELECT COUNT(*) FROM app_notifications WHERE id = :id")
    suspend fun countNotificationById(id: String): Int

    @Query("UPDATE app_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("SELECT * FROM maintenance_logs WHERE assetCode = :assetCode ORDER BY id DESC")
    fun observeMaintenanceLogs(assetCode: String): Flow<List<MaintenanceLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceLogs(logs: List<MaintenanceLogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenanceLog(log: MaintenanceLogEntity)

    @Query("SELECT * FROM contacts ORDER BY createdAt DESC")
    fun observeContacts(): Flow<List<ContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Query("DELETE FROM contacts WHERE id = :contactId")
    suspend fun deleteContact(contactId: String)
}
