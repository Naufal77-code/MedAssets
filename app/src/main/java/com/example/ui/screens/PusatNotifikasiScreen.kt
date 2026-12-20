package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentLate
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppNotificationEntity
import com.example.ui.components.ContextualTopBar
import com.example.ui.components.SelectablePillChip
import com.example.ui.theme.MedAssetTheme
import com.example.ui.theme.MonoSmallStyle

@Composable
fun PusatNotifikasiScreen(
    notifications: List<AppNotificationEntity>,
    roleSubtitle: String = "Admin IPSRS",
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationAction: (AppNotificationEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    val c = MedAssetTheme.colors
    var selectedCategory by rememberSaveable { mutableStateOf("Semua") }

    val isNurse = roleSubtitle.contains("Perawat", ignoreCase = true) ||
        roleSubtitle.contains("ICU", ignoreCase = true) ||
        roleSubtitle.contains("Unit", ignoreCase = true)

    val actualNotifications = remember(notifications, isNurse) {
        if (isNurse) {
            notifications.filter { it.category != "audit" }
        } else {
            notifications
        }
    }

    val unreadCount = actualNotifications.count { !it.isRead }

    val filtered = remember(actualNotifications, selectedCategory, isNurse) {
        if (isNurse) {
            when (selectedCategory) {
                "Peminjaman" -> actualNotifications.filter { it.category == "inventaris" }
                "Eskalasi" -> actualNotifications.filter { it.category == "eskalasi" }
                "Kalibrasi" -> actualNotifications.filter { it.category == "kalibrasi" }
                else -> actualNotifications
            }
        } else {
            when (selectedCategory) {
                "Audit KARS" -> actualNotifications.filter { it.category == "audit" }
                "Kalibrasi" -> actualNotifications.filter { it.category == "kalibrasi" }
                "Eskalasi" -> actualNotifications.filter { it.category == "eskalasi" }
                else -> actualNotifications
            }
        }
    }

    val todayList = filtered.filter { it.section == "today" }
    val earlierList = filtered.filter { it.section != "today" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualTopBar(
            title = "Pusat Notifikasi",
            subtitle = roleSubtitle,
            onBack = onBack,
            trailing = {
                TextButton(
                    onClick = onMarkAllRead,
                    modifier = Modifier.testTag("notifications_mark_all_read")
                ) {
                    Text(
                        text = "Tandai Dibaca",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        Surface(color = c.surfaceCard, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SelectablePillChip(
                        label = "Semua (${actualNotifications.size})",
                        selected = selectedCategory == "Semua",
                        onClick = { selectedCategory = "Semua" }
                    )
                    if (isNurse) {
                        SelectablePillChip(
                            label = "Peminjaman",
                            selected = selectedCategory == "Peminjaman",
                            onClick = { selectedCategory = "Peminjaman" }
                        )
                        SelectablePillChip(
                            label = "Eskalasi",
                            selected = selectedCategory == "Eskalasi",
                            onClick = { selectedCategory = "Eskalasi" }
                        )
                        SelectablePillChip(
                            label = "Kalibrasi",
                            selected = selectedCategory == "Kalibrasi",
                            onClick = { selectedCategory = "Kalibrasi" }
                        )
                    } else {
                        SelectablePillChip(
                            label = "Audit KARS",
                            selected = selectedCategory == "Audit KARS",
                            onClick = { selectedCategory = "Audit KARS" }
                        )
                        SelectablePillChip(
                            label = "Kalibrasi",
                            selected = selectedCategory == "Kalibrasi",
                            onClick = { selectedCategory = "Kalibrasi" }
                        )
                        SelectablePillChip(
                            label = "Eskalasi",
                            selected = selectedCategory == "Eskalasi",
                            onClick = { selectedCategory = "Eskalasi" }
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (todayList.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hari Ini",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (unreadCount > 0) {
                            Surface(shape = CircleShape, color = c.redContainer) {
                                Text(
                                    text = "$unreadCount belum dibaca",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.onRedContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                items(todayList, key = { it.id }) { item ->
                    NotificationCard(item = item, onClick = { onNotificationAction(item) })
                }
            }

            if (earlierList.isNotEmpty()) {
                item {
                    Text(
                        text = "Sebelumnya",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(earlierList, key = { it.id }) { item ->
                    NotificationCard(item = item, onClick = { onNotificationAction(item) })
                }
            }

            if (todayList.isEmpty() && earlierList.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = c.surfaceCard,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Belum ada notifikasi di kategori ini",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Notifikasi peminjaman, eskalasi, dan pengingat kalibrasi akan muncul otomatis di sini.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    item: AppNotificationEntity,
    onClick: () -> Unit
) {
    val c = MedAssetTheme.colors
    val (icon, boxBg, boxFg) = when (item.category) {
        "eskalasi" -> Triple(Icons.Filled.AssignmentLate, c.redContainer, c.onRedContainer)
        "kalibrasi" -> Triple(Icons.Filled.EventAvailable, c.yellowContainer, c.onYellowContainer)
        "audit" -> Triple(Icons.Filled.VerifiedUser, c.blueContainer, c.onBlueContainer)
        else -> Triple(Icons.Filled.Inventory2, c.greenContainer, c.onGreenContainer)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (!item.isRead) c.surfaceCard else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
        border = BorderStroke(
            if (!item.isRead) 1.2.dp else 1.dp,
            if (!item.isRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(boxBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = boxFg, modifier = Modifier.size(20.dp))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = CircleShape, color = boxBg) {
                        Text(
                            text = item.badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = boxFg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.timeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!item.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(c.redSolid)
                            )
                        }
                    }
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = item.subtitleMono,
                    style = MonoSmallStyle,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (!item.actionLabel.isNullOrBlank()) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        onClick = onClick,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text(
                            text = item.actionLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
