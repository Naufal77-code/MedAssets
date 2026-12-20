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
import androidx.compose.material.icons.filled.FactCheck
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AssetStatus
import com.example.data.CalibrationAlert
import com.example.data.MedicalAssetEntity
import com.example.data.calibrationAlert
import com.example.data.daysUntilCalibration
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

private data class PmScheduleRow(
    val asset: MedicalAssetEntity,
    val daysRemaining: Long,
    val alertLevel: CalibrationAlert
) {
    val isUrgent: Boolean
        get() = alertLevel == CalibrationAlert.OVERDUE ||
            alertLevel == CalibrationAlert.H7 ||
            asset.statusEnum == AssetStatus.KALIBRASI

    val isUpcomingH30: Boolean
        get() = alertLevel == CalibrationAlert.H30 && !isUrgent

    val isThreeMonth: Boolean
        get() = asset.pmFrequencyMonths <= 3

    val badge: String
        get() = when {
            daysRemaining < 0L -> "Lewat ${-daysRemaining} hari • Interval ${asset.pmFrequencyMonths} bln"
            daysRemaining == 0L -> "Jatuh Tempo Hari Ini • ${asset.pmFrequencyMonths} bln"
            daysRemaining <= 7L -> "H-$daysRemaining Mendesak • Interval ${asset.pmFrequencyMonths} bln"
            daysRemaining <= 30L -> "H-$daysRemaining Kalibrasi • Interval ${asset.pmFrequencyMonths} bln"
            else -> "H-$daysRemaining • ${asset.nextCalibration}"
        }

    val actionLabel: String
        get() = if (isUrgent) "Mulai Checklist PM / Kalibrasi" else "Mulai Checklist PM"
}

@Composable
fun JadwalPemeliharaanScreen(
    assets: List<MedicalAssetEntity>,
    onBack: () -> Unit,
    onStartChecklist: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MedAssetTheme.colors
    var selectedFilter by rememberSaveable { mutableStateOf("Semua") }
    val nowMillis = remember { System.currentTimeMillis() }

    val allSchedules = remember(assets, nowMillis) {
        assets.map { asset ->
            val days = asset.daysUntilCalibration(nowMillis) ?: 999L
            val alert = asset.calibrationAlert(nowMillis)
            PmScheduleRow(asset = asset, daysRemaining = days, alertLevel = alert)
        }.sortedWith(
            compareBy<PmScheduleRow> { it.daysRemaining }
                .thenByDescending { it.asset.emScore }
        )
    }

    val urgentCount = remember(allSchedules) { allSchedules.count { it.isUrgent } }
    val upcomingCount = remember(allSchedules) { allSchedules.count { it.isUpcomingH30 } }

    val displayed = remember(allSchedules, selectedFilter) {
        allSchedules.filter { row ->
            when (selectedFilter) {
                "H-7 Mendesak" -> row.isUrgent
                "H-30 Mendatang" -> row.isUpcomingH30
                "PM 3 Bulan" -> row.isThreeMonth
                else -> true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Jadwal PM & Kalibrasi",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text(
                        text = "Internal IPSRS",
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
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RadarSummaryTile(
                        title = "Radar H-7 / Lewat",
                        count = "$urgentCount alat",
                        bg = c.redContainer,
                        fg = c.onRedContainer,
                        modifier = Modifier.weight(1f)
                    )
                    RadarSummaryTile(
                        title = "Radar H-30 (Mendatang)",
                        count = "$upcomingCount alat",
                        bg = c.yellowContainer,
                        fg = c.onYellowContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Semua" to "Semua (${allSchedules.size})",
                        "H-7 Mendesak" to "H-7 Mendesak ($urgentCount)",
                        "H-30 Mendatang" to "H-30 Mendatang ($upcomingCount)",
                        "PM 3 Bulan" to "PM 3 Bulan"
                    ).forEach { (key, label) ->
                        SelectablePillChip(label, selectedFilter == key, { selectedFilter = key })
                    }
                }
            }

            if (displayed.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = c.surfaceCard,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Tidak ada jadwal di kategori ini",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Semua jadwal kalibrasi & PM pada filter ini sudah terpantau.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(displayed, key = { it.asset.code }) { item ->
                    val asset = item.asset
                    val (badgeBg, badgeFg) = when {
                        item.isUrgent -> c.redContainer to c.onRedContainer
                        item.isUpcomingH30 -> c.yellowContainer to c.onYellowContainer
                        else -> MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurfaceVariant
                    }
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
                                Surface(
                                    shape = CircleShape,
                                    color = badgeBg
                                ) {
                                    Text(
                                        text = item.badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeFg,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                AssetStatusPill(status = asset.statusEnum, solidStyle = false)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = asset.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${asset.code} • ${asset.room} • EM ${asset.emScore} • Jatuh Tempo: ${asset.nextCalibration}",
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { onStartChecklist(asset.code) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(item.actionLabel, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarSummaryTile(
    title: String,
    count: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Surface(shape = RoundedCornerShape(14.dp), color = bg, modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = fg)
            Text(count, style = MaterialTheme.typography.headlineMedium, color = fg)
        }
    }
}
