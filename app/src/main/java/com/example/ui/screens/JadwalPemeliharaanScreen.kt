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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.MedicalAssetEntity
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

private data class PmScheduleItem(
    val assetCode: String,
    val badge: String,
    val isUrgent: Boolean,
    val isThreeMonth: Boolean,
    val actionLabel: String
)

@Composable
fun JadwalPemeliharaanScreen(
    assets: List<MedicalAssetEntity>,
    onBack: () -> Unit,
    onStartChecklist: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val c = MedAssetTheme.colors
    var selectedFilter by remember { mutableStateOf("Semua") }

    val schedules = remember {
        listOf(
            PmScheduleItem("AST-009", "H-5 Kalibrasi • Interval 6 bln", isUrgent = true, isThreeMonth = false, actionLabel = "Mulai Checklist PM / Kalibrasi"),
            PmScheduleItem("AST-001", "H-3 PM Berkala • Interval 3 bln", isUrgent = true, isThreeMonth = true, actionLabel = "Mulai Checklist PM"),
            PmScheduleItem("AST-005", "H-21 Kalibrasi • Interval 3 bln", isUrgent = false, isThreeMonth = true, actionLabel = "Mulai Checklist PM"),
            PmScheduleItem("AST-006", "H-28 Kalibrasi • Interval 6 bln", isUrgent = false, isThreeMonth = false, actionLabel = "Mulai Checklist PM")
        )
    }

    val displayed = remember(schedules, assets, selectedFilter) {
        schedules.mapNotNull { item ->
            val asset = assets.firstOrNull { it.code == item.assetCode } ?: return@mapNotNull null
            item to asset
        }.filter { (item, _) ->
            when (selectedFilter) {
                "H-7 Mendesak" -> item.isUrgent
                "H-30 Mendatang" -> !item.isUrgent
                "PM 3 Bulan" -> item.isThreeMonth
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
                        title = "Radar H-7 (Mendesak)",
                        count = "2 alat",
                        bg = c.redContainer,
                        fg = c.onRedContainer,
                        modifier = Modifier.weight(1f)
                    )
                    RadarSummaryTile(
                        title = "Radar H-30 (Mendatang)",
                        count = "2 alat",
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
                    listOf("Semua (4)", "H-7 Mendesak", "H-30 Mendatang", "PM 3 Bulan").forEach { f ->
                        val key = if (f.startsWith("Semua")) "Semua" else f
                        SelectablePillChip(f, selectedFilter == key, { selectedFilter = key })
                    }
                }
            }

            items(displayed, key = { it.first.assetCode }) { (item, asset) ->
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
                                color = if (item.isUrgent) c.redContainer else c.yellowContainer
                            ) {
                                Text(
                                    text = item.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isUrgent) c.onRedContainer else c.onYellowContainer,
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
                                text = "${asset.code} • ${asset.room} • EM ${asset.emScore}",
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
