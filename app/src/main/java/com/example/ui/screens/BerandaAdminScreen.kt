package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppNotificationEntity
import com.example.data.AppPreferences
import com.example.data.AssetStatus
import com.example.data.MedicalAssetEntity
import com.example.data.RiskLevel
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.MedAssetLogoMark
import com.example.ui.components.RolePillBadge
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun BerandaAdminScreen(
    prefs: AppPreferences,
    assets: List<MedicalAssetEntity>,
    notifications: List<AppNotificationEntity>,
    onAddAsset: () -> Unit,
    onOpenAssets: (String?) -> Unit,
    onOpenAssetDetail: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenExport: () -> Unit,
    onQuickExport: (String) -> Unit
) {
    val c = MedAssetTheme.colors
    val unreadCount = notifications.count { !it.isRead }
    val totalCount = assets.size
    val calibratedCount = assets.count { it.statusEnum != AssetStatus.KALIBRASI }
    val calibrationPct = if (totalCount > 0) (calibratedCount * 100) / totalCount else 0
    val criticalCount = assets.count { it.riskLevel == RiskLevel.KRITIS }
    val highCount = assets.count { it.riskLevel == RiskLevel.TINGGI }
    val normalCount = assets.count { it.riskLevel == RiskLevel.NORMAL }
    val followUpCount = assets.count { it.statusEnum != AssetStatus.LAYAK }
    val recentAssets = assets.filter { it.code == "AST-006" || it.code == "AST-009" }
        .ifEmpty { assets.take(2) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header Bar
        Surface(color = c.surfaceCard, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        MedAssetLogoMark(size = 34.dp, iconSize = 18.dp)
                        Text(
                            text = "MedAsset-CMMS",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        RolePillBadge(label = "Admin IPSRS")
                        Box {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("admin_notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Pusat Notifikasi",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-8).dp, y = 8.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(c.redSolid),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("admin_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Pengaturan Admin",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Greeting
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Selamat pagi, ${prefs.adminName}!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Kelola inventaris aset dan klasifikasi risiko SPK.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Dual Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onAddAsset,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("admin_add_asset_button")
                ) {
                    Icon(Icons.Filled.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Tambah Aset", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }

                Button(
                    onClick = { onOpenAssets(null) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("admin_open_assets_button")
                ) {
                    Icon(Icons.Filled.MonitorHeart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Daftar Aset", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }

            // Ringkasan Inventaris 2x2
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Ringkasan Inventaris",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pantau kepatuhan kalibrasi dan sebaran aset rumah sakit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryMetricCard(
                        icon = Icons.Filled.Inventory2,
                        iconBg = MaterialTheme.colorScheme.primaryContainer,
                        iconFg = MaterialTheme.colorScheme.primary,
                        value = totalCount.toString(),
                        label = "Total Aset",
                        onClick = { onOpenAssets("Semua") },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        icon = Icons.Filled.Check,
                        iconBg = c.greenContainer,
                        iconFg = c.onGreenContainer,
                        value = "$calibrationPct%",
                        label = "Terkalibrasi",
                        onClick = { onOpenAssets("Layak Pakai") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryMetricCard(
                        icon = Icons.Filled.PriorityHigh,
                        iconBg = c.redContainer,
                        iconFg = c.onRedContainer,
                        value = criticalCount.toString(),
                        label = "Risiko Kritis",
                        onClick = { onOpenAssets("Risiko Kritis") },
                        modifier = Modifier.weight(1f)
                    )
                    SummaryMetricCard(
                        icon = Icons.Filled.Schedule,
                        iconBg = c.yellowContainer,
                        iconFg = c.onYellowContainer,
                        value = followUpCount.toString(),
                        label = "Perlu Tindak Lanjut",
                        onClick = { onOpenAssets("Perlu Kalibrasi") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Klasifikasi Risiko SPK
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = c.surfaceCard,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Klasifikasi Risiko SPK",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    RiskBreakdownRow(
                        label = "Risiko Kritis",
                        range = "EM 15–20",
                        count = criticalCount,
                        bgColor = c.redContainer,
                        fgColor = c.onRedContainer,
                        borderColor = c.redSolid.copy(alpha = 0.3f),
                        onClick = { onOpenAssets("Risiko Kritis") }
                    )
                    RiskBreakdownRow(
                        label = "Risiko Tinggi",
                        range = "EM 12–14",
                        count = highCount,
                        bgColor = c.yellowContainer,
                        fgColor = c.onYellowContainer,
                        borderColor = c.yellowSolid.copy(alpha = 0.4f),
                        onClick = { onOpenAssets("Semua") }
                    )
                    RiskBreakdownRow(
                        label = "Risiko Normal",
                        range = "EM < 12",
                        count = normalCount,
                        bgColor = MaterialTheme.colorScheme.surfaceContainer,
                        fgColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = MaterialTheme.colorScheme.outlineVariant,
                        onClick = { onOpenAssets("Semua") }
                    )
                }
            }

            // Aset Baru Terdaftar
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aset Baru Terdaftar",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = { onOpenAssets(null) }) {
                        Text(
                            text = "Lihat Semua",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                recentAssets.forEach { asset ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = c.surfaceCard,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenAssetDetail(asset.code) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AssetThumbnail(
                                categoryKey = asset.categoryKey,
                                contentDescription = asset.name,
                                photoUri = asset.photoUri,
                                size = 48.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = asset.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${asset.code} • ${asset.room} • EM ${asset.emScore}",
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = c.onGreenContainer
                            ) {
                                Text(
                                    text = asset.statusEnum.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Ekspor Audit KARS Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = c.surfaceCard,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ekspor Audit KARS",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = c.greenContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = c.onGreenContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Offline",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onGreenContainer
                                )
                            }
                        }
                    }
                    Text(
                        text = "Laporan kepatuhan kalibrasi & pemeliharaan untuk akreditasi KARS/JCI dan Direktur RS.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onQuickExport("PDF") },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_quick_export_pdf")
                        ) {
                            Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor PDF", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onQuickExport("CSV") },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_quick_export_csv")
                        ) {
                            Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Ekspor CSV", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconFg: Color,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = MedAssetTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = c.surfaceCard,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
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
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconFg,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RiskBreakdownRow(
    label: String,
    range: String,
    count: Int,
    bgColor: Color,
    fgColor: Color,
    borderColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = CircleShape,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Text(
                text = "$label ($range)",
                style = MaterialTheme.typography.labelSmall,
                color = fgColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
        Text(
            text = "$count alat",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
