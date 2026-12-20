package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ChatMessageEntity
import com.example.data.MedicalAssetEntity
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.OutlinedDropdownField
import com.example.ui.components.RiskEmBadge
import com.example.ui.components.SectionCard
import com.example.ui.components.rememberPhotoAttachmentController
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun CatatLaporanTeleponScreen(
    assets: List<MedicalAssetEntity>,
    messages: List<ChatMessageEntity> = emptyList(),
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onSubmit: (
        asset: MedicalAssetEntity,
        reporterRoom: String,
        complaint: String,
        backupStatus: String,
        photoUri: String?
    ) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    val c = MedAssetTheme.colors
    val defaultAsset = remember(assets) {
        assets.firstOrNull { it.code == "AST-001" } ?: assets.firstOrNull()
    }
    var selectedAssetCode by rememberSaveable(defaultAsset?.code) { mutableStateOf(defaultAsset?.code ?: "") }
    val selectedAsset = remember(assets, selectedAssetCode) {
        assets.firstOrNull { it.code == selectedAssetCode } ?: defaultAsset
    }

    var selectedRoom by rememberSaveable { mutableStateOf("ICU") }
    var selectedComplaint by rememberSaveable { mutableStateOf("Selang / Bocor") }
    var extraNote by rememberSaveable { mutableStateOf("") }
    var selectedBackup by rememberSaveable { mutableStateOf("Sudah pakai cadangan") }
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }

    val photoController = rememberPhotoAttachmentController(
        sheetTitle = "Foto Bukti Laporan",
        onPhotoSelected = { uri -> photoUri = uri },
        onPermissionDenied = onShowMessage
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Catat Laporan Telepon",
            showBack = showBackButton,
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = c.greenContainer,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "< 10 dtk",
                        style = MonoSmallStyle,
                        color = c.onGreenContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Pull from Nurse Chat Banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Chat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = "Ada pesan di Chat Perawat?",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "Isi otomatis ruangan, alat & keluhan",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = {
                            val latestNurseMsg = messages.lastOrNull { it.isFromNurse }
                            if (latestNurseMsg != null) {
                                val matchedAsset = assets.firstOrNull { it.code == latestNurseMsg.assetTag }
                                    ?: assets.firstOrNull { it.code == "AST-001" }
                                if (matchedAsset != null) {
                                    selectedAssetCode = matchedAsset.code
                                    selectedRoom = when {
                                        matchedAsset.room.contains("ICU", true) -> "ICU"
                                        matchedAsset.room.contains("IGD", true) -> "IGD"
                                        matchedAsset.room.contains("Rawat", true) -> "R. Inap"
                                        matchedAsset.room.contains("Poli", true) -> "Poli"
                                        else -> selectedRoom
                                    }
                                }
                                val lower = latestNurseMsg.text.lowercase()
                                selectedComplaint = when {
                                    lower.contains("mati") -> "Mati Total"
                                    lower.contains("sensor") || lower.contains("kalib") -> "Sensor Error"
                                    lower.contains("alarm") || lower.contains("layar") -> "Alarm / Layar"
                                    else -> "Selang / Bocor"
                                }
                                extraNote = latestNurseMsg.text.take(120)
                                latestNurseMsg.photoUri?.takeIf { !it.startsWith("drawable://") }?.let { photoUri = it }
                                onShowMessage("Form diisi dari chat terakhir ${latestNurseMsg.senderName}")
                            } else {
                                onShowMessage("Belum ada pesan baru dari perawat")
                            }
                        },
                        modifier = Modifier.testTag("phone_report_autofill_chat")
                    ) {
                        Text(
                            text = "Ambil Chat",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Selected Asset Card
            if (selectedAsset != null) {
                SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedAsset.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedAsset.code} • ${selectedAsset.room}",
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            RiskEmBadge(
                                riskLevel = selectedAsset.riskLevel,
                                emScore = selectedAsset.emScore
                            )
                        }
                        OutlinedDropdownField(
                            label = "Pilih Alat Medis",
                            selectedText = "${selectedAsset.code} — ${selectedAsset.name} (${selectedAsset.room})",
                            options = assets.map { "${it.code} — ${it.name} (${it.room})" },
                            onSelect = { label ->
                                val code = label.substringBefore(" —").trim()
                                selectedAssetCode = code
                            }
                        )
                    }
                }
            }

            // Fast Entry Card
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Catat Cepat Teknisi",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                            Text(
                                text = "Via Telepon",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // 1. Ruangan Pelapor
                    Text("1. Ruangan Pelapor", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("ICU", "IGD", "R. Inap", "Poli").forEach { room ->
                            ChoiceChipTile(
                                label = room,
                                selected = selectedRoom == room,
                                onClick = { selectedRoom = room },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // 2. Keluhan Utama
                    Text("2. Keluhan Utama", style = MaterialTheme.typography.labelMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Mati Total", "Sensor Error").forEach { item ->
                                ChoiceChipTile(
                                    label = item,
                                    selected = selectedComplaint == item,
                                    onClick = { selectedComplaint = item },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Selang / Bocor", "Alarm / Layar").forEach { item ->
                                ChoiceChipTile(
                                    label = item,
                                    selected = selectedComplaint == item,
                                    onClick = { selectedComplaint = item },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        OutlinedTextField(
                            value = extraNote,
                            onValueChange = { extraNote = it },
                            placeholder = { Text("Catatan tambahan singkat (opsional)...", style = MaterialTheme.typography.bodySmall) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_report_extra_note")
                        )
                    }

                    // 3. Status Alat Cadangan di Ruangan
                    Text("3. Status Alat Cadangan di Ruangan", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Sudah pakai cadangan", "Tidak ada cadangan").forEach { status ->
                            ChoiceChipTile(
                                label = status,
                                selected = selectedBackup == status,
                                onClick = { selectedBackup = status },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Optional Evidence Photo
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (photoUri != null) 140.dp else 56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                photoController.openChooser()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoUri != null) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Foto bukti laporan",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.AddAPhoto,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "+ Tambah Foto Bukti (Opsional)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Auto Queue Preview
            if (selectedAsset != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = c.redContainer,
                    border = BorderStroke(1.dp, c.redSolid.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Antrean Otomatis SPK",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onRedContainer
                            )
                            Text(
                                text = "${selectedAsset.riskLevel.priorityCode} (EM ${selectedAsset.emScore})",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onRedContainer
                            )
                        }
                        Surface(shape = CircleShape, color = c.greenContainer) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.OfflinePin,
                                    contentDescription = null,
                                    tint = c.onGreenContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Offline Ready",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onGreenContainer
                                )
                            }
                        }
                    }
                }
            }

            // Actions
            Button(
                onClick = {
                    if (selectedAsset != null) {
                        val finalComplaint = if (extraNote.isNotBlank()) {
                            "$selectedComplaint — ${extraNote.trim()}"
                        } else {
                            selectedComplaint
                        }
                        onSubmit(selectedAsset, selectedRoom, finalComplaint, selectedBackup, photoUri)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("phone_report_save_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Simpan ke Antrean (< 10 dtk)", style = MaterialTheme.typography.labelLarge)
            }

            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Batal", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ChoiceChipTile(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
