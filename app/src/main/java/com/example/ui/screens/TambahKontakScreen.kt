package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HospitalOptions
import com.example.data.generateContactInitials
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.OutlinedDropdownField
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme

private val technicianRoleOptions = listOf(
    "Teknisi ATEM",
    "Teknisi ATEM Senior",
    "Koordinator ATEM",
    "Teknisi Kalibrasi",
    "Teknisi Elektromedik"
)

private val shiftOptions = listOf("Shift Pagi", "Shift Siang", "Shift Malam")

/**
 * Layar Tambah Kontak untuk daftar Chat & Telepon.
 * - Jika [isTechnicianTarget] == true  -> dibuka oleh Perawat untuk menambah kontak Teknisi ATEM.
 * - Jika [isTechnicianTarget] == false -> dibuka oleh Teknisi ATEM untuk menambah kontak Perawat / Ruangan.
 */
@Composable
fun TambahKontakScreen(
    isTechnicianTarget: Boolean,
    actorSubtitle: String,
    onBack: () -> Unit,
    onSave: (
        name: String,
        roleOrUnit: String,
        extension: String,
        phone: String,
        shift: String,
        isOnline: Boolean
    ) -> Unit
) {
    val c = MedAssetTheme.colors
    val scrollState = rememberScrollState()
    val unitOptions = HospitalOptions.nurseUnits.map { it.first }

    var name by rememberSaveable { mutableStateOf("") }
    var roleOrUnit by rememberSaveable {
        mutableStateOf(
            if (isTechnicianTarget) technicianRoleOptions.first() else unitOptions.first()
        )
    }
    var phone by rememberSaveable { mutableStateOf("") }
    var extension by rememberSaveable { mutableStateOf("") }
    var shift by rememberSaveable { mutableStateOf(shiftOptions.first()) }
    var isOnline by rememberSaveable { mutableStateOf(true) }

    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var phoneError by rememberSaveable { mutableStateOf<String?>(null) }

    val previewName = name.trim().ifBlank {
        if (isTechnicianTarget) "Nama Teknisi ATEM" else "Nama Perawat Ruangan"
    }
    val previewInitials = if (name.isBlank()) {
        if (isTechnicianTarget) "TA" else "PR"
    } else {
        generateContactInitials(name)
    }
    val previewExt = extension.trim().let { raw ->
        when {
            raw.isEmpty() -> "Ext. -"
            raw.startsWith("Ext", ignoreCase = true) -> raw
            else -> "Ext. $raw"
        }
    }
    val previewPhone = phone.trim().ifBlank { "Nomor telepon belum diisi" }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface
    )

    fun validateAndSubmit() {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val digitCount = cleanPhone.count { it.isDigit() }

        nameError = when {
            cleanName.isEmpty() -> "Nama kontak wajib diisi."
            cleanName.length < 2 -> "Nama terlalu pendek (minimal 2 karakter)."
            else -> null
        }
        phoneError = when {
            cleanPhone.isEmpty() -> "Nomor telepon / HP wajib diisi."
            digitCount < 8 -> "Masukkan minimal 8 digit nomor telepon yang valid."
            else -> null
        }

        if (nameError == null && phoneError == null) {
            onSave(cleanName, roleOrUnit, extension.trim(), cleanPhone, shift, isOnline)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        ContextualTopBar(
            title = "Tambah Kontak",
            subtitle = actorSubtitle,
            leadingIcon = Icons.Filled.PersonAdd,
            showBack = true,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Preview Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = previewInitials,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "$previewName ($roleOrUnit)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$previewExt • $shift",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = previewPhone,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (isOnline) c.greenContainer else MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            text = if (isOnline) "Online" else "Standby",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOnline) c.onGreenContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Section 1: Identitas Kontak
            SectionCard(contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Badge,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isTechnicianTarget) "Identitas Teknisi ATEM" else "Identitas Perawat / Ruangan",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Nama Lengkap *",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                if (nameError != null) nameError = null
                            },
                            placeholder = {
                                Text(
                                    text = if (isTechnicianTarget) "Mis. Dimas Pratama, S.T." else "Mis. Ns. Siti Rahmawati",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            isError = nameError != null,
                            supportingText = nameError?.let { err -> { Text(err) } },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_contact_name")
                        )
                    }

                    OutlinedDropdownField(
                        label = if (isTechnicianTarget) "Jabatan / Spesialisasi" else "Unit / Ruangan",
                        selectedText = roleOrUnit,
                        options = if (isTechnicianTarget) technicianRoleOptions else unitOptions,
                        onSelect = { roleOrUnit = it }
                    )
                }
            }

            // Section 2: Nomor Telepon & Jadwal Piket
            SectionCard(contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Kontak & Jadwal Piket",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Nomor Telepon / HP *",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it
                                if (phoneError != null) phoneError = null
                            },
                            placeholder = {
                                Text("Mis. 0812-3456-7899", style = MaterialTheme.typography.bodyMedium)
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            isError = phoneError != null,
                            supportingText = phoneError?.let { err -> { Text(err) } },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_contact_phone")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Ekstensi Internal RS (Opsional)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = extension,
                            onValueChange = { extension = it },
                            placeholder = {
                                Text(
                                    if (isTechnicianTarget) "Mis. Ext. 207 atau 207" else "Mis. Ext. 112 atau 112",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Dialpad,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = fieldColors,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_contact_ext")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Shift Piket",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            shiftOptions.forEach { option ->
                                SelectablePillChip(
                                    label = option,
                                    selected = shift == option,
                                    onClick = { shift = option },
                                    modifier = Modifier.weight(1f)
                                )
                            }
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
                                text = "Status Online Sekarang",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isOnline) "Siap menerima chat & panggilan darurat" else "Ditandai standby / luar jam piket",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = isOnline,
                            onCheckedChange = { isOnline = it }
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }

        // Sticky Bottom Action Bar
        Surface(
            color = c.surfaceCard,
            tonalElevation = 2.dp,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(0.38f)
                            .height(48.dp)
                    ) {
                        Text("Batal")
                    }
                    Button(
                        onClick = { validateAndSubmit() },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(0.62f)
                            .height(48.dp)
                            .testTag("btn_save_contact")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Simpan Kontak")
                    }
                }
            }
        }
    }
}
