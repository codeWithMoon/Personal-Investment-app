package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.InvestmentCategory

@Entity(tableName = "investments")
data class InvestmentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val category: InvestmentCategory,
  val phone: String = "",
  val investmentDate: Long,
  val initialAmount: Double,
  val expectedProfitPercentage: Double? = null,
  val notes: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)
