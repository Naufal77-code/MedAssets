package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AssetStatus
import com.example.data.HospitalOptions
import com.example.data.MedicalAssetEntity
import com.example.data.computeEmScore
import com.example.data.computeRiskLevel
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.OutlinedDropdownField
import com.example.ui.components.RiskEmBadge
import com.example.ui.components.SectionCard
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle
import com.example.ui.theme.MonoTitleStyle
import kotlin.random.Random

@Composable
fun TambahAsetScreen(
    existingCount: Int,
    onBack: () -> Unit,
    onSave: (MedicalAssetEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    val c = MedAssetTheme.colors
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf(String.format("AST-%03d", existingCount + 1)) }
    var brand by remember { mutableStateOf("") }
    var serialNumber by remember { mutableStateOf("") }
    var serialError by remember { mutableStateOf(false) }
    var year by remember { mutableStateOf("2026") }
    var room by remember { mutableStateOf("ICU") }

    var fScore by remember { mutableIntStateOf(7) }
    var rScore by remember { mutableIntStateOf(4) }
    var mScore by remember { mutableIntStateOf(3) }

    val emScore = computeEmScore(fScore, rScore, mScore)
    val riskLevel = computeRiskLevel(emScore)
    val frequencyLabel = "${riskLevel.pmIntervalMonths} bulan sekali"

    var nextPmDate by remember { mutableStateOf("03/07/2027") }
    var reminderEnabled by remember { mutableStateOf(true) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedPhotoUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Tambah Aset",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Photo Picker Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.surfaceCard)
                    .border(
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .testTag("add_asset_photo_picker"),
                contentAlignment = Alignment.Center
            ) {
                if (pickedPhotoUri != null) {
                    AsyncImage(
                        model = pickedPhotoUri,
                        contentDescription = "Foto alat dipilih",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddAPhoto,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "Tambah Foto Alat",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Ketuk untuk memilih dari galeri perangkat",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Card 1: Informasi Dasar Aset
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Informasi Dasar Aset",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama Alat Medis") },
                        placeholder = { Text("Misal: Syringe Pump Terumo") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_asset_name_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = code,
                            onValueChange = { code = it.uppercase() },
                            label = { Text("Kode Aset") },
                            textStyle = MonoSmallStyle,
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val nextNum = existingCount + Random.nextInt(1, 90)
                                code = String.format("AST-%03d", nextNum)
                            },
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Autorenew,
                                contentDescription = "Buat kode aset otomatis",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Merek / Pabrikan") },
                        placeholder = { Text("Misal: Dräger, Mindray, GE") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = serialNumber,
                        onValueChange = {
                            serialNumber = it
                            if (serialError && it.isNotBlank()) serialError = false
                        },
                        label = { Text("Nomor Seri *") },
                        placeholder = { Text("Misal: SN-MD-2026-0812") },
                        textStyle = MonoSmallStyle,
                        isError = serialError,
                        supportingText = if (serialError) {
                            { Text("Nomor seri wajib diisi.", color = c.onRedContainer) }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_asset_serial_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedDropdownField(
                            label = "Tahun Pengadaan",
                            selectedText = year,
                            options = HospitalOptions.years,
                            onSelect = { year = it },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedDropdownField(
                            label = "Lokasi Ruangan",
                            selectedText = room,
                            options = HospitalOptions.units,
                            onSelect = { room = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Card 2: Klasifikasi Alat (SPK)
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Klasifikasi Alat",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedDropdownField(
                        label = "F — Fungsi Alat (1–10)",
                        selectedText = HospitalOptions.fOptions.firstOrNull { it.first == fScore }?.second ?: "$fScore",
                        options = HospitalOptions.fOptions.map { it.second },
                        onSelect = { chosen ->
                            fScore = HospitalOptions.fOptions.firstOrNull { it.second == chosen }?.first ?: fScore
                        }
                    )

                    OutlinedDropdownField(
                        label = "R — Risiko Fisik (1–5)",
                        selectedText = HospitalOptions.rOptions.firstOrNull { it.first == rScore }?.second ?: "$rScore",
                        options = HospitalOptions.rOptions.map { it.second },
                        onSelect = { chosen ->
                            rScore = HospitalOptions.rOptions.firstOrNull { it.second == chosen }?.first ?: rScore
                        }
                    )

                    OutlinedDropdownField(
                        label = "M — Persyaratan Pemeliharaan (1–5)",
                        selectedText = HospitalOptions.mOptions.firstOrNull { it.first == mScore }?.second ?: "$mScore",
                        options = HospitalOptions.mOptions.map { it.second },
                        onSelect = { chosen ->
                            mScore = HospitalOptions.mOptions.firstOrNull { it.second == chosen }?.first ?: mScore
                        }
                    )

                    // Live SPK Preview
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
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
                                Text(
                                    text = "Pratinjau Klasifikasi SPK",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                RiskEmBadge(
                                    riskLevel = riskLevel,
                                    emScore = emScore,
                                    textOverride = riskLevel.priorityCode
                                )
                            }
                            Text(
                                text = "EM $emScore ($fScore + $rScore + $mScore) • ${riskLevel.label}",
                                style = MonoTitleStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Interval pemeliharaan preventif otomatis: setiap ${riskLevel.pmIntervalMonths} bulan sekali (rumus KARS/JCI: EM = F + R + M).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // Card 3: Jadwal Pemeliharaan
            SectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Jadwal Pemeliharaan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedDropdownField(
                        label = "Frekuensi Pemeliharaan (Otomatis)",
                        selectedText = frequencyLabel,
                        options = listOf("3 bulan sekali", "6 bulan sekali", "12 bulan sekali"),
                        onSelect = { /* synced to EM score */ },
                        useContainerFill = true
                    )

                    OutlinedTextField(
                        value = nextPmDate,
                        onValueChange = { nextPmDate = it },
                        label = { Text("Tanggal PM Berikutnya") },
                        textStyle = MonoSmallStyle,
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pengingat Pemeliharaan",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Kirim notifikasi 14 hari sebelum jatuh tempo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { reminderEnabled = it }
                        )
                    }
                }
            }

            // Buttons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (serialNumber.isBlank()) {
                            serialError = true
                            return@Button
                        }
                        val resolvedCategory = when {
                            name.lowercase().contains("vent") -> "ventilator"
                            name.lowercase().contains("infus") || name.lowercase().contains("syringe") -> "infusion"
                            name.lowercase().contains("defib") -> "defibrillator"
                            name.lowercase().contains("ecg") || name.lowercase().contains("ekg") -> "ecg"
                            else -> "monitor"
                        }
                        val newEntity = MedicalAssetEntity(
                            code = code.trim().ifEmpty { String.format("AST-%03d", existingCount + 1) },
                            name = name.trim().ifEmpty { "Alat Medis Baru" },
                            categoryKey = resolvedCategory,
                            serialNumber = serialNumber.trim(),
                            brand = brand.trim().ifEmpty { "Mindray" },
                            procurementYear = year,
                            room = room,
                            roomDetail = "$room • Terdaftar Baru",
                            assetValue = "Rp 85 Jt",
                            status = AssetStatus.LAYAK.name,
                            fScore = fScore,
                            rScore = rScore,
                            mScore = mScore,
                            lastCalibration = "18/12/2026",
                            nextCalibration = nextPmDate.trim().ifEmpty { "03/07/2027" },
                            certificateNumber = "CAL-2026-${Random.nextInt(1000, 9999)}",
                            pmFrequencyMonths = riskLevel.pmIntervalMonths,
                            reminderEnabled = reminderEnabled,
                            photoUri = pickedPhotoUri
                        )
                        onSave(newEntity)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("add_asset_save_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Simpan Aset", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Batal", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
