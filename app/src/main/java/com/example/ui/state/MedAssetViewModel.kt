package com.example.ui.state

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppNotificationEntity
import com.example.data.AppPreferences
import com.example.data.AssetStatus
import com.example.data.AuditReportExporter
import com.example.data.BaseReportExporter
import com.example.data.BorrowRequestEntity
import com.example.data.CallLogEntity
import com.example.data.ChatMessageEntity
import com.example.data.ContactEntity
import com.example.data.HospitalNurseContact
import com.example.data.HospitalTechnician
import com.example.data.LocalMedAssetRepository
import com.example.data.MaintenanceLogEntity
import com.example.data.MedAssetDatabase
import com.example.data.MedAssetRepository
import com.example.data.MedicalAssetEntity
import com.example.data.PreferencesRepository
import com.example.data.UserRole
import com.example.data.activeRepairQueue
import com.example.data.defaultNurseContacts
import com.example.data.defaultTechnicians
import com.example.data.generateContactInitials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CallDirection {
    OUTGOING,
    INCOMING
}

enum class CallPhase {
    RINGING,
    CONNECTED,
    ENDED
}

data class ActiveCallState(
    val technician: HospitalTechnician = defaultTechnicians.first(),
    val assetLabel: String = "Ventilator • AST-001 (ICU)",
    val callerNote: String = "",
    val direction: CallDirection = CallDirection.OUTGOING,
    val phase: CallPhase = CallPhase.CONNECTED,
    val durationSeconds: Int = 84,
    val isMuted: Boolean = false,
    val isSpeaker: Boolean = true,
    val isRingerMuted: Boolean = false,
    val isActive: Boolean = false
)

