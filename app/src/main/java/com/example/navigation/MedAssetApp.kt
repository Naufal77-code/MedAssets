package com.example.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.core.content.ContextCompat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.UserRole
import com.example.data.activeRepairQueue
import com.example.data.defaultNurseContacts
import com.example.data.defaultTechnicians
import com.example.ui.components.BottomNavTab
import com.example.ui.components.FloatingToastBanner
import com.example.ui.components.MedAssetBottomBar
import com.example.ui.screens.PanggilanAktifScreen
import com.example.ui.screens.PanggilanKeluarScreen
import com.example.ui.screens.PanggilanMasukScreen
import com.example.ui.screens.TambahAsetScreen
import com.example.ui.screens.DaftarAsetAdminScreen
import com.example.ui.screens.BerandaAdminScreen
import com.example.ui.screens.PengaturanAdminScreen
import com.example.ui.screens.DetailAsetScreen
import com.example.ui.screens.EksporLaporanAuditScreen
import com.example.ui.screens.DaftarAsetCadanganScreen
import com.example.ui.screens.AjukanPeminjamanAsetScreen
import com.example.ui.screens.DaftarChatPerawatTeknisiScreen
import com.example.ui.screens.DaftarChatTeleponScreen
import com.example.ui.screens.ObrolanChatScreen
import com.example.ui.screens.TambahKontakScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.RiwayatPemeliharaanScreen
import com.example.ui.screens.PusatNotifikasiScreen
import com.example.ui.screens.BerandaPerawatScreen
import com.example.ui.screens.PengaturanPerawatScreen
import com.example.ui.screens.CatatLaporanTeleponScreen
import com.example.ui.screens.JadwalPemeliharaanScreen
import com.example.ui.screens.CatatPemeliharaanScreen
import com.example.ui.screens.AntreanSpkScreen
import com.example.ui.screens.DetailAsetTeknisiScreen
import com.example.ui.screens.DaftarAsetTeknisiScreen
import com.example.ui.screens.EditProfilTeknisiScreen
import com.example.ui.screens.BerandaTeknisiScreen
import com.example.ui.screens.PengaturanTeknisiScreen
import com.example.ui.state.MedAssetViewModel
import com.example.worker.CalibrationWorkScheduler
import kotlinx.coroutines.delay

object Routes {
    const val LOGIN = "login"

    // Nurse
    const val NURSE_HOME = "nurse_home"
    const val NURSE_BACKUP = "nurse_backup"
    const val BORROW = "borrow/{assetCode}"
    const val NURSE_CHAT_LIST = "nurse_chat_list"
    const val NURSE_ADD_CONTACT = "nurse_add_contact"
    const val CHAT_THREAD = "chat_thread/{techId}"
    const val OUTGOING_CALL = "outgoing_call"
    const val INCOMING_CALL = "incoming_call"
    const val ACTIVE_CALL = "active_call"
    const val NURSE_NOTIFICATIONS = "nurse_notifications"
    const val NURSE_SETTINGS = "nurse_settings"

    // Admin IPSRS
    const val ADMIN_HOME = "admin_home"
    const val ADMIN_ASSETS = "admin_assets?filter={filter}"
    const val ASSET_DETAIL = "asset_detail/{assetCode}"
    const val ADD_ASSET = "add_asset"
    const val ADMIN_EXPORT = "admin_export"
    const val ADMIN_NOTIFICATIONS = "admin_notifications"
    const val ADMIN_SETTINGS = "admin_settings"

    // Technician
    const val TECH_HOME = "tech_home"
    const val TECH_ASSETS = "tech_assets?filter={filter}"
    const val TECH_PHONE_REPORT = "tech_phone_report"
    const val TECH_SETTINGS = "tech_settings"
    const val TECH_EDIT_PROFILE = "tech_edit_profile"
    const val TECH_SPK_QUEUE = "tech_spk_queue"
    const val TECH_ASSET_DETAIL = "tech_asset_detail/{assetCode}"
    const val TECH_PM_SCHEDULE = "tech_pm_schedule"
    const val TECH_RECORD_MAINT = "tech_record_maintenance/{assetCode}"
    const val TECH_HISTORY = "tech_history/{assetCode}"
    const val TECH_CHAT_LIST = "tech_chat_list"
    const val TECH_ADD_CONTACT = "tech_add_contact"
    const val TECH_CHAT_THREAD = "tech_chat_thread/{nurseId}"
    const val TECH_OUTGOING_CALL = "tech_outgoing_call"
    const val TECH_INCOMING_CALL = "tech_incoming_call"
    const val TECH_ACTIVE_CALL = "tech_active_call"
    const val TECH_NOTIFICATIONS = "tech_notifications"

    fun borrowRoute(assetCode: String) = "borrow/$assetCode"
    fun chatThreadRoute(techId: String) = "chat_thread/$techId"
    fun techChatThreadRoute(nurseId: String) = "tech_chat_thread/$nurseId"
    fun adminAssetsRoute(filter: String? = null) =
        if (filter.isNullOrBlank()) "admin_assets?filter=Semua" else "admin_assets?filter=$filter"
    fun assetDetailRoute(assetCode: String) = "asset_detail/$assetCode"
    fun techAssetsRoute(filter: String? = null) =
        if (filter.isNullOrBlank()) "tech_assets?filter=Semua" else "tech_assets?filter=$filter"
    fun techAssetDetailRoute(assetCode: String) = "tech_asset_detail/$assetCode"
    fun techRecordMaintRoute(assetCode: String) = "tech_record_maintenance/$assetCode"
    fun techHistoryRoute(assetCode: String) = "tech_history/$assetCode"
}

