package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = WorkRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["workId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [
        Index(value = ["workId"]),
        Index(value = ["paymentDate"]),
    ]
)
data class PaymentRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val workId: Long,
    /** Positive payment amount in minor units (e.g. ₹500 = 50000L) */
    val amountMinor: Long,
    /** Canonical ISO date "yyyy-MM-dd" */
    val paymentDate: String,
    /** Person who paid the money */
    val paidByPerson: String,
    val notes: String = "",
    val overpaymentReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
