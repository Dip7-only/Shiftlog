package com.example.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.backup.BackupManager
import com.example.data.backup.BackupPreview
import com.example.data.export.ReportPdfGenerator
import com.example.data.local.ShiftLogDatabase
import com.example.data.local.WorkWithPayments
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.preferences.ThemeMode
import com.example.data.preferences.UserPreferences
import com.example.data.repository.ShiftLogRepository
import com.example.data.update.GitHubReleaseConfig
import com.example.data.update.GitHubUpdateManager
import com.example.data.update.ReleaseMetadata
import com.example.data.update.UpdateError
import com.example.data.update.UpdateException
import com.example.data.update.UpdateUiState
import com.example.domain.AdvancedAnalyticsReport
import com.example.domain.AnalyticsEngine
import com.example.domain.AnalyticsFilterState
import com.example.domain.ChartBucket
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.FinancialCalculator
import com.example.domain.FinancialSummary
import com.example.domain.HistorySortOrder
import com.example.domain.MonthlyAndYearlyReportData
import com.example.domain.PaymentHistoryRow
import com.example.domain.PaymentStatus
import com.example.domain.ReportPeriodType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ToastEvent(
    val message: String,
    val isError: Boolean = false,
)

data class HistoryFilterState(
    val query: String = "",
    val fromDateIso: String = "",
    val toDateIso: String = "",
    val statusFilter: PaymentStatus? = null,
    val sortOrder: HistorySortOrder = HistorySortOrder.NEWEST_FIRST,
)

data class CalendarMonthState(
    val year: Int = DateUtils.currentYear(),
    val month1Based: Int = DateUtils.currentMonth(),
)

data class ReportsPeriodState(
    val monthYear: Int = DateUtils.currentYear(),
    val month1Based: Int = DateUtils.currentMonth(),
    val reportYear: Int = DateUtils.currentYear(),
)

