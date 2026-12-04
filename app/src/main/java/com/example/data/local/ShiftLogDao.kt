package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShiftLogDao {

    @Transaction
    @Query("SELECT * FROM work_records ORDER BY workDate DESC, createdAt DESC")
    fun observeAllWorksWithPayments(): Flow<List<WorkWithPayments>>

    @Transaction
    @Query("SELECT * FROM work_records WHERE id = :workId LIMIT 1")
    fun observeWorkWithPaymentsById(workId: Long): Flow<WorkWithPayments?>

    @Transaction
    @Query("SELECT * FROM work_records WHERE id = :workId LIMIT 1")
    suspend fun getWorkWithPaymentsById(workId: Long): WorkWithPayments?

    @Transaction
    @Query("SELECT * FROM work_records ORDER BY workDate DESC, createdAt DESC")
    suspend fun getAllWorksWithPaymentsOnce(): List<WorkWithPayments>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWork(work: WorkRecordEntity): Long

    @Update
    suspend fun updateWork(work: WorkRecordEntity)

    @Query("DELETE FROM work_records WHERE id = :workId")
    suspend fun deleteWorkById(workId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: PaymentRecordEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentRecordEntity)

    @Query("DELETE FROM payments WHERE id = :paymentId")
    suspend fun deletePaymentById(paymentId: Long)

    @Query("SELECT * FROM payments WHERE id = :paymentId LIMIT 1")
    suspend fun getPaymentById(paymentId: Long): PaymentRecordEntity?

    @Query("DELETE FROM payments")
    suspend fun deleteAllPayments()

    @Query("DELETE FROM work_records")
    suspend fun deleteAllWorks()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorksRaw(works: List<WorkRecordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentsRaw(payments: List<PaymentRecordEntity>)

    /**
     * Atomically creates a work record and, if an initial received amount > 0 was entered,
     * inserts the corresponding single payment row so payments are never double-counted.
     */
    @Transaction
    suspend fun insertWorkWithInitialPayment(
        work: WorkRecordEntity,
        initialReceivedMinor: Long,
        initialPaidBy: String,
        initialPaymentNotes: String,
        overpaymentReason: String,
    ): Long {
        val workId = insertWork(work)
        if (initialReceivedMinor > 0L) {
            insertPayment(
                PaymentRecordEntity(
                    workId = workId,
                    amountMinor = initialReceivedMinor,
                    paymentDate = work.workDate,
                    paidByPerson = initialPaidBy.ifBlank { work.paymentResponsiblePerson },
                    notes = initialPaymentNotes,
                    overpaymentReason = overpaymentReason,
                    createdAt = work.createdAt + 1L,
                )
            )
        }
        return workId
    }

    /**
     * Atomically replaces all records from a validated JSON backup.
     * Deletes existing rows and restores backed-up works and payments in one transaction.
     */
    @Transaction
    suspend fun replaceAllFromBackup(
        works: List<WorkRecordEntity>,
        payments: List<PaymentRecordEntity>,
    ) {
        deleteAllPayments()
        deleteAllWorks()
        if (works.isNotEmpty()) {
            insertWorksRaw(works)
        }
        if (payments.isNotEmpty()) {
            insertPaymentsRaw(payments)
        }
    }
}
