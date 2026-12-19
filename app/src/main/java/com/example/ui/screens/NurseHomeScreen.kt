package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SignalCellularAlt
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.AssetStatus
import com.example.data.MedicalAssetEntity
import com.example.ui.components.AssetStatusPill
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.MedAssetLogoMark
import com.example.ui.components.RolePillBadge
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme

@Composable
fun NurseHomeScreen(
    prefs: AppPreferences,
    assets: List<MedicalAssetEntity>,
    onCallAtem: () -> Unit,
    onChatAtem: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenBackupDetail: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val c = MedAssetTheme.colors
    var selectedCategory by remember { mutableStateOf("semua") }

    val backupAssets = remember(assets, selectedCategory) {
        assets.filter { it.isBackupAvailable && (selectedCategory == "semua" || it.categoryKey == selectedCategory) }
    }
    val handledIcuAssets = remember(assets) {
        assets.filter { it.statusEnum == AssetStatus.RUSAK || it.statusEnum == AssetStatus.PERBAIKAN }
            .filter { it.room.equals("ICU", ignoreCase = true) }
            .ifEmpty { assets.filter { it.statusEnum == AssetStatus.RUSAK || it.statusEnum == AssetStatus.PERBAIKAN }.take(2) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MedAssetLogoMark()
                Text(
                    text = "MedAsset-CMMS",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RolePillBadge(label = "Perawat ${prefs.nurseUnit.removePrefix("Unit ")}", isTeal = true)
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onOpenSettings() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = "Profil Perawat",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Greeting
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Selamat pagi, Perawat!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Cek stok alat cadangan siap pakai atau hubungi Teknisi ATEM langsung.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Hero Action Card: Ada Alat Bermasalah?
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = c.heroNavy,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Ada Alat Bermasalah?",
                            style = MaterialTheme.typography.titleLarge,
                            color = c.onHero
                        )
                        Text(
                            text = buildAnnotatedString {
                                append("Pakai alat cadangan dulu agar pasien tertangani, lalu telepon Teknisi ATEM langsung ")
                                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = c.onHero)) {
                                    append("tanpa perlu isi formulir.")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onHero.copy(alpha = 0.9f)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = c.heroTeal,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("hero_call_icon_button")
                            .clickable(onClick = onCallAtem)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = "Hubungi Teknisi ATEM",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // Dual Primary Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onCallAtem,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.heroTeal,
                            contentColor = Color(0xFF0A1418)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("telepon_atem_button")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Telepon ATEM", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }

                    Button(
                        onClick = onChatAtem,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF14181D)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("chat_atem_button")
                    ) {
                        Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Chat ATEM", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }

                // Secondary History Button
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .testTag("view_history_button")
                        .clickable(onClick = onOpenHistory)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Lihat Riwayat Chat & Telepon",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SignalCellularAlt,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Jalur seluler tetap aktif meski Wi-Fi / listrik padam.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Section: Alat Cadangan Siap Dipinjam
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Alat Cadangan Siap Dipinjam",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Unit siap pakai di ruangan lain jika butuh pengganti cepat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "semua" to "Semua",
                    "ventilator" to "Ventilator",
                    "infusion" to "Infusion Pump",
                    "monitor" to "Patient Monitor"
                ).forEach { (key, label) ->
                    SelectablePillChip(
                        label = label,
                        selected = selectedCategory == key,
                        onClick = { selectedCategory = key }
                    )
                }
            }

            backupAssets.forEach { asset ->
                SectionCard(
                    contentPadding = PaddingValues(12.dp),
                    modifier = Modifier.clickable { onOpenBackupDetail(asset.code) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AssetThumbnail(
                                categoryKey = asset.categoryKey,
                                contentDescription = asset.name,
                                photoUri = asset.photoUri,
                                size = 48.dp
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = asset.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${asset.backupLocation.ifBlank { asset.room }} • ${asset.backupUnitsCount.coerceAtLeast(1)} unit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = c.onGreenContainer
                            ) {
                                Text(
                                    text = "Siap Pakai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Section: Alat ICU Ditangani Teknisi
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Alat ICU Ditangani Teknisi",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${handledIcuAssets.size} alat",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            handledIcuAssets.forEach { asset ->
                val isWaiting = asset.statusEnum == AssetStatus.RUSAK
                SectionCard(
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.clickable {
                        onShowMessage("${asset.name} (${asset.code}) — ${if (isWaiting) "Menunggu Teknisi" else "Sedang Diperbaiki"}")
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${asset.name} (${asset.code})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isWaiting) "Dicatat dari telepon • ${asset.escalationTimeLabel.ifBlank { "15 menit lalu" }}"
                                else "Teknisi sedang memperbaiki • ${asset.escalationTimeLabel.ifBlank { "2 jam lalu" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (isWaiting) c.redContainer else c.blueContainer
                        ) {
                            Text(
                                text = if (isWaiting) "Menunggu Teknisi" else "Sedang Diperbaiki",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isWaiting) c.onRedContainer else c.onBlueContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}