class ShiftLogViewModel(
    private val repository: ShiftLogRepository,
    private val preferencesRepository: AppPreferencesRepository,
    private val updateManager: GitHubUpdateManager? = null,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserPreferences(),
    )

    val allWorks: StateFlow<List<WorkWithPayments>> = repository.allWorksWithPayments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    val recentLocations: StateFlow<List<String>> = allWorks
        .map { FinancialCalculator.recentLocations(it, limit = 10) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val allTimeSummary: StateFlow<FinancialSummary> = allWorks
        .map { FinancialCalculator.calculateSummary(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FinancialSummary(),
        )

    val todaySummary: StateFlow<FinancialSummary> = allWorks
        .map { works ->
            val today = DateUtils.todayIso()
            FinancialCalculator.calculateSummary(works.filter { it.work.workDate == today })
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FinancialSummary(),
        )

    val currentMonthSummary: StateFlow<FinancialSummary> = allWorks
        .map { works ->
            val prefix = DateUtils.monthPrefix(DateUtils.currentYear(), DateUtils.currentMonth())
            FinancialCalculator.calculateSummary(works.filter { it.work.workDate.startsWith(prefix) })
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FinancialSummary(),
        )

    val currentMonthWeeklyBuckets: StateFlow<List<ChartBucket>> = allWorks
        .map { works ->
            FinancialCalculator.buildWeeklyBucketsForMonth(
                allWorks = works,
                year = DateUtils.currentYear(),
                month1Based = DateUtils.currentMonth(),
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val pendingWorksOldestFirst: StateFlow<List<WorkWithPayments>> = allWorks
        .map { works ->
            works.filter { it.pendingMinor > 0L }
                .sortedWith(compareBy<WorkWithPayments> { it.work.workDate }.thenBy { it.work.createdAt })
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val allPaymentRows: StateFlow<List<PaymentHistoryRow>> = allWorks
        .map { works ->
            works.flatMap { item ->
                item.payments.map { payment -> PaymentHistoryRow(payment, item.work) }
            }.sortedWith(
                compareByDescending<PaymentHistoryRow> { it.payment.paymentDate }
                    .thenByDescending { it.payment.createdAt }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    // --- Calendar ---
    private val _calendarMonth = MutableStateFlow(CalendarMonthState())
    val calendarMonth: StateFlow<CalendarMonthState> = _calendarMonth.asStateFlow()

    fun shiftCalendarMonth(delta: Int) {
        _calendarMonth.update { cur ->
            var m = cur.month1Based + delta
            var y = cur.year
            while (m > 12) {
                m -= 12
                y += 1
            }
            while (m < 1) {
                m += 12
                y -= 1
            }
            CalendarMonthState(year = y.coerceIn(2000, 2100), month1Based = m)
        }
    }

    // --- History Filters ---
    private val _historyFilter = MutableStateFlow(HistoryFilterState())
    val historyFilter: StateFlow<HistoryFilterState> = _historyFilter.asStateFlow()

    val filteredHistoryWorks: StateFlow<List<WorkWithPayments>> =
        combine(allWorks, _historyFilter) { works, filter ->
            FinancialCalculator.filterHistoryWorks(
                works = works,
                query = filter.query,
                fromDateIso = filter.fromDateIso.ifBlank { null },
                toDateIso = filter.toDateIso.ifBlank { null },
                statusFilter = filter.statusFilter,
                sortOrder = filter.sortOrder,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun updateHistoryQuery(query: String) {
        _historyFilter.update { it.copy(query = query) }
    }

    fun updateHistoryFromDate(dateIso: String) {
        _historyFilter.update { it.copy(fromDateIso = dateIso) }
    }

    fun updateHistoryToDate(dateIso: String) {
        _historyFilter.update { it.copy(toDateIso = dateIso) }
    }

    fun updateHistoryStatus(status: PaymentStatus?) {
        _historyFilter.update { it.copy(statusFilter = status) }
    }

    fun updateHistorySort(order: HistorySortOrder) {
        _historyFilter.update { it.copy(sortOrder = order) }
    }

    fun clearHistoryFilters() {
        _historyFilter.value = HistoryFilterState()
    }

    // --- Reports ---
    private val _reportsPeriod = MutableStateFlow(ReportsPeriodState())
    val reportsPeriod: StateFlow<ReportsPeriodState> = _reportsPeriod.asStateFlow()

    val combinedReport: StateFlow<MonthlyAndYearlyReportData> =
        combine(allWorks, _reportsPeriod) { works, period ->
            FinancialCalculator.buildCombinedReport(
                allWorks = works,
                monthYear = period.monthYear,
                month1Based = period.month1Based,
                reportYear = period.reportYear,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FinancialCalculator.buildCombinedReport(
                allWorks = emptyList(),
                monthYear = DateUtils.currentYear(),
                month1Based = DateUtils.currentMonth(),
                reportYear = DateUtils.currentYear(),
            ),
        )

    fun shiftReportMonth(delta: Int) {
        _reportsPeriod.update { cur ->
            var m = cur.month1Based + delta
            var y = cur.monthYear
            while (m > 12) {
                m -= 12
                y += 1
            }
            while (m < 1) {
                m += 12
                y -= 1
            }
            cur.copy(monthYear = y.coerceIn(2000, 2100), month1Based = m)
        }
    }

    fun shiftReportYear(delta: Int) {
        _reportsPeriod.update { cur ->
            cur.copy(reportYear = (cur.reportYear + delta).coerceIn(2000, 2100))
        }
    }

    // --- Advanced Analytics & Comparison ---
    private val _analyticsFilter = MutableStateFlow(AnalyticsFilterState())
    val analyticsFilter: StateFlow<AnalyticsFilterState> = _analyticsFilter.asStateFlow()

    val advancedReport: StateFlow<AdvancedAnalyticsReport> =
        combine(allWorks, _analyticsFilter) { works, filter ->
            AnalyticsEngine.buildReport(allWorks = works, filter = filter)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AnalyticsEngine.buildReport(
                allWorks = emptyList(),
                filter = AnalyticsFilterState(),
            ),
        )

    fun setAnalyticsPeriodType(type: ReportPeriodType) {
        _analyticsFilter.update { it.copy(periodType = type) }
    }

    fun setAnalyticsDailyDate(isoDate: String) {
        if (!DateUtils.isValidIsoDate(isoDate)) return
        _analyticsFilter.update { it.copy(selectedDateIso = isoDate) }
    }

    fun stepAnalyticsPeriod(delta: Int) {
        _analyticsFilter.update { cur ->
            when (cur.periodType) {
                ReportPeriodType.DAILY -> cur.copy(
                    selectedDateIso = DateUtils.addDays(cur.selectedDateIso, delta),
                )
                ReportPeriodType.WEEKLY -> cur.copy(
                    weekAnchorIso = DateUtils.addDays(cur.weekAnchorIso, delta * 7),
                )
                ReportPeriodType.MONTHLY -> {
                    val (y, m) = DateUtils.shiftYearMonth(cur.monthYear, cur.month1Based, delta)
                    cur.copy(monthYear = y, month1Based = m)
                }
                ReportPeriodType.YEARLY -> cur.copy(
                    reportYear = (cur.reportYear + delta).coerceIn(2000, 2100),
                )
                ReportPeriodType.CUSTOM -> {
                    val span = DateUtils.daysBetweenInclusive(cur.customStartIso, cur.customEndIso)
                    cur.copy(
                        customStartIso = DateUtils.addDays(cur.customStartIso, delta * span),
                        customEndIso = DateUtils.addDays(cur.customEndIso, delta * span),
                    )
                }
            }
        }
    }

    fun setAnalyticsCustomStart(isoDate: String) {
        if (!DateUtils.isValidIsoDate(isoDate)) return
        _analyticsFilter.update { cur ->
            val end = if (cur.customEndIso < isoDate) isoDate else cur.customEndIso
            cur.copy(customStartIso = isoDate, customEndIso = end)
        }
    }

    fun setAnalyticsCustomEnd(isoDate: String) {
        if (!DateUtils.isValidIsoDate(isoDate)) return
        _analyticsFilter.update { cur ->
            val start = if (cur.customStartIso > isoDate) isoDate else cur.customStartIso
            cur.copy(customStartIso = start, customEndIso = isoDate)
        }
    }

    fun shiftCompareMonthA(delta: Int) {
        _analyticsFilter.update { cur ->
            val (y, m) = DateUtils.shiftYearMonth(cur.compareMonthAYear, cur.compareMonthA, delta)
            cur.copy(compareMonthAYear = y, compareMonthA = m)
        }
    }

    fun shiftCompareMonthB(delta: Int) {
        _analyticsFilter.update { cur ->
            val (y, m) = DateUtils.shiftYearMonth(cur.compareMonthBYear, cur.compareMonthB, delta)
            cur.copy(compareMonthBYear = y, compareMonthB = m)
        }
    }

    fun generateAnalyticsReportCsv(): String {
        return BackupManager.exportAnalyticsReportToCsv(advancedReport.value, preferences.value.currency)
    }

    fun generateAnalyticsReportPdfBytes(): ByteArray {
        return ReportPdfGenerator.generatePdfBytes(advancedReport.value, preferences.value.currency)
    }

    // --- Restore Preview & Toast ---
    private val _pendingRestorePreview = MutableStateFlow<BackupPreview?>(null)
    val pendingRestorePreview: StateFlow<BackupPreview?> = _pendingRestorePreview.asStateFlow()

    private val _toasts = MutableSharedFlow<ToastEvent>(extraBufferCapacity = 4)
    val toasts: SharedFlow<ToastEvent> = _toasts.asSharedFlow()

    // --- In-App Update System (GitHub Releases, isolated from financial records) ---
    private val _updateUiState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateUiState: StateFlow<UpdateUiState> = _updateUiState.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    private var hasCheckedOnLaunch = false
    private var downloadJob: Job? = null
    private var lastVerifiedApkPath: String? = null

    fun checkForUpdatesOnLaunch() {
        if (hasCheckedOnLaunch) return
        hasCheckedOnLaunch = true
        val manager = updateManager ?: return
        viewModelScope.launch {
            val prefs = preferencesRepository.preferences.first()
            if (!prefs.autoCheckUpdates) return@launch
            if (prefs.githubUpdateRepo.isBlank()) return@launch
            performUpdateCheck(manager = manager, prefs = prefs, isManual = false)
        }
    }

    fun checkForUpdatesManually() {
        val manager = updateManager ?: return
        if (_updateUiState.value is UpdateUiState.Checking ||
            _updateUiState.value is UpdateUiState.Downloading ||
            _updateUiState.value is UpdateUiState.Verifying
        ) {
            return
        }
        viewModelScope.launch {
            val prefs = preferencesRepository.preferences.first()
            performUpdateCheck(manager = manager, prefs = prefs, isManual = true)
        }
    }

    private suspend fun performUpdateCheck(
        manager: GitHubUpdateManager,
        prefs: UserPreferences,
        isManual: Boolean,
    ) {
        _updateUiState.value = UpdateUiState.Checking
        val result = manager.checkForUpdate(
            repoSlug = prefs.githubUpdateRepo,
            currentVersionCode = BuildConfig.VERSION_CODE,
            currentVersionName = BuildConfig.VERSION_NAME,
        )
        result.onSuccess { check ->
            val now = System.currentTimeMillis()
            preferencesRepository.setLastUpdateCheckMillis(now)
            if (!check.updateAvailable) {
                _updateUiState.value = UpdateUiState.UpToDate(checkedAtMillis = now)
                if (isManual) {
                    showToast("SHIFTLOG is up to date (v${BuildConfig.VERSION_NAME})")
                }
            } else {
                val isSkipped = !check.isMandatory && prefs.skippedVersionCode == check.metadata.versionCode
                _updateUiState.value = UpdateUiState.UpdateAvailable(
                    metadata = check.metadata,
                    isMandatory = check.isMandatory,
                )
                if (isManual || !isSkipped) {
                    _showUpdateDialog.value = true
                    if (prefs.autoDownloadUpdates) {
                        startUpdateDownload(check.metadata, check.isMandatory)
                    }
                }
            }
        }.onFailure { err ->
            val updateError = (err as? UpdateException)?.error
                ?: UpdateError.GitHubUnavailable(err.message)
            if (isManual) {
                _updateUiState.value = UpdateUiState.Error(error = updateError)
                showToast(updateError.userMessage, isError = true)
            } else {
                // Keep startup check unobtrusive if offline or GitHub is temporarily unreachable
                _updateUiState.value = UpdateUiState.Idle
            }
        }
    }

    fun startUpdateDownload(
        explicitMetadata: ReleaseMetadata? = null,
        explicitMandatory: Boolean? = null,
    ) {
        val manager = updateManager ?: return
        val current = _updateUiState.value
        val metadata = explicitMetadata ?: when (current) {
            is UpdateUiState.UpdateAvailable -> current.metadata
            is UpdateUiState.Error -> current.metadata
            is UpdateUiState.ReadyToInstall -> current.metadata
            else -> null
        } ?: return
        val isMandatory = explicitMandatory ?: when (current) {
            is UpdateUiState.UpdateAvailable -> current.isMandatory
            is UpdateUiState.Error -> current.isMandatory
            is UpdateUiState.ReadyToInstall -> current.isMandatory
            else -> false
        }

        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _updateUiState.value = UpdateUiState.Downloading(
                metadata = metadata,
                isMandatory = isMandatory,
                bytesDownloaded = 0L,
                totalBytes = metadata.apkSize,
            )
            try {
                val res = manager.downloadAndVerifyApk(
                    metadata = metadata,
                    currentVersionCode = BuildConfig.VERSION_CODE,
                    onProgress = { downloaded, total ->
                        if (downloaded >= total && total > 0L) {
                            _updateUiState.value = UpdateUiState.Verifying(
                                metadata = metadata,
                                isMandatory = isMandatory,
                            )
                        } else {
                            _updateUiState.value = UpdateUiState.Downloading(
                                metadata = metadata,
                                isMandatory = isMandatory,
                                bytesDownloaded = downloaded,
                                totalBytes = total,
                            )
                        }
                    },
                )
                res.onSuccess { verifiedFile ->
                    lastVerifiedApkPath = verifiedFile.absolutePath
                    _updateUiState.value = UpdateUiState.ReadyToInstall(
                        metadata = metadata,
                        isMandatory = isMandatory,
                        apkFilePath = verifiedFile.absolutePath,
                    )
                    showToast("Update v${metadata.versionName} verified and ready to install")
                }.onFailure { err ->
                    val updateError = (err as? UpdateException)?.error
                        ?: UpdateError.DownloadInterrupted(err.message)
                    _updateUiState.value = UpdateUiState.Error(
                        error = updateError,
                        metadata = metadata,
                        isMandatory = isMandatory,
                    )
                }
            } catch (_: CancellationException) {
                _updateUiState.value = UpdateUiState.UpdateAvailable(
                    metadata = metadata,
                    isMandatory = isMandatory,
                )
            }
        }
    }

    fun cancelUpdateDownload() {
        downloadJob?.cancel()
        downloadJob = null
    }

    fun installVerifiedUpdate(onRequestInstallPermission: (Intent) -> Unit) {
        val manager = updateManager ?: return
        val state = _updateUiState.value
        val (metadata, isMandatory, apkPath) = when (state) {
            is UpdateUiState.ReadyToInstall -> Triple(state.metadata, state.isMandatory, state.apkFilePath)
            is UpdateUiState.Error -> {
                val meta = state.metadata ?: return
                val cached = lastVerifiedApkPath?.takeIf { File(it).isFile }
                if (cached == null) {
                    startUpdateDownload(meta, state.isMandatory)
                    return
                }
                Triple(meta, state.isMandatory, cached)
            }
            else -> return
        }

        val apkFile = File(apkPath)
        val result = manager.launchVerifiedInstaller(
            apkFile = apkFile,
            expectedSha256 = metadata.sha256,
            currentVersionCode = BuildConfig.VERSION_CODE,
        )
        result.onSuccess {
            _updateUiState.value = UpdateUiState.ReadyToInstall(
                metadata = metadata,
                isMandatory = isMandatory,
                apkFilePath = apkFile.absolutePath,
            )
        }.onFailure { err ->
            val updateError = (err as? UpdateException)?.error
                ?: UpdateError.IncompatibleApk(err.message ?: "Unable to install update.")
            if (updateError is UpdateError.InstallPermissionDenied) {
                _updateUiState.value = UpdateUiState.Error(
                    error = updateError,
                    metadata = metadata,
                    isMandatory = isMandatory,
                )
                onRequestInstallPermission(manager.getUnknownSourcesSettingsIntent())
            } else {
                lastVerifiedApkPath = null
                _updateUiState.value = UpdateUiState.Error(
                    error = updateError,
                    metadata = metadata,
                    isMandatory = isMandatory,
                )
                showToast(updateError.userMessage, isError = true)
            }
        }
    }

    fun openUpdateDialog() {
        _showUpdateDialog.value = true
    }

    fun dismissUpdateDialog() {
        val state = _updateUiState.value
        val isMandatory = when (state) {
            is UpdateUiState.UpdateAvailable -> state.isMandatory
            is UpdateUiState.Downloading -> state.isMandatory
            is UpdateUiState.Verifying -> state.isMandatory
            is UpdateUiState.ReadyToInstall -> state.isMandatory
            is UpdateUiState.Error -> state.isMandatory
            else -> false
        }
        if (!isMandatory) {
            _showUpdateDialog.value = false
        }
    }

    fun skipAvailableVersion() {
        val state = _updateUiState.value
        val meta = when (state) {
            is UpdateUiState.UpdateAvailable -> if (!state.isMandatory) state.metadata else null
            is UpdateUiState.ReadyToInstall -> if (!state.isMandatory) state.metadata else null
            is UpdateUiState.Error -> if (!state.isMandatory) state.metadata else null
            else -> null
        } ?: return
        viewModelScope.launch {
            preferencesRepository.setSkippedVersionCode(meta.versionCode)
            _showUpdateDialog.value = false
            showToast("Skipped update v${meta.versionName}")
        }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoCheckUpdates(enabled)
        }
    }

    fun setAutoDownloadUpdates(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoDownloadUpdates(enabled)
        }
    }

    fun setGitHubUpdateRepo(rawRepo: String, onError: (String) -> Unit, onSaved: () -> Unit) {
        val trimmed = rawRepo.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch {
                preferencesRepository.setGitHubUpdateRepo("")
                _updateUiState.value = UpdateUiState.Idle
                showToast("GitHub update repository cleared")
                onSaved()
            }
            return
        }
        val normalized = GitHubReleaseConfig.normalizeRepoSlug(trimmed)
        if (!GitHubReleaseConfig.isValidRepoSlug(normalized)) {
            onError("Enter a valid GitHub repository in 'owner/repo' format (e.g. username/shiftlog).")
            return
        }
        viewModelScope.launch {
            preferencesRepository.setGitHubUpdateRepo(normalized)
            _updateUiState.value = UpdateUiState.Idle
            showToast("Update repository saved: $normalized")
            onSaved()
        }
    }

    fun observeWork(workId: Long): Flow<WorkWithPayments?> = repository.observeWorkById(workId)

    // --- Work CRUD ---
    fun saveNewWork(
        workDate: String,
        location: String,
        description: String,
        agreedAmountMinor: Long,
        initialReceivedMinor: Long,
        takenByPerson: String,
        paymentResponsiblePerson: String,
        startTime: String,
        endTime: String,
        notes: String,
        overpaymentReason: String,
        tipsMinor: Long = 0L,
        personalExpensesMinor: Long = 0L,
        goingExpenseMinor: Long = 0L,
        returningExpenseMinor: Long = 0L,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
            repository.addWork(
                workDate = workDate,
                location = location,
                description = description,
                agreedAmountMinor = agreedAmountMinor,
                initialReceivedMinor = initialReceivedMinor,
                takenByPerson = takenByPerson,
                paymentResponsiblePerson = paymentResponsiblePerson,
                startTime = startTime,
                endTime = endTime,
                notes = notes,
                overpaymentReason = overpaymentReason,
                tipsMinor = tipsMinor,
                personalExpensesMinor = personalExpensesMinor,
                goingExpenseMinor = goingExpenseMinor,
                returningExpenseMinor = returningExpenseMinor,
            ).onSuccess {
                showToast("Work saved")
                onSuccess()
            }.onFailure { err ->
                val msg = err.message ?: "Unable to save work."
                showToast(msg, isError = true)
                onError(msg)
            }
        }
    }

    fun updateExistingWork(
        workId: Long,
        workDate: String,
        location: String,
        description: String,
        agreedAmountMinor: Long,
        takenByPerson: String,
        paymentResponsiblePerson: String,
        startTime: String,
        endTime: String,
        notes: String,
        overpaymentReason: String,
        tipsMinor: Long = 0L,
        personalExpensesMinor: Long = 0L,
        goingExpenseMinor: Long = 0L,
        returningExpenseMinor: Long = 0L,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
            repository.updateWork(
                workId = workId,
                workDate = workDate,
                location = location,
                description = description,
                agreedAmountMinor = agreedAmountMinor,
                takenByPerson = takenByPerson,
                paymentResponsiblePerson = paymentResponsiblePerson,
                startTime = startTime,
                endTime = endTime,
                notes = notes,
                overpaymentReason = overpaymentReason,
                tipsMinor = tipsMinor,
                personalExpensesMinor = personalExpensesMinor,
                goingExpenseMinor = goingExpenseMinor,
                returningExpenseMinor = returningExpenseMinor,
            ).onSuccess {
                showToast("Work updated")
                onSuccess()
            }.onFailure { err ->
                val msg = err.message ?: "Unable to save work."
                showToast(msg, isError = true)
                onError(msg)
            }
        }
    }

    fun deleteWork(workId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteWork(workId)
                .onSuccess {
                    showToast("Work deleted")
                    onDeleted()
                }
                .onFailure { err ->
                    showToast(err.message ?: "Failed to delete work", isError = true)
                }
        }
    }

    // --- Payment CRUD ---
    fun addPayment(
        workId: Long,
        amountMinor: Long,
        paymentDate: String,
        paidByPerson: String,
        notes: String,
        overpaymentReason: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
            repository.addPayment(
                workId = workId,
                amountMinor = amountMinor,
                paymentDate = paymentDate,
                paidByPerson = paidByPerson,
                notes = notes,
                overpaymentReason = overpaymentReason,
            ).onSuccess {
                showToast("Payment saved")
                onSuccess()
            }.onFailure { err ->
                val msg = err.message ?: "Unable to save payment."
                showToast(msg, isError = true)
                onError(msg)
            }
        }
    }

    fun updatePayment(
        paymentId: Long,
        workId: Long,
        amountMinor: Long,
        paymentDate: String,
        paidByPerson: String,
        notes: String,
        overpaymentReason: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        viewModelScope.launch {
            repository.updatePayment(
                paymentId = paymentId,
                workId = workId,
                amountMinor = amountMinor,
                paymentDate = paymentDate,
                paidByPerson = paidByPerson,
                notes = notes,
                overpaymentReason = overpaymentReason,
            ).onSuccess {
                showToast("Payment updated")
                onSuccess()
            }.onFailure { err ->
                val msg = err.message ?: "Unable to update payment."
                showToast(msg, isError = true)
                onError(msg)
            }
        }
    }

    fun deletePayment(paymentId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deletePayment(paymentId)
                .onSuccess {
                    showToast("Payment deleted")
                    onDeleted()
                }
                .onFailure { err ->
                    showToast(err.message ?: "Failed to delete payment", isError = true)
                }
        }
    }

    // --- Settings ---
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            preferencesRepository.setCurrency(currency)
            showToast("Currency set to ${currency.code}")
        }
    }

    // --- Backup, Restore (Merge & Replace + Undo), Export, Wipe ---
    suspend fun generateBackupJson(): String {
        val works = repository.getAllWorksOnce()
        return BackupManager.serializeToJson(works)
    }

    suspend fun generateRecordsCsv(): String? {
        val works = repository.getAllWorksOnce()
        if (works.isEmpty()) return null
        return BackupManager.exportRecordsToCsv(works, preferences.value.currency)
    }

    fun generateCurrentReportCsv(): String {
        return BackupManager.exportReportToCsv(combinedReport.value, preferences.value.currency)
    }

    fun inspectRestoreJson(jsonContent: String) {
        BackupManager.parseAndValidateBackup(jsonContent)
            .onSuccess { preview ->
                _pendingRestorePreview.value = preview
            }
            .onFailure { err ->
                showToast(err.message ?: "Backup file is invalid or corrupted.", isError = true)
            }
    }

    fun dismissRestorePreview() {
        _pendingRestorePreview.value = null
    }

    fun confirmMergeRestore() {
        val preview = _pendingRestorePreview.value ?: return
        viewModelScope.launch {
            val currentWorks = repository.getAllWorksOnce()
            preferencesRepository.saveUndoSnapshot(BackupManager.serializeToJson(currentWorks))
            repository.mergeFromBackup(preview.works, preview.payments)
                .onSuccess { res ->
                    _pendingRestorePreview.value = null
                    val label = if (res.addedWorks == 1) "record" else "records"
                    showToast("${res.addedWorks} new $label added; ${res.skippedDuplicates} skipped")
                }
                .onFailure { err ->
                    _pendingRestorePreview.value = null
                    showToast(err.message ?: "Merge failed", isError = true)
                }
        }
    }

    fun confirmReplaceRestore() {
        val preview = _pendingRestorePreview.value ?: return
        viewModelScope.launch {
            val currentWorks = repository.getAllWorksOnce()
            preferencesRepository.saveUndoSnapshot(BackupManager.serializeToJson(currentWorks))
            repository.replaceAllFromBackup(preview.works, preview.payments)
                .onSuccess {
                    _pendingRestorePreview.value = null
                    showToast("Backup restored")
                }
                .onFailure { err ->
                    _pendingRestorePreview.value = null
                    showToast(err.message ?: "Restore failed", isError = true)
                }
        }
    }

    fun undoLastRestore() {
        viewModelScope.launch {
            val snapshot = preferencesRepository.getUndoSnapshot()
            if (snapshot.isNullOrBlank()) {
                showToast("Nothing to undo.", isError = true)
                return@launch
            }
            BackupManager.parseAndValidateBackup(snapshot)
                .onSuccess { prev ->
                    repository.replaceAllFromBackup(prev.works, prev.payments)
                        .onSuccess {
                            preferencesRepository.clearUndoSnapshot()
                            showToast("Previous data restored")
                        }
                        .onFailure {
                            showToast("Could not undo restore.", isError = true)
                        }
                }
                .onFailure {
                    showToast("Nothing to undo.", isError = true)
                }
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllData()
                .onSuccess { showToast("All data deleted") }
                .onFailure { err -> showToast(err.message ?: "Delete failed", isError = true) }
        }
    }

    fun showToast(message: String, isError: Boolean = false) {
        _toasts.tryEmit(ToastEvent(message, isError))
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = ShiftLogDatabase.getInstance(appContext)
                    val repo = ShiftLogRepository(db.shiftLogDao())
                    val prefs = AppPreferencesRepository(appContext)
                    val updater = GitHubUpdateManager.createDefault(appContext)
                    return ShiftLogViewModel(repo, prefs, updater) as T
                }
            }
        }
    }
}
