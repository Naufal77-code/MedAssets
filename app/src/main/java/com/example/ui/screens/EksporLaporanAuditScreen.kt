package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AssetStatus
import com.example.data.HospitalOptions
import com.example.data.MedicalAssetEntity
import com.example.data.RiskLevel
import com.example.ui.components.OutlinedDropdownField
import com.example.ui.components.SectionCard
import com.example.ui.theme.MedAssetTheme

@Composable
fun EksporLaporanAuditScreen(
    assets: List<MedicalAssetEntity>,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onExport: (period: String, format: String, scopes: Set<String>) -> Unit
) {
    val c = MedAssetTheme.colors
    var selectedPeriod by rememberSaveable { mutableStateOf(HospitalOptions.auditPeriods.first().first) }
    var selectedFormat by rememberSaveable { mutableStateOf("PDF") }
    var scopeKalibrasi by rememberSaveable { mutableStateOf(true) }
    var scopeSpk by rememberSaveable { mutableStateOf(true) }
    var scopeInventaris by rememberSaveable { mutableStateOf(false) }

    val totalAssets = assets.size
    val needCalibration = assets.count { it.statusEnum == AssetStatus.KALIBRASI }
    val compliantCount = totalAssets - needCalibration
    val compliancePct = if (totalAssets > 0) (compliantCount * 100) / totalAssets else 100
    val criticalAssets = assets.filter { it.riskLevel == RiskLevel.KRITIS }
    val p1ReadyPct = if (criticalAssets.isEmpty()) 100 else {
        (criticalAssets.count { it.statusEnum == AssetStatus.LAYAK } * 100) / criticalAssets.size
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Surface(color = c.surfaceCard, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (showBackButton) 8.dp else 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (showBackButton) {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Kembali",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = "Ekspor Laporan Audit",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(shape = CircleShape, color = c.greenContainer) {
                        Text(
                            text = "KARS / JCI",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.onGreenContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Periode & Jenis Rekap
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "1. Periode & Jenis Rekap",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val selectedLabel = HospitalOptions.auditPeriods
                        .firstOrNull { it.first == selectedPeriod }?.second ?: selectedPeriod
                    OutlinedDropdownField(
                        label = "Periode Laporan",
                        selectedText = selectedLabel,
                        options = HospitalOptions.auditPeriods.map { it.second },
                        onSelect = { label ->
                            selectedPeriod = HospitalOptions.auditPeriods
                                .firstOrNull { it.second == label }?.first ?: selectedPeriod
                        }
                    )

                    ScopeCheckRow(
                        title = "Kepatuhan Kalibrasi & PM (KARS/JCI)",
                        subtitle = "Sertifikat BPFK & jadwal jatuh tempo alat",
                        checked = scopeKalibrasi,
                        onToggle = { scopeKalibrasi = !scopeKalibrasi }
                    )
                    ScopeCheckRow(
                        title = "Rekap Kerusakan & Prioritas SPK",
                        subtitle = "Skor EM, eskalasi P1, & waktu respons ATEM",
                        checked = scopeSpk,
                        onToggle = { scopeSpk = !scopeSpk }
                    )
                    ScopeCheckRow(
                        title = "Daftar Inventaris Aset & Ruangan",
                        subtitle = "Nomor seri, merek, lokasi unit, & status layak",
                        checked = scopeInventaris,
                        onToggle = { scopeInventaris = !scopeInventaris }
                    )
                }
            }

            // Section 2: Pratinjau Ringkasan
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "2. Pratinjau Ringkasan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PreviewStatBox(
                            value = totalAssets.toString(),
                            label = "Total Aset Medis",
                            valueColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        PreviewStatBox(
                            value = "$compliancePct%",
                            label = "Kepatuhan Kalibrasi",
                            valueColor = c.onGreenContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PreviewStatBox(
                            value = "$p1ReadyPct%",
                            label = "Aset P1 Layak",
                            valueColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        PreviewStatBox(
                            value = "$needCalibration unit",
                            label = "Perlu Kalibrasi",
                            valueColor = c.onYellowContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Dokumen dilengkapi ringkasan eksekutif serta kolom tanda tangan digital Kepala IPSRS RS Medika Sejahtera untuk arsip akreditasi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            // Section 3: Format Berkas
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "3. Format Berkas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FormatSelectCard(
                            title = "PDF Resmi",
                            subtitle = "Siap cetak A4",
                            icon = Icons.Filled.Description,
                            selected = selectedFormat == "PDF",
                            onClick = { selectedFormat = "PDF" },
                            modifier = Modifier.weight(1f)
                        )
                        FormatSelectCard(
                            title = "CSV / Excel",
                            subtitle = "Data mentah",
                            icon = Icons.Filled.TableChart,
                            selected = selectedFormat == "CSV",
                            onClick = { selectedFormat = "CSV" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Sticky Footer CTA
        Surface(color = c.surfaceCard, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Button(
                        onClick = {
                            val scopes = buildSet {
                                if (scopeKalibrasi) add("kalibrasi")
                                if (scopeSpk) add("spk")
                                if (scopeInventaris) add("inventaris")
                                if (isEmpty()) add("kalibrasi")
                            }
                            onExport(selectedPeriod, selectedFormat, scopes)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("export_download_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Unduh Laporan $selectedFormat",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeCheckRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (checked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PreviewStatBox(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge, color = valueColor)
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FormatSelectCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
