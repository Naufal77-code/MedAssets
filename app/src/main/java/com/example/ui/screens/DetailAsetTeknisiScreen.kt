package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AssetStatus
import com.example.data.CalibrationAlert
import com.example.data.MaintenanceLogEntity
import com.example.data.MedicalAssetEntity
import com.example.data.calibrationAlert
import com.example.data.daysBetween
import com.example.data.daysUntilCalibration
import com.example.data.parseIndoDateOrNull
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.RiskEmBadge
import com.example.ui.components.SectionCard
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun DetailAsetTeknisiScreen(
    asset: MedicalAssetEntity?,
    maintenanceLogs: List<MaintenanceLogEntity>,
    onBack: () -> Unit,
    onChangeStatus: (MedicalAssetEntity, AssetStatus) -> Unit,
    onRecordMaintenance: (String) -> Unit,
    onReportDamage: () -> Unit,
    onOpenAllHistory: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MedAssetTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Detail Aset",
            onBack = onBack
        )

        if (asset == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aset tidak ditemukan.", style = MaterialTheme.typography.bodyMedium)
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
            // Identity Card
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = asset.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = asset.code,
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = asset.room,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Status Operasional",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            AssetStatusPill(status = asset.statusEnum, solidStyle = true)
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Tingkat Risiko",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            RiskEmBadge(riskLevel = asset.riskLevel, emScore = asset.emScore)
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TechMiniMeta("Merek", asset.brand, Modifier.weight(1f))
                        TechMiniMeta("Nomor Seri", asset.serialNumber, Modifier.weight(1.2f))
                        TechMiniMeta("Tahun", asset.procurementYear, Modifier.weight(0.7f))
                    }
                }
            }

            // Latest Damage Report
            if (asset.escalationTitle.isNotBlank() || asset.statusEnum == AssetStatus.RUSAK) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = c.redContainer,
                    border = BorderStroke(1.dp, c.redSolid.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = c.onRedContainer, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Laporan Kerusakan Terbaru",
                                style = MaterialTheme.typography.titleSmall,
                                color = c.onRedContainer
                            )
                        }
                        Text(
                            text = "\"${asset.escalationTitle.ifBlank { "Gangguan pada sistem ventilasi" }}\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.onRedContainer
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Pelapor: ${asset.escalationReporter.ifBlank { "Teknisi Elektromedis" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onRedContainer
                            )
                            Text(
                                text = asset.escalationTimeLabel.ifBlank { "15 menit lalu" },
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onRedContainer
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = c.yellowContainer,
                            border = BorderStroke(1.dp, c.yellowSolid.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "Menunggu Perbaikan",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.onYellowContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Quick Status Switcher Grid
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Ubah Status Alat",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "Ketuk status di bawah untuk memperbarui kondisi alat secara langsung.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusTileButton(
                            label = "Rusak",
                            icon = Icons.Filled.Warning,
                            selected = asset.statusEnum == AssetStatus.RUSAK,
                            bg = c.redContainer,
                            fg = c.onRedContainer,
                            onClick = { onChangeStatus(asset, AssetStatus.RUSAK) },
                            modifier = Modifier.weight(1f)
                        )
                        StatusTileButton(
                            label = "Dalam Perbaikan",
                            icon = Icons.Filled.Build,
                            selected = asset.statusEnum == AssetStatus.PERBAIKAN,
                            bg = c.blueContainer,
                            fg = c.onBlueContainer,
                            onClick = { onChangeStatus(asset, AssetStatus.PERBAIKAN) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusTileButton(
                            label = "Perlu Kalibrasi",
                            icon = Icons.Filled.Straighten,
                            selected = asset.statusEnum == AssetStatus.KALIBRASI,
                            bg = c.yellowContainer,
                            fg = c.onYellowContainer,
                            onClick = { onChangeStatus(asset, AssetStatus.KALIBRASI) },
                            modifier = Modifier.weight(1f)
                        )
                        StatusTileButton(
                            label = "Layak Pakai",
                            icon = Icons.Filled.CheckCircle,
                            selected = asset.statusEnum == AssetStatus.LAYAK,
                            bg = c.greenContainer,
                            fg = c.onGreenContainer,
                            onClick = { onChangeStatus(asset, AssetStatus.LAYAK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Calibration Info Card
            val nowMillis = remember { System.currentTimeMillis() }
            val daysRemaining = asset.daysUntilCalibration(nowMillis)
            val calAlert = asset.calibrationAlert(nowMillis)
            val totalCycleDays = remember(asset.lastCalibration, asset.nextCalibration) {
                val start = asset.lastCalibration.parseIndoDateOrNull()
                val end = asset.nextCalibration.parseIndoDateOrNull()
                if (start != null && end != null && end > start) {
                    daysBetween(start, end).coerceAtLeast(1L)
                } else {
                    365L
                }
            }
            val progressFraction = daysRemaining?.let { d ->
                (d.coerceAtLeast(0L).toFloat() / totalCycleDays.toFloat()).coerceIn(0f, 1f)
            } ?: 0.5f
            val progressPct = (progressFraction * 100f).toInt()
            val (calPillText, calBg, calFg) = when {
                calAlert == CalibrationAlert.OVERDUE || asset.statusEnum == AssetStatus.KALIBRASI ->
                    Triple("Perlu Kalibrasi", c.redContainer, c.onRedContainer)
                calAlert == CalibrationAlert.H7 ->
                    Triple("Mendesak (H-${daysRemaining ?: 0})", c.yellowContainer, c.onYellowContainer)
                calAlert == CalibrationAlert.H30 ->
                    Triple("Mendekati (H-${daysRemaining ?: 0})", c.yellowContainer, c.onYellowContainer)
                else ->
                    Triple("Masih Berlaku", c.greenContainer, c.onGreenContainer)
            }
            val remainingLabel = when {
                daysRemaining == null -> "Belum terjadwal"
                daysRemaining < 0L -> "Lewat ${-daysRemaining} hari"
                daysRemaining == 0L -> "Jatuh tempo hari ini"
                else -> "$daysRemaining hari"
            }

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
                            Icon(Icons.Filled.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Informasi Kalibrasi",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(shape = CircleShape, color = calBg) {
                            Text(
                                text = calPillText,
                                style = MaterialTheme.typography.labelSmall,
                                color = calFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TechMiniMeta("Kalibrasi Terakhir", asset.lastCalibration, Modifier.weight(1f))
                        TechMiniMeta("Kalibrasi Berikutnya", asset.nextCalibration, Modifier.weight(1f))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sisa Waktu", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(remainingLabel, style = MonoSmallStyle, color = calFg)
                        }
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            color = calFg,
                            trackColor = calBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = if (daysRemaining != null && daysRemaining <= 0L) {
                                "Jadwal kalibrasi sudah jatuh tempo — segera jadwalkan ulang"
                            } else {
                                "Masa berlaku $progressPct% tersisa menuju jadwal berikutnya"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Maintenance History Preview
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

                    val preview = maintenanceLogs.take(3)
                    if (preview.isEmpty()) {
                        Text(
                            text = "Belum ada riwayat pemeliharaan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        preview.forEach { log ->
                            val dotColor = when (log.type) {
                                "Preventif" -> c.greenSolid
                                "Kalibrasi" -> c.blueSolid
                                "Korektif" -> c.redSolid
                                else -> c.greenSolid
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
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
                                    Text(
                                        text = log.description.ifBlank { log.outcome },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = { onOpenAllHistory(asset.code) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = c.surfaceCard,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("Lihat Semua Riwayat", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Bottom Actions
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onRecordMaintenance(asset.code) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("tech_detail_record_maint_button")
                ) {
                    Icon(Icons.Filled.Assignment, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Catat Pemeliharaan", style = MaterialTheme.typography.labelLarge)
                }
                OutlinedButton(
                    onClick = onReportDamage,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, c.redSolid),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = c.onRedContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Laporkan Kerusakan", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun TechMiniMeta(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
        }
    }
}

@Composable
private fun StatusTileButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) bg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) fg else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (selected) fg else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) fg else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
