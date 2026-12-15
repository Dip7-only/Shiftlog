package com.example.ui.navigation

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.export.DocumentExportHelper
import com.example.data.export.ReportShareHelper
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.WorkWithPayments
import com.example.domain.DateUtils
import com.example.ui.components.FloatingNavItem
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassBottomNavScrim
import com.example.ui.components.LiquidGlassFab
import com.example.ui.components.LiquidGlassFloatingNavBar
import com.example.ui.components.LiquidGlassPillContainer
import com.example.ui.components.ShiftLogBrandMark
import com.example.ui.components.ShiftLogDimens
import com.example.ui.components.ShiftLogIcons
import com.example.ui.components.ShiftLogSplashOverlay
import com.example.ui.components.ShiftLogToastBanner
import com.example.ui.components.ShiftLogTopAppBar
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkCalendarScreen
import com.example.ui.sheets.DayDetailSheet
import com.example.ui.sheets.PaymentFormSheet
import com.example.ui.sheets.RestoreBackupSheet
import com.example.ui.sheets.UpdateDialogSheet
import com.example.ui.sheets.WorkDetailSheet
import com.example.ui.sheets.WorkFormSheet
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SurfaceWhite
import com.example.ui.viewmodel.ShiftLogViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class MainTab(
    val routeId: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", "Home", ShiftLogIcons.HomeActive, ShiftLogIcons.Home),
    WORK_RECORDS("work_records", "Work", ShiftLogIcons.WorkRecordsActive, ShiftLogIcons.WorkRecords),
    CALENDAR("calendar", "Calendar", ShiftLogIcons.CalendarActive, ShiftLogIcons.Calendar),
    REPORTS("reports", "Reports", ShiftLogIcons.ReportsActive, ShiftLogIcons.Reports),
    SETTINGS("settings", "Settings", ShiftLogIcons.SettingsActive, ShiftLogIcons.Settings),
}

private enum class PendingExportType {
    JSON_BACKUP,
    ALL_RECORDS_CSV,
    ANALYTICS_REPORT_CSV,
    ANALYTICS_REPORT_PDF,
}

