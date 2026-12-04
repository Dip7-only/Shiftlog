package com.example.ui.sheets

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.backup.BackupPreview
import com.example.data.local.PaymentRecordEntity
import com.example.data.local.WorkWithPayments
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.KeyValueDividerRow
import com.example.ui.components.LiquidGlassPlumPanel
import com.example.ui.components.PrimaryMintButton
import com.example.ui.components.PrimaryPlumButton
import com.example.ui.components.SecondaryGhostButton
import com.example.ui.components.ShiftLogCard
import com.example.ui.components.ShiftLogDatePickerField
import com.example.ui.components.ShiftLogTextField
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.WorkRecordRowItem
import com.example.ui.theme.CloudWhite
import com.example.ui.theme.FreshMint
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.ShiftLogThemeTokens
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TabularAmountSmallStyle
import com.example.ui.theme.TabularAmountStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkFormSheet(
    editingWork: WorkWithPayments?,
    initialDateIso: String,
    recentLocations: List<String>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSaveNew: (
        workDate: String,
        location: String,
        description: String,
        agreedMinor: Long,
        initialReceivedMinor: Long,
        takenBy: String,
        payer: String,
        notes: String,
        overpaymentReason: String,
        tipsMinor: Long,
        personalExpensesMinor: Long,
        goingExpenseMinor: Long,
        returningExpenseMinor: Long,
        onError: (String) -> Unit,
    ) -> Unit,
    onSaveEdit: (
        workId: Long,
        workDate: String,
        location: String,
        description: String,
        agreedMinor: Long,
        takenBy: String,
        payer: String,
        notes: String,
        overpaymentReason: String,
        tipsMinor: Long,
        personalExpensesMinor: Long,
        goingExpenseMinor: Long,
        returningExpenseMinor: Long,
        onError: (String) -> Unit,
    ) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val isEdit = editingWork != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var workDate by remember(editingWork, initialDateIso) {
        mutableStateOf(editingWork?.work?.workDate ?: initialDateIso.ifBlank { DateUtils.todayIso() })
    }
    var location by remember(editingWork) { mutableStateOf(editingWork?.work?.location.orEmpty()) }
    var description by remember(editingWork) { mutableStateOf(editingWork?.work?.description.orEmpty()) }
    var agreedInput by remember(editingWork) {
        mutableStateOf(editingWork?.work?.agreedAmountMinor?.let { CurrencyFormatter.minorToInputString(it) }.orEmpty())
    }
    var initialReceivedInput by remember(editingWork) { mutableStateOf("") }
    var tipsInput by remember(editingWork) {
        mutableStateOf(editingWork?.tipsMinor?.takeIf { it > 0L }?.let { CurrencyFormatter.minorToInputString(it) }.orEmpty())
    }
    var personalExpInput by remember(editingWork) {
        mutableStateOf(editingWork?.personalExpensesMinor?.takeIf { it > 0L }?.let { CurrencyFormatter.minorToInputString(it) }.orEmpty())
    }
    var goingExpInput by remember(editingWork) {
        mutableStateOf(editingWork?.goingExpenseMinor?.takeIf { it > 0L }?.let { CurrencyFormatter.minorToInputString(it) }.orEmpty())
    }
    var returningExpInput by remember(editingWork) {
        mutableStateOf(editingWork?.returningExpenseMinor?.takeIf { it > 0L }?.let { CurrencyFormatter.minorToInputString(it) }.orEmpty())
    }
    var takenBy by remember(editingWork) { mutableStateOf(editingWork?.work?.takenByPerson.orEmpty()) }
    var payer by remember(editingWork) { mutableStateOf(editingWork?.work?.paymentResponsiblePerson.orEmpty()) }
    var notes by remember(editingWork) { mutableStateOf(editingWork?.work?.notes.orEmpty()) }
    var overpaymentReason by remember(editingWork) { mutableStateOf(editingWork?.work?.overpaymentReason.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Live calculation preview (empty optional fields safely default to 0)
    val agreedPreview = CurrencyFormatter.parseToMinorUnits(agreedInput) ?: 0L
    val tipsPreview = if (tipsInput.isBlank()) 0L else (CurrencyFormatter.parseToMinorUnits(tipsInput) ?: 0L)
    val personalPreview = if (personalExpInput.isBlank()) 0L else (CurrencyFormatter.parseToMinorUnits(personalExpInput) ?: 0L)
    val goingPreview = if (goingExpInput.isBlank()) 0L else (CurrencyFormatter.parseToMinorUnits(goingExpInput) ?: 0L)
    val returningPreview = if (returningExpInput.isBlank()) 0L else (CurrencyFormatter.parseToMinorUnits(returningExpInput) ?: 0L)
    val totalTravelPreview = goingPreview + returningPreview
    val grossPreview = agreedPreview + tipsPreview
    val netPreview = grossPreview - personalPreview - totalTravelPreview
    val initialReceivedPreview = if (initialReceivedInput.isBlank()) 0L else (CurrencyFormatter.parseToMinorUnits(initialReceivedInput) ?: 0L)
    val needsOverpayReason = !isEdit && initialReceivedPreview > agreedPreview && agreedPreview > 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (c.isDark) MidnightPlum.copy(alpha = 0.94f) else CloudWhite.copy(alpha = 0.96f),
        dragHandle = { LiquidGlassSheetDragHandle() },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetHeader(
                title = if (isEdit) "Edit Work Record" else "Add New Work",
                subtitle = "Log catering shift, optional tips & travel expenses",
                onClose = onDismiss,
            )

            // Live Financial Preview Banner in Liquid Glass Midnight Plum
            LiquidGlassPlumPanel(
                shape = RoundedCornerShape(22.dp),
                padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("GROSS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SoftLavender)
                        Text(
                            CurrencyFormatter.format(grossPreview, currency),
                            style = TabularAmountSmallStyle.copy(fontSize = 14.sp),
                            color = SurfaceWhite,
                        )
                    }
                    Column {
                        Text("TRAVEL", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = SoftLavender)
                        Text(
                            CurrencyFormatter.format(totalTravelPreview, currency),
                            style = TabularAmountSmallStyle.copy(fontSize = 14.sp),
                            color = SurfaceWhite,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("NET EARNINGS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = FreshMint)
                        Text(
                            CurrencyFormatter.format(netPreview, currency),
                            style = TabularAmountStyle.copy(fontSize = 16.sp),
                            color = if (netPreview >= 0L) FreshMint else ColorRoseHex,
                        )
                    }
                }
            }

            // Section 1: Shift Details
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Text("Shift Details", style = MaterialTheme.typography.titleSmall, color = c.ink)
                Spacer(modifier = Modifier.height(10.dp))
                ShiftLogDatePickerField(
                    label = "Work Date *",
                    isoDate = workDate,
                    onDateSelected = { workDate = it },
                )
                Spacer(modifier = Modifier.height(12.dp))
                ShiftLogTextField(
                    value = location,
                    onValueChange = { location = it; errorMsg = null },
                    label = "Work Location / Venue *",
                    placeholder = "e.g. Grand Palace Banquet Hall",
                    modifier = Modifier.testTag("work_location_input"),
                )
                if (recentLocations.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        recentLocations.forEach { loc ->
                            Surface(
                                shape = CircleShape,
                                color = c.lavenderSoft,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { location = loc; errorMsg = null },
                            ) {
                                Text(
                                    text = loc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.lavenderText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ShiftLogTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Event / Role (Optional)",
                    placeholder = "e.g. Evening wedding reception service",
                )
            }

            // Section 2: Earnings & Optional Tips
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Text("Earnings & Tips", style = MaterialTheme.typography.titleSmall, color = c.ink)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShiftLogTextField(
                        value = agreedInput,
                        onValueChange = { agreedInput = it; errorMsg = null },
                        label = "Work Payment *",
                        placeholder = "0",
                        leadingText = currency.symbol.trim(),
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("work_agreed_input"),
                    )
                    ShiftLogTextField(
                        value = tipsInput,
                        onValueChange = { tipsInput = it; errorMsg = null },
                        label = "Tips (Optional)",
                        placeholder = "0",
                        leadingText = currency.symbol.trim(),
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("work_tips_input"),
                    )
                }

                if (!isEdit) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ShiftLogTextField(
                        value = initialReceivedInput,
                        onValueChange = { initialReceivedInput = it; errorMsg = null },
                        label = "Received Today (Optional)",
                        placeholder = "0 if payment is still pending",
                        leadingText = currency.symbol.trim(),
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier.testTag("work_received_input"),
                    )
                    if (needsOverpayReason) {
                        Spacer(modifier = Modifier.height(10.dp))
                        ShiftLogTextField(
                            value = overpaymentReason,
                            onValueChange = { overpaymentReason = it; errorMsg = null },
                            label = "Overpayment Reason *",
                            placeholder = "Why received exceeds agreed payment",
                        )
                    }
                }
            }

            // Section 3: Optional Expenses (Personal, Going Travel, Returning Travel)
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Text("Expenses (Optional — defaults to 0)", style = MaterialTheme.typography.titleSmall, color = c.ink)
                Spacer(modifier = Modifier.height(10.dp))
                ShiftLogTextField(
                    value = personalExpInput,
                    onValueChange = { personalExpInput = it; errorMsg = null },
                    label = "Personal Expenses",
                    placeholder = "Food, water, uniform, misc",
                    leadingText = currency.symbol.trim(),
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.testTag("work_personal_exp_input"),
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShiftLogTextField(
                        value = goingExpInput,
                        onValueChange = { goingExpInput = it; errorMsg = null },
                        label = "Going Travel",
                        placeholder = "0",
                        leadingText = currency.symbol.trim(),
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("work_going_exp_input"),
                    )
                    ShiftLogTextField(
                        value = returningExpInput,
                        onValueChange = { returningExpInput = it; errorMsg = null },
                        label = "Returning Travel",
                        placeholder = "0",
                        leadingText = currency.symbol.trim(),
                        keyboardType = KeyboardType.Decimal,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("work_returning_exp_input"),
                    )
                }
            }

            // Section 4: People & Notes
            ShiftLogCard(padding = PaddingValues(14.dp)) {
                Text("Contacts & Notes", style = MaterialTheme.typography.titleSmall, color = c.ink)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShiftLogTextField(
                        value = takenBy,
                        onValueChange = { takenBy = it },
                        label = "Taken By",
                        placeholder = "Contractor / friend",
                        modifier = Modifier.weight(1f),
                    )
                    ShiftLogTextField(
                        value = payer,
                        onValueChange = { payer = it },
                        label = "Payer",
                        placeholder = "Who pays you",
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ShiftLogTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notes (Optional)",
                    placeholder = "Any extra shift reminders",
                    singleLine = false,
                    maxLines = 3,
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = c.roseSoft,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.rose,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SecondaryGhostButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                PrimaryMintButton(
                    text = if (isEdit) "Update Work" else "Save Work",
                    onClick = {
                        val agreedMinor = CurrencyFormatter.parseToMinorUnits(agreedInput)
                        if (location.isBlank()) {
                            errorMsg = "Please enter the work location."
                            return@PrimaryMintButton
                        }
                        if (agreedMinor == null || agreedMinor <= 0L) {
                            errorMsg = "Please enter a valid work payment greater than 0."
                            return@PrimaryMintButton
                        }
                        val tipsMinor = parseOptionalMoney(tipsInput)
                        val personalMinor = parseOptionalMoney(personalExpInput)
                        val goingMinor = parseOptionalMoney(goingExpInput)
                        val returningMinor = parseOptionalMoney(returningExpInput)
                        if (tipsMinor == null || personalMinor == null || goingMinor == null || returningMinor == null) {
                            errorMsg = "Tips and expense fields must be valid non-negative numbers."
                            return@PrimaryMintButton
                        }
                        if (isEdit && editingWork != null) {
                            onSaveEdit(
                                editingWork.work.id,
                                workDate,
                                location,
                                description,
                                agreedMinor,
                                takenBy,
                                payer,
                                notes,
                                overpaymentReason,
                                tipsMinor,
                                personalMinor,
                                goingMinor,
                                returningMinor,
                            ) { err -> errorMsg = err }
                        } else {
                            val initRec = parseOptionalMoney(initialReceivedInput)
                            if (initRec == null) {
                                errorMsg = "Initial received amount must be a valid non-negative number."
                                return@PrimaryMintButton
                            }
                            if (initRec > agreedMinor && overpaymentReason.isBlank()) {
                                errorMsg = "Please enter a reason because received exceeds work payment."
                                return@PrimaryMintButton
                            }
                            onSaveNew(
                                workDate,
                                location,
                                description,
                                agreedMinor,
                                initRec,
                                takenBy,
                                payer,
                                notes,
                                overpaymentReason,
                                tipsMinor,
                                personalMinor,
                                goingMinor,
                                returningMinor,
                            ) { err -> errorMsg = err }
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("save_work_button"),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private val ColorRoseHex = androidx.compose.ui.graphics.Color(0xFFFB7185)

private fun parseOptionalMoney(raw: String): Long? {
    if (raw.isBlank()) return 0L
    return CurrencyFormatter.parseToMinorUnits(raw)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkDetailSheet(
    item: WorkWithPayments,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onEditWork: (WorkWithPayments) -> Unit,
    onDeleteWork: (Long) -> Unit,
    onAddPayment: (WorkWithPayments) -> Unit,
    onEditPayment: (WorkWithPayments, PaymentRecordEntity) -> Unit,
    onDeletePayment: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    var showDeleteWorkConfirm by remember { mutableStateOf(false) }
    var paymentToDelete by remember { mutableStateOf<PaymentRecordEntity?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (c.isDark) MidnightPlum.copy(alpha = 0.94f) else CloudWhite.copy(alpha = 0.96f),
        dragHandle = { LiquidGlassSheetDragHandle() },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetHeader(
                title = item.work.location,
                subtitle = DateUtils.formatDisplayDate(item.work.workDate),
                onClose = onDismiss,
            )

            // Liquid Glass Midnight Plum Summary Banner
            LiquidGlassPlumPanel(
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(18.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("NET EARNINGS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = SoftLavender)
                            Text(
                                text = CurrencyFormatter.format(item.netEarningsMinor, currency),
                                style = TabularAmountStyle.copy(fontSize = 26.sp),
                                color = FreshMint,
                            )
                        }
                        StatusPillBadge(status = item.paymentStatus)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        DetailHeroStat("Work Pay", CurrencyFormatter.format(item.work.agreedAmountMinor, currency), SurfaceWhite)
                        DetailHeroStat("Received", CurrencyFormatter.format(item.totalReceivedMinor, currency), FreshMint)
                        DetailHeroStat("Pending", CurrencyFormatter.format(item.pendingMinor, currency), if (item.pendingMinor > 0L) ColorRoseHex else SurfaceWhite)
                    }
                }
            }

            // Financial Breakdown
            ShiftLogCard {
                Text("Earnings & Expenses Breakdown", style = MaterialTheme.typography.titleSmall, color = c.ink)
                Spacer(modifier = Modifier.height(6.dp))
                KeyValueDividerRow("Work Payment", CurrencyFormatter.format(item.work.agreedAmountMinor, currency))
                KeyValueDividerRow("Tips Received", CurrencyFormatter.format(item.tipsMinor, currency), valueColor = c.lavenderText)
                KeyValueDividerRow("Gross Earnings", CurrencyFormatter.format(item.grossEarningsMinor, currency))
                KeyValueDividerRow("Personal Expenses", CurrencyFormatter.format(item.personalExpensesMinor, currency))
                KeyValueDividerRow("Going Travel", CurrencyFormatter.format(item.goingExpenseMinor, currency))
                KeyValueDividerRow("Returning Travel", CurrencyFormatter.format(item.returningExpenseMinor, currency))
                KeyValueDividerRow("Total Travel", CurrencyFormatter.format(item.totalTravelExpenseMinor, currency), valueColor = c.lavenderText)
                KeyValueDividerRow("Net Earnings", CurrencyFormatter.format(item.netEarningsMinor, currency), valueColor = c.mintText, showDivider = false)
            }

            // Contacts & Notes
            if (item.work.takenByPerson.isNotBlank() || item.work.paymentResponsiblePerson.isNotBlank() ||
                item.work.description.isNotBlank() || item.work.notes.isNotBlank()
            ) {
                ShiftLogCard {
                    Text("Shift Details", style = MaterialTheme.typography.titleSmall, color = c.ink)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (item.work.description.isNotBlank()) KeyValueDividerRow("Event / Role", item.work.description)
                    if (item.work.takenByPerson.isNotBlank()) KeyValueDividerRow("Taken By", item.work.takenByPerson)
                    if (item.work.paymentResponsiblePerson.isNotBlank()) KeyValueDividerRow("Payer", item.work.paymentResponsiblePerson)
                    if (item.work.notes.isNotBlank()) {
                        Text(
                            text = item.work.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.inkSecondary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }

            // Payments Received Section
            ShiftLogCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Payments (${item.sortedPayments.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = c.ink,
                    )
                    Surface(
                        shape = CircleShape,
                        color = FreshMint,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onAddPayment(item) }
                            .testTag("detail_add_payment_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = MidnightPlum, modifier = Modifier.size(16.dp))
                            Text("Add Payment", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MidnightPlum)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (item.sortedPayments.isEmpty()) {
                    Text(
                        text = "No payments logged yet for this shift.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.inkMuted,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    item.sortedPayments.forEachIndexed { idx, payment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = CurrencyFormatter.format(payment.amountMinor, currency),
                                    style = TabularAmountStyle.copy(fontSize = 15.sp),
                                    color = c.mintText,
                                )
                                Text(
                                    text = buildList {
                                        add(DateUtils.formatDisplayDate(payment.paymentDate))
                                        if (payment.paidByPerson.isNotBlank()) add("By ${payment.paidByPerson}")
                                        if (payment.notes.isNotBlank()) add(payment.notes)
                                    }.joinToString(" • "),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.inkMuted,
                                )
                            }
                            Row {
                                IconButton(onClick = { onEditPayment(item, payment) }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit payment", tint = c.lavenderText, modifier = Modifier.size(19.dp))
                                }
                                IconButton(onClick = { paymentToDelete = payment }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete payment", tint = c.rose, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                        if (idx < item.sortedPayments.lastIndex) {
                            HorizontalDivider(color = c.border.copy(alpha = 0.65f))
                        }
                    }
                }
            }

            // Bottom Actions: Edit & Delete Work
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SecondaryGhostButton(
                    text = "Delete",
                    icon = Icons.Outlined.DeleteOutline,
                    contentColor = c.rose,
                    onClick = { showDeleteWorkConfirm = true },
                    modifier = Modifier.weight(1f),
                )
                PrimaryPlumButton(
                    text = "Edit Work",
                    icon = Icons.Outlined.Edit,
                    onClick = { onEditWork(item) },
                    modifier = Modifier.weight(1.3f),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDeleteWorkConfirm) {
        ConfirmDangerDialog(
            title = "Delete work record?",
            body = "Deleting '${item.work.location}' will also remove its ${item.payments.size} linked payment entries.",
            confirmLabel = "Delete Work",
            onConfirm = {
                showDeleteWorkConfirm = false
                onDeleteWork(item.work.id)
            },
            onDismiss = { showDeleteWorkConfirm = false },
        )
    }

    paymentToDelete?.let { pay ->
        ConfirmDangerDialog(
            title = "Delete payment?",
            body = "Remove this payment of ${CurrencyFormatter.format(pay.amountMinor, currency)} recorded on ${DateUtils.formatDisplayDate(pay.paymentDate)}?",
            confirmLabel = "Delete Payment",
            onConfirm = {
                val id = pay.id
                paymentToDelete = null
                onDeletePayment(id)
            },
            onDismiss = { paymentToDelete = null },
        )
    }
}

@Composable
private fun DetailHeroStat(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = SurfaceWhite.copy(alpha = 0.65f))
        Text(value, style = TabularAmountSmallStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold), color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentFormSheet(
    work: WorkWithPayments,
    editingPayment: PaymentRecordEntity?,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (
        paymentId: Long?,
        amountMinor: Long,
        paymentDate: String,
        paidBy: String,
        notes: String,
        overpaymentReason: String,
        onError: (String) -> Unit,
    ) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    var amountInput by remember(editingPayment, work) {
        mutableStateOf(
            when {
                editingPayment != null -> CurrencyFormatter.minorToInputString(editingPayment.amountMinor)
                work.pendingMinor > 0L -> CurrencyFormatter.minorToInputString(work.pendingMinor)
                else -> ""
            }
        )
    }
    var paymentDate by remember(editingPayment) {
        mutableStateOf(editingPayment?.paymentDate ?: DateUtils.todayIso())
    }
    var paidBy by remember(editingPayment, work) {
        mutableStateOf(editingPayment?.paidByPerson ?: work.work.paymentResponsiblePerson)
    }
    var notes by remember(editingPayment) { mutableStateOf(editingPayment?.notes.orEmpty()) }
    var overpaymentReason by remember(editingPayment) { mutableStateOf(editingPayment?.overpaymentReason.orEmpty()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val existingOtherPaid = work.totalReceivedMinor - (editingPayment?.amountMinor ?: 0L)
    val enteredMinor = CurrencyFormatter.parseToMinorUnits(amountInput) ?: 0L
    val willOverpay = existingOtherPaid + enteredMinor > work.work.agreedAmountMinor

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (c.isDark) MidnightPlum.copy(alpha = 0.94f) else CloudWhite.copy(alpha = 0.96f),
        dragHandle = { LiquidGlassSheetDragHandle() },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetHeader(
                title = if (editingPayment != null) "Edit Payment" else "Record Payment",
                subtitle = "${work.work.location} • Pending ${CurrencyFormatter.format(work.pendingMinor, currency)}",
                onClose = onDismiss,
            )

            ShiftLogCard(padding = PaddingValues(14.dp)) {
                ShiftLogTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it; errorMsg = null },
                    label = "Payment Amount *",
                    placeholder = "0",
                    leadingText = currency.symbol.trim(),
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.testTag("payment_amount_input"),
                )
                Spacer(modifier = Modifier.height(12.dp))
                ShiftLogDatePickerField(
                    label = "Payment Date *",
                    isoDate = paymentDate,
                    onDateSelected = { paymentDate = it },
                )
                Spacer(modifier = Modifier.height(12.dp))
                ShiftLogTextField(
                    value = paidBy,
                    onValueChange = { paidBy = it },
                    label = "Paid By",
                    placeholder = "Employer or contractor name",
                )
                Spacer(modifier = Modifier.height(12.dp))
                ShiftLogTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Notes (Optional)",
                    placeholder = "Cash, UPI, bank transfer...",
                )
                if (willOverpay) {
                    Spacer(modifier = Modifier.height(12.dp))
                    ShiftLogTextField(
                        value = overpaymentReason,
                        onValueChange = { overpaymentReason = it; errorMsg = null },
                        label = "Overpayment Reason *",
                        placeholder = "Explain why total exceeds agreed pay",
                    )
                }
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(shape = RoundedCornerShape(14.dp), color = c.roseSoft, modifier = Modifier.fillMaxWidth()) {
                    Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = c.rose, modifier = Modifier.padding(12.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SecondaryGhostButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
                PrimaryMintButton(
                    text = if (editingPayment != null) "Update Payment" else "Save Payment",
                    icon = Icons.Rounded.Payments,
                    onClick = {
                        val amt = CurrencyFormatter.parseToMinorUnits(amountInput)
                        if (amt == null || amt <= 0L) {
                            errorMsg = "Please enter a valid payment amount greater than 0."
                            return@PrimaryMintButton
                        }
                        if (willOverpay && overpaymentReason.isBlank()) {
                            errorMsg = "Please provide a reason for the overpayment."
                            return@PrimaryMintButton
                        }
                        onSave(
                            editingPayment?.id,
                            amt,
                            paymentDate,
                            paidBy,
                            notes,
                            overpaymentReason,
                        ) { err -> errorMsg = err }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("save_payment_button"),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayDetailSheet(
    dateIso: String,
    worksOnDate: List<WorkWithPayments>,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onAddWorkOnDate: (String) -> Unit,
    onOpenWorkDetail: (Long) -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    val dayNet = worksOnDate.sumOf { it.netEarningsMinor }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (c.isDark) MidnightPlum.copy(alpha = 0.94f) else CloudWhite.copy(alpha = 0.96f),
        dragHandle = { LiquidGlassSheetDragHandle() },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetHeader(
                title = DateUtils.formatDisplayDate(dateIso),
                subtitle = "${worksOnDate.size} ${if (worksOnDate.size == 1) "shift" else "shifts"} • Net ${CurrencyFormatter.format(dayNet, currency)}",
                onClose = onDismiss,
            )

            ShiftLogCard(padding = PaddingValues(0.dp)) {
                if (worksOnDate.isEmpty()) {
                    EmptyStatePanel(
                        title = "No shifts on this date",
                        subtitle = "Add a catering shift directly for ${DateUtils.formatDisplayDate(dateIso)}.",
                        actionLabel = "Add Work for Day",
                        onAction = { onAddWorkOnDate(dateIso) },
                    )
                } else {
                    worksOnDate.forEachIndexed { idx, item ->
                        WorkRecordRowItem(
                            item = item,
                            currency = currency,
                            onClick = { onOpenWorkDetail(item.work.id) },
                        )
                        if (idx < worksOnDate.lastIndex) {
                            HorizontalDivider(color = c.border.copy(alpha = 0.65f), modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }

            if (worksOnDate.isNotEmpty()) {
                PrimaryMintButton(
                    text = "Add Another Shift on ${DateUtils.formatShortDate(dateIso)}",
                    icon = Icons.Rounded.Add,
                    onClick = { onAddWorkOnDate(dateIso) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestoreBackupSheet(
    preview: BackupPreview,
    currency: CurrencyOption,
    onMerge: () -> Unit,
    onReplace: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = if (c.isDark) MidnightPlum.copy(alpha = 0.94f) else CloudWhite.copy(alpha = 0.96f),
        dragHandle = { LiquidGlassSheetDragHandle() },
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SheetHeader(
                title = "Restore Backup Preview",
                subtitle = "SHIFTLOG v${preview.version} • Safe undo snapshot created automatically",
                onClose = onDismiss,
            )

            ShiftLogCard {
                KeyValueDividerRow("Work Records", "${preview.works.size}")
                KeyValueDividerRow("Payment Entries", "${preview.payments.size}")
                KeyValueDividerRow("Gross Earnings", CurrencyFormatter.format(preview.totalEarningsMinor, currency))
                KeyValueDividerRow(
                    "Payments Received",
                    CurrencyFormatter.format(preview.totalReceivedMinor, currency),
                    valueColor = c.mintText,
                    showDivider = false,
                )
            }

            PrimaryMintButton(
                text = "Merge New Records (Recommended)",
                onClick = onMerge,
                modifier = Modifier.fillMaxWidth(),
            )
            SecondaryGhostButton(
                text = "Replace All Existing Data",
                contentColor = c.rose,
                onClick = onReplace,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun LiquidGlassSheetDragHandle() {
    val c = ShiftLogThemeTokens.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(
                    if (c.isDark) SoftLavender.copy(alpha = 0.40f)
                    else MidnightPlum.copy(alpha = 0.22f)
                ),
        )
    }
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit,
) {
    val c = ShiftLogThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = c.inkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = c.inkMuted)
        }
    }
}
