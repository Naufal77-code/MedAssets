package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AssetStatus
import com.example.data.MedicalAssetEntity
import com.example.data.RiskLevel
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.RiskEmBadge
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun AntreanSpkScreen(
    assets: List<MedicalAssetEntity>,
    onBack: () -> Unit,
    onAddSpk: () -> Unit,
    onHandleAsset: (String) -> Unit,
    onRecordMaintenance: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MedAssetTheme.colors
    var selectedFilter by remember { mutableStateOf("Semua") }

    val activeQueue = remember(assets) {
        assets.filter { it.statusEnum == AssetStatus.RUSAK || it.statusEnum == AssetStatus.PERBAIKAN }
            .sortedWith(
                compareByDescending<MedicalAssetEntity> { it.statusEnum == AssetStatus.RUSAK }
                    .thenByDescending { it.emScore }
                    .thenByDescending { it.rScore }
                    .thenBy { it.updatedAt }
            )
    }

    val p1Count = activeQueue.count { it.riskLevel == RiskLevel.KRITIS }
    val p2Count = activeQueue.count { it.riskLevel == RiskLevel.TINGGI }
    val p3Count = activeQueue.count { it.riskLevel == RiskLevel.NORMAL }

    val filtered = remember(activeQueue, selectedFilter) {
        when (selectedFilter) {
            "P1" -> activeQueue.filter { it.riskLevel == RiskLevel.KRITIS }
            "P2" -> activeQueue.filter { it.riskLevel == RiskLevel.TINGGI }
            "P3" -> activeQueue.filter { it.riskLevel == RiskLevel.NORMAL }
            else -> activeQueue
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Antrean SPK",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    onClick = onAddSpk,
                    modifier = Modifier
                        .padding(end = 6.dp)
                        .testTag("spk_add_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Catat SPK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpkPriorityTile("P1 • Segera", "$p1Count alat", "EM ≥ 15", c.redContainer, c.onRedContainer, Modifier.weight(1f))
                    SpkPriorityTile("P2 • Hari Ini", "$p2Count alat", "EM 12–14", c.yellowContainer, c.onYellowContainer, Modifier.weight(1f))
                    SpkPriorityTile("P3 • Normal", "$p3Count alat", "EM < 12", MaterialTheme.colorScheme.surfaceContainer, MaterialTheme.colorScheme.onSurfaceVariant, Modifier.weight(1f))
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Urutan SPK dihitung otomatis dari skor EM (Fennigkoh & Smith: Fungsi + Risiko + Pemeliharaan).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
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
                    SelectablePillChip("Semua (${activeQueue.size})", selectedFilter == "Semua", { selectedFilter = "Semua" })
                    SelectablePillChip("P1 • Segera ($p1Count)", selectedFilter == "P1", { selectedFilter = "P1" })
                    SelectablePillChip("P2 • Hari Ini ($p2Count)", selectedFilter == "P2", { selectedFilter = "P2" })
                    SelectablePillChip("P3 • Normal ($p3Count)", selectedFilter == "P3", { selectedFilter = "P3" })
                }
            }

            items(filtered, key = { it.code }) { asset ->
                val (pBg, pFg) = when (asset.riskLevel) {
                    RiskLevel.KRITIS -> c.redContainer to c.onRedContainer
                    RiskLevel.TINGGI -> c.yellowContainer to c.onYellowContainer
                    RiskLevel.NORMAL -> MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurfaceVariant
                }
                val isRepairing = asset.statusEnum == AssetStatus.PERBAIKAN

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = c.surfaceCard,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = CircleShape, color = pBg) {
                                    Text(
                                        text = asset.riskLevel.priorityCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = pFg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = asset.escalationTicket.ifBlank { "SPK Aktif" },
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AssetStatusPill(status = asset.statusEnum, solidStyle = true)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = asset.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Kode: ${asset.code} • Ruangan: ${asset.room}",
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            RiskEmBadge(
                                riskLevel = asset.riskLevel,
                                emScore = asset.emScore
                            )
                        }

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
                                    text = "Keluhan: \"${asset.escalationTitle.ifBlank { "Perlu pemeriksaan teknis" }}\"",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Dilaporkan: ${asset.escalationTimeLabel.ifBlank { "Hari ini" }} • ${asset.escalationReporter.ifBlank { "Perawat Ruangan" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (isRepairing) onRecordMaintenance(asset.code)
                                else onHandleAsset(asset.code)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRepairing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary,
                                contentColor = if (isRepairing) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = if (isRepairing) "Catat Pemeliharaan" else "Tangani Sekarang",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpkPriorityTile(
    title: String,
    count: String,
    range: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(shape = RoundedCornerShape(12.dp), color = bg, modifier = modifier) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
            Text(text = count, style = MaterialTheme.typography.titleMedium, color = fg)
            Text(text = range, style = MonoSmallStyle, color = fg.copy(alpha = 0.8f))
        }
    }
}