@Composable
fun ShiftLogApp(
    viewModel: ShiftLogViewModel,
) {
    val c = ShiftLogThemeTokens.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val allWorks by viewModel.allWorks.collectAsStateWithLifecycle()
    val recentLocations by viewModel.recentLocations.collectAsStateWithLifecycle()
    val allTimeSummary by viewModel.allTimeSummary.collectAsStateWithLifecycle()
    val todaySummary by viewModel.todaySummary.collectAsStateWithLifecycle()
    val currentMonthSummary by viewModel.currentMonthSummary.collectAsStateWithLifecycle()
    val currentMonthWeeklyBuckets by viewModel.currentMonthWeeklyBuckets.collectAsStateWithLifecycle()
    val pendingWorks by viewModel.pendingWorksOldestFirst.collectAsStateWithLifecycle()
    val allPaymentRows by viewModel.allPaymentRows.collectAsStateWithLifecycle()
    val calendarMonth by viewModel.calendarMonth.collectAsStateWithLifecycle()
    val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
    val filteredHistoryWorks by viewModel.filteredHistoryWorks.collectAsStateWithLifecycle()
    val analyticsFilter by viewModel.analyticsFilter.collectAsStateWithLifecycle()
    val advancedReport by viewModel.advancedReport.collectAsStateWithLifecycle()
    val restorePreview by viewModel.pendingRestorePreview.collectAsStateWithLifecycle()
    val updateUiState by viewModel.updateUiState.collectAsStateWithLifecycle()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var workRecordsMode by remember { mutableIntStateOf(0) } // 0 = Shifts History, 1 = Payments

    // Sheet states
    var showWorkForm by remember { mutableStateOf(false) }
    var editingWork by remember { mutableStateOf<WorkWithPayments?>(null) }
    var formInitialDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var selectedWorkDetailId by remember { mutableStateOf<Long?>(null) }
    var paymentFormWork by remember { mutableStateOf<WorkWithPayments?>(null) }
    var editingPayment by remember { mutableStateOf<PaymentRecordEntity?>(null) }
    var selectedDayIso by remember { mutableStateOf<String?>(null) }

    // Splash & Startup Update Check (guarded to run once per app session)
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(850)
        showSplash = false
        viewModel.checkForUpdatesOnLaunch()
    }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    var toastIsError by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        viewModel.toasts.collect { event ->
            toastMessage = event.message
            toastIsError = event.isError
            delay(2600)
            toastMessage = null
        }
    }

    // Back handling returns non-Home tabs to Home
    BackHandler(enabled = activeTab != MainTab.HOME) {
        activeTab = MainTab.HOME
    }

    // --- SAF Document Export & Import Launchers ---
    var pendingExportType by remember { mutableStateOf<PendingExportType?>(null) }

    val createTextDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*"),
    ) { uri: Uri? ->
        val type = pendingExportType
        pendingExportType = null
        if (uri == null || type == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                when (type) {
                    PendingExportType.JSON_BACKUP -> {
                        val content = viewModel.generateBackupJson()
                        val bytes = content.toByteArray(Charsets.UTF_8)
                        withContext(Dispatchers.IO) {
                            DocumentExportHelper.writeBytesToUri(
                                contentResolver = context.contentResolver,
                                uri = uri,
                                bytes = bytes,
                            ).getOrThrow()
                        }
                        "Backup exported"
                    }
                    PendingExportType.ALL_RECORDS_CSV -> {
                        val content = viewModel.generateRecordsCsv() ?: error("No records to export yet.")
                        val bytes = content.toByteArray(Charsets.UTF_8)
                        withContext(Dispatchers.IO) {
                            DocumentExportHelper.writeBytesToUri(
                                contentResolver = context.contentResolver,
                                uri = uri,
                                bytes = bytes,
                            ).getOrThrow()
                        }
                        "Records CSV exported"
                    }
                    PendingExportType.ANALYTICS_REPORT_CSV -> {
                        val content = viewModel.generateAnalyticsReportCsv()
                        val bytes = content.toByteArray(Charsets.UTF_8)
                        withContext(Dispatchers.IO) {
                            DocumentExportHelper.writeBytesToUri(
                                contentResolver = context.contentResolver,
                                uri = uri,
                                bytes = bytes,
                            ).getOrThrow()
                        }
                        "Analytics CSV exported"
                    }
                    PendingExportType.ANALYTICS_REPORT_PDF -> {
                        val bytes = withContext(Dispatchers.Default) { viewModel.generateAnalyticsReportPdfBytes() }
                        withContext(Dispatchers.IO) {
                            DocumentExportHelper.writeBytesToUri(
                                contentResolver = context.contentResolver,
                                uri = uri,
                                bytes = bytes,
                            ).getOrThrow()
                        }
                        "Analytics PDF exported"
                    }
                }
            }.onSuccess { msg ->
                viewModel.showToast(msg)
            }.onFailure { err ->
                viewModel.showToast(err.message ?: "Export failed", isError = true)
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: ""
                }
            }.onSuccess { json ->
                viewModel.inspectRestoreJson(json)
            }.onFailure {
                viewModel.showToast("Could not read backup file.", isError = true)
            }
        }
    }

    fun launchExport(type: PendingExportType, fileName: String) {
        pendingExportType = type
        createTextDocLauncher.launch(fileName)
    }

    fun shareAnalyticsPdf() {
        scope.launch {
            val bytes = withContext(Dispatchers.Default) { viewModel.generateAnalyticsReportPdfBytes() }
            val name = "SHIFTLOG_${advancedReport.periodType.label}_${DateUtils.exportFileTimestamp()}.pdf"
            ReportShareHelper.shareBytes(
                context = context,
                fileName = name,
                mimeType = "application/pdf",
                bytes = bytes,
                subject = "SHIFTLOG ${advancedReport.periodLabel} Report",
            ).onFailure {
                viewModel.showToast("Unable to share PDF report.", isError = true)
            }
        }
    }

    fun shareAnalyticsCsv() {
        scope.launch {
            val csv = viewModel.generateAnalyticsReportCsv()
            val name = "SHIFTLOG_${advancedReport.periodType.label}_${DateUtils.exportFileTimestamp()}.csv"
            ReportShareHelper.shareBytes(
                context = context,
                fileName = name,
                mimeType = "text/csv",
                bytes = csv.toByteArray(Charsets.UTF_8),
                subject = "SHIFTLOG ${advancedReport.periodLabel} Report",
            ).onFailure {
                viewModel.showToast("Unable to share CSV report.", isError = true)
            }
        }
    }

    fun openAddWork(dateIso: String = DateUtils.todayIso()) {
        editingWork = null
        formInitialDate = dateIso
        showWorkForm = true
    }

    val floatingNavItems = remember {
        MainTab.entries.map { tab ->
            FloatingNavItem(
                routeId = tab.routeId,
                label = tab.label,
                selectedIcon = tab.selectedIcon,
                unselectedIcon = tab.unselectedIcon,
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidGlassBackdrop()

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                // Adaptive Navigation Rail on Medium/Expanded screens (tablets & foldables)
                if (isWide) {
                    NavigationRail(
                        containerColor = c.plumHero.copy(alpha = 0.94f),
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
                            ) {
                                ShiftLogBrandMark(size = 40.dp)
                                Spacer(modifier = Modifier.height(14.dp))
                                LiquidGlassFab(onClick = { openAddWork() })
                            }
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .statusBarsPadding(),
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label, fontSize = 11.sp) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MidnightPlum,
                                    selectedTextColor = c.mint,
                                    indicatorColor = c.mint,
                                    unselectedIconColor = SurfaceWhite.copy(alpha = 0.70f),
                                    unselectedTextColor = SurfaceWhite.copy(alpha = 0.70f),
                                ),
                            )
                        }
                    }
                }

                // Main Content Area with status bar inset; bottom scrolls behind Floating Pill Bar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp),
                    ) {
                        Crossfade(
                            targetState = activeTab,
                            animationSpec = tween(durationMillis = 200),
                            label = "main_tab_crossfade",
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    allTimeSummary = allTimeSummary,
                                    todaySummary = todaySummary,
                                    currentMonthSummary = currentMonthSummary,
                                    currentMonthWeeklyBuckets = currentMonthWeeklyBuckets,
                                    recentWorks = allWorks,
                                    recentPayments = allPaymentRows,
                                    currency = preferences.currency,
                                    onAddWork = { openAddWork() },
                                    onOpenWorkDetail = { selectedWorkDetailId = it },
                                    onNavigatePayments = {
                                        workRecordsMode = 1
                                        activeTab = MainTab.WORK_RECORDS
                                    },
                                    onNavigateHistory = {
                                        workRecordsMode = 0
                                        activeTab = MainTab.WORK_RECORDS
                                    },
                                    onNavigateReports = { activeTab = MainTab.REPORTS },
                                    onNavigateCalendar = { activeTab = MainTab.CALENDAR },
                                    onNavigateSettings = { activeTab = MainTab.SETTINGS },
                                )

                                MainTab.WORK_RECORDS -> WorkRecordsHub(
                                    selectedMode = workRecordsMode,
                                    totalShiftsCount = allWorks.size,
                                    pendingCount = pendingWorks.size,
                                    onSelectMode = { workRecordsMode = it },
                                    shiftsContent = {
                                        HistoryScreen(
                                            filter = historyFilter,
                                            works = filteredHistoryWorks,
                                            currency = preferences.currency,
                                            onQueryChange = viewModel::updateHistoryQuery,
                                            onFromDateChange = viewModel::updateHistoryFromDate,
                                            onToDateChange = viewModel::updateHistoryToDate,
                                            onStatusChange = viewModel::updateHistoryStatus,
                                            onSortChange = viewModel::updateHistorySort,
                                            onClearFilters = viewModel::clearHistoryFilters,
                                            onOpenWorkDetail = { selectedWorkDetailId = it },
                                            onAddWork = { openAddWork() },
                                        )
                                    },
                                    paymentsContent = {
                                        PaymentsScreen(
                                            allTimeSummary = allTimeSummary,
                                            allWorks = allWorks,
                                            pendingWorks = pendingWorks,
                                            paymentRows = allPaymentRows,
                                            currency = preferences.currency,
                                            onQuickAddPayment = { workId ->
                                                allWorks.firstOrNull { it.work.id == workId }?.let { w ->
                                                    editingPayment = null
                                                    paymentFormWork = w
                                                }
                                            },
                                            onOpenWorkDetail = { selectedWorkDetailId = it },
                                        )
                                    },
                                )

                                MainTab.CALENDAR -> WorkCalendarScreen(
                                    monthState = calendarMonth,
                                    allWorks = allWorks,
                                    currency = preferences.currency,
                                    onShiftMonth = viewModel::shiftCalendarMonth,
                                    onDayClick = { selectedDayIso = it },
                                    onAddWorkOnDate = { openAddWork(it) },
                                    onOpenWorkDetail = { selectedWorkDetailId = it },
                                )

                                MainTab.REPORTS -> ReportsScreen(
                                    filter = analyticsFilter,
                                    report = advancedReport,
                                    currency = preferences.currency,
                                    onSelectPeriodType = viewModel::setAnalyticsPeriodType,
                                    onStepPeriod = viewModel::stepAnalyticsPeriod,
                                    onSelectDailyDate = viewModel::setAnalyticsDailyDate,
                                    onSelectCustomStart = viewModel::setAnalyticsCustomStart,
                                    onSelectCustomEnd = viewModel::setAnalyticsCustomEnd,
                                    onShiftCompareMonthA = viewModel::shiftCompareMonthA,
                                    onShiftCompareMonthB = viewModel::shiftCompareMonthB,
                                    onExportPdf = {
                                        launchExport(
                                            PendingExportType.ANALYTICS_REPORT_PDF,
                                            "SHIFTLOG_${advancedReport.periodType.label}_${DateUtils.exportFileTimestamp()}.pdf",
                                        )
                                    },
                                    onExportCsv = {
                                        launchExport(
                                            PendingExportType.ANALYTICS_REPORT_CSV,
                                            "SHIFTLOG_${advancedReport.periodType.label}_${DateUtils.exportFileTimestamp()}.csv",
                                        )
                                    },
                                    onSharePdf = ::shareAnalyticsPdf,
                                    onShareCsv = ::shareAnalyticsCsv,
                                    onOpenWorkDetail = { selectedWorkDetailId = it },
                                )

                                MainTab.SETTINGS -> SettingsScreen(
                                    preferences = preferences,
                                    totalWorksCount = allWorks.size,
                                    updateUiState = updateUiState,
                                    onBack = { activeTab = MainTab.HOME },
                                    onThemeChange = viewModel::setThemeMode,
                                    onCurrencyChange = viewModel::setCurrency,
                                    onExportJsonBackup = {
                                        launchExport(
                                            PendingExportType.JSON_BACKUP,
                                            "SHIFTLOG_backup_${DateUtils.exportFileTimestamp()}.json",
                                        )
                                    },
                                    onImportJsonBackup = {
                                        openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                    },
                                    onExportAllRecordsCsv = {
                                        launchExport(
                                            PendingExportType.ALL_RECORDS_CSV,
                                            "SHIFTLOG_records_${DateUtils.exportFileTimestamp()}.csv",
                                        )
                                    },
                                    onExportAnalyticsPdf = {
                                        launchExport(
                                            PendingExportType.ANALYTICS_REPORT_PDF,
                                            "SHIFTLOG_report_${DateUtils.exportFileTimestamp()}.pdf",
                                        )
                                    },
                                    onUndoRestore = viewModel::undoLastRestore,
                                    onCheckForUpdates = viewModel::checkForUpdatesManually,
                                    onOpenUpdateDialog = viewModel::openUpdateDialog,
                                    onAutoCheckUpdatesChange = viewModel::setAutoCheckUpdates,
                                    onAutoDownloadUpdatesChange = viewModel::setAutoDownloadUpdates,
                                    onSaveGitHubRepo = viewModel::setGitHubUpdateRepo,
                                    onDeleteAllData = viewModel::deleteAllData,
                                )
                            }
                        }
                    }

                    // Bottom scrim + Floating Pill Nav Bar + FAB
                    if (!isWide) {
                        LiquidGlassBottomNavScrim(
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )

                        if (activeTab != MainTab.REPORTS && activeTab != MainTab.SETTINGS) {
                            LiquidGlassFab(
                                onClick = { openAddWork() },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .navigationBarsPadding()
                                    .padding(
                                        end = ShiftLogDimens.FabEndMargin,
                                        bottom = ShiftLogDimens.FabBottomOffset,
                                    ),
                            )
                        }

                        LiquidGlassFloatingNavBar(
                            items = floatingNavItems,
                            selectedIndex = activeTab.ordinal,
                            onSelect = { idx ->
                                activeTab = MainTab.entries[idx]
                            },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }

        // --- Modal Bottom Sheets ---
        if (showWorkForm) {
            WorkFormSheet(
                editingWork = editingWork,
                initialDateIso = formInitialDate,
                recentLocations = recentLocations,
                currency = preferences.currency,
                onDismiss = {
                    showWorkForm = false
                    editingWork = null
                },
                onSaveNew = { date, loc, desc, agreed, initRec, by, payer, notes, overpay, tips, personal, going, ret, onErr ->
                    viewModel.saveNewWork(
                        workDate = date,
                        location = loc,
                        description = desc,
                        agreedAmountMinor = agreed,
                        initialReceivedMinor = initRec,
                        takenByPerson = by,
                        paymentResponsiblePerson = payer,
                        startTime = "",
                        endTime = "",
                        notes = notes,
                        overpaymentReason = overpay,
                        tipsMinor = tips,
                        personalExpensesMinor = personal,
                        goingExpenseMinor = going,
                        returningExpenseMinor = ret,
                        onSuccess = {
                            showWorkForm = false
                            editingWork = null
                        },
                        onError = onErr,
                    )
                },
                onSaveEdit = { id, date, loc, desc, agreed, by, payer, notes, overpay, tips, personal, going, ret, onErr ->
                    viewModel.updateExistingWork(
                        workId = id,
                        workDate = date,
                        location = loc,
                        description = desc,
                        agreedAmountMinor = agreed,
                        takenByPerson = by,
                        paymentResponsiblePerson = payer,
                        startTime = "",
                        endTime = "",
                        notes = notes,
                        overpaymentReason = overpay,
                        tipsMinor = tips,
                        personalExpensesMinor = personal,
                        goingExpenseMinor = going,
                        returningExpenseMinor = ret,
                        onSuccess = {
                            showWorkForm = false
                            editingWork = null
                        },
                        onError = onErr,
                    )
                },
            )
        }

        val detailWork = remember(selectedWorkDetailId, allWorks) {
            selectedWorkDetailId?.let { id -> allWorks.firstOrNull { it.work.id == id } }
        }
        if (detailWork != null) {
            WorkDetailSheet(
                item = detailWork,
                currency = preferences.currency,
                onDismiss = { selectedWorkDetailId = null },
                onEditWork = { w ->
                    selectedWorkDetailId = null
                    editingWork = w
                    showWorkForm = true
                },
                onDeleteWork = { id ->
                    selectedWorkDetailId = null
                    viewModel.deleteWork(id)
                },
                onAddPayment = { w ->
                    editingPayment = null
                    paymentFormWork = w
                },
                onEditPayment = { w, pay ->
                    editingPayment = pay
                    paymentFormWork = w
                },
                onDeletePayment = { payId ->
                    viewModel.deletePayment(payId)
                },
            )
        }

        paymentFormWork?.let { targetWork ->
            val liveWork = allWorks.firstOrNull { it.work.id == targetWork.work.id } ?: targetWork
            PaymentFormSheet(
                work = liveWork,
                editingPayment = editingPayment,
                currency = preferences.currency,
                onDismiss = {
                    paymentFormWork = null
                    editingPayment = null
                },
                onSave = { paymentId, amountMinor, payDate, paidBy, notes, overpay, onErr ->
                    if (paymentId != null) {
                        viewModel.updatePayment(
                            paymentId = paymentId,
                            workId = liveWork.work.id,
                            amountMinor = amountMinor,
                            paymentDate = payDate,
                            paidByPerson = paidBy,
                            notes = notes,
                            overpaymentReason = overpay,
                            onSuccess = {
                                paymentFormWork = null
                                editingPayment = null
                            },
                            onError = onErr,
                        )
                    } else {
                        viewModel.addPayment(
                            workId = liveWork.work.id,
                            amountMinor = amountMinor,
                            paymentDate = payDate,
                            paidByPerson = paidBy,
                            notes = notes,
                            overpaymentReason = overpay,
                            onSuccess = {
                                paymentFormWork = null
                                editingPayment = null
                            },
                            onError = onErr,
                        )
                    }
                },
            )
        }

        selectedDayIso?.let { iso ->
            val worksOnDate = remember(allWorks, iso) {
                allWorks.filter { it.work.workDate == iso }
            }
            DayDetailSheet(
                dateIso = iso,
                worksOnDate = worksOnDate,
                currency = preferences.currency,
                onDismiss = { selectedDayIso = null },
                onAddWorkOnDate = { d ->
                    selectedDayIso = null
                    openAddWork(d)
                },
                onOpenWorkDetail = { id ->
                    selectedDayIso = null
                    selectedWorkDetailId = id
                },
            )
        }

        restorePreview?.let { preview ->
            RestoreBackupSheet(
                preview = preview,
                currency = preferences.currency,
                onMerge = viewModel::confirmMergeRestore,
                onReplace = viewModel::confirmReplaceRestore,
                onDismiss = viewModel::dismissRestorePreview,
            )
        }

        if (showUpdateDialog) {
            UpdateDialogSheet(
                state = updateUiState,
                onStartDownload = { viewModel.startUpdateDownload() },
                onCancelDownload = viewModel::cancelUpdateDownload,
                onInstallUpdate = {
                    viewModel.installVerifiedUpdate { settingsIntent ->
                        runCatching { context.startActivity(settingsIntent) }
                            .onFailure {
                                viewModel.showToast(
                                    "Enable 'Install unknown apps' for SHIFTLOG in Android Settings.",
                                    isError = true,
                                )
                            }
                    }
                },
                onSkipVersion = viewModel::skipAvailableVersion,
                onDismiss = viewModel::dismissUpdateDialog,
            )
        }

        // Toast Feedback Banner
        ShiftLogToastBanner(
            message = toastMessage,
            isError = toastIsError,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp),
        )

        // Splash Overlay
        ShiftLogSplashOverlay(visible = showSplash)
    }
}

