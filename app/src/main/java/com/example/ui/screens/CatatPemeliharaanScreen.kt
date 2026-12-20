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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppPreferences
import com.example.data.AssetStatus
import com.example.data.MedicalAssetEntity
import com.example.data.plusMonths
import com.example.data.toIndoDateLabel
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.RiskEmBadge
import com.example.ui.components.SectionCard
import com.example.ui.components.rememberPhotoAttachmentController
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun CatatPemeliharaanScreen(
    asset: MedicalAssetEntity?,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onSave: (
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
    ) -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val c = MedAssetTheme.colors

    val todayMillis = remember { System.currentTimeMillis() }
    val initialFreq = asset?.pmFrequencyMonths ?: 3
    var type by rememberSaveable { mutableStateOf("Korektif") }
    var dateLabel by rememberSaveable { mutableStateOf(todayMillis.toIndoDateLabel()) }
    var techName by rememberSaveable { mutableStateOf(prefs.techName) }
    var description by rememberSaveable { mutableStateOf("") }
    var actionTaken by rememberSaveable { mutableStateOf("") }
    var partsReplaced by rememberSaveable { mutableStateOf("") }
    var finalStatus by rememberSaveable { mutableStateOf(AssetStatus.LAYAK) }
    var frequencyMonths by rememberSaveable { mutableIntStateOf(initialFreq) }
    var nextDate by rememberSaveable { mutableStateOf(todayMillis.plusMonths(initialFreq).toIndoDateLabel()) }
    var reminderEnabled by rememberSaveable { mutableStateOf(true) }

    var beforePhotoUri by rememberSaveable { mutableStateOf<String?>(null) }
    var afterPhotoUri by rememberSaveable { mutableStateOf<String?>(null) }

    val beforePhotoController = rememberPhotoAttachmentController(
        sheetTitle = "Foto Kondisi Sebelum",
        onPhotoSelected = { uri -> beforePhotoUri = uri },
        onPermissionDenied = onShowMessage
    )

    val afterPhotoController = rememberPhotoAttachmentController(
        sheetTitle = "Foto Kondisi Sesudah",
        onPhotoSelected = { uri -> afterPhotoUri = uri },
        onPermissionDenied = onShowMessage
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(title = "Catat Pemeliharaan", onBack = onBack)

        if (asset == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aset tidak ditemukan.")
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Managed Asset
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Aset yang Dikelola",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AssetThumbnail(
                            categoryKey = asset.categoryKey,
                            contentDescription = asset.name,
                            photoUri = asset.photoUri,
                            size = 56.dp,
                            cornerRadius = 10.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(asset.name, style = MaterialTheme.typography.titleMedium)
                            Text("${asset.code} • ${asset.room}", style = MonoSmallStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AssetStatusPill(status = asset.statusEnum, solidStyle = false)
                    }
                    RiskEmBadge(riskLevel = asset.riskLevel, emScore = asset.emScore)
                }
            }

            // Jenis Pemeliharaan
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Jenis Pemeliharaan", style = MaterialTheme.typography.titleMedium)
                    MaintTypeCard(
                        title = "Preventif",
                        subtitle = "Pemeliharaan rutin untuk mencegah kerusakan alat.",
                        icon = Icons.Filled.VerifiedUser,
                        selected = type == "Preventif",
                        onClick = { type = "Preventif" }
                    )
                    MaintTypeCard(
                        title = "Korektif",
                        subtitle = "Tindakan perbaikan untuk mengatasi kerusakan alat.",
                        icon = Icons.Filled.Build,
                        selected = type == "Korektif",
                        onClick = { type = "Korektif" }
                    )
                    MaintTypeCard(
                        title = "Kalibrasi",
                        subtitle = "Pemeriksaan dan penyesuaian ketepatan pengukuran alat.",
                        icon = Icons.Filled.Straighten,
                        selected = type == "Kalibrasi",
                        onClick = { type = "Kalibrasi" }
                    )
                }
            }

            // Informasi Pemeliharaan
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Informasi Pemeliharaan", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = dateLabel,
                        onValueChange = { dateLabel = it },
                        label = { Text("Tanggal Pemeliharaan") },
                        textStyle = MonoSmallStyle,
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = techName,
                        onValueChange = { techName = it },
                        label = { Text("Nama Teknisi") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Deskripsi Pekerjaan") },
                        minLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = actionTaken,
                        onValueChange = { actionTaken = it },
                        label = { Text("Tindakan yang Dilakukan") },
                        minLines = 2,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = partsReplaced,
                        onValueChange = { partsReplaced = it },
                        label = { Text("Komponen yang Diganti") },
                        placeholder = { Text("Misal: Selang Sirkuit Napas (1 unit)") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Hasil Pemeliharaan
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Hasil Pemeliharaan", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Status aset diperbarui berdasarkan hasil pemeriksaan dan tindakan pemeliharaan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Status Akhir Alat", style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusOptionChip("Layak Pakai", finalStatus == AssetStatus.LAYAK, { finalStatus = AssetStatus.LAYAK }, Modifier.weight(1f))
                        StatusOptionChip("Perlu Kalibrasi", finalStatus == AssetStatus.KALIBRASI, { finalStatus = AssetStatus.KALIBRASI }, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusOptionChip("Dalam Perbaikan", finalStatus == AssetStatus.PERBAIKAN, { finalStatus = AssetStatus.PERBAIKAN }, Modifier.weight(1f))
                        StatusOptionChip("Rusak", finalStatus == AssetStatus.RUSAK, { finalStatus = AssetStatus.RUSAK }, Modifier.weight(1f))
                    }
                }
            }

            // Dokumentasi Foto
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Dokumentasi Pemeliharaan", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Tambahkan foto sebelum dan sesudah pemeliharaan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PhotoSlotBox(
                            label = "Kondisi Sebelum",
                            uri = beforePhotoUri,
                            onClick = { beforePhotoController.openChooser() },
                            modifier = Modifier.weight(1f)
                        )
                        PhotoSlotBox(
                            label = "Kondisi Sesudah",
                            uri = afterPhotoUri,
                            onClick = { afterPhotoController.openChooser() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (beforePhotoUri == null || afterPhotoUri == null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Dokumentasi foto sebelum & sesudah belum lengkap (opsional).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Jadwal Berikutnya
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Jadwal Pemeliharaan Berikutnya", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = nextDate,
                        onValueChange = { nextDate = it },
                        label = { Text("Tanggal Pemeliharaan Berikutnya") },
                        textStyle = MonoSmallStyle,
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Frekuensi Pemeliharaan", style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 6, 12).forEach { months ->
                            StatusOptionChip(
                                label = "$months Bulan",
                                selected = frequencyMonths == months,
                                onClick = {
                                    frequencyMonths = months
                                    nextDate = todayMillis.plusMonths(months).toIndoDateLabel()
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Aktifkan Pengingat", style = MaterialTheme.typography.titleSmall)
                        }
                        Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                    }
                }
            }

            Button(
                onClick = {
                    val combined = listOf(description.trim(), actionTaken.trim())
                        .filter { it.isNotEmpty() }
                        .joinToString(" — ")
                    onSave(
                        asset,
                        type,
                        techName.ifBlank { prefs.techName },
                        dateLabel.ifBlank { todayMillis.toIndoDateLabel() },
                        combined,
                        partsReplaced.trim(),
                        finalStatus,
                        nextDate.trim(),
                        frequencyMonths,
                        reminderEnabled,
                        beforePhotoUri,
                        afterPhotoUri
                    )
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("record_maint_save_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Simpan Pemeliharaan", style = MaterialTheme.typography.labelLarge)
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
private fun MaintTypeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun StatusOptionChip(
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
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PhotoSlotBox(
    label: String,
    uri: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (uri != null) {
            AsyncImage(
                model = uri,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }
}
