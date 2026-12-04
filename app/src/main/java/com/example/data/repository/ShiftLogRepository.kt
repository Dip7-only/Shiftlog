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
        require(location.isNotBlank()) { "Enter the work location." }
        require(agreedAmountMinor > 0L) { "Enter an agreed amount greater than 0." }
        require(initialReceivedMinor >= 0L) { "The received amount is not valid." }
        require(tipsMinor >= 0L) { "Tips received cannot be negative." }
        require(personalExpensesMinor >= 0L) { "Personal expenses cannot be negative." }
        require(goingExpenseMinor >= 0L) { "Going expense cannot be negative." }
        require(returningExpenseMinor >= 0L) { "Returning expense cannot be negative." }

        val cleanDate = workDate.trim()
        val cleanLoc = location.trim()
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
        val existing = dao.getWorkWithPaymentsById(workId)
            ?: throw IllegalArgumentException("Work record not found.")

        require(DateUtils.isValidIsoDate(workDate)) { "Choose the work date." }
        require(location.isNotBlank()) { "Enter the work location." }
        require(agreedAmountMinor > 0L) { "Enter an agreed amount greater than 0." }
        require(tipsMinor >= 0L) { "Tips received cannot be negative." }
        require(personalExpensesMinor >= 0L) { "Personal expenses cannot be negative." }
        require(goingExpenseMinor >= 0L) { "Going expense cannot be negative." }
        require(returningExpenseMinor >= 0L) { "Returning expense cannot be negative." }

        val cleanDate = workDate.trim()
        val cleanLoc = location.trim()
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
        val workWithPayments = dao.getWorkWithPaymentsById(workId)
            ?: throw IllegalArgumentException("Choose a work record.")

        require(amountMinor > 0L) { "Enter an amount greater than 0." }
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

        val newTotal = workWithPayments.totalReceivedMinor + amountMinor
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

    suspend fun updatePayment(
        paymentId: Long,
        workId: Long,
        amountMinor: Long,
        paymentDate: String,
        paidByPerson: String,
        notes: String,
        overpaymentReason: String,
    ): Result<Unit> = runCatching {
        val existingPayment = dao.getPaymentById(paymentId)
            ?: throw IllegalArgumentException("Payment record not found.")
        val targetWork = dao.getWorkWithPaymentsById(workId)
            ?: throw IllegalArgumentException("Selected work record not found.")

        require(amountMinor > 0L) { "Enter an amount greater than 0." }
        require(DateUtils.isValidIsoDate(paymentDate)) { "Choose the payment date." }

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
        val newTotal = otherPaymentsTotal + amountMinor

        val updated = existingPayment.copy(
            workId = workId,
            amountMinor = amountMinor,
            paymentDate = cleanDate,
            paidByPerson = cleanPaidBy,
            notes = cleanNotes,
            overpaymentReason = if (newTotal > targetWork.work.agreedAmountMinor) overpaymentReason.trim() else "",
        )
        dao.updatePayment(updated)
    }

    suspend fun deletePayment(paymentId: Long): Result<Unit> = runCatching {
        dao.deletePaymentById(paymentId)
    }

    suspend fun replaceAllFromBackup(
        works: List<WorkRecordEntity>,
        payments: List<PaymentRecordEntity>,
    ): Result<Unit> = runCatching {
        dao.replaceAllFromBackup(works, payments)
    }

    /**
     * Merge restore: keeps all existing records and adds only non-duplicate records
     * along with their payments, preserving tips and expense fields.
     */
    suspend fun mergeFromBackup(
        works: List<WorkRecordEntity>,
        payments: List<PaymentRecordEntity>,
    ): Result<MergeRestoreResult> = runCatching {
        val existing = dao.getAllWorksWithPaymentsOnce()
        val existingSignatures = existing.map { workSignature(it.work) }.toMutableSet()
        val paymentsByOldWorkId = payments.groupBy { it.workId }

        var added = 0
        var skipped = 0

        for (w in works) {
            val sig = workSignature(w)
            if (!existingSignatures.add(sig)) {
                skipped++
                continue
            }
            val insertedWorkId = dao.insertWork(w.copy(id = 0L))
            val linkedPayments = paymentsByOldWorkId[w.id].orEmpty()
            for (p in linkedPayments) {
                dao.insertPayment(p.copy(id = 0L, workId = insertedWorkId))
            }
            added++
        }
        MergeRestoreResult(addedWorks = added, skippedDuplicates = skipped)
    }

    suspend fun deleteAllData(): Result<Unit> = runCatching {
        dao.replaceAllFromBackup(emptyList(), emptyList())
    }

    private fun workSignature(w: WorkRecordEntity): String {
        return listOf(
            w.workDate,
            w.location.trim().lowercase(),
            w.agreedAmountMinor.toString(),
            w.takenByPerson.trim().lowercase(),
            w.paymentResponsiblePerson.trim().lowercase(),
        ).joinToString("|")
    }
}
