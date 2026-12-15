package com.example.data.repository

import com.example.data.local.PaymentRecordEntity
import com.example.data.local.ShiftLogDao
import com.example.data.local.WorkRecordEntity
import com.example.data.local.WorkWithPayments
import com.example.domain.DateUtils
import kotlinx.coroutines.flow.Flow

data class MergeRestoreResult(
    val addedWorks: Int,
    val skippedDuplicates: Int,
)

class ShiftLogRepository(private val dao: ShiftLogDao) {

    companion object {
        const val MAX_MONETARY_MINOR: Long = 100_000_000_000L // 1,000,000,000.00 in minor units
    }

    val allWorksWithPayments: Flow<List<WorkWithPayments>> = dao.observeAllWorksWithPayments()

    fun observeWorkById(workId: Long): Flow<WorkWithPayments?> = dao.observeWorkWithPaymentsById(workId)

    suspend fun getWorkById(workId: Long): WorkWithPayments? = dao.getWorkWithPaymentsById(workId)

    suspend fun getAllWorksOnce(): List<WorkWithPayments> = dao.getAllWorksWithPaymentsOnce()

    suspend fun addWork(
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
    ): Result<Long> = runCatching {
        require(DateUtils.isValidIsoDate(workDate)) { "Choose the work date." }
        require(agreedAmountMinor in 1L..MAX_MONETARY_MINOR) { "Enter an agreed amount greater than 0." }
        require(initialReceivedMinor in 0L..MAX_MONETARY_MINOR) { "The received amount is not valid." }
        require(tipsMinor in 0L..MAX_MONETARY_MINOR) { "Tips received cannot be negative." }
        require(personalExpensesMinor in 0L..MAX_MONETARY_MINOR) { "Personal expenses cannot be negative." }
        require(goingExpenseMinor in 0L..MAX_MONETARY_MINOR) { "Going expense cannot be negative." }
        require(returningExpenseMinor in 0L..MAX_MONETARY_MINOR) { "Returning expense cannot be negative." }

        val cleanDate = workDate.trim()
        val cleanLoc = location.trim().ifBlank { description.trim().ifBlank { "Catering Shift" } }
        val cleanBy = takenByPerson.trim()
        val cleanPayer = paymentResponsiblePerson.trim()

        // Duplicate work guard
        val existingAll = dao.getAllWorksWithPaymentsOnce()
        val isDuplicate = existingAll.any { item ->
            val w = item.work
            w.workDate == cleanDate &&
                w.location.equals(cleanLoc, ignoreCase = true) &&
                w.agreedAmountMinor == agreedAmountMinor &&
                w.takenByPerson.equals(cleanBy, ignoreCase = true) &&
                w.paymentResponsiblePerson.equals(cleanPayer, ignoreCase = true)
        }
        require(!isDuplicate) { "This work record already exists." }

        val now = System.currentTimeMillis()
        val entity = WorkRecordEntity(
            workDate = cleanDate,
            location = cleanLoc,
            description = description.trim(),
            agreedAmountMinor = agreedAmountMinor,
            takenByPerson = cleanBy,
            paymentResponsiblePerson = cleanPayer,
            startTime = startTime.trim(),
            endTime = endTime.trim(),
            notes = notes.trim(),
            overpaymentReason = if (initialReceivedMinor > agreedAmountMinor) overpaymentReason.trim() else "",
            tipsMinor = tipsMinor,
            personalExpensesMinor = personalExpensesMinor,
            goingExpenseMinor = goingExpenseMinor,
            returningExpenseMinor = returningExpenseMinor,
            createdAt = now,
            updatedAt = now,
        )

        dao.insertWorkWithInitialPayment(
            work = entity,
            initialReceivedMinor = initialReceivedMinor,
            initialPaidBy = cleanPayer,
            initialPaymentNotes = "Received when added",
            overpaymentReason = if (initialReceivedMinor > agreedAmountMinor) overpaymentReason.trim() else "",
        )
    }

