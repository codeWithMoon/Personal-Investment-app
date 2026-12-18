package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType

@Entity(
  tableName = "transactions",
  foreignKeys =
    [
      ForeignKey(
        entity = InvestmentEntity::class,
        parentColumns = ["id"],
        childColumns = ["investmentId"],
        onDelete = ForeignKey.CASCADE,
      )
    ],
  indices = [Index(value = ["investmentId"])],
)
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val investmentId: Long,
  val transactionType: TransactionType,
  val amount: Double,
  val capitalReturned: Double = 0.0,
  val profitReceived: Double = 0.0,
  val paymentMethod: PaymentMethod,
  val date: Long,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
