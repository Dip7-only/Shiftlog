package com.example.data.local

import androidx.room.Embedded
import androidx.room.Relation
import com.example.domain.FinancialCalculator
import com.example.domain.PaymentStatus

data class WorkWithPayments(
    @Embedded
    val work: WorkRecordEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "workId",
    )
    val payments: List<PaymentRecordEntity>,
) {
    /** Sum of all valid recorded payments for this work record. Single source of truth prevents double counting. */
    val totalReceivedMinor: Long
        get() = payments.sumOf { it.amountMinor }

    /** Remaining pending balance due on the regular work payment (floored at 0 if confirmed overpayment). */
    val pendingMinor: Long
        get() = (work.agreedAmountMinor - totalReceivedMinor).coerceAtLeast(0L)

    /** Any confirmed amount received above agreed payment. */
    val overpaidMinor: Long
        get() = (totalReceivedMinor - work.agreedAmountMinor).coerceAtLeast(0L)

    /** Optional tips received (default 0). */
    val tipsMinor: Long
        get() = work.tipsMinor

    /** Optional personal expenses (default 0). */
    val personalExpensesMinor: Long
        get() = work.personalExpensesMinor

    /** Optional going travel expense (default 0). */
    val goingExpenseMinor: Long
        get() = work.goingExpenseMinor

    /** Optional returning travel expense (default 0). */
    val returningExpenseMinor: Long
        get() = work.returningExpenseMinor

    /** Total Travel Expense = Going Expense + Returning Expense */
    val totalTravelExpenseMinor: Long
        get() = work.goingExpenseMinor + work.returningExpenseMinor

    /** Total Expenses = Personal Expenses + Going Expense + Returning Expense */
    val totalExpensesMinor: Long
        get() = work.personalExpensesMinor + totalTravelExpenseMinor

    /** Gross Earnings = Work Payment + Tips Received */
    val grossEarningsMinor: Long
        get() = work.agreedAmountMinor + work.tipsMinor

    /** Net Earnings = Work Payment + Tips Received - Personal Expenses - Going Expense - Returning Expense */
    val netEarningsMinor: Long
        get() = work.agreedAmountMinor + work.tipsMinor -
            work.personalExpensesMinor - work.goingExpenseMinor - work.returningExpenseMinor

    val paymentStatus: PaymentStatus
        get() = FinancialCalculator.calculateStatus(work.agreedAmountMinor, totalReceivedMinor)

    val sortedPayments: List<PaymentRecordEntity>
        get() = payments.sortedWith(
            compareByDescending<PaymentRecordEntity> { it.paymentDate }
                .thenByDescending { it.createdAt }
        )
}
