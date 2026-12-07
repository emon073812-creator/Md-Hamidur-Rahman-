package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOff
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppSettings
import com.example.data.local.StudentEntity
import com.example.ui.AdminDialogState
import com.example.ui.MadrasahViewModel
import com.example.ui.MainTab
import com.example.ui.components.BulkPasteDialog
import com.example.ui.components.ClassFormDialog
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.MadrasahTopBar
import com.example.ui.components.PinUnlockDialog
import com.example.ui.components.StudentFormDialog
import com.example.ui.screens.AbsenteesScreen
import com.example.ui.screens.ClassDetailScreen
import com.example.ui.screens.HomeClassesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MadrasahColors
import com.example.ui.theme.MadrasahTheme
import com.example.util.BengaliUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MadrasahApp
        setContent {
            MadrasahTheme {
                val vm: MadrasahViewModel = viewModel(
                    factory = MadrasahViewModel.Factory(app.repository)
                )
                MadrasahAppRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun MadrasahAppRoot(viewModel: MadrasahViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val content = viewModel.buildExportJson()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            os.write(content.toByteArray(Charsets.UTF_8))
                        }
                    }.isSuccess
                }
                viewModel.emitMessage(
                    if (ok) "JSON ব্যাকআপ সংরক্ষিত হয়েছে।" else "ফাইল সেভ করা যায়নি।"
                )
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val content = viewModel.buildExportCsv()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { os ->
                            os.write(content.toByteArray(Charsets.UTF_8))
                        }
                    }.isSuccess
                }
                viewModel.emitMessage(
                    if (ok) "CSV ফাইল সংরক্ষিত হয়েছে।" else "CSV সেভ করা যায়নি।"
                )
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.readText()
                    }.getOrNull()
                }
                if (content != null) {
                    viewModel.importBackupJson(content)
                } else {
                    viewModel.emitMessage("ব্যাকআপ ফাইলটি পড়া যায়নি।")
                }
            }
        }
    }

    fun handleCall(student: StudentEntity) {
        BengaliUtils.launchDialer(context, student.phone)?.let { viewModel.emitMessage(it) }
    }

    fun handleWhatsApp(student: StudentEntity, isAbsentNotice: Boolean) {
        val message = if (isAbsentNotice) {
            BengaliUtils.buildAbsenteeNotice(state.settings.madrasahName, student)
        } else {
            BengaliUtils.buildGeneralGreeting(state.settings.madrasahName, student)
        }
        BengaliUtils.launchWhatsApp(context, student.phone, message)?.let { viewModel.emitMessage(it) }
    }

    fun handleSms(student: StudentEntity, isAbsentNotice: Boolean) {
        val message = if (isAbsentNotice) {
            BengaliUtils.buildAbsenteeNotice(state.settings.madrasahName, student)
        } else {
            BengaliUtils.buildGeneralGreeting(state.settings.madrasahName, student)
        }
        BengaliUtils.launchSms(context, student.phone, message)?.let { viewModel.emitMessage(it) }
    }

    val isInsideClass = state.currentTab == MainTab.HOME && state.selectedClass != null
    val topBarTitle = when {
        isInsideClass -> state.selectedClass!!.name
        state.currentTab == MainTab.ABSENTEES -> "আজকের অনুপস্থিত"
        state.currentTab == MainTab.SETTINGS -> "সেটিংস ও ব্যাকআপ"
        else -> state.settings.madrasahName
    }
    val topBarSubtitle = when {
        isInsideClass -> "${state.settings.madrasahName} • মোট: ${BengaliUtils.toBengaliDigits(state.selectedClassStudents.size)} জন"
        state.currentTab == MainTab.ABSENTEES -> "${state.settings.madrasahName} • ${state.todayDisplayBn}"
        state.currentTab == MainTab.SETTINGS -> "মাদ্রাসা স্মার্ট কন্টাক্ট"
        else -> "মাদ্রাসা স্মার্ট কন্টাক্ট • ${state.todayDisplayBn}"
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = MadrasahColors.SlateBackground,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                MadrasahTopBar(
                    title = topBarTitle,
                    subtitle = topBarSubtitle,
                    showBackButton = isInsideClass,
                    onBackClick = { viewModel.closeClassDetail() },
                    isAdminUnlocked = state.isAdminUnlocked,
                    onAdminBadgeClick = { viewModel.toggleAdminBadge() }
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    MadrasahBottomBar(
                        currentTab = state.currentTab,
                        absentCount = state.totalAbsentToday,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    MadrasahNavRail(
                        currentTab = state.currentTab,
                        absentCount = state.totalAbsentToday,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(MadrasahColors.SlateBackground)
                ) {
                    when (state.currentTab) {
                        MainTab.HOME -> {
                            if (state.selectedClass != null) {
                                ClassDetailScreen(
                                    state = state,
                                    onBack = { viewModel.closeClassDetail() },
                                    onInClassSearchChange = { viewModel.updateInClassSearch(it) },
                                    onModeChange = { viewModel.setClassDetailMode(it) },
                                    onAddStudentClick = { clsId ->
                                        viewModel.openDialogProtected(AdminDialogState.AddEditStudent(clsId))
                                    },
                                    onBulkPasteClick = { clsName ->
                                        viewModel.openDialogProtected(AdminDialogState.BulkPaste(clsName))
                                    },
                                    onCallStudent = { handleCall(it) },
                                    onWhatsAppStudent = { handleWhatsApp(it, isAbsentNotice = false) },
                                    onSmsStudent = { handleSms(it, isAbsentNotice = false) },
                                    onEditStudent = { student ->
                                        viewModel.openDialogProtected(
                                            AdminDialogState.AddEditStudent(student.classId, student)
                                        )
                                    },
                                    onDeleteStudent = { student ->
                                        viewModel.openDialogProtected(AdminDialogState.DeleteStudent(student))
                                    },
                                    onMarkAttendance = { studentId, status ->
                                        viewModel.markAttendance(studentId, status)
                                    },
                                    onMarkAllPresent = { viewModel.markAllPresentInSelectedClass() }
                                )
                            } else {
                                HomeClassesScreen(
                                    state = state,
                                    onGlobalSearchChange = { viewModel.updateGlobalSearch(it) },
                                    onOpenClass = { viewModel.openClass(it) },
                                    onAddClassClick = {
                                        viewModel.openDialogProtected(AdminDialogState.AddClass)
                                    },
                                    onRenameClassClick = { cls ->
                                        viewModel.openDialogProtected(AdminDialogState.RenameClass(cls))
                                    },
                                    onDeleteClassClick = { cls ->
                                        viewModel.openDialogProtected(AdminDialogState.DeleteClass(cls))
                                    },
                                    onCallStudent = { handleCall(it) },
                                    onWhatsAppStudent = { handleWhatsApp(it, isAbsentNotice = false) },
                                    onSmsStudent = { handleSms(it, isAbsentNotice = false) },
                                    onEditStudent = { student ->
                                        viewModel.openDialogProtected(
                                            AdminDialogState.AddEditStudent(student.classId, student)
                                        )
                                    },
                                    onDeleteStudent = { student ->
                                        viewModel.openDialogProtected(AdminDialogState.DeleteStudent(student))
                                    },
                                    onUnlockAdminClick = { viewModel.requestAdminUnlock() }
                                )
                            }
                        }

                        MainTab.ABSENTEES -> {
                            AbsenteesScreen(
                                state = state,
                                onCallAbsentee = { handleCall(it) },
                                onWhatsAppAbsentee = { handleWhatsApp(it, isAbsentNotice = true) },
                                onSmsAbsentee = { handleSms(it, isAbsentNotice = true) },
                                onMarkPresent = { studentId ->
                                    viewModel.markAttendance(
                                        studentId,
                                        com.example.data.model.AttendanceStatus.PRESENT
                                    )
                                }
                            )
                        }

                        MainTab.SETTINGS -> {
                            SettingsScreen(
                                state = state,
                                onUnlockOrLockClick = { viewModel.toggleAdminBadge() },
                                onSaveMadrasahName = { viewModel.updateMadrasahName(it) },
                                onSaveAdminPin = { viewModel.updateAdminPin(it) },
                                onSyncGoogleSheet = { viewModel.syncGoogleSheet(it) },
                                onOpenBulkPaste = {
                                    viewModel.openDialogProtected(AdminDialogState.BulkPaste(null))
                                },
                                onExportJsonClick = {
                                    exportJsonLauncher.launch("madrasah_backup_${state.todayIso}.json")
                                },
                                onExportCsvClick = {
                                    exportCsvLauncher.launch("madrasah_students_${state.todayIso}.csv")
                                },
                                onImportJsonClick = {
                                    viewModel.requestAdminUnlock {
                                        importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // PIN Unlock Modal
    if (state.showPinPrompt) {
        PinUnlockDialog(
            errorText = state.pinError,
            isDefaultPinActive = state.settings.adminPin == AppSettings.DEFAULT_ADMIN_PIN,
            onSubmitPin = { viewModel.submitPin(it) },
            onDismiss = { viewModel.dismissPinPrompt() }
        )
    }

    // Admin CRUD & Import Modals
    when (val dialog = state.activeDialog) {
        AdminDialogState.None -> Unit
        AdminDialogState.AddClass -> {
            ClassFormDialog(
                title = "নতুন শ্রেণি যোগ করুন",
                confirmLabel = "যোগ করুন",
                onConfirm = { viewModel.addClass(it) },
                onDismiss = { viewModel.dismissDialog() }
            )
        }
        is AdminDialogState.RenameClass -> {
            ClassFormDialog(
                title = "শ্রেণির নাম পরিবর্তন",
                initialName = dialog.target.name,
                confirmLabel = "সংরক্ষণ করুন",
                onConfirm = { viewModel.renameClass(dialog.target, it) },
                onDismiss = { viewModel.dismissDialog() }
            )
        }
        is AdminDialogState.DeleteClass -> {
            ConfirmDeleteDialog(
                title = "শ্রেণি মুছে ফেলবেন?",
                message = "'${dialog.target.name}' এবং এই শ্রেণির সকল শিক্ষার্থীর তথ্য স্থায়ীভাবে মুছে যাবে।",
                onConfirm = { viewModel.deleteClass(dialog.target.id) },
                onDismiss = { viewModel.dismissDialog() }
            )
        }
        is AdminDialogState.AddEditStudent -> {
            StudentFormDialog(
                classes = state.allClasses,
                initialClassId = dialog.classId,
                existing = dialog.existing,
                onSave = { id, clsId, roll, name, guardian, phone ->
                    viewModel.saveStudent(id, clsId, roll, name, guardian, phone)
                },
                onDismiss = { viewModel.dismissDialog() }
            )
        }
        is AdminDialogState.DeleteStudent -> {
            ConfirmDeleteDialog(
                title = "শিক্ষার্থী মুছে ফেলবেন?",
                message = "'${dialog.target.name}' (রোল: ${BengaliUtils.toBengaliDigits(dialog.target.rollNumber)}) এর তথ্য মুছে ফেলতে চান?",
                onConfirm = { viewModel.deleteStudent(dialog.target.id) },
                onDismiss = { viewModel.dismissDialog() }
            )
        }
        is AdminDialogState.BulkPaste -> {
            BulkPasteDialog(
                fixedClassName = dialog.fixedClassName,
                onImport = { rawText -> viewModel.bulkPasteImport(rawText, dialog.fixedClassName) },
                onDismiss = { viewModel.dismissDialog() }
            )
        }
    }
}

@Composable
private fun MadrasahBottomBar(
    currentTab: MainTab,
    absentCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationBar(
        containerColor = MadrasahColors.CardWhite,
        tonalElevation = 3.dp,
        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationBarItem(
            selected = currentTab == MainTab.HOME,
            onClick = { onSelectTab(MainTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (currentTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "হোম"
                )
            },
            label = { Text("হোম") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MadrasahColors.EmeraldPrimary,
                selectedTextColor = MadrasahColors.EmeraldPrimary,
                indicatorColor = MadrasahColors.EmeraldSoft
            ),
            modifier = Modifier.testTag("nav_home")
        )

        NavigationBarItem(
            selected = currentTab == MainTab.ABSENTEES,
            onClick = { onSelectTab(MainTab.ABSENTEES) },
            icon = {
                BadgedBox(
                    badge = {
                        if (absentCount > 0) {
                            Badge(
                                containerColor = MadrasahColors.AbsentRed,
                                contentColor = Color.White
                            ) {
                                Text(BengaliUtils.toBengaliDigits(absentCount))
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (currentTab == MainTab.ABSENTEES) Icons.Filled.PersonOff else Icons.Outlined.PersonOff,
                        contentDescription = "আজকের অনুপস্থিত"
                    )
                }
            },
            label = { Text("আজকের অনুপস্থিত") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MadrasahColors.EmeraldPrimary,
                selectedTextColor = MadrasahColors.EmeraldPrimary,
                indicatorColor = MadrasahColors.EmeraldSoft
            ),
            modifier = Modifier.testTag("nav_absentees")
        )

        NavigationBarItem(
            selected = currentTab == MainTab.SETTINGS,
            onClick = { onSelectTab(MainTab.SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (currentTab == MainTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                    contentDescription = "সেটিংস"
                )
            },
            label = { Text("সেটিংস") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MadrasahColors.EmeraldPrimary,
                selectedTextColor = MadrasahColors.EmeraldPrimary,
                indicatorColor = MadrasahColors.EmeraldSoft
            ),
            modifier = Modifier.testTag("nav_settings")
        )
    }
}

@Composable
private fun MadrasahNavRail(
    currentTab: MainTab,
    absentCount: Int,
    onSelectTab: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = MadrasahColors.CardWhite,
        modifier = Modifier
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        NavigationRailItem(
            selected = currentTab == MainTab.HOME,
            onClick = { onSelectTab(MainTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (currentTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "হোম"
                )
            },
            label = { Text("হোম") },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = MadrasahColors.EmeraldPrimary,
                selectedTextColor = MadrasahColors.EmeraldPrimary,
                indicatorColor = MadrasahColors.EmeraldSoft
            )
        )
        NavigationRailItem(
            selected = currentTab == MainTab.ABSENTEES,
            onClick = { onSelectTab(MainTab.ABSENTEES) },
            icon = {
                BadgedBox(
                    badge = {
                        if (absentCount > 0) {
                            Badge(
                                containerColor = MadrasahColors.AbsentRed,
                                contentColor = Color.White
                            ) {
                                Text(BengaliUtils.toBengaliDigits(absentCount))
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (currentTab == MainTab.ABSENTEES) Icons.Filled.PersonOff else Icons.Outlined.PersonOff,
                        contentDescription = "আজকের অনুপস্থিত"
                    )
                }
            },
            label = { Text("আজকের অনুপস্থিত") },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = MadrasahColors.EmeraldPrimary,
                selectedTextColor = MadrasahColors.EmeraldPrimary,
                indicatorColor = MadrasahColors.EmeraldSoft
            )
        )
        NavigationRailItem(
            selected = currentTab == MainTab.SETTINGS,
            onClick = { onSelectTab(MainTab.SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (currentTab == MainTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                    contentDescription = "সেটিংস"
                )
            },
            label = { Text("সেটিংস") },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = MadrasahColors.EmeraldPrimary,
                selectedTextColor = MadrasahColors.EmeraldPrimary,
                indicatorColor = MadrasahColors.EmeraldSoft
            )
        )
    }
}
