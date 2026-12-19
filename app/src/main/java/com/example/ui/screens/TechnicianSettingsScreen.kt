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
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AppPreferences
import com.example.ui.components.AppModalSheet
import com.example.ui.components.SectionCard
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun TechnicianSettingsScreen(
    prefs: AppPreferences,
    onEditProfile: () -> Unit,
    onToggleH30: (Boolean) -> Unit,
    onToggleH7: (Boolean) -> Unit,
    onTogglePmNotif: (Boolean) -> Unit,
    onToggleNurseChatNotif: (Boolean) -> Unit,
    onToggleP1Notif: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onLogout: () -> Unit
) {
    val c = MedAssetTheme.colors
    var showLanguageSheet by remember { mutableStateOf(false) }
    var infoTitle by remember { mutableStateOf<String?>(null) }
    var infoBody by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = c.surfaceCard, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    Text("Pengaturan", style = MaterialTheme.typography.titleLarge)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profil Teknisi
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Profil Teknisi", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!prefs.techPhotoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = prefs.techPhotoUri,
                                    contentDescription = prefs.techName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Filled.ManageAccounts, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(26.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(prefs.techName, style = MaterialTheme.typography.titleMedium)
                            Text(prefs.techJobTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${prefs.techUnit} • ${prefs.techHospital}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("NIP: ${prefs.techNip}", style = MonoSmallStyle, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    OutlinedButton(
                        onClick = onEditProfile,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("tech_edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profil", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Pengingat Kalibrasi
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Pengingat Kalibrasi", style = MaterialTheme.typography.titleMedium)
                    TechToggleRow("Pengingat H-30", "Ingatkan 30 hari sebelum jadwal kalibrasi", prefs.techCalH30, onToggleH30)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TechToggleRow("Pengingat H-7", "Ingatkan 7 hari sebelum jadwal kalibrasi", prefs.techCalH7, onToggleH7)
                }
            }

            // Notifikasi Pekerjaan Lapangan
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Notifikasi Pekerjaan Lapangan", style = MaterialTheme.typography.titleMedium)
                    TechToggleRow("Jadwal Pemeliharaan Preventif", "Pengingat tugas PM rutin alat medis di ruangan", prefs.techPmNotif, onTogglePmNotif)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TechToggleRow("Panggilan & Chat Ruang Perawat", "Pemberitahuan masuk saat perawat melapor kendala alat", prefs.techNurseChatNotif, onToggleNurseChatNotif)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TechToggleRow("Antrean Prioritas P1 (Segera)", "Peringatan darurat untuk kerusakan alat penunjang hidup", prefs.techP1Notif, onToggleP1Notif)
                }
            }

            // Tampilan Aplikasi
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Tampilan Aplikasi", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Mode Gelap", style = MaterialTheme.typography.titleSmall)
                                Text("Gunakan tampilan gelap pada aplikasi", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(checked = prefs.darkMode, onCheckedChange = onToggleDarkMode)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TechLinkRow(Icons.Filled.Language, "Bahasa Aplikasi", prefs.language) { showLanguageSheet = true }
                }
            }

            // Informasi Aplikasi
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Informasi Aplikasi", style = MaterialTheme.typography.titleMedium)
                    TechLinkRow(Icons.Filled.Info, "Tentang Aplikasi") {
                        infoTitle = "Tentang Aplikasi"
                        infoBody = "MedAsset-CMMS Versi 1.0.0 • RS Medika Sejahtera\n\nSistem manajemen inventaris, pemeliharaan preventif, dan kepatuhan kalibrasi alat medis berbasis standar akreditasi KARS/JCI serta klasifikasi risiko Fennigkoh & Smith (EM = F + R + M)."
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TechLinkRow(Icons.Filled.Settings, "Versi Aplikasi", "1.0.0") {}
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TechLinkRow(Icons.AutoMirrored.Filled.HelpOutline, "Panduan Penggunaan") {
                        infoTitle = "Panduan Teknisi ATEM"
                        infoBody = "1. Terima Laporan & Antrean SPK\nCatat kendala dari telepon atau chat perawat ke antrean SPK sesuai prioritas P1, P2, atau P3.\n\n2. Eksekusi PM & Kalibrasi\nPantau pengingat H-30/H-7 dan selesaikan pemeriksaan preventif alat medis di ruangan.\n\n3. Catat Hasil Pemeliharaan\nUnggah foto kondisi, hasil uji fungsi, dan status layak pakai untuk riwayat audit KARS/JCI."
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    TechLinkRow(Icons.Filled.PrivacyTip, "Kebijakan Privasi") {
                        infoTitle = "Kebijakan Privasi"
                        infoBody = "Keamanan Data Pemeliharaan & Audit:\nSeluruh data aset medis, riwayat perbaikan, dan log audit KARS/JCI disimpan secara aman untuk kebutuhan internal RS Medika Sejahtera.\n\nHak Akses Berbasis Peran:\nAkses dibatasi sesuai peran (Perawat, Teknisi ATEM, Admin IPSRS)."
                    }
                }
            }

            OutlinedButton(
                onClick = onLogout,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, c.redSolid),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = c.surfaceCard,
                    contentColor = c.onRedContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("tech_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Keluar", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showLanguageSheet) {
        AppModalSheet("Pilih Bahasa Aplikasi", { showLanguageSheet = false }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "Bahasa Indonesia" to "Bahasa standar RS Medika Sejahtera",
                    "English" to "International JCI accreditation mode"
                ).forEach { (lang, desc) ->
                    val selected = prefs.language == lang
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectLanguage(lang)
                                showLanguageSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(lang, style = MaterialTheme.typography.titleSmall)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (selected) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    if (infoTitle != null) {
        AppModalSheet(infoTitle ?: "", { infoTitle = null }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(infoBody, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(
                    onClick = { infoTitle = null },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Mengerti") }
            }
        }
    }
}

@Composable
private fun TechToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun TechLinkRow(icon: ImageVector, title: String, trailingText: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (!trailingText.isNullOrBlank()) {
                Text(trailingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}
