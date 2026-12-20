package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MaintenanceLogEntity
import com.example.data.MedicalAssetEntity
import com.example.ui.components.AppModalSheet
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.RiskEmBadge
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun RiwayatPemeliharaanScreen(
    asset: MedicalAssetEntity?,
    logs: List<MaintenanceLogEntity>,
    onBack: () -> Unit,
    onAddMaintenance: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MedAssetTheme.colors
    var selectedType by rememberSaveable { mutableStateOf("Semua") }
    var selectedDetail by remember { mutableStateOf<MaintenanceLogEntity?>(null) }

    val filtered = remember(logs, selectedType) {
        if (selectedType == "Semua") logs else logs.filter { it.type.equals(selectedType, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Riwayat Pemeliharaan",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "${logs.size} Catatan",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (asset != null) {
                item {
                    SectionCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectablePillChip("Semua (${logs.size})", selectedType == "Semua", { selectedType = "Semua" })
                    SelectablePillChip("Kalibrasi", selectedType == "Kalibrasi", { selectedType = "Kalibrasi" })
                    SelectablePillChip("Korektif", selectedType == "Korektif", { selectedType = "Korektif" })
                    SelectablePillChip("Preventif", selectedType == "Preventif", { selectedType = "Preventif" })
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Catatan Aktivitas", style = MaterialTheme.typography.titleSmall)
                    Text("Terbaru ke terlama", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            items(filtered, key = { it.id }) { log ->
                val (badgeBg, badgeFg) = when (log.type) {
                    "Kalibrasi" -> c.blueContainer to c.onBlueContainer
                    "Korektif" -> c.yellowContainer to c.onYellowContainer
                    else -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = c.surfaceCard,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { selectedDetail = log }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = CircleShape, color = badgeBg) {
                                    Text(
                                        text = log.type,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(log.dateLabel, style = MonoSmallStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = c.onGreenContainer, modifier = Modifier.size(14.dp))
                                Text(log.outcome, style = MaterialTheme.typography.labelSmall, color = c.onGreenContainer)
                            }
                        }

                        Text(log.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)

                        if (log.description.isNotBlank()) {
                            Text(
                                text = log.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Teknisi: ${log.technician}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Lihat Detail", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (asset != null) {
                item {
                    Button(
                        onClick = { onAddMaintenance(asset.code) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Catat Pemeliharaan Baru", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    val detail = selectedDetail
    if (detail != null) {
        AppModalSheet(
            title = "${detail.type} • ${detail.dateLabel}",
            onDismiss = { selectedDetail = null }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(detail.title, style = MaterialTheme.typography.titleMedium)
                if (detail.description.isNotBlank()) {
                    Text(detail.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DetailKeyValue("Teknisi Pelaksana", detail.technician)
                DetailKeyValue("Suku Cadang / Dokumen", detail.partsReplaced.ifBlank { "Tidak ada penggantian suku cadang" })
                DetailKeyValue("Hasil Pengujian", detail.outcome)
                Button(
                    onClick = { selectedDetail = null },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Tutup Detail")
                }
            }
        }
    }
}

@Composable
private fun DetailKeyValue(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
