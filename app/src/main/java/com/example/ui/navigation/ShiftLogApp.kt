package com.example.ui.navigation

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.export.ReportShareHelper
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.WorkWithPayments
import com.example.domain.DateUtils
import com.example.ui.components.ShiftLogBrandMark
import com.example.ui.components.ShiftLogSplashOverlay
import com.example.ui.components.ShiftLogToastBanner
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PaymentsScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkCalendarScreen
import com.example.ui.sheets.DayDetailSheet
import com.example.ui.sheets.PaymentFormSheet
import com.example.ui.sheets.RestoreBackupSheet
import com.example.ui.sheets.WorkDetailSheet
import com.example.ui.sheets.WorkFormSheet
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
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
    HOME("dashboard", "Home", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    CALENDAR("calendar", "Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    PAYMENTS("payments", "Payments", Icons.Rounded.Payments, Icons.Outlined.Payments),
    HISTORY("history", "History", Icons.Rounded.History, Icons.Outlined.History),
    REPORTS("reports", "Reports", Icons.Rounded.Analytics, Icons.Outlined.Analytics),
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

    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var showSettings by remember { mutableStateOf(false) }

    // Sheet states
    var showWorkForm by remember { mutableStateOf(false) }
    var editingWork by remember { mutableStateOf<WorkWithPayments?>(null) }
    var formInitialDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var selectedWorkDetailId by remember { mutableStateOf<Long?>(null) }
    var paymentFormWork by remember { mutableStateOf<WorkWithPayments?>(null) }
    var editingPayment by remember { mutableStateOf<PaymentRecordEntity?>(null) }
    var selectedDayIso by remember { mutableStateOf<String?>(null) }

    // Splash & Toast state
    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(850)
        showSplash = false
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

    // Back handling for Settings and non-Home tabs
    BackHandler(enabled = showSettings || activeTab != MainTab.HOME) {
        if (showSettings) {
            showSettings = false
        } else {
            activeTab = MainTab.HOME
        }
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
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
                        }
                        "Backup exported"
                    }
                    PendingExportType.ALL_RECORDS_CSV -> {
                        val content = viewModel.generateRecordsCsv() ?: error("No records to export yet.")
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
                        }
                        "Records CSV exported"
                    }
                    PendingExportType.ANALYTICS_REPORT_CSV -> {
                        val content = viewModel.generateAnalyticsReportCsv()
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
                        }
                        "Analytics CSV exported"
                    }
                    PendingExportType.ANALYTICS_REPORT_PDF -> {
                        val bytes = withContext(Dispatchers.Default) { viewModel.generateAnalyticsReportPdfBytes() }
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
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

    Box(modifier = Modifier.fillMaxSize().background(c.background)) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                // Adaptive Navigation Rail on Medium/Expanded screens
                if (isWide && !showSettings) {
                    NavigationRail(
                        containerColor = MidnightPlum,
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 12.dp, bottom = 12.dp),
                            ) {
                                ShiftLogBrandMark(size = 40.dp)
                                Spacer(modifier = Modifier.height(14.dp))
                                FloatingActionButton(
                                    onClick = { openAddWork() },
                                    containerColor = FreshMint,
                                    contentColor = MidnightPlum,
                                    shape = RoundedCornerShape(16.dp),
                                    elevation = FloatingActionButtonDefaults.elevation(0.dp),
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Add work")
                                }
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
                                    selectedTextColor = FreshMint,
                                    indicatorColor = FreshMint,
                                    unselectedIconColor = SurfaceWhite.copy(alpha = 0.65f),
                                    unselectedTextColor = SurfaceWhite.copy(alpha = 0.65f),
                                ),
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = c.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    floatingActionButton = {
                        if (!isWide && !showSettings && activeTab != MainTab.REPORTS) {
                            FloatingActionButton(
                                onClick = { openAddWork() },
                                containerColor = FreshMint,
                                contentColor = MidnightPlum,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.testTag("main_add_fab"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add new work")
                            }
                        }
                    },
                    bottomBar = {
                        if (!isWide && !showSettings) {
                            MidnightPlumBottomBar(
                                activeTab = activeTab,
                                onSelectTab = { activeTab = it },
                            )
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 760.dp),
                        ) {
                            if (showSettings) {
                                SettingsScreen(
                                    preferences = preferences,
                                    totalWorksCount = allWorks.size,
                                    onBack = { showSettings = false },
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
                                    onDeleteAllData = viewModel::deleteAllData,
                                )
                            } else {
                                when (activeTab) {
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
                                        onNavigatePayments = { activeTab = MainTab.PAYMENTS },
                                        onNavigateHistory = { activeTab = MainTab.HISTORY },
                                        onNavigateReports = { activeTab = MainTab.REPORTS },
                                        onNavigateCalendar = { activeTab = MainTab.CALENDAR },
                                        onNavigateSettings = { showSettings = true },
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

                                    MainTab.PAYMENTS -> PaymentsScreen(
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

                                    MainTab.HISTORY -> HistoryScreen(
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
                                }
                            }
                        }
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

        // Toast Feedback Banner
        ShiftLogToastBanner(
            message = toastMessage,
            isError = toastIsError,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 20.dp, end = 20.dp),
        )

        // Branded v4.0.0 Splash Overlay
        ShiftLogSplashOverlay(visible = showSplash)
    }
}

@Composable
private fun MidnightPlumBottomBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
) {
    Surface(
        color = MidnightPlum,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        border = BorderStroke(1.dp, SoftLavender.copy(alpha = 0.16f)),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val selected = activeTab == tab
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("nav_${tab.routeId}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) FreshMint else Color.Transparent)
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                            tint = if (selected) MidnightPlum else SurfaceWhite.copy(alpha = 0.65f),
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) FreshMint else SurfaceWhite.copy(alpha = 0.65f),
                    )
                }
            }
        }
    }
}