    suspend fun updateWork(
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
    ): Result<Unit> = runCatching {
        require(workId > 0L) { "Invalid work ID." }
        val existing = dao.getWorkWithPaymentsById(workId)
            ?: throw IllegalArgumentException("Work record not found.")

        require(DateUtils.isValidIsoDate(workDate)) { "Choose the work date." }
        require(agreedAmountMinor in 1L..MAX_MONETARY_MINOR) { "Enter an agreed amount greater than 0." }
        require(tipsMinor in 0L..MAX_MONETARY_MINOR) { "Tips received cannot be negative." }
        require(personalExpensesMinor in 0L..MAX_MONETARY_MINOR) { "Personal expenses cannot be negative." }
        require(goingExpenseMinor in 0L..MAX_MONETARY_MINOR) { "Going expense cannot be negative." }
        require(returningExpenseMinor in 0L..MAX_MONETARY_MINOR) { "Returning expense cannot be negative." }

        val cleanDate = workDate.trim()
        val cleanLoc = location.trim().ifBlank { description.trim().ifBlank { "Catering Shift" } }
        val cleanBy = takenByPerson.trim()
        val cleanPayer = paymentResponsiblePerson.trim()

        val existingAll = dao.getAllWorksWithPaymentsOnce()
        val isDuplicate = existingAll.any { item ->
            val w = item.work
            w.id != workId &&
                w.workDate == cleanDate &&
                w.location.equals(cleanLoc, ignoreCase = true) &&
                w.agreedAmountMinor == agreedAmountMinor &&
                w.takenByPerson.equals(cleanBy, ignoreCase = true) &&
                w.paymentResponsiblePerson.equals(cleanPayer, ignoreCase = true)
        }
        require(!isDuplicate) { "This work record already exists." }

        val updated = existing.work.copy(
            workDate = cleanDate,
            location = cleanLoc,
            description = description.trim(),
            agreedAmountMinor = agreedAmountMinor,
            takenByPerson = cleanBy,
            paymentResponsiblePerson = cleanPayer,
            startTime = startTime.trim(),
            endTime = endTime.trim(),
            notes = notes.trim(),
            overpaymentReason = if (existing.totalReceivedMinor > agreedAmountMinor && overpaymentReason.isNotBlank()) {
                overpaymentReason.trim()
            } else {
                existing.work.overpaymentReason
            },
            tipsMinor = tipsMinor,
            personalExpensesMinor = personalExpensesMinor,
            goingExpenseMinor = goingExpenseMinor,
            returningExpenseMinor = returningExpenseMinor,
            updatedAt = System.currentTimeMillis(),
        )
        dao.updateWork(updated)
    }

    suspend fun deleteWork(workId: Long): Result<Unit> = runCatching {
        require(workId > 0L) { "Invalid work ID." }
        dao.deleteWorkById(workId)
    }

    suspend fun addPayment(
        workId: Long,
        amountMinor: Long,
        paymentDate: String,
        paidByPerson: String,
        notes: String,
        overpaymentReason: String,
    ): Result<Long> = runCatching {
        require(workId > 0L) { "Choose a valid work record." }
        val workWithPayments = dao.getWorkWithPaymentsById(workId)
            ?: throw IllegalArgumentException("Choose a work record.")

        require(amountMinor in 1L..MAX_MONETARY_MINOR) { "Enter a valid amount greater than 0." }
        require(DateUtils.isValidIsoDate(paymentDate)) { "Choose the payment date." }

        val cleanDate = paymentDate.trim()
        val cleanNotes = notes.trim()
        val cleanPaidBy = paidByPerson.trim().ifBlank { workWithPayments.work.paymentResponsiblePerson }

        val isDuplicate = workWithPayments.payments.any { p ->
            p.paymentDate == cleanDate &&
                p.amountMinor == amountMinor &&
                p.notes.equals(cleanNotes, ignoreCase = true)
        }
        require(!isDuplicate) { "Duplicate payment: same date, amount and note already recorded." }

        val existingReceived = workWithPayments.totalReceivedMinor
        require(existingReceived <= Long.MAX_VALUE - amountMinor) { "Total received amount is too large." }
        val newTotal = existingReceived + amountMinor

        val payment = PaymentRecordEntity(
            workId = workId,
            amountMinor = amountMinor,
            paymentDate = cleanDate,
            paidByPerson = cleanPaidBy,
            notes = cleanNotes,
            overpaymentReason = if (newTotal > workWithPayments.work.agreedAmountMinor) overpaymentReason.trim() else "",
            createdAt = System.currentTimeMillis(),
        )
        dao.insertPayment(payment)
    }

