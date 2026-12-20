package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AssetStatus
import com.example.data.MaintenanceLogEntity
import com.example.data.MedicalAssetEntity
import com.example.ui.components.AppModalSheet
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.RiskEmBadge
import com.example.ui.components.SectionCard
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle

@Composable
fun DetailAsetScreen(
    asset: MedicalAssetEntity?,
    maintenanceLogs: List<MaintenanceLogEntity>,
    onBack: () -> Unit,
    onUpdateAsset: (
        asset: MedicalAssetEntity,
        name: String,
        roomDetail: String,
        certificateNumber: String,
        nextCalibration: String
    ) -> Unit,
    onSendReminder: (MedicalAssetEntity) -> Unit,
    onExportAssetPdf: (MedicalAssetEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    val c = MedAssetTheme.colors
    var showEditModal by remember { mutableStateOf(false) }
    var showHistoryModal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Detail Aset (Admin)",
            onBack = onBack,
            trailing = {
                if (asset != null) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        onClick = { showEditModal = true },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("detail_edit_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Edit Data",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        )

        if (asset == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Data aset tidak ditemukan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Card 1: Identity
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AssetThumbnail(
                            categoryKey = asset.categoryKey,
                            contentDescription = asset.name,
                            photoUri = asset.photoUri,
                            size = 64.dp,
                            cornerRadius = 12.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = asset.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                AssetStatusPill(status = asset.statusEnum, solidStyle = true)
                            }
                            Text(
                                text = "${asset.code} • ${asset.serialNumber}",
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = asset.roomDetail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetaMiniBox(label = "Merek", value = asset.brand, modifier = Modifier.weight(1f))
                        MetaMiniBox(label = "Pengadaan", value = asset.procurementYear, modifier = Modifier.weight(1f))
                        MetaMiniBox(label = "Nilai Aset", value = asset.assetValue, modifier = Modifier.weight(1f))
                    }
                }
            }

            // Card 2: Skor EM & Prioritas SPK
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Skor EM & Prioritas SPK",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        RiskEmBadge(
                            riskLevel = asset.riskLevel,
                            emScore = asset.emScore,
                            textOverride = "EM ${asset.emScore} • ${asset.riskLevel.priorityCode}"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EmComponentCard(code = "F", label = "Fungsi", score = asset.fScore, max = 10, modifier = Modifier.weight(1f))
                        EmComponentCard(code = "R", label = "Risiko", score = asset.rScore, max = 5, modifier = Modifier.weight(1f))
                        EmComponentCard(code = "M", label = "Pemeliharaan", score = asset.mScore, max = 5, modifier = Modifier.weight(1f))
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Berdasarkan standar KARS/JCI, alat dengan skor EM ${asset.emScore} masuk kategori ${asset.riskLevel.label} dengan jadwal pemeliharaan preventif (PM) setiap ${asset.pmFrequencyMonths} bulan sekali.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Card 3: Status Eskalasi & Penanganan
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                imageVector = if (asset.escalationTitle.isNotBlank() || asset.statusEnum == AssetStatus.RUSAK || asset.statusEnum == AssetStatus.PERBAIKAN) Icons.Filled.Warning else Icons.Filled.Verified,
                                contentDescription = null,
                                tint = if (asset.escalationTitle.isNotBlank() || asset.statusEnum == AssetStatus.RUSAK || asset.statusEnum == AssetStatus.PERBAIKAN) c.onRedContainer else c.onGreenContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Status Eskalasi & Penanganan",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (asset.escalationTitle.isNotBlank() || asset.statusEnum == AssetStatus.RUSAK || asset.statusEnum == AssetStatus.PERBAIKAN) c.redContainer else c.greenContainer
                        ) {
                            Text(
                                text = if (asset.escalationTitle.isNotBlank() || asset.statusEnum == AssetStatus.RUSAK || asset.statusEnum == AssetStatus.PERBAIKAN) asset.escalationTicket.ifBlank { "SPK Aktif" } else "Normal",
                                style = MonoSmallStyle,
                                color = if (asset.escalationTitle.isNotBlank() || asset.statusEnum == AssetStatus.RUSAK || asset.statusEnum == AssetStatus.PERBAIKAN) c.onRedContainer else c.onGreenContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (asset.escalationTitle.isNotBlank() || asset.statusEnum == AssetStatus.RUSAK || asset.statusEnum == AssetStatus.PERBAIKAN) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = c.redContainer,
                            border = BorderStroke(1.dp, c.redSolid.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = c.onRedContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = asset.escalationTitle.ifBlank { "Alat dalam penanganan teknisi" },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = c.onRedContainer
                                    )
                                }
                                Text(
                                    text = "Pelapor: ${asset.escalationReporter.ifBlank { "Ns. Rina Kartika" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onRedContainer
                                )
                                Text(
                                    text = "Teknisi: ${asset.escalationTechnician.ifBlank { "Budi Santoso, S.T." }} • ${asset.escalationTimeLabel.ifBlank { "Hari ini" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.onRedContainer
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { onSendReminder(asset) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, c.redSolid),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.onRedContainer),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("detail_send_reminder_button")
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Kirim Pengingat ke Teknisi ATEM", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Tidak ada eskalasi atau gangguan aktif",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Aset berfungsi normal, siap digunakan, dan terpantau dalam sistem kalibrasi berkala KARS/JCI.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Card 4: Kepatuhan Kalibrasi
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kepatuhan Kalibrasi (KARS/JCI)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(shape = CircleShape, color = c.greenContainer) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = null,
                                    tint = c.onGreenContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Tersertifikasi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onGreenContainer
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetaMiniBox(label = "Kalibrasi Terakhir", value = asset.lastCalibration, modifier = Modifier.weight(1f))
                        MetaMiniBox(label = "Kalibrasi Berikutnya", value = asset.nextCalibration, modifier = Modifier.weight(1f))
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Nomor Sertifikat BPFK",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = asset.certificateNumber,
                                    style = MonoTitleStyle,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.Build,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Card 5: Riwayat Pemeliharaan Preview
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Riwayat Pemeliharaan",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(onClick = { showHistoryModal = true }) {
                            Text("Lihat Semua", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    val preview = maintenanceLogs.take(3)
                    if (preview.isEmpty()) {
                        Text(
                            text = "Belum ada catatan pemeliharaan untuk aset ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        preview.forEachIndexed { idx, log ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = log.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = log.dateLabel,
                                        style = MonoSmallStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = log.description.ifBlank { log.outcome },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                            if (idx < preview.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            // Bottom Actions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onExportAssetPdf(asset) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("detail_export_pdf_button")
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Ekspor Berkas Audit Aset (PDF)", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = { showHistoryModal = true },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = c.surfaceCard,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("detail_history_button")
                ) {
                    Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Lihat Riwayat Pemeliharaan", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showEditModal && asset != null) {
        var nameInput by remember(asset.code) { mutableStateOf(asset.name) }
        var roomInput by remember(asset.code) { mutableStateOf(asset.roomDetail) }
        var certInput by remember(asset.code) { mutableStateOf(asset.certificateNumber) }
        var nextCalInput by remember(asset.code) { mutableStateOf(asset.nextCalibration) }
        AppModalSheet(
            title = "Edit Data Aset • ${asset.code}",
            onDismiss = { showEditModal = false }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Nama Alat Medis") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roomInput,
                    onValueChange = { roomInput = it },
                    label = { Text("Lokasi & Detail Ruangan") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = certInput,
                    onValueChange = { certInput = it },
                    label = { Text("Nomor Sertifikat BPFK") },
                    textStyle = MonoSmallStyle,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nextCalInput,
                    onValueChange = { nextCalInput = it },
                    label = { Text("Kalibrasi Berikutnya") },
                    textStyle = MonoSmallStyle,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditModal = false },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) { Text("Batal") }
                    Button(
                        onClick = {
                            if (roomInput.isNotBlank() && nameInput.isNotBlank()) {
                                onUpdateAsset(
                                    asset,
                                    nameInput.trim(),
                                    roomInput.trim(),
                                    certInput.trim(),
                                    nextCalInput.trim()
                                )
                                showEditModal = false
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) { Text("Simpan") }
                }
            }
        }
    }

    if (showHistoryModal && asset != null) {
        AppModalSheet(
            title = "Riwayat Pemeliharaan • ${asset.code}",
            onDismiss = { showHistoryModal = false }
        ) {
            if (maintenanceLogs.isEmpty()) {
                Text(
                    text = "Belum ada catatan pemeliharaan untuk aset ini.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    maintenanceLogs.forEach { log ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = log.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = log.dateLabel,
                                        style = MonoSmallStyle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = c.surfaceCard,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (log.description.isNotBlank()) {
                                            Text(
                                                text = log.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (log.partsReplaced.isNotBlank()) {
                                            Text(
                                                text = "Komponen Diganti: ${log.partsReplaced}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "Teknisi: ${log.technician}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = log.outcome,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = c.onGreenContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaMiniBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun EmComponentCard(
    code: String,
    label: String,
    score: Int,
    max: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "$score / $max",
                style = MonoTitleStyle,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
