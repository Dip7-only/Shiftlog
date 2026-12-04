package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "work_records",
    indices = [
        Index(value = ["workDate"]),
        Index(value = ["location"]),
    ]
)
data class WorkRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    /** Canonical ISO date "yyyy-MM-dd" */
    val workDate: String,
    val location: String,
    val description: String,
    /** Agreed regular work payment in minor units (e.g. paise/cents: ₹2,000 = 200000L) */
    val agreedAmountMinor: Long,
    /** Person who took or brought the user to the work location */
    val takenByPerson: String,
    /** Person responsible for paying the user */
    val paymentResponsiblePerson: String,
    val startTime: String = "",
    val endTime: String = "",
    val notes: String = "",
    /** Recorded reason if the user explicitly confirmed received > agreed */
    val overpaymentReason: String = "",
    /** Optional tips received on this job (minor units, default 0) */
    @ColumnInfo(defaultValue = "0")
    val tipsMinor: Long = 0L,
    /** Optional personal expenses spent while working (minor units, default 0) */
    @ColumnInfo(defaultValue = "0")
    val personalExpensesMinor: Long = 0L,
    /** Optional travel expense from home to catering venue (minor units, default 0) */
    @ColumnInfo(defaultValue = "0")
    val goingExpenseMinor: Long = 0L,
    /** Optional travel expense returning from venue to home (minor units, default 0) */
    @ColumnInfo(defaultValue = "0")
    val returningExpenseMinor: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