/**
 * Unified Work Records Hub for Tab 2 ("Work") featuring a translucent Liquid Glass
 * segmented switcher between Work Shifts (History) and Payments tracking.
 */
@Composable
private fun WorkRecordsHub(
    selectedMode: Int,
    totalShiftsCount: Int,
    pendingCount: Int,
    onSelectMode: (Int) -> Unit,
    shiftsContent: @Composable () -> Unit,
    paymentsContent: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = ShiftLogDimens.ScreenHorizontal,
                    end = ShiftLogDimens.ScreenHorizontal,
                    top = ShiftLogDimens.ScreenTop,
                    bottom = 6.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ShiftLogTopAppBar(
                title = "Work Records",
                subtitle = if (pendingCount > 0) {
                    "$totalShiftsCount ${if (totalShiftsCount == 1) "shift" else "shifts"} • $pendingCount pending payment"
                } else {
                    "$totalShiftsCount ${if (totalShiftsCount == 1) "shift" else "shifts"} • All settled"
                },
            )

            LiquidGlassPillContainer(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    WorkSegmentButton(
                        label = "Work Shifts",
                        icon = if (selectedMode == 0) ShiftLogIcons.WorkRecordsActive else ShiftLogIcons.WorkRecords,
                        selected = selectedMode == 0,
                        onClick = { onSelectMode(0) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("work_segment_shifts"),
                    )
                    WorkSegmentButton(
                        label = if (pendingCount > 0) "Payments ($pendingCount)" else "Payments",
                        icon = if (selectedMode == 1) ShiftLogIcons.PaymentsActive else ShiftLogIcons.Payments,
                        selected = selectedMode == 1,
                        onClick = { onSelectMode(1) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("work_segment_payments"),
                    )
                }
            }
        }

        Crossfade(
            targetState = selectedMode,
            animationSpec = tween(durationMillis = 180),
            modifier = Modifier.weight(1f),
            label = "work_records_mode",
        ) { mode ->
            if (mode == 0) {
                shiftsContent()
            } else {
                paymentsContent()
            }
        }
    }
}

@Composable
private fun WorkSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = ShiftLogThemeTokens.colors
    val bg by animateColorAsState(
        targetValue = when {
            selected && c.isDark -> c.mint
            selected -> c.plumHero
            else -> Color.Transparent
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "segment_bg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            selected && c.isDark -> MidnightPlum
            selected -> c.mint
            else -> c.inkSecondary
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "segment_fg",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(CircleShape)
            .background(bg)
            .then(
                if (selected) {
                    Modifier.border(
                        width = 1.dp,
                        color = if (c.isDark) SurfaceWhite.copy(alpha = 0.42f) else c.mint.copy(alpha = 0.45f),
                        shape = CircleShape,
                    )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = c.mint),
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = fg,
        )
    }
}
