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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BorrowRequestEntity
import com.example.data.MedicalAssetEntity
import com.example.ui.components.AssetThumbnail
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.SectionCard
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme

@Composable
fun DaftarAsetCadanganScreen(
    assets: List<MedicalAssetEntity>,
    borrowRequests: List<BorrowRequestEntity>,
    onBack: () -> Unit,
    onCallAtem: () -> Unit,
    onCallRoom: (String) -> Unit,
    onBorrow: (String) -> Unit,
    onReturn: (String) -> Unit = {}
) {
    val c = MedAssetTheme.colors
    var query by rememberSaveable { mutableStateOf("") }
    var selectedRoom by rememberSaveable { mutableStateOf("semua") }

    val filtered = remember(assets, borrowRequests, query, selectedRoom) {
        assets.filter { it.backupLocation.isNotBlank() || it.isBackupAvailable }.filter { asset ->
            val roomKey = asset.room.lowercase()
            val matchesRoom = when (selectedRoom) {
                "semua" -> true
                "igd" -> roomKey.contains("igd")
                "rawat-inap" -> roomKey.contains("rawat")
                "poli" -> roomKey.contains("poli")
                else -> true
            }
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                asset.name.lowercase().contains(q) ||
                asset.room.lowercase().contains(q) ||
                asset.backupLocation.lowercase().contains(q) ||
                asset.code.lowercase().contains(q)
            matchesRoom && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Alat Cadangan",
            onBack = onBack,
            trailing = {
                Surface(
                    shape = CircleShape,
                    color = c.heroTeal,
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .height(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCallAtem)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = null,
                            tint = c.onHero,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Teknisi ATEM",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.onHero
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = {
                        Text(
                            "Cari alat atau ruangan (misal: Ventilator, IGD...)",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = c.surfaceCard,
                        unfocusedContainerColor = c.surfaceCard
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("backup_search_input")
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "semua" to "Semua",
                        "igd" to "IGD",
                        "rawat-inap" to "Rawat Inap",
                        "poli" to "Poli"
                    ).forEach { (key, label) ->
                        SelectablePillChip(
                            label = label,
                            selected = selectedRoom == key,
                            onClick = { selectedRoom = key }
                        )
                    }
                }
            }

            items(filtered, key = { it.code }) { asset ->
                val hasActiveBorrow = borrowRequests.any { it.assetCode == asset.code }
                val isAvailable = asset.backupUnitsCount > 0 && !hasActiveBorrow
                val callLabel = when {
                    asset.room.contains("IGD", ignoreCase = true) -> "Hubungi IGD"
                    asset.room.contains("Poli", ignoreCase = true) -> "Hubungi Poli"
                    else -> "Hubungi Ruang"
                }
                SectionCard(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isAvailable) "${asset.backupLocation.ifBlank { asset.room }} • ${asset.backupUnitsCount} unit siap"
                                        else "${asset.backupLocation.ifBlank { asset.room }} • Dipinjam Ruangan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = if (isAvailable) c.onGreenContainer else c.blueContainer
                            ) {
                                Text(
                                    text = if (isAvailable) "Siap Pakai" else "Dipinjam",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isAvailable) Color.White else c.onBlueContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onCallRoom(asset.backupLocation.ifBlank { asset.room }) },
                                shape = CircleShape,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Call,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = callLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                            if (isAvailable) {
                                Button(
                                    onClick = { onBorrow(asset.code) },
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("borrow_btn_${asset.code.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.SwapHoriz,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Pinjam Unit",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { onReturn(asset.code) },
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, c.onGreenContainer),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = c.greenContainer,
                                        contentColor = c.onGreenContainer
                                    ),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .testTag("return_btn_${asset.code.lowercase()}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = c.onGreenContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Kembalikan",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = c.onGreenContainer,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tidak ada alat cadangan sesuai filter permintaan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
