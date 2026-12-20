package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Engineering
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
import com.example.data.HospitalTechnician
import com.example.data.defaultTechnicians
import com.example.ui.components.ContextualTopBar
import com.example.ui.theme.MedAssetTheme

@Composable
fun DaftarChatTeleponScreen(
    messages: List<ChatMessageEntity>,
    callLogs: List<CallLogEntity>,
    unitSubtitle: String,
    technicians: List<HospitalTechnician> = defaultTechnicians,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onOpenThread: (HospitalTechnician) -> Unit,
    onStartCall: (HospitalTechnician) -> Unit,
    onSimulateIncomingCall: (HospitalTechnician) -> Unit = {},
    onAddContact: () -> Unit = {},
    onClearChat: (String) -> Unit = {},
    onDeleteCallLog: (Int) -> Unit = {}
) {
    val c = MedAssetTheme.colors
    var activeTab by rememberSaveable { mutableStateOf("chat") }
    var searchVisible by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var chatTechToDelete by remember { mutableStateOf<HospitalTechnician?>(null) }
    var callLogToDelete by remember { mutableStateOf<CallLogEntity?>(null) }

    val unreadChatCount = remember(messages, technicians) {
        technicians.count { tech ->
            messages.any { it.technicianId == tech.id && !it.isFromNurse && !it.isRead }
        }
    }

    val filteredTechnicians = remember(searchQuery, messages, technicians) {
        val q = searchQuery.trim().lowercase()
        technicians.filter { tech ->
            val lastMsg = messages.lastOrNull { it.technicianId == tech.id }?.text.orEmpty()
            q.isEmpty() ||
                tech.name.lowercase().contains(q) ||
                tech.roleLabel.lowercase().contains(q) ||
                tech.phone.lowercase().contains(q) ||
                tech.shift.lowercase().contains(q) ||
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
                modifier = Modifier.testTag("chat_fab")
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
                title = "Chat & Telepon",
                subtitle = "Perawat Ruang ${unitSubtitle.removePrefix("Unit ")}",
                showBack = showBackButton,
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
                                contentDescription = "Cari riwayat",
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
                    placeholder = {
                        Text(
                            if (activeTab == "chat") "Cari nama teknisi atau alat..." else "Cari teknisi atau shift...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            // Segmented Tabs
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf(
                    Triple("chat", "Chat", unreadChatCount.coerceAtLeast(1)),
                    Triple("telepon", "Telepon", callLogs.size.coerceAtLeast(1))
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
                    items(filteredTechnicians, key = { it.id }) { tech ->
                        val threadMessages = messages.filter { it.technicianId == tech.id }
                        val latest = threadMessages.lastOrNull()
                        val hasUnread = threadMessages.any { !it.isFromNurse && !it.isRead }
                        SwipeableActionRow(
                            onDelete = { chatTechToDelete = tech }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenThread(tech) }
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
                                            imageVector = Icons.Filled.Engineering,
                                            contentDescription = null,
                                            tint = if (hasUnread) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${tech.name} (${tech.roleLabel})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = latest?.text ?: "Mulai percakapan dengan teknisi...",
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
                    item(key = "banner_simulasi_masuk_perawat") {
                        val sampleCaller = technicians.firstOrNull() ?: defaultTechnicians.first()
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = c.greenContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, c.greenSolid.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("btn_simulasi_panggilan_masuk")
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
                                        text = "Uji layar telepon masuk dari ${sampleCaller.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.onGreenContainer.copy(alpha = 0.8f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    item(key = "header_kontak_cepat") {
                        Text(
                            text = "KONTAK TEKNISI (${filteredTechnicians.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(filteredTechnicians, key = { "contact_${it.id}" }) { tech ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStartCall(tech) }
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
                                        text = tech.initials,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${tech.name} (${tech.roleLabel})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${tech.extension} • ${tech.phone} • ${tech.shift}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IconButton(onClick = { onStartCall(tech) }) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = "Telepon ${tech.name}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    if (filteredCalls.isNotEmpty()) {
                        item(key = "header_riwayat_telepon") {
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
                        val tech = technicians.firstOrNull { it.id == log.technicianId }
                            ?: technicians.firstOrNull()
                            ?: defaultTechnicians.first()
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
                                            text = log.technicianInitials,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "${log.technicianName} (${log.roleLabel})",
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
                                                imageVector = if (log.isOutgoing) Icons.AutoMirrored.Filled.CallMade else Icons.AutoMirrored.Filled.CallReceived,
                                                contentDescription = null,
                                                tint = if (log.isOutgoing) MaterialTheme.colorScheme.primary else c.greenSolid,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "${log.timeLabel} • ${log.durationLabel}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { onStartCall(tech) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Telepon ulang ${log.technicianName}",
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

    if (chatTechToDelete != null) {
        AlertDialog(
            onDismissRequest = { chatTechToDelete = null },
            title = { Text("Hapus Pesan") },
            text = {
                Text("Hapus pesan dengan ${chatTechToDelete?.name}? Jika dihapus, pesan sebelumnya tidak dapat dipulihkan.")
            },
            confirmButton = {
                TextButton(onClick = {
                    val tech = chatTechToDelete
                    chatTechToDelete = null
                    if (tech != null) onClearChat(tech.id)
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { chatTechToDelete = null }) {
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
                Text("Hapus panggilan dengan ${callLogToDelete?.technicianName}? Jika dihapus, panggilan sebelumnya tidak dapat dipulihkan.")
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
