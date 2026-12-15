package com.example.data.backup

import com.example.data.local.PaymentRecordEntity
import com.example.data.local.WorkRecordEntity
import com.example.data.local.WorkWithPayments
import com.example.domain.AdvancedAnalyticsReport
import com.example.domain.CurrencyFormatter
import com.example.domain.CurrencyOption
import com.example.domain.DateUtils
import com.example.domain.MonthlyAndYearlyReportData
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import kotlin.math.roundToLong

data class BackupPreview(
    val version: String,
    val exportedAtMillis: Long,
    val works: List<WorkRecordEntity>,
    val payments: List<PaymentRecordEntity>,
    val totalEarningsMinor: Long,
    val totalReceivedMinor: Long,
)

object BackupManager {
    private const val APP_IDENTIFIER = "SHIFTLOG"
    private const val APP_VERSION = "4.0.0"
    private const val MAX_MONETARY_MINOR = 100_000_000_000L // 1,000,000,000.00 in minor units
    private const val MAX_MONETARY_MAJOR = 1_000_000_000.0

    /**
     * Exports in SHIFTLOG v4.0.0 format (nested works + pays, backward compatible with v2/v3/HTML)
     * including optional tips, personal expenses, going expense, and returning expense fields.
     */
    fun serializeToJson(worksWithPayments: List<WorkWithPayments>): String {
        val root = JSONObject()
        root.put("app", APP_IDENTIFIER)
        root.put("version", APP_VERSION)
        root.put("schemaVersion", 3)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val worksArray = JSONArray()
        for (item in worksWithPayments) {
            val w = item.work
            val paysArray = JSONArray()
            for (p in item.payments) {
                paysArray.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("date", p.paymentDate)
                        put("amt", p.amountMinor / 100.0)
                        put("amountMinor", p.amountMinor)
                        put("paidByPerson", p.paidByPerson)
                        put("note", p.notes)
                        put("overpaymentReason", p.overpaymentReason)
                        put("t", p.createdAt)
                    }
                )
            }
            worksArray.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("date", w.workDate)
                    put("loc", w.location)
                    put("description", w.description)
                    put("agreed", w.agreedAmountMinor / 100.0)
                    put("agreedAmountMinor", w.agreedAmountMinor)
                    put("tips", w.tipsMinor / 100.0)
                    put("tipsMinor", w.tipsMinor)
                    put("personalExpenses", w.personalExpensesMinor / 100.0)
                    put("personalExpensesMinor", w.personalExpensesMinor)
                    put("goingExpense", w.goingExpenseMinor / 100.0)
                    put("goingExpenseMinor", w.goingExpenseMinor)
                    put("returningExpense", w.returningExpenseMinor / 100.0)
                    put("returningExpenseMinor", w.returningExpenseMinor)
                    put("by", w.takenByPerson)
                    put("payer", w.paymentResponsiblePerson)
                    put("startTime", w.startTime)
                    put("endTime", w.endTime)
                    put("notes", w.notes)
                    put("overpaymentReason", w.overpaymentReason)
                    put("t", w.createdAt)
                    put("updatedAt", w.updatedAt)
                    put("pays", paysArray)
                }
            )
        }
        root.put("works", worksArray)
        return root.toString(2)
    }

    /**
     * Strictly parses and validates SHIFTLOG v3/v4, v2 (nested works[].pays[] including HTML backups),
     * and v1 (flat works[] + payments[]).
     *
     * Missing optional expense/tip fields safely default to 0, while present invalid or negative
     * values are strictly rejected with descriptive error messages so existing data is never corrupted.
     */
    fun parseAndValidateBackup(jsonString: String): Result<BackupPreview> = runCatching {
        require(jsonString.isNotBlank()) { "Backup file is empty." }
        val root = try {
            JSONObject(jsonString)
        } catch (_: JSONException) {
            throw IllegalArgumentException("Backup file is corrupted or not valid JSON.")
        }

        val app = root.optString("app", "")
        require(app == APP_IDENTIFIER) { "This is not a valid SHIFTLOG backup file." }

        val version = root.optString("version", "1.0.0").trim().ifBlank { "1.0.0" }
        val exportedAt = readOptionalNonNegativeTimestamp(root, "exportedAtMillis", null, "Backup header: ")
            ?: System.currentTimeMillis()

        val rawWorks = if (root.has("works") && !root.isNull("works")) root.get("works") else null
        val worksArray = rawWorks as? JSONArray
            ?: throw IllegalArgumentException("Backup file is missing a valid 'works' list.")

        val hasTopLevelPayments = root.has("payments") && !root.isNull("payments")
        return@runCatching if (hasTopLevelPayments) {
            parseV1Flat(root, worksArray, version, exportedAt)
        } else {
            parseNested(worksArray, version, exportedAt)
        }
    }

    /**
     * Reads a required positive financial value from minor or major JSON keys.
     * Strictly rejects null, booleans, non-numeric strings, NaN/Infinity, zero, negative, or out-of-range values.
     */
    private fun readStrictPositiveMinor(
        obj: JSONObject,
        minorKey: String,
        majorKey: String?,
        fieldLabel: String,
        recLabel: String,
    ): Long {
        if (obj.has(minorKey) && !obj.isNull(minorKey)) {
            val minor = parseStrictMinorNumber(obj.get(minorKey), fieldLabel, recLabel)
            require(minor > 0L) { "${recLabel}$fieldLabel must be greater than 0." }
            return minor
        }
        if (majorKey != null && obj.has(majorKey) && !obj.isNull(majorKey)) {
            val majorMinor = parseStrictMajorToMinor(obj.get(majorKey), fieldLabel, recLabel)
            require(majorMinor > 0L) { "${recLabel}$fieldLabel must be greater than 0." }
            return majorMinor
        }
        throw IllegalArgumentException("${recLabel}missing required $fieldLabel.")
    }

    /**
     * Reads an optional non-negative financial value (tips, expenses).
     * Returns 0L ONLY when both keys are absent or explicitly null.
     * Rejects negative, NaN/Infinity, boolean, non-numeric, or out-of-range values instead of silently clamping to 0.
     */
    private fun readStrictOptionalNonNegativeMinor(
        obj: JSONObject,
        minorKey: String,
        majorKey: String,
        fieldLabel: String,
        recLabel: String,
    ): Long {
        if (obj.has(minorKey) && !obj.isNull(minorKey)) {
            return parseStrictMinorNumber(obj.get(minorKey), fieldLabel, recLabel)
        }
        if (obj.has(majorKey) && !obj.isNull(majorKey)) {
            return parseStrictMajorToMinor(obj.get(majorKey), fieldLabel, recLabel)
        }
        return 0L
    }

    private fun parseStrictMinorNumber(
        raw: Any?,
        fieldLabel: String,
        recLabel: String,
    ): Long {
        if (raw == null || raw == JSONObject.NULL || raw is Boolean || raw !is Number) {
            throw IllegalArgumentException("${recLabel}$fieldLabel must be a valid number.")
        }
        val value = when (raw) {
            is Long, is Int, is Short, is Byte -> raw.toLong()
            is Double, is Float -> {
                val d = raw.toDouble()
                require(d.isFinite() && d % 1.0 == 0.0) {
                    "${recLabel}$fieldLabel must be a valid whole number."
                }
                require(d >= Long.MIN_VALUE.toDouble() && d <= Long.MAX_VALUE.toDouble()) {
                    "${recLabel}$fieldLabel is out of supported range."
                }
                d.toLong()
            }
            else -> throw IllegalArgumentException("${recLabel}$fieldLabel must be a valid number.")
        }
        require(value >= 0L) { "${recLabel}$fieldLabel cannot be negative." }
        require(value <= MAX_MONETARY_MINOR) { "${recLabel}$fieldLabel exceeds maximum supported amount." }
        return value
    }

    private fun parseStrictMajorToMinor(
        raw: Any?,
        fieldLabel: String,
        recLabel: String,
    ): Long {
        if (raw == null || raw == JSONObject.NULL || raw is Boolean || raw !is Number) {
            throw IllegalArgumentException("${recLabel}$fieldLabel must be a valid number.")
        }
        val dbl = raw.toDouble()
        require(dbl.isFinite()) { "${recLabel}$fieldLabel must be a finite number." }
        require(dbl >= 0.0) { "${recLabel}$fieldLabel cannot be negative." }
        require(dbl <= MAX_MONETARY_MAJOR) { "${recLabel}$fieldLabel exceeds maximum supported amount." }
        return (dbl * 100.0).roundToLong()
    }

    private fun readOptionalNonNegativeTimestamp(
        obj: JSONObject,
        primaryKey: String,
        fallbackKey: String?,
        recLabel: String,
    ): Long? {
        val key = when {
            obj.has(primaryKey) && !obj.isNull(primaryKey) -> primaryKey
            fallbackKey != null && obj.has(fallbackKey) && !obj.isNull(fallbackKey) -> fallbackKey
            else -> return null
        }
        val raw = obj.get(key)
        if (raw is Boolean || raw !is Number) {
            throw IllegalArgumentException("${recLabel}invalid timestamp in '$key'.")
        }
        val v = raw.toLong()
        require(v >= 0L) { "${recLabel}timestamp '$key' cannot be negative." }
        return v
    }

    private fun parseNested(
        worksArray: JSONArray,
        version: String,
        exportedAt: Long,
    ): BackupPreview {
        val works = mutableListOf<WorkRecordEntity>()
        val payments = mutableListOf<PaymentRecordEntity>()
        var nextWorkId = 1L
        var nextPaymentId = 1L
        val usedWorkIds = mutableSetOf<Long>()

        for (i in 0 until worksArray.length()) {
            val recLabel = "Record #${i + 1}: "
            val obj = worksArray.optJSONObject(i)
                ?: throw IllegalArgumentException("${recLabel}corrupted work entry.")

            val rawIdObj = if (obj.has("id") && !obj.isNull("id")) obj.get("id") else null
            val rawId = when (rawIdObj) {
                null -> 0L
                is Number -> {
                    val v = rawIdObj.toLong()
                    require(v >= 0L) { "${recLabel}work ID cannot be negative." }
                    v
                }
                is String -> rawIdObj.toLongOrNull()?.also {
                    require(it >= 0L) { "${recLabel}work ID cannot be negative." }
                } ?: 0L // Legacy HTML v2 backups used alphanumeric string IDs like "abc1"
                else -> throw IllegalArgumentException("${recLabel}invalid work ID.")
            }

            val workId = if (rawId > 0L && usedWorkIds.add(rawId)) {
                nextWorkId = maxOf(nextWorkId, rawId + 1L)
                rawId
            } else {
                while (!usedWorkIds.add(nextWorkId)) nextWorkId++
                nextWorkId++
            }

            val workDate = obj.optString("date", obj.optString("workDate", "")).trim()
            val location = obj.optString("loc", obj.optString("location", "")).trim().take(120)
            val description = obj.optString("description", "").trim().take(300)

            require(DateUtils.isValidIsoDate(workDate)) { "${recLabel}missing or invalid date." }
            require(location.isNotBlank()) { "${recLabel}missing work location." }

            val agreedMinor = readStrictPositiveMinor(
                obj = obj,
                minorKey = "agreedAmountMinor",
                majorKey = "agreed",
                fieldLabel = "agreed amount",
                recLabel = recLabel,
            )

            val tipsMinor = readStrictOptionalNonNegativeMinor(obj, "tipsMinor", "tips", "tips", recLabel)
            val personalExpensesMinor = readStrictOptionalNonNegativeMinor(obj, "personalExpensesMinor", "personalExpenses", "personal expenses", recLabel)
            val goingExpenseMinor = readStrictOptionalNonNegativeMinor(obj, "goingExpenseMinor", "goingExpense", "going travel expense", recLabel)
            val returningExpenseMinor = readStrictOptionalNonNegativeMinor(obj, "returningExpenseMinor", "returningExpense", "returning travel expense", recLabel)

            val by = obj.optString("by", obj.optString("takenByPerson", "")).trim().take(80)
            val payer = obj.optString("payer", obj.optString("paymentResponsiblePerson", "")).trim().take(80)
            val notes = obj.optString("notes", "").trim().take(500)
            val createdAt = readOptionalNonNegativeTimestamp(obj, "t", "createdAt", recLabel) ?: System.currentTimeMillis()
            val updatedAt = readOptionalNonNegativeTimestamp(obj, "updatedAt", null, recLabel) ?: createdAt

            works.add(
                WorkRecordEntity(
                    id = workId,
                    workDate = workDate,
                    location = location,
                    description = description,
                    agreedAmountMinor = agreedMinor,
                    takenByPerson = by,
                    paymentResponsiblePerson = payer,
                    startTime = obj.optString("startTime", "").trim(),
                    endTime = obj.optString("endTime", "").trim(),
                    notes = notes,
                    overpaymentReason = obj.optString("overpaymentReason", "").trim(),
                    tipsMinor = tipsMinor,
                    personalExpensesMinor = personalExpensesMinor,
                    goingExpenseMinor = goingExpenseMinor,
                    returningExpenseMinor = returningExpenseMinor,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                )
            )

            val rawPays = if (obj.has("pays") && !obj.isNull("pays")) obj.get("pays") else null
            val paysArray = rawPays as? JSONArray
                ?: throw IllegalArgumentException("${recLabel}payments list is missing or corrupted.")
            for (j in 0 until paysArray.length()) {
                val payLabel = "${recLabel}payment #${j + 1}: "
                val pObj = paysArray.optJSONObject(j)
                    ?: throw IllegalArgumentException("${payLabel}corrupted payment entry.")
                val pDate = pObj.optString("date", pObj.optString("paymentDate", "")).trim()
                require(DateUtils.isValidIsoDate(pDate)) { "${payLabel}missing or invalid payment date." }
                val pMinor = readStrictPositiveMinor(
                    obj = pObj,
                    minorKey = "amountMinor",
                    majorKey = "amt",
                    fieldLabel = "payment amount",
                    recLabel = payLabel,
                )
                val pNote = pObj.optString("note", pObj.optString("notes", "")).trim().take(200)
                val paidBy = pObj.optString("paidByPerson", "").trim().ifBlank { payer }
                val pTime = readOptionalNonNegativeTimestamp(pObj, "t", "createdAt", payLabel) ?: System.currentTimeMillis()

                payments.add(
                    PaymentRecordEntity(
                        id = nextPaymentId++,
                        workId = workId,
                        amountMinor = pMinor,
                        paymentDate = pDate,
                        paidByPerson = paidBy,
                        notes = pNote,
                        overpaymentReason = pObj.optString("overpaymentReason", "").trim(),
                        createdAt = pTime,
                    )
                )
            }
        }

        return BackupPreview(
            version = version,
            exportedAtMillis = exportedAt,
            works = works,
            payments = payments,
            totalEarningsMinor = works.sumOf { it.agreedAmountMinor + it.tipsMinor },
            totalReceivedMinor = payments.sumOf { it.amountMinor },
        )
    }

    private fun parseV1Flat(
        root: JSONObject,
        worksArray: JSONArray,
        version: String,
        exportedAt: Long,
    ): BackupPreview {
        val rawPayments = root.get("payments")
        val paymentsArray = rawPayments as? JSONArray
            ?: throw IllegalArgumentException("Backup file has an invalid 'payments' list.")
        val works = mutableListOf<WorkRecordEntity>()
        val validWorkIds = mutableSetOf<Long>()

        for (i in 0 until worksArray.length()) {
            val recLabel = "Record #${i + 1}: "
            val obj = worksArray.optJSONObject(i)
                ?: throw IllegalArgumentException("${recLabel}corrupted work entry.")

            val id = parseStrictPositiveId(obj, "id", "work ID", recLabel)
            val workDate = obj.optString("workDate", "").trim()
            val location = obj.optString("location", "").trim().take(120)
            val description = obj.optString("description", "").trim().take(300)
            val takenBy = obj.optString("takenByPerson", "").trim().take(80)
            val responsible = obj.optString("paymentResponsiblePerson", "").trim().take(80)

            require(validWorkIds.add(id)) { "${recLabel}duplicate work ID $id." }
            require(DateUtils.isValidIsoDate(workDate)) { "${recLabel}invalid work date '$workDate'." }
            require(location.isNotBlank()) { "${recLabel}missing work location." }

            val agreedAmountMinor = readStrictPositiveMinor(
                obj = obj,
                minorKey = "agreedAmountMinor",
                majorKey = "agreed",
                fieldLabel = "agreed amount",
                recLabel = recLabel,
            )

            val tipsMinor = readStrictOptionalNonNegativeMinor(obj, "tipsMinor", "tips", "tips", recLabel)
            val personalExpensesMinor = readStrictOptionalNonNegativeMinor(obj, "personalExpensesMinor", "personalExpenses", "personal expenses", recLabel)
            val goingExpenseMinor = readStrictOptionalNonNegativeMinor(obj, "goingExpenseMinor", "goingExpense", "going travel expense", recLabel)
            val returningExpenseMinor = readStrictOptionalNonNegativeMinor(obj, "returningExpenseMinor", "returningExpense", "returning travel expense", recLabel)
            val createdAt = readOptionalNonNegativeTimestamp(obj, "createdAt", "t", recLabel) ?: System.currentTimeMillis()
            val updatedAt = readOptionalNonNegativeTimestamp(obj, "updatedAt", null, recLabel) ?: createdAt

            works.add(
                WorkRecordEntity(
                    id = id,
                    workDate = workDate,
                    location = location,
                    description = description,
                    agreedAmountMinor = agreedAmountMinor,
                    takenByPerson = takenBy,
                    paymentResponsiblePerson = responsible,
                    startTime = obj.optString("startTime", "").trim(),
                    endTime = obj.optString("endTime", "").trim(),
                    notes = obj.optString("notes", "").trim(),
                    overpaymentReason = obj.optString("overpaymentReason", "").trim(),
                    tipsMinor = tipsMinor,
                    personalExpensesMinor = personalExpensesMinor,
                    goingExpenseMinor = goingExpenseMinor,
                    returningExpenseMinor = returningExpenseMinor,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                )
            )
        }

        val payments = mutableListOf<PaymentRecordEntity>()
        val seenPaymentIds = mutableSetOf<Long>()
        for (i in 0 until paymentsArray.length()) {
            val payLabel = "Payment #${i + 1}: "
            val obj = paymentsArray.optJSONObject(i)
                ?: throw IllegalArgumentException("${payLabel}corrupted payment entry.")

            val id = parseStrictPositiveId(obj, "id", "payment ID", payLabel)
            val workId = parseStrictPositiveId(obj, "workId", "work ID", payLabel)
            val amountMinor = readStrictPositiveMinor(
                obj = obj,
                minorKey = "amountMinor",
                majorKey = "amt",
                fieldLabel = "payment amount",
                recLabel = payLabel,
            )
            val paymentDate = obj.optString("paymentDate", "").trim()
            val paidBy = obj.optString("paidByPerson", "").trim()

            require(seenPaymentIds.add(id)) { "${payLabel}duplicate payment ID $id." }
            require(workId in validWorkIds) { "${payLabel}references missing work ID $workId." }
            require(DateUtils.isValidIsoDate(paymentDate)) { "${payLabel}invalid payment date '$paymentDate'." }

            val createdAt = readOptionalNonNegativeTimestamp(obj, "createdAt", "t", payLabel) ?: System.currentTimeMillis()

            payments.add(
                PaymentRecordEntity(
                    id = id,
                    workId = workId,
                    amountMinor = amountMinor,
                    paymentDate = paymentDate,
                    paidByPerson = paidBy,
                    notes = obj.optString("notes", "").trim(),
                    overpaymentReason = obj.optString("overpaymentReason", "").trim(),
                    createdAt = createdAt,
                )
            )
        }

        return BackupPreview(
            version = version,
            exportedAtMillis = exportedAt,
            works = works,
            payments = payments,
            totalEarningsMinor = works.sumOf { it.agreedAmountMinor + it.tipsMinor },
            totalReceivedMinor = payments.sumOf { it.amountMinor },
        )
    }

    private fun parseStrictPositiveId(
        obj: JSONObject,
        key: String,
        fieldLabel: String,
        recLabel: String,
    ): Long {
        if (!obj.has(key) || obj.isNull(key)) {
            throw IllegalArgumentException("${recLabel}missing $fieldLabel.")
        }
        val raw = obj.get(key)
        if (raw is Boolean || raw !is Number) {
            throw IllegalArgumentException("${recLabel}invalid $fieldLabel.")
        }
        val value = raw.toLong()
        require(value > 0L) { "${recLabel}$fieldLabel must be greater than 0." }
        return value
    }

    fun exportRecordsToCsv(
        worksWithPayments: List<WorkWithPayments>,
        currency: CurrencyOption,
    ): String {
        val sb = StringBuilder("\uFEFF")
        sb.appendLine(
            listOf(
                "Date",
                "Location",
                "Description",
                "Taken by",
                "Payment responsible",
                "Work Payment (${currency.code})",
                "Tips (${currency.code})",
                "Gross Earnings (${currency.code})",
                "Personal Expenses (${currency.code})",
                "Going Expense (${currency.code})",
                "Returning Expense (${currency.code})",
                "Total Travel (${currency.code})",
                "Net Earnings (${currency.code})",
                "Received (${currency.code})",
                "Pending (${currency.code})",
                "Status",
                "Notes",
                "Payments",
            ).joinToString(",") { csvEscape(it) }
        )

        val sorted = worksWithPayments.sortedWith(
            compareByDescending<WorkWithPayments> { it.work.workDate }
                .thenByDescending { it.work.createdAt }
        )
        for (item in sorted) {
            val w = item.work
            val breakdown = item.sortedPayments.joinToString(" | ") { p ->
                val notePart = if (p.notes.isNotBlank()) " (${p.notes})" else ""
                "${p.paymentDate}: ${CurrencyFormatter.minorToDecimalString(p.amountMinor)}$notePart"
            }
            sb.appendLine(
                listOf(
                    w.workDate,
                    w.location,
                    w.description,
                    w.takenByPerson,
                    w.paymentResponsiblePerson,
                    CurrencyFormatter.minorToDecimalString(w.agreedAmountMinor),
                    CurrencyFormatter.minorToDecimalString(item.tipsMinor),
                    CurrencyFormatter.minorToDecimalString(item.grossEarningsMinor),
                    CurrencyFormatter.minorToDecimalString(item.personalExpensesMinor),
                    CurrencyFormatter.minorToDecimalString(item.goingExpenseMinor),
                    CurrencyFormatter.minorToDecimalString(item.returningExpenseMinor),
                    CurrencyFormatter.minorToDecimalString(item.totalTravelExpenseMinor),
                    CurrencyFormatter.minorToDecimalString(item.netEarningsMinor),
                    CurrencyFormatter.minorToDecimalString(item.totalReceivedMinor),
                    CurrencyFormatter.minorToDecimalString(item.pendingMinor),
                    item.paymentStatus.label,
                    w.notes,
                    breakdown,
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    fun exportReportToCsv(
        report: MonthlyAndYearlyReportData,
        currency: CurrencyOption,
    ): String {
        val ms = report.monthSummary
        val ys = report.yearlySummary
        val sb = StringBuilder("\uFEFF")
        sb.appendLine(csvEscape("SHIFTLOG Financial Report"))
        sb.appendLine("${csvEscape("Month")},${csvEscape(report.monthLabel)}")
        sb.appendLine("${csvEscape("Currency")},${csvEscape(currency.code)}")
        sb.appendLine("${csvEscape("Jobs Completed")},${ms.shiftsCount}")
        sb.appendLine("${csvEscape("Work Days")},${ms.workDaysCount}")
        sb.appendLine("${csvEscape("Work Payments")},${CurrencyFormatter.minorToDecimalString(ms.totalWorkPaymentMinor)}")
        sb.appendLine("${csvEscape("Tips Received")},${CurrencyFormatter.minorToDecimalString(ms.totalTipsMinor)}")
        sb.appendLine("${csvEscape("Gross Earnings")},${CurrencyFormatter.minorToDecimalString(ms.totalGrossEarningsMinor)}")
        sb.appendLine("${csvEscape("Personal Expenses")},${CurrencyFormatter.minorToDecimalString(ms.totalPersonalExpensesMinor)}")
        sb.appendLine("${csvEscape("Going Expenses")},${CurrencyFormatter.minorToDecimalString(ms.totalGoingExpenseMinor)}")
        sb.appendLine("${csvEscape("Returning Expenses")},${CurrencyFormatter.minorToDecimalString(ms.totalReturningExpenseMinor)}")
        sb.appendLine("${csvEscape("Total Travel Expenses")},${CurrencyFormatter.minorToDecimalString(ms.totalTravelExpensesMinor)}")
        sb.appendLine("${csvEscape("Net Earnings")},${CurrencyFormatter.minorToDecimalString(ms.totalNetEarningsMinor)}")
        sb.appendLine("${csvEscape("Received")},${CurrencyFormatter.minorToDecimalString(ms.totalReceivedMinor)}")
        sb.appendLine("${csvEscape("Pending Payments")},${CurrencyFormatter.minorToDecimalString(ms.totalPendingMinor)}")
        sb.appendLine()
        sb.appendLine(
            listOf(
                "Year ${report.reportYear} Month",
                "Jobs",
                "Gross (${currency.code})",
                "Tips (${currency.code})",
                "Personal Exp (${currency.code})",
                "Going Exp (${currency.code})",
                "Returning Exp (${currency.code})",
                "Travel Exp (${currency.code})",
                "Net (${currency.code})",
                "Pending (${currency.code})",
            ).joinToString(",") { csvEscape(it) }
        )
        for (b in report.monthlyBuckets) {
            if (b.jobsCount > 0) {
                sb.appendLine(
                    listOf(
                        b.fullLabel,
                        b.jobsCount.toString(),
                        CurrencyFormatter.minorToDecimalString(b.grossEarningsMinor),
                        CurrencyFormatter.minorToDecimalString(b.tipsMinor),
                        CurrencyFormatter.minorToDecimalString(b.personalExpensesMinor),
                        CurrencyFormatter.minorToDecimalString(b.goingExpenseMinor),
                        CurrencyFormatter.minorToDecimalString(b.returningExpenseMinor),
                        CurrencyFormatter.minorToDecimalString(b.totalTravelExpensesMinor),
                        CurrencyFormatter.minorToDecimalString(b.netEarningsMinor),
                        CurrencyFormatter.minorToDecimalString(b.pendingMinor),
                    ).joinToString(",") { csvEscape(it) }
                )
            }
        }
        sb.appendLine(
            listOf(
                "${report.reportYear} Total",
                ys.shiftsCount.toString(),
                CurrencyFormatter.minorToDecimalString(ys.totalGrossEarningsMinor),
                CurrencyFormatter.minorToDecimalString(ys.totalTipsMinor),
                CurrencyFormatter.minorToDecimalString(ys.totalPersonalExpensesMinor),
                CurrencyFormatter.minorToDecimalString(ys.totalGoingExpenseMinor),
                CurrencyFormatter.minorToDecimalString(ys.totalReturningExpenseMinor),
                CurrencyFormatter.minorToDecimalString(ys.totalTravelExpensesMinor),
                CurrencyFormatter.minorToDecimalString(ys.totalNetEarningsMinor),
                CurrencyFormatter.minorToDecimalString(ys.totalPendingMinor),
            ).joinToString(",") { csvEscape(it) }
        )
        return sb.toString()
    }

    /**
     * Exports the active Daily / Weekly / Monthly / Yearly / Custom AdvancedAnalyticsReport
     * to an RFC-4180 CSV document with formula-injection neutralization.
     */
    fun exportAnalyticsReportToCsv(
        report: AdvancedAnalyticsReport,
        currency: CurrencyOption,
    ): String {
        val s = report.summary
        val pa = report.paymentAnalytics
        val cmp = report.monthlyComparison
        val sb = StringBuilder("\uFEFF")
        sb.appendLine(csvEscape("SHIFTLOG Advanced Analytics Report (v$APP_VERSION)"))
        sb.appendLine("${csvEscape("Period Type")},${csvEscape(report.periodType.label)}")
        sb.appendLine("${csvEscape("Period")},${csvEscape(report.periodLabel)}")
        sb.appendLine("${csvEscape("Date Range")},${csvEscape("${report.rangeStartIso} to ${report.rangeEndIso}")}")
        sb.appendLine("${csvEscape("Currency")},${csvEscape(currency.code)}")
        sb.appendLine()
        sb.appendLine("${csvEscape("Metric")},${csvEscape("Value")}")
        sb.appendLine("${csvEscape("Jobs Completed")},${s.shiftsCount}")
        sb.appendLine("${csvEscape("Work Days")},${s.workDaysCount}")
        sb.appendLine("${csvEscape("Work Payments")},${CurrencyFormatter.minorToDecimalString(s.totalWorkPaymentMinor)}")
        sb.appendLine("${csvEscape("Tips Received")},${CurrencyFormatter.minorToDecimalString(s.totalTipsMinor)}")
        sb.appendLine("${csvEscape("Gross Earnings")},${CurrencyFormatter.minorToDecimalString(s.totalGrossEarningsMinor)}")
        sb.appendLine("${csvEscape("Personal Expenses")},${CurrencyFormatter.minorToDecimalString(s.totalPersonalExpensesMinor)}")
        sb.appendLine("${csvEscape("Going Travel Expense")},${CurrencyFormatter.minorToDecimalString(s.totalGoingExpenseMinor)}")
        sb.appendLine("${csvEscape("Returning Travel Expense")},${CurrencyFormatter.minorToDecimalString(s.totalReturningExpenseMinor)}")
        sb.appendLine("${csvEscape("Total Travel Expense")},${CurrencyFormatter.minorToDecimalString(s.totalTravelExpensesMinor)}")
        sb.appendLine("${csvEscape("Total Expenses")},${CurrencyFormatter.minorToDecimalString(s.totalExpensesMinor)}")
        sb.appendLine("${csvEscape("Net Earnings")},${CurrencyFormatter.minorToDecimalString(s.totalNetEarningsMinor)}")
        sb.appendLine("${csvEscape("Payments Received")},${CurrencyFormatter.minorToDecimalString(pa.totalReceivedMinor)}")
        sb.appendLine("${csvEscape("Pending Payments")},${CurrencyFormatter.minorToDecimalString(pa.totalPendingMinor)}")
        sb.appendLine("${csvEscape("Fully Paid Jobs")},${pa.fullyPaidJobsCount}")
        sb.appendLine("${csvEscape("Partially Paid Jobs")},${pa.partiallyPaidJobsCount}")
        sb.appendLine("${csvEscape("Unpaid Jobs")},${pa.unpaidJobsCount}")
        sb.appendLine()
        sb.appendLine(
            listOf(
                "Month Comparison",
                cmp.monthALabel,
                cmp.monthBLabel,
                "Difference",
            ).joinToString(",") { csvEscape(it) }
        )
        sb.appendLine(
            listOf(
                "Gross Earnings",
                CurrencyFormatter.minorToDecimalString(cmp.monthASummary.totalGrossEarningsMinor),
                CurrencyFormatter.minorToDecimalString(cmp.monthBSummary.totalGrossEarningsMinor),
                CurrencyFormatter.minorToDecimalString(cmp.grossDelta.diff),
            ).joinToString(",") { csvEscape(it) }
        )
        sb.appendLine(
            listOf(
                "Net Earnings",
                CurrencyFormatter.minorToDecimalString(cmp.monthASummary.totalNetEarningsMinor),
                CurrencyFormatter.minorToDecimalString(cmp.monthBSummary.totalNetEarningsMinor),
                CurrencyFormatter.minorToDecimalString(cmp.netDelta.diff),
            ).joinToString(",") { csvEscape(it) }
        )
        sb.appendLine(
            listOf(
                "Total Expenses",
                CurrencyFormatter.minorToDecimalString(cmp.monthASummary.totalExpensesMinor),
                CurrencyFormatter.minorToDecimalString(cmp.monthBSummary.totalExpensesMinor),
                CurrencyFormatter.minorToDecimalString(cmp.expensesDelta.diff),
            ).joinToString(",") { csvEscape(it) }
        )
        sb.appendLine(
            listOf(
                "Tips Received",
                CurrencyFormatter.minorToDecimalString(cmp.monthASummary.totalTipsMinor),
                CurrencyFormatter.minorToDecimalString(cmp.monthBSummary.totalTipsMinor),
                CurrencyFormatter.minorToDecimalString(cmp.tipsDelta.diff),
            ).joinToString(",") { csvEscape(it) }
        )
        sb.appendLine(
            listOf(
                "Jobs Completed",
                cmp.monthASummary.shiftsCount.toString(),
                cmp.monthBSummary.shiftsCount.toString(),
                cmp.jobsDelta.diff.toString(),
            ).joinToString(",") { csvEscape(it) }
        )
        sb.appendLine()
        sb.appendLine(
            listOf(
                "Date",
                "Location",
                "Work Payment (${currency.code})",
                "Tips (${currency.code})",
                "Gross (${currency.code})",
                "Personal Exp (${currency.code})",
                "Going Exp (${currency.code})",
                "Returning Exp (${currency.code})",
                "Total Travel (${currency.code})",
                "Net (${currency.code})",
                "Received (${currency.code})",
                "Pending (${currency.code})",
                "Status",
            ).joinToString(",") { csvEscape(it) }
        )
        for (item in report.worksInPeriod) {
            val w = item.work
            sb.appendLine(
                listOf(
                    w.workDate,
                    w.location,
                    CurrencyFormatter.minorToDecimalString(w.agreedAmountMinor),
                    CurrencyFormatter.minorToDecimalString(item.tipsMinor),
                    CurrencyFormatter.minorToDecimalString(item.grossEarningsMinor),
                    CurrencyFormatter.minorToDecimalString(item.personalExpensesMinor),
                    CurrencyFormatter.minorToDecimalString(item.goingExpenseMinor),
                    CurrencyFormatter.minorToDecimalString(item.returningExpenseMinor),
                    CurrencyFormatter.minorToDecimalString(item.totalTravelExpenseMinor),
                    CurrencyFormatter.minorToDecimalString(item.netEarningsMinor),
                    CurrencyFormatter.minorToDecimalString(item.totalReceivedMinor),
                    CurrencyFormatter.minorToDecimalString(item.pendingMinor),
                    item.paymentStatus.label,
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    /** RFC-4180 CSV escaping plus spreadsheet formula-injection neutralization. */
    private fun csvEscape(raw: String): String {
        val safe = if (raw.isNotEmpty() && raw[0] in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$raw"
        } else {
            raw
        }
        val needsQuotes = safe.contains(',') || safe.contains('"') || safe.contains('\n') || safe.contains('\r')
        val escaped = safe.replace("\"", "\"\"")
        return if (needsQuotes) "\"$escaped\"" else escaped
    }
}
