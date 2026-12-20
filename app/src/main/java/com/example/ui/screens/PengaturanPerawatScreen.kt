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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.HospitalOptions
import com.example.ui.components.AppModalSheet
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.OutlinedDropdownField
import com.example.ui.components.SectionCard
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun PengaturanPerawatScreen(
    prefs: AppPreferences,
    onBack: () -> Unit,
    onUpdateProfile: (String, String, String) -> Unit,
    onUpdateUnit: (String) -> Unit,
    onToggleRepairNotif: (Boolean) -> Unit,
    onToggleOfflineCache: (Boolean) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onTestCall: () -> Unit,
    onLogout: () -> Unit
) {
    val c = MedAssetTheme.colors
    var showEditSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var infoTitle by remember { mutableStateOf<String?>(null) }
    var infoBody by remember { mutableStateOf("") }

    val (badgeBg, badgeFg) = when (prefs.nurseDutyStatus) {
        "Aktif" -> c.greenContainer to c.onGreenContainer
        "Cuti" -> c.yellowContainer to c.onYellowContainer
        else -> MaterialTheme.colorScheme.surfaceContainer to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Pengaturan Perawat",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card
            SectionCard(contentPadding = PaddingValues(16.dp)) {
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
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = prefs.nurseName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Perawat Ruangan • ${prefs.nurseUnit}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(shape = CircleShape, color = badgeBg) {
                            Text(
                                text = prefs.nurseDutyStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = badgeFg,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = { showEditSheet = true }) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Ubah profil perawat",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Ruangan & Kontak Darurat
            SectionCard(contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Ruangan & Kontak Darurat",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    val selectedLabel = HospitalOptions.nurseUnits
                        .firstOrNull { it.first == prefs.nurseUnit }?.second ?: prefs.nurseUnit
                    OutlinedDropdownField(
                        label = "Ruangan Tugas Utama",
                        selectedText = selectedLabel,
                        options = HospitalOptions.nurseUnits.map { it.second },
                        onSelect = { label ->
                            val key = HospitalOptions.nurseUnits.firstOrNull { it.second == label }?.first ?: label
                            onUpdateUnit(key)
                        }
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Nomor Piket Teknisi ATEM",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Ext. 204 • 0812-3456-7890",
                                    style = MonoSmallStyle,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = onTestCall,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Uji Panggil", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Preferensi Aplikasi
            SectionCard(contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Preferensi Aplikasi",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Kabar Alat Selesai Diperbaiki",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Notifikasi saat alat ruangan siap dipakai lagi",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onToggleRepairNotif(!prefs.nurseRepairNotif) }) {
                            Icon(
                                imageVector = if (prefs.nurseRepairNotif) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = "Toggle notifikasi alat selesai",
                                tint = if (prefs.nurseRepairNotif) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Simpan Daftar Cadangan Offline",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Tetap bisa cek stok cadangan saat Wi-Fi padam",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (prefs.nurseOfflineCache) c.greenContainer else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onToggleOfflineCache(!prefs.nurseOfflineCache) }
                        ) {
                            Text(
                                text = if (prefs.nurseOfflineCache) "Aktif" else "Nonaktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (prefs.nurseOfflineCache) c.onGreenContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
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
                    NurseLinkRow(Icons.Filled.Language, "Bahasa Aplikasi", prefs.language) { showLanguageSheet = true }
                }
            }

            // Informasi Aplikasi
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Informasi Aplikasi", style = MaterialTheme.typography.titleMedium)
                    NurseLinkRow(Icons.Filled.Info, "Tentang Aplikasi") {
                        infoTitle = "Tentang Aplikasi"
                        infoBody = "MedAsset-CMMS Versi 1.0.0 • RS Medika Sejahtera\n\nAplikasi manajemen dan layanan alat medis untuk perawat ruangan dalam memantau ketersediaan alat cadangan, mengajukan peminjaman darurat, menghubungi Teknisi ATEM secara instan, serta melaporkan kendala alat medis (< 10 detik)."
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NurseLinkRow(Icons.Filled.Settings, "Versi Aplikasi", "1.0.0", showArrow = false) {}
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NurseLinkRow(Icons.AutoMirrored.Filled.HelpOutline, "Panduan Penggunaan") {
                        infoTitle = "Panduan Perawat Ruangan"
                        infoBody = "1. Cek Alat Cadangan\nPeriksa ketersediaan alat medis cadangan di ruangan Anda dan ajukan peminjaman darurat dengan cepat saat alat utama mengalami kendala.\n\n2. Komunikasi Darurat ATEM\nHubungi Teknisi ATEM secara langsung melalui menu Telepon Darurat atau Chat ATEM untuk eskalasi cepat.\n\n3. Laporan Cepat\nCatat laporan lisan kendala alat dari perawat/ruangan ke teknisi dengan mudah."
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    NurseLinkRow(Icons.Filled.PrivacyTip, "Kebijakan Privasi") {
                        infoTitle = "Kebijakan Privasi"
                        infoBody = "Keamanan Data Ruangan & Peminjaman:\nSeluruh data peminjaman alat medis, riwayat komunikasi perawat dengan Teknisi ATEM, serta laporan gangguan ruangan disimpan secara aman dan terisolasi untuk kebutuhan operasional RS Medika Sejahtera."
                    }
                }
            }

            // Logout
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
                    .testTag("nurse_logout_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Keluar Akun", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (showEditSheet) {
        var nameInput by remember { mutableStateOf(prefs.nurseName) }
        var idInput by remember { mutableStateOf(prefs.staffId) }
        var dutyInput by remember { mutableStateOf(prefs.nurseDutyStatus) }

        AppModalSheet(
            title = "Ubah Profil Perawat",
            onDismiss = { showEditSheet = false }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = idInput,
                    onValueChange = { idInput = it },
                    label = { Text("ID Pegawai") },
                    textStyle = MonoSmallStyle,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status Tugas", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Aktif", "Cuti", "Lepas Piket").forEach { option ->
                        val selected = option == dutyInput
                        Surface(
                            shape = CircleShape,
                            color = if (selected) c.greenContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (selected) c.greenSolid else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { dutyInput = option }
                        ) {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) c.onGreenContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showEditSheet = false },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) { Text("Batal") }
                    Button(
                        onClick = {
                            if (nameInput.isNotBlank() && idInput.isNotBlank()) {
                                onUpdateProfile(nameInput.trim(), idInput.trim(), dutyInput)
                                showEditSheet = false
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) { Text("Simpan") }
                }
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
private fun NurseLinkRow(icon: ImageVector, title: String, trailingText: String? = null, showArrow: Boolean = true, onClick: () -> Unit) {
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
            if (showArrow) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}