class MedAssetViewModel(
    private val repository: MedAssetRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppPreferences()
    )

    val assets: StateFlow<List<MedicalAssetEntity>> = repository.allAssets.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val borrowRequests: StateFlow<List<BorrowRequestEntity>> = repository.borrowRequests.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allMessages: StateFlow<List<ChatMessageEntity>> = repository.allMessages.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val callLogs: StateFlow<List<CallLogEntity>> = repository.callLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notifications: StateFlow<List<AppNotificationEntity>> = repository.notifications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val technicians: StateFlow<List<HospitalTechnician>> = repository.contacts
        .map { saved ->
            val custom = saved
                .filter { it.contactType == "TECHNICIAN" }
                .map { it.toHospitalTechnician() }
            (custom + defaultTechnicians).distinctBy { it.id }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = defaultTechnicians
        )

    val nurseContacts: StateFlow<List<HospitalNurseContact>> = repository.contacts
        .map { saved ->
            val custom = saved
                .filter { it.contactType == "NURSE" }
                .map { it.toHospitalNurseContact() }
            (custom + defaultNurseContacts).distinctBy { it.id }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = defaultNurseContacts
        )

    private val _activeCall = MutableStateFlow(ActiveCallState())
    val activeCall: StateFlow<ActiveCallState> = _activeCall.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private var callTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun showToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun observeAsset(code: String): Flow<MedicalAssetEntity?> = repository.observeAssetByCode(code)

    fun observeMessagesForTechnician(technicianId: String): Flow<List<ChatMessageEntity>> =
        repository.observeMessagesForTechnician(technicianId)

    fun observeMaintenanceLogs(assetCode: String): Flow<List<MaintenanceLogEntity>> =
        repository.observeMaintenanceLogs(assetCode)

    fun login(role: UserRole, staffId: String, onDone: (UserRole) -> Unit) {
        viewModelScope.launch {
            preferencesRepository.login(role, staffId.trim())
            showToast("Berhasil masuk, membuka Beranda ${role.displayName}...")
            onDone(role)
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            val currentName = when (preferences.value.role) {
                UserRole.ADMIN_IPSRS -> "${preferences.value.adminName} (${preferences.value.staffId})"
                UserRole.TEKNISI_ATEM -> preferences.value.techName
                UserRole.PERAWAT -> preferences.value.nurseName
            }
            preferencesRepository.logout()
            showToast("Keluar dari akun $currentName")
            onDone()
        }
    }

    fun updateNurseProfile(name: String, staffId: String, dutyStatus: String) {
        viewModelScope.launch {
            preferencesRepository.updateNurseProfile(name, staffId, dutyStatus)
            showToast("Profil perawat berhasil diperbarui")
        }
    }

    fun updateNurseUnit(unit: String) {
        viewModelScope.launch {
            preferencesRepository.updateNurseUnit(unit)
            showToast("Ruangan tugas utama diubah ke $unit")
        }
    }

    fun setNurseRepairNotif(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNurseRepairNotif(enabled)
            showToast(if (enabled) "Notifikasi alat selesai diaktifkan" else "Notifikasi alat selesai dimatikan")
        }
    }

    fun setNurseOfflineCache(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setNurseOfflineCache(enabled)
            showToast(if (enabled) "Penyimpanan daftar cadangan offline diaktifkan" else "Penyimpanan daftar cadangan offline dimatikan")
        }
    }

    fun updateAdminProfile(name: String, title: String) {
        viewModelScope.launch {
            preferencesRepository.updateAdminProfile(name, title)
            showToast("Profil Admin IPSRS berhasil diperbarui")
        }
    }

    fun setAdminAuditReminder(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAdminAuditReminder(enabled)
            showToast("Pengingat rekap audit bulanan ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setAdminCalibrationAlert(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAdminCalibrationAlert(enabled)
            showToast("Peringatan kalibrasi jatuh tempo ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setAdminCriticalEscalation(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAdminCriticalEscalation(enabled)
            showToast("Eskalasi risiko kritis (EM ≥ 15) ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setAdminOfflineSync(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAdminOfflineSync(enabled)
            showToast("Sinkronisasi data offline ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkMode(enabled)
            showToast("Mode Gelap ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
            showToast("Bahasa diubah ke $language")
        }
    }

    fun saveNewAsset(asset: MedicalAssetEntity) {
        viewModelScope.launch {
            repository.saveAsset(asset)
            showToast("Aset ${asset.code} (${asset.name}) disimpan ke database lokal")
        }
    }

    fun updateAssetRoom(asset: MedicalAssetEntity, newRoomDetail: String) {
        viewModelScope.launch {
            val baseRoom = newRoomDetail.substringBefore("•").trim().ifEmpty { asset.room }
            repository.updateAsset(asset.copy(room = baseRoom, roomDetail = newRoomDetail))
            showToast("Data aset ${asset.code} berhasil diperbarui")
        }
    }

    fun updateAssetDetails(
        asset: MedicalAssetEntity,
        name: String,
        roomDetail: String,
        certificateNumber: String,
        nextCalibration: String
    ) {
        viewModelScope.launch {
            val cleanRoom = roomDetail.trim().ifEmpty { asset.roomDetail }
            val baseRoom = cleanRoom.substringBefore("•").trim().ifEmpty { asset.room }
            repository.updateAsset(
                asset.copy(
                    name = name.trim().ifEmpty { asset.name },
                    room = baseRoom,
                    roomDetail = cleanRoom,
                    certificateNumber = certificateNumber.trim().ifEmpty { asset.certificateNumber },
                    nextCalibration = nextCalibration.trim().ifEmpty { asset.nextCalibration }
                )
            )
            showToast("Data aset ${asset.code} berhasil diperbarui")
        }
    }

    fun sendEscalationReminder(asset: MedicalAssetEntity) {
        viewModelScope.launch {
            val notif = AppNotificationEntity(
                id = "notif_remind_${asset.code}_${System.currentTimeMillis()}",
                category = "eskalasi",
                badgeLabel = "Pengingat Admin",
                timeLabel = "Baru saja",
                title = "Eskalasi ${asset.name} (${asset.code})",
                subtitleMono = "${asset.code} • ${asset.room} • EM ${asset.emScore}",
                body = "${preferences.value.adminName} mengingatkan tindak lanjut segera untuk ${asset.name} (${asset.statusEnum.label}).",
                actionLabel = "Lihat Aset",
                targetAssetCode = asset.code,
                section = "today",
                isRead = false,
                sortOrder = 0
            )
            repository.addNotificationIfAbsent(notif)
            showToast("Pengingat eskalasi ${asset.code} dikirim ke Teknisi ATEM")
        }
    }

    fun updateAssetStatus(asset: MedicalAssetEntity, newStatus: AssetStatus, note: String) {
        viewModelScope.launch {
            repository.updateAssetStatus(asset, newStatus, note, preferences.value.techName)
            showToast("${asset.code} diperbarui menjadi ${newStatus.label}")
        }
    }

    fun updateTechProfile(
        name: String,
        jobTitle: String,
        unit: String,
        hospital: String,
        nip: String,
        phone: String,
        email: String,
        photoUri: String?
    ) {
        viewModelScope.launch {
            preferencesRepository.updateTechProfile(
                name, jobTitle, unit, hospital, nip, phone, email, photoUri
            )
            showToast("Profil teknisi berhasil diperbarui")
        }
    }

    fun setTechCalH30(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setTechCalH30(enabled)
            showToast("Pengingat H-30 ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setTechCalH7(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setTechCalH7(enabled)
            showToast("Pengingat H-7 ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setTechPmNotif(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setTechPmNotif(enabled)
            showToast("Notifikasi jadwal PM ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setTechNurseChatNotif(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setTechNurseChatNotif(enabled)
            showToast("Notifikasi chat perawat ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun setTechP1Notif(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setTechP1Notif(enabled)
            showToast("Peringatan prioritas P1 ${if (enabled) "diaktifkan" else "dinonaktifkan"}")
        }
    }

    fun submitPhoneReport(
        asset: MedicalAssetEntity,
        reporterRoom: String,
        complaint: String,
        backupStatus: String,
        photoUri: String?
    ) {
        viewModelScope.launch {
            repository.submitPhoneReport(
                asset = asset,
                reporterRoom = reporterRoom,
                complaint = complaint,
                backupStatus = backupStatus,
                technicianName = preferences.value.techName,
                photoUri = photoUri
            )
            showToast("Laporan ${asset.code} disimpan ke antrean SPK")
        }
    }

    fun recordMaintenance(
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
        viewModelScope.launch {
            repository.recordMaintenance(
                asset = asset,
                type = type,
                technicianName = technicianName,
                dateLabel = dateLabel,
                description = description,
                partsReplaced = partsReplaced,
                newStatus = newStatus,
                nextDate = nextDate,
                frequencyMonths = frequencyMonths,
                reminderEnabled = reminderEnabled,
                photoBeforeUri = photoBeforeUri,
                photoAfterUri = photoAfterUri
            )
            showToast("Pemeliharaan $type ${asset.code} disimpan")
        }
    }

    fun submitBorrowRequest(
        asset: MedicalAssetEntity,
        borrowerName: String,
        destinationRoom: String,
        duration: String,
        reason: String
    ) {
        viewModelScope.launch {
            repository.borrowAssetUnit(
                assetCode = asset.code,
                borrower = borrowerName,
                destination = destinationRoom,
                duration = duration,
                reason = reason
            )
            showToast("Peminjaman ${asset.name} untuk $destinationRoom berhasil! Stok diperbarui.")
        }
    }

    fun returnBorrowedAsset(assetCode: String) {
        viewModelScope.launch {
            repository.returnAssetUnit(assetCode)
            showToast("Unit alat telah dikembalikan. Stok kembali Siap Pakai.")
        }
    }

    fun sendChatMessage(
        technicianId: String,
        text: String,
        photoUri: String? = null,
        assetTag: String? = null
    ) {
        if (text.isBlank() && photoUri == null) return
        val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val isFromNurse = preferences.value.role != UserRole.TEKNISI_ATEM
        val sender = if (isFromNurse) preferences.value.nurseName else preferences.value.techName
        val resolvedTag = assetTag
            ?: assets.value.activeRepairQueue().firstOrNull()?.code
            ?: assets.value.firstOrNull()?.code
            ?: "AST-001"
        viewModelScope.launch {
            repository.sendMessage(
                ChatMessageEntity(
                    technicianId = technicianId,
                    senderName = sender,
                    isFromNurse = isFromNurse,
                    text = text.ifBlank { "Foto kondisi alat terlampir" },
                    timeLabel = now,
                    photoUri = photoUri,
                    isRead = true,
                    assetTag = resolvedTag
                )
            )
            showToast("Pesan terkirim")
        }
    }

    fun markThreadRead(technicianId: String) {
        viewModelScope.launch {
            repository.markTechnicianMessagesRead(technicianId)
        }
    }

    fun deleteMessage(messageId: Int) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
            showToast("Pesan dihapus")
        }
    }

    fun editMessage(messageId: Int, newText: String) {
        viewModelScope.launch {
            repository.editMessage(messageId, newText)
            showToast("Pesan diperbarui")
        }
    }

    fun clearChatHistory(technicianId: String) {
        viewModelScope.launch {
            repository.deleteMessagesForTechnician(technicianId)
            showToast("Riwayat chat berhasil dihapus")
        }
    }

    fun deleteCallLog(callLogId: Int) {
        viewModelScope.launch {
            repository.deleteCallLog(callLogId)
            showToast("Riwayat telepon berhasil dihapus")
        }
    }

    fun addTechnicianContact(
        name: String,
        roleLabel: String,
        extension: String,
        phone: String,
        shift: String,
        isOnline: Boolean
    ): HospitalTechnician {
        val cleanName = name.trim()
        val cleanRole = roleLabel.trim().ifBlank { "Teknisi ATEM" }
        val cleanExt = formatExtension(extension)
        val cleanPhone = phone.trim()
        val cleanShift = shift.trim().ifBlank { "Shift Pagi" }
        val id = "tech_custom_${System.currentTimeMillis()}"
        val entity = ContactEntity(
            id = id,
            contactType = "TECHNICIAN",
            name = cleanName,
            initials = generateContactInitials(cleanName),
            roleOrUnit = cleanRole,
            extension = cleanExt,
            phone = cleanPhone,
            shift = cleanShift,
            threadKey = id,
            isOnline = isOnline
        )
        viewModelScope.launch {
            repository.addContact(entity)
            showToast("Kontak $cleanName berhasil ditambahkan")
        }
        return entity.toHospitalTechnician()
    }

    fun addNurseContact(
        name: String,
        unit: String,
        extension: String,
        phone: String,
        shift: String,
        isOnline: Boolean
    ): HospitalNurseContact {
        val cleanName = name.trim()
        val cleanUnit = unit.trim().ifBlank { "Unit ICU" }
        val cleanExt = formatExtension(extension)
        val cleanPhone = phone.trim()
        val cleanShift = shift.trim().ifBlank { "Shift Pagi" }
        val id = "nurse_custom_${System.currentTimeMillis()}"
        val entity = ContactEntity(
            id = id,
            contactType = "NURSE",
            name = cleanName,
            initials = generateContactInitials(cleanName),
            roleOrUnit = cleanUnit,
            extension = cleanExt,
            phone = cleanPhone,
            shift = cleanShift,
            threadKey = id,
            isOnline = isOnline
        )
        viewModelScope.launch {
            repository.addContact(entity)
            showToast("Kontak $cleanName ($cleanUnit) berhasil ditambahkan")
        }
        return entity.toHospitalNurseContact()
    }

    private fun formatExtension(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return "Ext. -"
        return if (trimmed.startsWith("Ext", ignoreCase = true)) trimmed else "Ext. $trimmed"
    }

    fun startCall(
        technician: HospitalTechnician,
        assetLabel: String = "Ventilator • AST-001 (ICU)",
        callerNote: String = "Menghubungi untuk koordinasi alat medis"
    ) {
        callTimerJob?.cancel()
        _activeCall.value = ActiveCallState(
            technician = technician,
            assetLabel = assetLabel,
            callerNote = callerNote,
            direction = CallDirection.OUTGOING,
            phase = CallPhase.RINGING,
            durationSeconds = 0,
            isMuted = false,
            isSpeaker = false,
            isRingerMuted = false,
            isActive = true
        )
    }

    fun startRoomCall(roomName: String, phoneExt: String = "Ext. 208", assetLabel: String = "Stok Alat Cadangan") {
        val roomTech = HospitalTechnician(
            id = "room_${roomName.lowercase().replace(" ", "_")}",
            name = if (roomName.startsWith("Gudang") || roomName.startsWith("Poli") || roomName.startsWith("IGD") || roomName.startsWith("Rawat")) roomName else "Ruangan $roomName",
            initials = "RS",
            roleLabel = "Petugas $roomName",
            extension = phoneExt,
            phone = "0812-3456-7890",
            shift = "Piket Ruangan",
            isOnline = true
        )
        startCall(roomTech, assetLabel, callerNote = "Menghubungi petugas penyimpanan cadangan")
    }

    fun startNurseCall(
        nurse: HospitalNurseContact,
        assetLabel: String = "Koordinasi Alat Ruangan",
        callerNote: String = "Menghubungi ruangan ${nurse.unit}"
    ) {
        val nurseTarget = HospitalTechnician(
            id = nurse.threadKey,
            name = nurse.name,
            initials = nurse.initials,
            roleLabel = "Perawat ${nurse.unit}",
            extension = nurse.extension,
            phone = nurse.phone,
            shift = nurse.shift,
            isOnline = nurse.isOnline
        )
        startCall(nurseTarget, assetLabel, callerNote = callerNote)
    }

    fun startIncomingCallFromTechnician(
        technician: HospitalTechnician,
        assetLabel: String = "Ventilator • AST-001 (ICU)",
        callerNote: String = "Tindak lanjut SPK #2408 — konfirmasi kondisi alat"
    ) {
        callTimerJob?.cancel()
        _activeCall.value = ActiveCallState(
            technician = technician,
            assetLabel = assetLabel,
            callerNote = callerNote,
            direction = CallDirection.INCOMING,
            phase = CallPhase.RINGING,
            durationSeconds = 0,
            isMuted = false,
            isSpeaker = false,
            isRingerMuted = false,
            isActive = true
        )
    }

    fun startIncomingCallFromNurse(
        nurse: HospitalNurseContact,
        assetLabel: String = "Ventilator • AST-001 (ICU)",
        callerNote: String = "Laporan darurat dari ${nurse.unit} — butuh pengecekan segera"
    ) {
        callTimerJob?.cancel()
        val caller = HospitalTechnician(
            id = nurse.threadKey,
            name = nurse.name,
            initials = nurse.initials,
            roleLabel = "Perawat ${nurse.unit}",
            extension = nurse.extension,
            phone = nurse.phone,
            shift = nurse.shift,
            isOnline = nurse.isOnline
        )
        _activeCall.value = ActiveCallState(
            technician = caller,
            assetLabel = assetLabel,
            callerNote = callerNote,
            direction = CallDirection.INCOMING,
            phase = CallPhase.RINGING,
            durationSeconds = 0,
            isMuted = false,
            isSpeaker = false,
            isRingerMuted = false,
            isActive = true
        )
    }

    /** Memulai timer & memindahkan panggilan keluar/masuk ke status terhubung aktif. */
    fun connectActiveCall() {
        val current = _activeCall.value
        if (current.phase == CallPhase.CONNECTED && callTimerJob?.isActive == true) return
        callTimerJob?.cancel()
        _activeCall.value = current.copy(
            phase = CallPhase.CONNECTED,
            durationSeconds = 0,
            isActive = true
        )
        callTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _activeCall.value = _activeCall.value.copy(
                    durationSeconds = _activeCall.value.durationSeconds + 1
                )
            }
        }
    }

    fun cancelOutgoingCall() {
        val state = _activeCall.value
        callTimerJob?.cancel()
        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            repository.addCallLog(
                CallLogEntity(
                    technicianId = state.technician.id,
                    technicianName = state.technician.name,
                    technicianInitials = state.technician.initials,
                    roleLabel = state.technician.roleLabel,
                    isOutgoing = true,
                    timeLabel = "Hari ini, $nowTime",
                    durationLabel = "Dibatalkan",
                    assetTag = extractAssetTag(state.assetLabel)
                )
            )
            _activeCall.value = state.copy(phase = CallPhase.ENDED, isActive = false)
            showToast("Panggilan keluar dibatalkan")
        }
    }

    fun declineIncomingCall(quickReplyText: String? = null) {
        val state = _activeCall.value
        callTimerJob?.cancel()
        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            repository.addCallLog(
                CallLogEntity(
                    technicianId = state.technician.id,
                    technicianName = state.technician.name,
                    technicianInitials = state.technician.initials,
                    roleLabel = state.technician.roleLabel,
                    isOutgoing = false,
                    timeLabel = "Hari ini, $nowTime",
                    durationLabel = if (quickReplyText.isNullOrBlank()) "Ditolak" else "Dibalas Chat",
                    assetTag = extractAssetTag(state.assetLabel)
                )
            )
            if (!quickReplyText.isNullOrBlank()) {
                val isFromNurse = preferences.value.role != UserRole.TEKNISI_ATEM
                val sender = if (isFromNurse) preferences.value.nurseName else preferences.value.techName
                repository.sendMessage(
                    ChatMessageEntity(
                        technicianId = state.technician.id,
                        senderName = sender,
                        isFromNurse = isFromNurse,
                        text = quickReplyText,
                        timeLabel = nowTime,
                        isRead = true,
                        assetTag = extractAssetTag(state.assetLabel)
                    )
                )
                showToast("Panggilan ditolak & pesan cepat terkirim")
            } else {
                showToast("Panggilan masuk ditolak")
            }
            _activeCall.value = state.copy(phase = CallPhase.ENDED, isActive = false)
        }
    }

    fun toggleRingerMuted() {
        val next = !_activeCall.value.isRingerMuted
        _activeCall.value = _activeCall.value.copy(isRingerMuted = next)
        showToast(if (next) "Nada dering dibisukan" else "Nada dering aktif")
    }

    private fun extractAssetTag(assetLabel: String): String {
        val match = Regex("AST-\\d+").find(assetLabel)
        return match?.value ?: "AST-001"
    }

    fun toggleMute() {
        val next = !_activeCall.value.isMuted
        _activeCall.value = _activeCall.value.copy(isMuted = next)
        showToast(if (next) "Mikrofon dibisukan" else "Mikrofon aktif")
    }

    fun toggleSpeaker() {
        val next = !_activeCall.value.isSpeaker
        _activeCall.value = _activeCall.value.copy(isSpeaker = next)
        showToast(if (next) "Speaker aktif" else "Speaker dimatikan")
    }

    fun endCall() {
        val state = _activeCall.value
        callTimerJob?.cancel()
        val mins = state.durationSeconds / 60
        val secs = state.durationSeconds % 60
        val formattedDur = String.format(Locale.US, "%02d:%02d", mins, secs)
        val nowTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            repository.addCallLog(
                CallLogEntity(
                    technicianId = state.technician.id,
                    technicianName = state.technician.name,
                    technicianInitials = state.technician.initials,
                    roleLabel = state.technician.roleLabel,
                    isOutgoing = state.direction == CallDirection.OUTGOING,
                    timeLabel = "Hari ini, $nowTime",
                    durationLabel = formattedDur,
                    assetTag = extractAssetTag(state.assetLabel)
                )
            )
            _activeCall.value = state.copy(phase = CallPhase.ENDED, isActive = false)
            showToast("Panggilan diakhiri ($formattedDur)")
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            showToast("Semua notifikasi ditandai sudah dibaca")
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun exportReport(
        context: Context,
        period: String,
        format: String,
        scopes: Set<String> = setOf("kalibrasi", "spk"),
        singleAsset: MedicalAssetEntity? = null
    ) {
        viewModelScope.launch {
            try {
                val targetList = if (singleAsset != null) listOf(singleAsset) else assets.value
                val exporter: BaseReportExporter = AuditReportExporter.forFormat(format)
                val title = singleAsset?.let {
                    "Berkas Audit Aset ${it.code} — ${it.name}"
                } ?: "Laporan Audit Kepatuhan Kalibrasi KARS/JCI"
                val file = withContext(Dispatchers.IO) {
                    exporter.export(context, period, targetList, title, scopes)
                }
                showToast("Laporan $format ($period) siap dibagikan")
                exporter.share(context, file)
            } catch (e: Exception) {
                showToast("Gagal membuat laporan: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}")
            }
        }
    }

    fun dialPhoneNumber(context: Context, rawNumber: String) {
        val clean = rawNumber.filter { it.isDigit() || it == '+' }
        if (clean.isNotEmpty()) {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
            context.startActivity(intent)
        }
    }

    override fun onCleared() {
        callTimerJob?.cancel()
        super.onCleared()
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = MedAssetDatabase.getInstance(context)
                    val prefs = PreferencesRepository(context)
                    val repo: MedAssetRepository = LocalMedAssetRepository(db.medAssetDao())
                    return MedAssetViewModel(repo, prefs) as T
                }
            }
    }
}
