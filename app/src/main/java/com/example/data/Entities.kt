package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medical_assets")
data class MedicalAssetEntity(
    @PrimaryKey val code: String,
    val name: String,
    val categoryKey: String,
    val serialNumber: String,
    val brand: String,
    val procurementYear: String,
    val room: String,
    val roomDetail: String,
    val assetValue: String,
    val status: String,
    val fScore: Int,
    val rScore: Int,
    val mScore: Int,
    val lastCalibration: String,
    val nextCalibration: String,
    val certificateNumber: String,
    val pmFrequencyMonths: Int,
    val reminderEnabled: Boolean = true,
    val isBackupAvailable: Boolean = false,
    val backupUnitsCount: Int = 0,
    val backupLocation: String = "",
    val escalationTitle: String = "",
    val escalationReporter: String = "",
    val escalationTechnician: String = "",
    val escalationTicket: String = "",
    val escalationTimeLabel: String = "",
    val photoUri: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val emScore: Int get() = computeEmScore(fScore, rScore, mScore)
    val riskLevel: RiskLevel get() = computeRiskLevel(emScore)
    val statusEnum: AssetStatus get() = AssetStatus.fromName(status)
}

@Entity(tableName = "borrow_requests")
data class BorrowRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetCode: String,
    val assetName: String,
    val borrowerName: String,
    val destinationRoom: String,
    val estimatedDuration: String,
    val clinicalReason: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val technicianId: String,
    val senderName: String,
    val isFromNurse: Boolean,
    val text: String,
    val timeLabel: String,
    val photoUri: String? = null,
    val isRead: Boolean = true,
    val assetTag: String = "AST-001",
    val replyText: String? = null,
    val isEdited: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "call_logs")
data class CallLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val technicianId: String,
    val technicianName: String,
    val technicianInitials: String,
    val roleLabel: String,
    val isOutgoing: Boolean,
    val timeLabel: String,
    val durationLabel: String = "01:24",
    val assetTag: String = "AST-001",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey val id: String,
    val category: String, // eskalasi, kalibrasi, audit, inventaris
    val badgeLabel: String,
    val timeLabel: String,
    val title: String,
    val subtitleMono: String,
    val body: String,
    val actionLabel: String?,
    val targetAssetCode: String?,
    val section: String, // today, earlier
    val isRead: Boolean,
    val sortOrder: Int
)

@Entity(tableName = "maintenance_logs")
data class MaintenanceLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val assetCode: String,
    val title: String,
    val technician: String,
    val dateLabel: String,
    val outcome: String,
    val type: String = "Preventif",
    val description: String = "",
    val partsReplaced: String = "",
    val photoBeforeUri: String? = null,
    val photoAfterUri: String? = null
)

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String,
    val contactType: String, // "TECHNICIAN" atau "NURSE"
    val name: String,
    val initials: String,
    val roleOrUnit: String,
    val extension: String,
    val phone: String,
    val shift: String,
    val threadKey: String,
    val isOnline: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toHospitalTechnician(): HospitalTechnician = HospitalTechnician(
        id = id,
        name = name,
        initials = initials,
        roleLabel = roleOrUnit,
        extension = extension,
        phone = phone,
        shift = shift,
        isOnline = isOnline
    )

    fun toHospitalNurseContact(): HospitalNurseContact = HospitalNurseContact(
        id = id,
        name = name,
        initials = initials,
        unit = roleOrUnit,
        extension = extension,
        phone = phone,
        shift = shift,
        threadKey = threadKey,
        isOnline = isOnline
    )
}

fun generateContactInitials(rawName: String): String {
    val cleaned = rawName
        .replace(Regex("^(Ns\\.|Dr\\.|dr\\.|Ir\\.|H\\.|Hj\\.)\\s*", RegexOption.IGNORE_CASE), "")
        .substringBefore(",")
        .trim()
    val parts = cleaned.split(Regex("\\s+")).filter { it.isNotBlank() }
    val letters = when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}"
        parts.size == 1 -> parts[0].take(2)
        else -> "KT"
    }
    return letters.uppercase()
}
