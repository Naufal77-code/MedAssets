package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppPreferences
import com.example.data.HospitalOptions
import com.example.data.MedicalAssetEntity
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.OutlinedDropdownField
import com.example.ui.components.SectionCard
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun AjukanPeminjamanAsetScreen(
    asset: MedicalAssetEntity,
    prefs: AppPreferences,
    hasActiveBorrow: Boolean = false,
    onBack: () -> Unit,
    onSubmit: (MedicalAssetEntity, String, String, String, String) -> Unit,
    onCallWarehouse: (String) -> Unit,
    onReturnAsset: ((String) -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val c = MedAssetTheme.colors
    val borrowerText = "${prefs.nurseName} (${prefs.staffId})"
    var destination by rememberSaveable { mutableStateOf(HospitalOptions.borrowDestinations.first()) }
    var duration by rememberSaveable { mutableStateOf(HospitalOptions.borrowDurations.first()) }
    var reason by rememberSaveable {
        mutableStateOf("Pengganti sementara untuk Ventilator AST-001 yang sedang mengalami gangguan sirkuit.")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
    ) {
        ContextualTopBar(
            title = "Ajukan Peminjaman Alat",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Card
            SectionCard(contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AssetThumbnail(
                            categoryKey = asset.categoryKey,
                            contentDescription = asset.name,
                            photoUri = asset.photoUri,
                            size = 64.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = asset.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val isReady = asset.isBackupAvailable && asset.backupUnitsCount > 0 && !hasActiveBorrow
                                Surface(
                                    shape = CircleShape,
                                    color = if (isReady) c.greenContainer else c.blueContainer
                                ) {
                                    Text(
                                        text = if (isReady) "Siap Pakai" else "Dipinjam",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isReady) c.onGreenContainer else c.onBlueContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${asset.code} • ${asset.brand}",
                                style = MonoSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Inventory2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Lokasi Asal: ${asset.backupLocation.ifBlank { asset.room }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = c.blueContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = null,
                                tint = c.onBlueContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Siap pakai • Kalibrasi aktif hingga ${asset.nextCalibration}",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.onBlueContainer
                            )
                        }
                    }
                }
            }

            // Form Card
            SectionCard(contentPadding = PaddingValues(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "Detail Peminjaman Ruangan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Perawat Peminjam",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = borrowerText,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedDropdownField(
                        label = "Ruangan Tujuan *",
                        selectedText = destination,
                        options = HospitalOptions.borrowDestinations,
                        onSelect = { destination = it }
                    )

                    OutlinedDropdownField(
                        label = "Estimasi Durasi Peminjaman",
                        selectedText = duration,
                        options = HospitalOptions.borrowDurations,
                        onSelect = { duration = it }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Alasan / Catatan Klinis",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = reason,
                            onValueChange = { reason = it },
                            minLines = 3,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    Button(
                        onClick = { onSubmit(asset, borrowerText, destination, duration, reason) },
                        enabled = asset.backupUnitsCount > 0,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("submit_borrow_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (asset.backupUnitsCount > 0) "Kirim Pengajuan Peminjaman" else "Stok Cadangan Sedang Kosong",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (hasActiveBorrow && onReturnAsset != null) {
                        OutlinedButton(
                            onClick = {
                                onReturnAsset(asset.code)
                                onBack()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, c.onGreenContainer),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = c.greenContainer,
                                contentColor = c.onGreenContainer
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("return_asset_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = c.onGreenContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Kembalikan Unit Alat Ini",
                                style = MaterialTheme.typography.labelLarge,
                                color = c.onGreenContainer
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onCallWarehouse(asset.backupLocation.ifBlank { asset.room }) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Hubungi ${asset.backupLocation.ifBlank { "Gudang Alat" }}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}