private val nurseTabs = listOf(
    BottomNavTab(Routes.NURSE_HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(Routes.NURSE_BACKUP, "Cadangan", Icons.Filled.Inventory2, Icons.Outlined.Inventory2),
    BottomNavTab(Routes.NURSE_CHAT_LIST, "Chat", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
    BottomNavTab(Routes.NURSE_SETTINGS, "Pengaturan", Icons.Filled.Settings, Icons.Outlined.Settings),
)

private val adminTabs = listOf(
    BottomNavTab(Routes.ADMIN_HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab("admin_assets?filter={filter}", "Aset", Icons.Filled.MonitorHeart, Icons.Outlined.MonitorHeart),
    BottomNavTab(Routes.ADMIN_EXPORT, "Ekspor", Icons.Filled.Download, Icons.Outlined.Download),
    BottomNavTab(Routes.ADMIN_SETTINGS, "Pengaturan", Icons.Filled.Settings, Icons.Outlined.Settings),
)

private val techTabs = listOf(
    BottomNavTab(Routes.TECH_HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(Routes.TECH_ASSETS, "Aset", Icons.Filled.MonitorHeart, Icons.Outlined.MonitorHeart),
    BottomNavTab(Routes.TECH_PHONE_REPORT, "Lapor", Icons.Filled.Warning, Icons.Outlined.Warning),
    BottomNavTab(Routes.TECH_CHAT_LIST, "Chat", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
    BottomNavTab(Routes.TECH_SETTINGS, "Pengaturan", Icons.Filled.Settings, Icons.Outlined.Settings),
)

@Composable
fun MedAssetApp(viewModel: MedAssetViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()

    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val messages by viewModel.allMessages.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val borrowRequests by viewModel.borrowRequests.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val technicians by viewModel.technicians.collectAsStateWithLifecycle()
    val nurseContacts by viewModel.nurseContacts.collectAsStateWithLifecycle()

    val unreadNotifications = remember(notifications) { notifications.count { !it.isRead } }
    val nurseUnreadNotifications = remember(notifications) {
        notifications.count { !it.isRead && (it.category == "inventaris" || it.category == "eskalasi") }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            CalibrationWorkScheduler.runImmediateCheck(context)
        }
    }

    LaunchedEffect(prefs.isLoggedIn) {
        if (prefs.isLoggedIn && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            toastMessage = msg
            delay(2400L)
            if (toastMessage == msg) {
                toastMessage = null
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showNurseBottomBar = prefs.role == UserRole.PERAWAT && currentRoute in setOf(
        Routes.NURSE_HOME,
        Routes.NURSE_BACKUP,
        Routes.NURSE_CHAT_LIST,
        Routes.NURSE_SETTINGS
    )
    val showAdminBottomBar = prefs.role == UserRole.ADMIN_IPSRS && currentRoute in setOf(
        Routes.ADMIN_HOME,
        Routes.ADMIN_ASSETS,
        Routes.ADMIN_EXPORT,
        Routes.ADMIN_SETTINGS
    )
    val showTechBottomBar = prefs.role == UserRole.TEKNISI_ATEM && currentRoute in setOf(
        Routes.TECH_HOME,
        Routes.TECH_ASSETS,
        Routes.TECH_PHONE_REPORT,
        Routes.TECH_CHAT_LIST,
        Routes.TECH_SETTINGS
    )

    val startDestination = remember {
        when {
            !prefs.isLoggedIn -> Routes.LOGIN
            prefs.role == UserRole.ADMIN_IPSRS -> Routes.ADMIN_HOME
            prefs.role == UserRole.TEKNISI_ATEM -> Routes.TECH_HOME
            else -> Routes.NURSE_HOME
        }
    }

    val isFullScreenEdgeRoute = currentRoute == Routes.LOGIN ||
        currentRoute == Routes.OUTGOING_CALL ||
        currentRoute == Routes.INCOMING_CALL ||
        currentRoute == Routes.ACTIVE_CALL ||
        currentRoute == Routes.TECH_OUTGOING_CALL ||
        currentRoute == Routes.TECH_INCOMING_CALL ||
        currentRoute == Routes.TECH_ACTIVE_CALL

    fun navigateBottomTab(homeRoute: String, targetRoute: String) {
        if (targetRoute == homeRoute) {
            val popped = navController.popBackStack(homeRoute, inclusive = false)
            if (!popped) {
                navController.navigate(homeRoute) {
                    launchSingleTop = true
                }
            }
        } else {
            navController.navigate(targetRoute) {
                popUpTo(homeRoute) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                when {
                    showNurseBottomBar -> {
                        MedAssetBottomBar(
                            tabs = nurseTabs,
                            currentRoute = currentRoute ?: Routes.NURSE_HOME,
                            onSelect = { target ->
                                navigateBottomTab(Routes.NURSE_HOME, target)
                            }
                        )
                    }
                    showAdminBottomBar -> {
                        MedAssetBottomBar(
                            tabs = adminTabs,
                            currentRoute = currentRoute ?: Routes.ADMIN_HOME,
                            onSelect = { target ->
                                val actualTarget = if (target == Routes.ADMIN_ASSETS) {
                                    Routes.adminAssetsRoute("Semua")
                                } else {
                                    target
                                }
                                navigateBottomTab(Routes.ADMIN_HOME, actualTarget)
                            }
                        )
                    }
                    showTechBottomBar -> {
                        MedAssetBottomBar(
                            tabs = techTabs,
                            currentRoute = currentRoute ?: Routes.TECH_HOME,
                            onSelect = { target ->
                                val actualTarget = if (target == Routes.TECH_ASSETS) {
                                    Routes.techAssetsRoute("Semua")
                                } else {
                                    target
                                }
                                navigateBottomTab(Routes.TECH_HOME, actualTarget)
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            val contentModifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .let { mod ->
                    when {
                        isFullScreenEdgeRoute -> mod
                        !showNurseBottomBar && !showAdminBottomBar && !showTechBottomBar ->
                            mod
                                .windowInsetsPadding(WindowInsets.statusBars)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        else -> mod.windowInsetsPadding(WindowInsets.statusBars)
                    }
                }

            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = contentModifier
            ) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        initialRole = prefs.role,
                        onLogin = { role, staffId ->
                            viewModel.login(role, staffId) { loggedInRole ->
                                val dest = when (loggedInRole) {
                                    UserRole.ADMIN_IPSRS -> Routes.ADMIN_HOME
                                    UserRole.TEKNISI_ATEM -> Routes.TECH_HOME
                                    UserRole.PERAWAT -> Routes.NURSE_HOME
                                }
                                navController.navigate(dest) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        onShowMessage = viewModel::showToast
                    )
                }

                // === NURSE FLOW ===
                composable(Routes.NURSE_HOME) {
                    BerandaPerawatScreen(
                        prefs = prefs,
                        assets = assets,
                        borrowRequests = borrowRequests,
                        unreadNotifications = nurseUnreadNotifications,
                        onCallAtem = {
                            viewModel.startCall(technicians.firstOrNull() ?: defaultTechnicians.first())
                            navController.navigate(Routes.OUTGOING_CALL)
                        },
                        onChatAtem = {
                            navController.navigate(Routes.chatThreadRoute(defaultTechnicians.first().id))
                        },
                        onOpenHistory = {
                            navigateBottomTab(Routes.NURSE_HOME, Routes.NURSE_CHAT_LIST)
                        },
                        onOpenBackupDetail = { code ->
                            navController.navigate(Routes.borrowRoute(code))
                        },
                        onOpenNotifications = {
                            navController.navigate(Routes.NURSE_NOTIFICATIONS)
                        },
                        onOpenSettings = {
                            navController.navigate(Routes.NURSE_SETTINGS) {
                                popUpTo(Routes.NURSE_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onShowMessage = viewModel::showToast
                    )
                }

                composable(Routes.NURSE_BACKUP) {
                    DaftarAsetCadanganScreen(
                        assets = assets,
                        borrowRequests = borrowRequests,
                        onBack = {
                            navController.navigate(Routes.NURSE_HOME) {
                                popUpTo(Routes.NURSE_HOME) { inclusive = true }
                            }
                        },
                        onCallAtem = {
                            viewModel.startCall(technicians.firstOrNull() ?: defaultTechnicians.first())
                            navController.navigate(Routes.OUTGOING_CALL)
                        },
                        onCallRoom = { room ->
                            viewModel.startRoomCall(room, assetLabel = "Alat Cadangan $room")
                            viewModel.dialPhoneNumber(context, "0215550204")
                            navController.navigate(Routes.OUTGOING_CALL)
                        },
                        onBorrow = { code ->
                            navController.navigate(Routes.borrowRoute(code))
                        },
                        onReturn = viewModel::returnBorrowedAsset
                    )
                }

                composable(
                    route = Routes.BORROW,
                    arguments = listOf(navArgument("assetCode") { type = NavType.StringType })
                ) { entry ->
                    val code = entry.arguments?.getString("assetCode") ?: ""
                    val asset = assets.firstOrNull { it.code == code }
                        ?: assets.firstOrNull { it.isBackupAvailable }
                        ?: assets.firstOrNull()
                    if (asset != null) {
                        val hasActiveBorrow = borrowRequests.any { it.assetCode == asset.code }
                        AjukanPeminjamanAsetScreen(
                            asset = asset,
                            prefs = prefs,
                            hasActiveBorrow = hasActiveBorrow,
                            onBack = { navController.popBackStack() },
                            onSubmit = { target, borrower, dest, duration, reason ->
                                viewModel.submitBorrowRequest(target, borrower, dest, duration, reason)
                                navController.popBackStack()
                            },
                            onCallWarehouse = { location ->
                                viewModel.startRoomCall(location, assetLabel = "Gudang Alat ${asset.name}")
                                viewModel.dialPhoneNumber(context, "0215550204")
                                navController.navigate(Routes.OUTGOING_CALL)
                            },
                            onReturnAsset = viewModel::returnBorrowedAsset
                        )
                    }
                }

                composable(Routes.NURSE_CHAT_LIST) {
                    DaftarChatTeleponScreen(
                        messages = messages,
                        callLogs = callLogs,
                        unitSubtitle = prefs.nurseUnit,
                        technicians = technicians,
                        showBackButton = true,
                        onBack = {
                            navigateBottomTab(Routes.NURSE_HOME, Routes.NURSE_HOME)
                        },
                        onOpenThread = { tech ->
                            navController.navigate(Routes.chatThreadRoute(tech.id))
                        },
                        onStartCall = { tech ->
                            viewModel.startCall(tech)
                            navController.navigate(Routes.OUTGOING_CALL)
                        },
                        onSimulateIncomingCall = { tech ->
                            val priorityAsset = assets.activeRepairQueue().firstOrNull()
                            viewModel.startIncomingCallFromTechnician(
                                technician = tech,
                                assetLabel = priorityAsset?.let { "${it.name} • ${it.code} (${it.room})" }
                                    ?: "Ventilator • AST-001 (ICU)"
                            )
                            navController.navigate(Routes.INCOMING_CALL)
                        },
                        onAddContact = {
                            navController.navigate(Routes.NURSE_ADD_CONTACT)
                        },
                        onClearChat = viewModel::clearChatHistory,
                        onDeleteCallLog = viewModel::deleteCallLog
                    )
                }

                composable(Routes.NURSE_ADD_CONTACT) {
                    TambahKontakScreen(
                        isTechnicianTarget = true,
                        actorSubtitle = "Tambah Teknisi ATEM • Perawat ${prefs.nurseUnit}",
                        onBack = { navController.popBackStack() },
                        onSave = { name, roleLabel, ext, phone, shift, isOnline ->
                            viewModel.addTechnicianContact(name, roleLabel, ext, phone, shift, isOnline)
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = Routes.CHAT_THREAD,
                    arguments = listOf(navArgument("techId") { type = NavType.StringType })
                ) { entry ->
                    val techId = entry.arguments?.getString("techId") ?: technicians.firstOrNull()?.id ?: defaultTechnicians.first().id
                    val technician = technicians.firstOrNull { it.id == techId }
                        ?: technicians.firstOrNull()
                        ?: defaultTechnicians.first()
                    val threadMessages by viewModel.observeMessagesForTechnician(technician.id)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    LaunchedEffect(technician.id) {
                        viewModel.markThreadRead(technician.id)
                    }

                    val linkedAsset = remember(threadMessages, assets) {
                        val lastTag = threadMessages.lastOrNull { it.assetTag.isNotBlank() }?.assetTag
                        assets.firstOrNull { it.code == lastTag }
                            ?: assets.activeRepairQueue().firstOrNull()
                            ?: assets.firstOrNull()
                    }

                    ObrolanChatScreen(
                        technician = technician,
                        messages = threadMessages,
                        isTechnicianMode = false,
                        nurseName = prefs.nurseName,
                        nurseUnit = prefs.nurseUnit,
                        linkedAsset = linkedAsset,
                        onBack = { navController.popBackStack() },
                        onCall = {
                            viewModel.startCall(
                                technician = technician,
                                assetLabel = linkedAsset?.let { "${it.name} • ${it.code} (${it.room})" }
                                    ?: "Ventilator • AST-001 (ICU)"
                            )
                            navController.navigate(Routes.OUTGOING_CALL)
                        },
                        onSendMessage = { text, photoUri ->
                            viewModel.sendChatMessage(
                                technicianId = technician.id,
                                text = text,
                                photoUri = photoUri,
                                assetTag = linkedAsset?.code
                            )
                        },
                        onDeleteMessage = viewModel::deleteMessage,
                        onEditMessage = viewModel::editMessage,
                        onShowMessage = viewModel::showToast
                    )
                }

                composable(Routes.NURSE_NOTIFICATIONS) {
                    PusatNotifikasiScreen(
                        notifications = notifications,
                        roleSubtitle = "Perawat ${prefs.nurseUnit}",
                        onBack = { navController.popBackStack() },
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onNotificationAction = { item ->
                            viewModel.markNotificationRead(item.id)
                            when {
                                item.category == "inventaris" && !item.targetAssetCode.isNullOrBlank() ->
                                    navController.navigate(Routes.borrowRoute(item.targetAssetCode))
                                item.category == "eskalasi" ->
                                    navController.navigate(Routes.chatThreadRoute(defaultTechnicians.first().id))
                                else -> viewModel.showToast("${item.title} sudah ditandai dibaca")
                            }
                        }
                    )
                }

                composable(Routes.OUTGOING_CALL) {
                    PanggilanKeluarScreen(
                        callState = activeCall,
                        onCancelCall = {
                            viewModel.cancelOutgoingCall()
                            navController.popBackStack()
                        },
                        onConnected = {
                            viewModel.connectActiveCall()
                            navController.navigate(Routes.ACTIVE_CALL) {
                                popUpTo(Routes.OUTGOING_CALL) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onOpenChat = {
                            navController.navigate(Routes.chatThreadRoute(activeCall.technician.id)) {
                                launchSingleTop = true
                            }
                        },
                        onToggleMute = viewModel::toggleMute,
                        onToggleSpeaker = viewModel::toggleSpeaker,
                        onDialCellular = {
                            viewModel.dialPhoneNumber(context, activeCall.technician.phone)
                        }
                    )
                }

                composable(Routes.INCOMING_CALL) {
                    PanggilanMasukScreen(
                        callState = activeCall,
                        isTechnicianReceiver = false,
                        onAccept = {
                            viewModel.connectActiveCall()
                            navController.navigate(Routes.ACTIVE_CALL) {
                                popUpTo(Routes.INCOMING_CALL) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onDecline = {
                            viewModel.declineIncomingCall()
                            navController.popBackStack()
                        },
                        onQuickReplyAndDecline = { reply ->
                            val techId = activeCall.technician.id
                            viewModel.declineIncomingCall(quickReplyText = reply)
                            navController.navigate(Routes.chatThreadRoute(techId)) {
                                popUpTo(Routes.INCOMING_CALL) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onToggleMuteRinger = viewModel::toggleRingerMuted
                    )
                }

                composable(Routes.ACTIVE_CALL) {
                    PanggilanAktifScreen(
                        callState = activeCall,
                        onMinimize = { navController.popBackStack() },
                        onOpenChat = {
                            navController.navigate(Routes.chatThreadRoute(activeCall.technician.id)) {
                                launchSingleTop = true
                            }
                        },
                        onToggleMute = viewModel::toggleMute,
                        onToggleSpeaker = viewModel::toggleSpeaker,
                        onSendPhotoPrompt = {
                            viewModel.showToast("Membuka chat untuk melampirkan foto alat")
                            navController.navigate(Routes.chatThreadRoute(activeCall.technician.id)) {
                                launchSingleTop = true
                            }
                        },
                        onDialCellular = {
                            viewModel.dialPhoneNumber(context, activeCall.technician.phone)
                        },
                        onEndCall = {
                            viewModel.endCall()
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.NURSE_SETTINGS) {
                    PengaturanPerawatScreen(
                        prefs = prefs,
                        onBack = {
                            navController.navigate(Routes.NURSE_HOME) {
                                popUpTo(Routes.NURSE_HOME) { inclusive = true }
                            }
                        },
                        onUpdateProfile = viewModel::updateNurseProfile,
                        onUpdateUnit = viewModel::updateNurseUnit,
                        onToggleRepairNotif = viewModel::setNurseRepairNotif,
                        onToggleOfflineCache = viewModel::setNurseOfflineCache,
                        onToggleDarkMode = viewModel::setDarkMode,
                        onSelectLanguage = viewModel::setLanguage,
                        onTestCall = {
                            viewModel.startCall(technicians.firstOrNull() ?: defaultTechnicians.first())
                            navController.navigate(Routes.OUTGOING_CALL)
                        },
                        onLogout = {
                            viewModel.logout {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                // === ADMIN IPSRS FLOW ===
                composable(Routes.ADMIN_HOME) {
                    BerandaAdminScreen(
                        prefs = prefs,
                        assets = assets,
                        notifications = notifications,
                        onAddAsset = { navController.navigate(Routes.ADD_ASSET) },
                        onOpenAssets = { filter ->
                            navController.navigate(Routes.adminAssetsRoute(filter))
                        },
                        onOpenAssetDetail = { code ->
                            navController.navigate(Routes.assetDetailRoute(code))
                        },
                        onOpenNotifications = { navController.navigate(Routes.ADMIN_NOTIFICATIONS) },
                        onOpenSettings = {
                            navController.navigate(Routes.ADMIN_SETTINGS) {
                                popUpTo(Routes.ADMIN_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenExport = {
                            navController.navigate(Routes.ADMIN_EXPORT) {
                                popUpTo(Routes.ADMIN_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onQuickExport = { format ->
                            viewModel.exportReport(context, "Desember 2026", format)
                        }
                    )
                }

                composable(
                    route = Routes.ADMIN_ASSETS,
                    arguments = listOf(
                        navArgument("filter") {
                            type = NavType.StringType
                            defaultValue = "Semua"
                        }
                    )
                ) { entry ->
                    val filter = entry.arguments?.getString("filter") ?: "Semua"
                    DaftarAsetAdminScreen(
                        assets = assets,
                        unreadNotifications = unreadNotifications,
                        initialFilter = filter,
                        onBack = {
                            navController.navigate(Routes.ADMIN_HOME) {
                                popUpTo(Routes.ADMIN_HOME) { inclusive = true }
                            }
                        },
                        onOpenNotifications = { navController.navigate(Routes.ADMIN_NOTIFICATIONS) },
                        onOpenDetail = { code ->
                            navController.navigate(Routes.assetDetailRoute(code))
                        },
                        onAddAsset = { navController.navigate(Routes.ADD_ASSET) }
                    )
                }

                composable(
                    route = Routes.ASSET_DETAIL,
                    arguments = listOf(navArgument("assetCode") { type = NavType.StringType })
                ) { entry ->
                    val code = entry.arguments?.getString("assetCode") ?: ""
                    val asset by viewModel.observeAsset(code).collectAsStateWithLifecycle(
                        initialValue = assets.firstOrNull { it.code == code }
                    )
                    val logs by viewModel.observeMaintenanceLogs(code)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    DetailAsetScreen(
                        asset = asset,
                        maintenanceLogs = logs,
                        onBack = { navController.popBackStack() },
                        onUpdateAsset = viewModel::updateAssetDetails,
                        onSendReminder = viewModel::sendEscalationReminder,
                        onExportAssetPdf = { item ->
                            viewModel.exportReport(
                                context = context,
                                period = "Desember 2026",
                                format = "PDF",
                                scopes = setOf("kalibrasi", "spk", "inventaris"),
                                singleAsset = item
                            )
                        }
                    )
                }

                composable(Routes.ADD_ASSET) {
                    TambahAsetScreen(
                        existingCount = assets.size,
                        onBack = { navController.popBackStack() },
                        onSave = { newAsset ->
                            viewModel.saveNewAsset(newAsset)
                            navController.popBackStack()
                        },
                        onShowMessage = viewModel::showToast
                    )
                }

                composable(Routes.ADMIN_EXPORT) {
                    EksporLaporanAuditScreen(
                        assets = assets,
                        showBackButton = false,
                        onBack = { navController.popBackStack() },
                        onExport = { period, format, scopes ->
                            viewModel.exportReport(context, period, format, scopes)
                        }
                    )
                }

                composable(Routes.ADMIN_NOTIFICATIONS) {
                    PusatNotifikasiScreen(
                        notifications = notifications,
                        roleSubtitle = "Admin IPSRS",
                        onBack = { navController.popBackStack() },
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onNotificationAction = { item ->
                            viewModel.markNotificationRead(item.id)
                            when {
                                item.category == "audit" -> navController.navigate(Routes.ADMIN_EXPORT)
                                !item.targetAssetCode.isNullOrBlank() ->
                                    navController.navigate(Routes.assetDetailRoute(item.targetAssetCode))
                            }
                        }
                    )
                }

                composable(Routes.ADMIN_SETTINGS) {
                    PengaturanAdminScreen(
                        prefs = prefs,
                        showBackButton = false,
                        onBack = { navController.popBackStack() },
                        onUpdateProfile = viewModel::updateAdminProfile,
                        onToggleAuditReminder = viewModel::setAdminAuditReminder,
                        onToggleCalibrationAlert = { enabled ->
                            viewModel.setAdminCalibrationAlert(enabled)
                            if (enabled) CalibrationWorkScheduler.runImmediateCheck(context)
                        },
                        onToggleCriticalEscalation = viewModel::setAdminCriticalEscalation,
                        onToggleOfflineSync = viewModel::setAdminOfflineSync,
                        onToggleDarkMode = viewModel::setDarkMode,
                        onSelectLanguage = viewModel::setLanguage,
                        onLogout = {
                            viewModel.logout {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                // === TECHNICIAN ATEM FLOW ===
                composable(Routes.TECH_HOME) {
                    BerandaTeknisiScreen(
                        prefs = prefs,
                        assets = assets,
                        unreadNotifications = unreadNotifications,
                        onOpenPhoneReport = {
                            navController.navigate(Routes.TECH_PHONE_REPORT) {
                                popUpTo(Routes.TECH_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenChatList = { navController.navigate(Routes.TECH_CHAT_LIST) },
                        onOpenSpkQueue = { navController.navigate(Routes.TECH_SPK_QUEUE) },
                        onOpenAssetsWithFilter = { filter ->
                            navController.navigate(Routes.techAssetsRoute(filter))
                        },
                        onOpenAssetDetail = { code ->
                            navController.navigate(Routes.techAssetDetailRoute(code))
                        },
                        onOpenPmSchedule = { navController.navigate(Routes.TECH_PM_SCHEDULE) },
                        onOpenNotifications = { navController.navigate(Routes.TECH_NOTIFICATIONS) },
                        onOpenSettings = {
                            navController.navigate(Routes.TECH_SETTINGS) {
                                popUpTo(Routes.TECH_HOME) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(
                    route = Routes.TECH_ASSETS,
                    arguments = listOf(
                        navArgument("filter") {
                            type = NavType.StringType
                            defaultValue = "Semua"
                        }
                    )
                ) { entry ->
                    val filter = entry.arguments?.getString("filter") ?: "Semua"
                    DaftarAsetTeknisiScreen(
                        assets = assets,
                        unreadNotifications = unreadNotifications,
                        initialFilter = filter,
                        onBack = { navController.popBackStack() },
                        onOpenNotifications = { navController.navigate(Routes.TECH_NOTIFICATIONS) },
                        onOpenAssetDetail = { code ->
                            navController.navigate(Routes.techAssetDetailRoute(code))
                        }
                    )
                }

                composable(Routes.TECH_PHONE_REPORT) {
                    CatatLaporanTeleponScreen(
                        assets = assets,
                        messages = messages,
                        showBackButton = false,
                        onBack = {
                            navController.navigate(Routes.TECH_HOME) {
                                popUpTo(Routes.TECH_HOME) { inclusive = true }
                            }
                        },
                        onSubmit = { asset, room, complaint, backup, photoUri ->
                            viewModel.submitPhoneReport(asset, room, complaint, backup, photoUri)
                            navController.navigate(Routes.TECH_SPK_QUEUE) {
                                popUpTo(Routes.TECH_HOME) { saveState = true }
                            }
                        },
                        onShowMessage = viewModel::showToast
                    )
                }

                composable(Routes.TECH_SPK_QUEUE) {
                    AntreanSpkScreen(
                        assets = assets,
                        onBack = { navController.popBackStack() },
                        onAddSpk = { navController.navigate(Routes.TECH_PHONE_REPORT) },
                        onHandleAsset = { code ->
                            navController.navigate(Routes.techAssetDetailRoute(code))
                        },
                        onRecordMaintenance = { code ->
                            navController.navigate(Routes.techRecordMaintRoute(code))
                        }
                    )
                }

                composable(
                    route = Routes.TECH_ASSET_DETAIL,
                    arguments = listOf(navArgument("assetCode") { type = NavType.StringType })
                ) { entry ->
                    val code = entry.arguments?.getString("assetCode") ?: ""
                    val asset by viewModel.observeAsset(code).collectAsStateWithLifecycle(
                        initialValue = assets.firstOrNull { it.code == code }
                    )
                    val logs by viewModel.observeMaintenanceLogs(code)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    DetailAsetTeknisiScreen(
                        asset = asset,
                        maintenanceLogs = logs,
                        onBack = { navController.popBackStack() },
                        onChangeStatus = { target, status ->
                            viewModel.updateAssetStatus(
                                target,
                                status,
                                "Perubahan status ke ${status.label} oleh ${prefs.techName}"
                            )
                        },
                        onRecordMaintenance = { targetCode ->
                            navController.navigate(Routes.techRecordMaintRoute(targetCode))
                        },
                        onReportDamage = {
                            navController.navigate(Routes.TECH_PHONE_REPORT)
                        },
                        onOpenAllHistory = { targetCode ->
                            navController.navigate(Routes.techHistoryRoute(targetCode))
                        }
                    )
                }

                composable(Routes.TECH_PM_SCHEDULE) {
                    JadwalPemeliharaanScreen(
                        assets = assets,
                        onBack = { navController.popBackStack() },
                        onStartChecklist = { code ->
                            navController.navigate(Routes.techRecordMaintRoute(code))
                        }
                    )
                }

                composable(
                    route = Routes.TECH_RECORD_MAINT,
                    arguments = listOf(navArgument("assetCode") { type = NavType.StringType })
                ) { entry ->
                    val code = entry.arguments?.getString("assetCode") ?: ""
                    val asset by viewModel.observeAsset(code).collectAsStateWithLifecycle(
                        initialValue = assets.firstOrNull { it.code == code }
                    )
                    CatatPemeliharaanScreen(
                        asset = asset,
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                        onSave = { target, type, tech, date, desc, parts, status, nextDate, freq, reminder, before, after ->
                            viewModel.recordMaintenance(
                                target, type, tech, date, desc, parts, status, nextDate, freq, reminder, before, after
                            )
                            navController.popBackStack()
                        },
                        onShowMessage = viewModel::showToast
                    )
                }

                composable(
                    route = Routes.TECH_HISTORY,
                    arguments = listOf(navArgument("assetCode") { type = NavType.StringType })
                ) { entry ->
                    val code = entry.arguments?.getString("assetCode") ?: ""
                    val asset by viewModel.observeAsset(code).collectAsStateWithLifecycle(
                        initialValue = assets.firstOrNull { it.code == code }
                    )
                    val logs by viewModel.observeMaintenanceLogs(code)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    RiwayatPemeliharaanScreen(
                        asset = asset,
                        logs = logs,
                        onBack = { navController.popBackStack() },
                        onAddMaintenance = { targetCode ->
                            navController.navigate(Routes.techRecordMaintRoute(targetCode))
                        }
                    )
                }

                composable(Routes.TECH_SETTINGS) {
                    PengaturanTeknisiScreen(
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                        onEditProfile = { navController.navigate(Routes.TECH_EDIT_PROFILE) },
                        onToggleH30 = { enabled ->
                            viewModel.setTechCalH30(enabled)
                            if (enabled) CalibrationWorkScheduler.runImmediateCheck(context)
                        },
                        onToggleH7 = { enabled ->
                            viewModel.setTechCalH7(enabled)
                            if (enabled) CalibrationWorkScheduler.runImmediateCheck(context)
                        },
                        onTogglePmNotif = viewModel::setTechPmNotif,
                        onToggleNurseChatNotif = viewModel::setTechNurseChatNotif,
                        onToggleP1Notif = viewModel::setTechP1Notif,
                        onToggleDarkMode = viewModel::setDarkMode,
                        onSelectLanguage = viewModel::setLanguage,
                        onLogout = {
                            viewModel.logout {
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable(Routes.TECH_EDIT_PROFILE) {
                    EditProfilTeknisiScreen(
                        prefs = prefs,
                        onBack = { navController.popBackStack() },
                        onSave = { name, job, unit, hospital, nip, phone, email, photoUri ->
                            viewModel.updateTechProfile(name, job, unit, hospital, nip, phone, email, photoUri)
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.TECH_CHAT_LIST) {
                    DaftarChatPerawatTeknisiScreen(
                        messages = messages,
                        callLogs = callLogs,
                        technicianName = prefs.techName,
                        nurseContacts = nurseContacts,
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Routes.TECH_HOME) {
                                    popUpTo(Routes.TECH_HOME) { inclusive = true }
                                }
                            }
                        },
                        onOpenNurseThread = { nurse ->
                            navController.navigate(Routes.techChatThreadRoute(nurse.id))
                        },
                        onCallNurse = { nurse ->
                            viewModel.startNurseCall(nurse)
                            navController.navigate(Routes.TECH_OUTGOING_CALL)
                        },
                        onSimulateIncomingCall = { nurse ->
                            val priorityAsset = assets.activeRepairQueue().firstOrNull()
                            viewModel.startIncomingCallFromNurse(
                                nurse = nurse,
                                assetLabel = priorityAsset?.let { "${it.name} • ${it.code} (${it.room})" }
                                    ?: "Ventilator • AST-001 (ICU)"
                            )
                            navController.navigate(Routes.TECH_INCOMING_CALL)
                        },
                        onAddContact = {
                            navController.navigate(Routes.TECH_ADD_CONTACT)
                        },
                        onClearChat = viewModel::clearChatHistory,
                        onDeleteCallLog = viewModel::deleteCallLog
                    )
                }

                composable(Routes.TECH_ADD_CONTACT) {
                    TambahKontakScreen(
                        isTechnicianTarget = false,
                        actorSubtitle = "Tambah Perawat / Ruangan • Teknisi ATEM",
                        onBack = { navController.popBackStack() },
                        onSave = { name, unit, ext, phone, shift, isOnline ->
                            viewModel.addNurseContact(name, unit, ext, phone, shift, isOnline)
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = Routes.TECH_CHAT_THREAD,
                    arguments = listOf(navArgument("nurseId") { type = NavType.StringType })
                ) { entry ->
                    val nurseId = entry.arguments?.getString("nurseId") ?: nurseContacts.firstOrNull()?.id ?: defaultNurseContacts.first().id
                    val nurse = nurseContacts.firstOrNull { it.id == nurseId }
                        ?: nurseContacts.firstOrNull()
                        ?: defaultNurseContacts.first()
                    val technician = technicians.firstOrNull { it.id == nurse.threadKey }
                        ?: technicians.firstOrNull()
                        ?: defaultTechnicians.first()
                    val threadMessages by viewModel.observeMessagesForTechnician(nurse.threadKey)
                        .collectAsStateWithLifecycle(initialValue = emptyList())

                    LaunchedEffect(nurse.threadKey) {
                        viewModel.markThreadRead(nurse.threadKey)
                    }

                    val linkedAsset = remember(threadMessages, assets) {
                        val lastTag = threadMessages.lastOrNull { it.assetTag.isNotBlank() }?.assetTag
                        assets.firstOrNull { it.code == lastTag }
                            ?: assets.activeRepairQueue().firstOrNull()
                            ?: assets.firstOrNull()
                    }

                    ObrolanChatScreen(
                        technician = technician,
                        messages = threadMessages,
                        isTechnicianMode = true,
                        nurseName = nurse.name,
                        nurseUnit = nurse.unit,
                        linkedAsset = linkedAsset,
                        onBack = { navController.popBackStack() },
                        onCall = {
                            viewModel.startNurseCall(
                                nurse = nurse,
                                assetLabel = linkedAsset?.let { "${it.name} • ${it.code} (${it.room})" }
                                    ?: "Koordinasi ${nurse.unit}"
                            )
                            navController.navigate(Routes.TECH_OUTGOING_CALL)
                        },
                        onSendMessage = { text, photoUri ->
                            viewModel.sendChatMessage(
                                technicianId = nurse.threadKey,
                                text = text,
                                photoUri = photoUri,
                                assetTag = linkedAsset?.code
                            )
                        },
                        onDeleteMessage = viewModel::deleteMessage,
                        onEditMessage = viewModel::editMessage,
                        onShowMessage = viewModel::showToast
                    )
                }

                composable(Routes.TECH_OUTGOING_CALL) {
                    val matchedNurse = remember(activeCall.technician.id, nurseContacts) {
                        nurseContacts.firstOrNull { it.threadKey == activeCall.technician.id }
                            ?: nurseContacts.firstOrNull()
                            ?: defaultNurseContacts.first()
                    }
                    PanggilanKeluarScreen(
                        callState = activeCall,
                        onCancelCall = {
                            viewModel.cancelOutgoingCall()
                            navController.popBackStack()
                        },
                        onConnected = {
                            viewModel.connectActiveCall()
                            navController.navigate(Routes.TECH_ACTIVE_CALL) {
                                popUpTo(Routes.TECH_OUTGOING_CALL) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onOpenChat = {
                            navController.navigate(Routes.techChatThreadRoute(matchedNurse.id)) {
                                launchSingleTop = true
                            }
                        },
                        onToggleMute = viewModel::toggleMute,
                        onToggleSpeaker = viewModel::toggleSpeaker,
                        onDialCellular = {
                            viewModel.dialPhoneNumber(context, activeCall.technician.phone)
                        }
                    )
                }

                composable(Routes.TECH_INCOMING_CALL) {
                    val matchedNurse = remember(activeCall.technician.id, nurseContacts) {
                        nurseContacts.firstOrNull { it.threadKey == activeCall.technician.id }
                            ?: nurseContacts.firstOrNull()
                            ?: defaultNurseContacts.first()
                    }
                    PanggilanMasukScreen(
                        callState = activeCall,
                        isTechnicianReceiver = true,
                        onAccept = {
                            viewModel.connectActiveCall()
                            navController.navigate(Routes.TECH_ACTIVE_CALL) {
                                popUpTo(Routes.TECH_INCOMING_CALL) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onDecline = {
                            viewModel.declineIncomingCall()
                            navController.popBackStack()
                        },
                        onQuickReplyAndDecline = { reply ->
                            viewModel.declineIncomingCall(quickReplyText = reply)
                            navController.navigate(Routes.techChatThreadRoute(matchedNurse.id)) {
                                popUpTo(Routes.TECH_INCOMING_CALL) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onToggleMuteRinger = viewModel::toggleRingerMuted
                    )
                }

                composable(Routes.TECH_ACTIVE_CALL) {
                    val matchedNurse = remember(activeCall.technician.id, nurseContacts) {
                        nurseContacts.firstOrNull { it.threadKey == activeCall.technician.id }
                            ?: nurseContacts.firstOrNull()
                            ?: defaultNurseContacts.first()
                    }
                    PanggilanAktifScreen(
                        callState = activeCall,
                        onMinimize = { navController.popBackStack() },
                        onOpenChat = {
                            navController.navigate(Routes.techChatThreadRoute(matchedNurse.id)) {
                                launchSingleTop = true
                            }
                        },
                        onToggleMute = viewModel::toggleMute,
                        onToggleSpeaker = viewModel::toggleSpeaker,
                        onSendPhotoPrompt = {
                            viewModel.showToast("Membuka chat perawat untuk melampirkan foto")
                            navController.navigate(Routes.techChatThreadRoute(matchedNurse.id)) {
                                launchSingleTop = true
                            }
                        },
                        onDialCellular = {
                            viewModel.dialPhoneNumber(context, activeCall.technician.phone)
                        },
                        onEndCall = {
                            viewModel.endCall()
                            navController.popBackStack()
                        }
                    )
                }

                composable(Routes.TECH_NOTIFICATIONS) {
                    PusatNotifikasiScreen(
                        notifications = notifications,
                        roleSubtitle = "Teknisi ATEM",
                        onBack = { navController.popBackStack() },
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onNotificationAction = { item ->
                            viewModel.markNotificationRead(item.id)
                            when {
                                !item.targetAssetCode.isNullOrBlank() ->
                                    navController.navigate(Routes.techAssetDetailRoute(item.targetAssetCode))
                                item.category == "kalibrasi" ->
                                    navController.navigate(Routes.TECH_PM_SCHEDULE)
                            }
                        }
                    )
                }
            }
        }

        val isChatRoute = currentRoute == Routes.CHAT_THREAD || currentRoute == Routes.TECH_CHAT_THREAD
        AnimatedVisibility(
            visible = toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(
                    bottom = when {
                        isChatRoute -> 128.dp
                        showNurseBottomBar || showAdminBottomBar || showTechBottomBar -> 88.dp
                        else -> 28.dp
                    }
                )
        ) {
            FloatingToastBanner(message = toastMessage)
        }
    }
}
