package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.RingVolume
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.CallLogEntity
import com.example.data.ChatMessageEntity
import com.example.data.HospitalNurseContact
import com.example.data.defaultNurseContacts
import com.example.ui.components.ContextualTopBar
import com.example.ui.theme.MedAssetTheme

/**
 * Layar Daftar Chat & Telepon khusus aktor **Teknisi ATEM**.
 * Menampilkan daftar Perawat / Ruangan rumah sakit (terpisah penuh dari layar Perawat)
 * namun terhubung ke thread Room yang sama untuk koordinasi 2 arah.
 */
@Composable
fun DaftarChatPerawatTeknisiScreen(
    messages: List<ChatMessageEntity>,
    callLogs: List<CallLogEntity>,
    technicianName: String,
    nurseContacts: List<HospitalNurseContact> = defaultNurseContacts,
    onBack: () -> Unit,
    onOpenNurseThread: (HospitalNurseContact) -> Unit,
    onCallNurse: (HospitalNurseContact) -> Unit,
    onSimulateIncomingCall: (HospitalNurseContact) -> Unit = {},
    onAddContact: () -> Unit = {},
    onClearChat: (String) -> Unit = {},
    onDeleteCallLog: (Int) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val c = MedAssetTheme.colors
    var activeTab by rememberSaveable { mutableStateOf("chat") }
    var searchVisible by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var nurseChatToDelete by remember { mutableStateOf<HospitalNurseContact?>(null) }
    var callLogToDelete by remember { mutableStateOf<CallLogEntity?>(null) }

    val unreadNurseChatCount = remember(messages, nurseContacts) {
        nurseContacts.count { nurse ->
            messages.any { it.technicianId == nurse.threadKey && it.isFromNurse && !it.isRead }
        }
    }

    val filteredNurses = remember(searchQuery, messages, nurseContacts) {
        val q = searchQuery.trim().lowercase()
        nurseContacts.filter { nurse ->
            val lastMsg = messages.lastOrNull { it.technicianId == nurse.threadKey }?.text.orEmpty()
            q.isEmpty() ||
                nurse.name.lowercase().contains(q) ||
                nurse.unit.lowercase().contains(q) ||
                nurse.phone.lowercase().contains(q) ||
                nurse.shift.lowercase().contains(q) ||
                lastMsg.lowercase().contains(q)
        }
    }

    val filteredCalls = remember(searchQuery, callLogs) {
        val q = searchQuery.trim().lowercase()
        callLogs.filter { log ->
            q.isEmpty() || log.technicianName.lowercase().contains(q) || log.assetTag.lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = c.surfaceCard,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddContact,
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("tech_chat_fab")
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Tambah kontak"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(c.surfaceCard)
        ) {
            ContextualTopBar(
                title = "Chat Perawat & Ruangan",
                subtitle = "Teknisi ATEM • $technicianName",
                onBack = onBack,
                trailing = {
                    IconButton(onClick = {
                        searchVisible = !searchVisible
                        if (!searchVisible) searchQuery = ""
                    }) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (searchVisible) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (searchVisible) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = "Cari ruangan atau perawat",
                                tint = if (searchVisible) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            )

            if (searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari nama perawat, ruangan, atau pesan...", style = MaterialTheme.typography.bodySmall) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // Tabs
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf(
                    Triple("chat", "Chat Perawat", unreadNurseChatCount),
                    Triple("call", "Riwayat Telepon", callLogs.size)
                ).forEach { (key, label, badge) ->
                    val selected = activeTab == key
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeTab = key },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = badge.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (activeTab == "chat") {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(filteredNurses, key = { it.id }) { nurse ->
                        val threadMessages = messages.filter { it.technicianId == nurse.threadKey }
                        val latest = threadMessages.lastOrNull()
                        val hasUnread = threadMessages.any { it.isFromNurse && !it.isRead }
                        SwipeableActionRow(
                            onDelete = { nurseChatToDelete = nurse }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenNurseThread(nurse) }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (hasUnread) MaterialTheme.colorScheme.secondaryContainer
                                                else MaterialTheme.colorScheme.surfaceContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocalHospital,
                                            contentDescription = null,
                                            tint = if (hasUnread) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${nurse.name} (${nurse.unit})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = latest?.text ?: "Belum ada laporan masuk dari ${nurse.unit}...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = latest?.timeLabel ?: "-",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (hasUnread) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(c.greenSolid)
                                        )
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    item(key = "banner_simulasi_masuk_teknisi") {
                        val sampleCaller = nurseContacts.firstOrNull() ?: defaultNurseContacts.first()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = c.greenContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, c.greenSolid.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("btn_simulasi_panggilan_masuk_tech")
                                .clickable { onSimulateIncomingCall(sampleCaller) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(c.greenSolid),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.RingVolume,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Simulasikan Panggilan Masuk",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.onGreenContainer
                                    )
                                    Text(
                                        text = "Uji layar telepon masuk dari ${sampleCaller.name} (${sampleCaller.unit})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onGreenContainer.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    item(key = "header_kontak_ruangan") {
                        Text(
                            text = "KONTAK PERAWAT & RUANGAN (${filteredNurses.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(filteredNurses, key = { "contact_${it.id}" }) { nurse ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCallNurse(nurse) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = nurse.initials,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${nurse.name} (${nurse.unit})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${nurse.extension} • ${nurse.phone} • ${nurse.shift}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = { onCallNurse(nurse) }) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Hubungi ${nurse.name}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    if (filteredCalls.isNotEmpty()) {
                        item(key = "header_riwayat_telepon_tech") {
                            Text(
                                text = "RIWAYAT PANGGILAN (${filteredCalls.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                    items(filteredCalls, key = { it.id }) { log ->
                        val matchedNurse = nurseContacts.firstOrNull { it.threadKey == log.technicianId }
                            ?: nurseContacts.firstOrNull()
                            ?: defaultNurseContacts.first()
                        SwipeableActionRow(
                            onDelete = { callLogToDelete = log }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surfaceContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = matchedNurse.initials,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${matchedNurse.name} (${matchedNurse.unit})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (log.isOutgoing) c.greenSolid.let { Icons.AutoMirrored.Filled.CallReceived } else Icons.AutoMirrored.Filled.CallMade,
                                                contentDescription = null,
                                                tint = if (log.isOutgoing) c.greenSolid else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "${log.timeLabel} • ${log.durationLabel} • ${log.assetTag}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { onCallNurse(matchedNurse) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Hubungi ${matchedNurse.name}",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
    }

    if (nurseChatToDelete != null) {
        AlertDialog(
            onDismissRequest = { nurseChatToDelete = null },
            title = { Text("Hapus Pesan") },
            text = {
                Text("Hapus pesan dengan ${nurseChatToDelete?.name}? Jika dihapus, pesan sebelumnya tidak dapat dipulihkan.")
            },
            confirmButton = {
                TextButton(onClick = {
                    val nurse = nurseChatToDelete
                    nurseChatToDelete = null
                    if (nurse != null) onClearChat(nurse.threadKey)
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { nurseChatToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }

    if (callLogToDelete != null) {
        AlertDialog(
            onDismissRequest = { callLogToDelete = null },
            title = { Text("Hapus Panggilan") },
            text = {
                val matchedNurse = nurseContacts.firstOrNull { it.threadKey == callLogToDelete?.technicianId }
                Text("Hapus panggilan dengan ${matchedNurse?.name ?: callLogToDelete?.technicianName}? Jika dihapus, panggilan sebelumnya tidak dapat dipulihkan.")
            },
            confirmButton = {
                TextButton(onClick = {
                    val log = callLogToDelete
                    callLogToDelete = null
                    if (log != null) onDeleteCallLog(log.id)
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { callLogToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun SwipeableActionRow(
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableStateOf(0f) }
    val density = LocalDensity.current
    val revealWidth = with(density) { 88.dp.toPx() }
    val c = MedAssetTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.redContainer)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(end = 20.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            IconButton(
                onClick = {
                    offsetX = 0f
                    onDelete()
                },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error)
            ) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Hapus",
                    tint = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.toInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            offsetX = (offsetX + dragAmount).coerceIn(-revealWidth, 0f)
                        },
                        onDragEnd = {
                            if (offsetX < -revealWidth / 2f) {
                                offsetX = -revealWidth
                            } else {
                                offsetX = 0f
                            }
                        }
                    )
                },
            color = c.surfaceCard
        ) {
            content()
        }
    }
}