    /**
     * Validates both Payment ID and Work ID before updating, prevents moving a payment
     * across different work records, checks amounts and duplicates, and protects financial integrity.
     */
    suspend fun updatePayment(
        paymentId: Long,
        workId: Long,
        amountMinor: Long,
        paymentDate: String,
        paidByPerson: String,
        notes: String,
        overpaymentReason: String,
    ): Result<Unit> = runCatching {
        require(paymentId > 0L) { "Invalid payment ID." }
        require(workId > 0L) { "Invalid work ID." }

        val existingPayment = dao.getPaymentById(paymentId)
            ?: throw IllegalArgumentException("Payment record not found.")

        // Guard against re-linking an existing payment to a different work record
        require(existingPayment.workId == workId) {
            "Payment cannot be reassigned to a different work record."
        }

        val targetWork = dao.getWorkWithPaymentsById(existingPayment.workId)
            ?: throw IllegalArgumentException("Associated work record not found.")

        require(targetWork.payments.any { it.id == paymentId }) {
            "Payment record is not linked to the specified work record."
        }

        require(amountMinor in 1L..MAX_MONETARY_MINOR) {
            "Enter a valid payment amount greater than 0."
        }
        require(DateUtils.isValidIsoDate(paymentDate)) {
            "Choose a valid payment date."
        }

        val cleanDate = paymentDate.trim()
        val cleanNotes = notes.trim()
        val cleanPaidBy = paidByPerson.trim().ifBlank { targetWork.work.paymentResponsiblePerson }

        val isDuplicate = targetWork.payments.any { p ->
            p.id != paymentId &&
                p.paymentDate == cleanDate &&
                p.amountMinor == amountMinor &&
                p.notes.equals(cleanNotes, ignoreCase = true)
        }
        require(!isDuplicate) { "Duplicate payment: same date, amount and note already recorded." }

        val otherPaymentsTotal = targetWork.payments
            .filter { it.id != paymentId }
            .sumOf { it.amountMinor }
        require(otherPaymentsTotal <= Long.MAX_VALUE - amountMinor) {
            "Total received amount exceeds supported limit."
        }
        val newTotal = otherPaymentsTotal + amountMinor
        val isOverpay = newTotal > targetWork.work.agreedAmountMinor
        val cleanOverpayReason = overpaymentReason.trim()
        if (isOverpay) {
            require(cleanOverpayReason.isNotBlank()) {
                "Please provide an overpayment reason because total received exceeds agreed work payment."
            }
        }

        val updated = existingPayment.copy(
            workId = existingPayment.workId, // Strictly preserve original work linkage
            amountMinor = amountMinor,
            paymentDate = cleanDate,
            paidByPerson = cleanPaidBy,
            notes = cleanNotes,
            overpaymentReason = if (isOverpay) cleanOverpayReason else "",
        )
        dao.updatePayment(updated)
    }

    suspend fun deletePayment(paymentId: Long): Result<Unit> = runCatching {
        require(paymentId > 0L) { "Invalid payment ID." }
        val existing = dao.getPaymentById(paymentId)
            ?: throw IllegalArgumentException("Payment record not found.")
        dao.deletePaymentById(existing.id)
    }

    suspend fun replaceAllFromBackup(
        works: List<WorkRecordEntity>,
        payments: List<PaymentRecordEntity>,
    ): Result<Unit> = runCatching {
        validateBackupEntities(works, payments)
        dao.replaceAllFromBackup(works, payments)
    }

    /**
     * Atomic merge restore executed inside a single Room database transaction.
     * Validates all works and payments beforehand and delegates writes to
     * [ShiftLogDao.mergeFromBackupAtomic] so any failure rolls back completely.
     */
    suspend fun mergeFromBackup(
        works: List<WorkRecordEntity>,
        payments: List<PaymentRecordEntity>,
    ): Result<MergeRestoreResult> = runCatching {
        validateBackupEntities(works, payments)
        val counts = dao.mergeFromBackupAtomic(works, payments)
        MergeRestoreResult(
            addedWorks = counts.addedWorks,
            skippedDuplicates = counts.skippedDuplicates,
        )
    }

    suspend fun deleteAllData(): Result<Unit> = runCatching {
        dao.replaceAllFromBackup(emptyList(), emptyList())
    }

    private fun validateBackupEntities(
        works: List<WorkRecordEntity>,
        payments: List<PaymentRecordEntity>,
    ) {
        val workIds = HashSet<Long>(works.size)
        for ((idx, w) in works.withIndex()) {
            val label = "Backup record #${idx + 1}: "
            require(DateUtils.isValidIsoDate(w.workDate)) { "${label}invalid work date '${w.workDate}'." }
            require(w.location.isNotBlank()) { "${label}missing work location." }
            require(w.agreedAmountMinor in 1L..MAX_MONETARY_MINOR) { "${label}agreed amount must be greater than 0." }
            require(w.tipsMinor in 0L..MAX_MONETARY_MINOR) { "${label}tips cannot be negative." }
            require(w.personalExpensesMinor in 0L..MAX_MONETARY_MINOR) { "${label}personal expenses cannot be negative." }
            require(w.goingExpenseMinor in 0L..MAX_MONETARY_MINOR) { "${label}going expense cannot be negative." }
            require(w.returningExpenseMinor in 0L..MAX_MONETARY_MINOR) { "${label}returning expense cannot be negative." }
            if (w.id > 0L) {
                workIds.add(w.id)
            }
        }
        for ((idx, p) in payments.withIndex()) {
            val label = "Backup payment #${idx + 1}: "
            require(p.workId in workIds) { "${label}references missing work ID ${p.workId}." }
            require(p.amountMinor in 1L..MAX_MONETARY_MINOR) { "${label}payment amount must be greater than 0." }
            require(DateUtils.isValidIsoDate(p.paymentDate)) { "${label}invalid payment date '${p.paymentDate}'." }
        }
    }
}
