package com.example.data.local

import androidx.room.TypeConverter
import com.example.data.model.InvestmentCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType

class Converters {
  @TypeConverter
  fun fromCategory(value: InvestmentCategory): String = value.name

  @TypeConverter
  fun toCategory(value: String): InvestmentCategory =
    runCatching { InvestmentCategory.valueOf(value) }.getOrDefault(InvestmentCategory.OTHER)

  @TypeConverter
  fun fromTransactionType(value: TransactionType): String = value.name

  @TypeConverter
  fun toTransactionType(value: String): TransactionType =
    runCatching { TransactionType.valueOf(value) }.getOrDefault(TransactionType.CAPITAL_RETURNED)

  @TypeConverter
  fun fromPaymentMethod(value: PaymentMethod): String = value.name

  @TypeConverter
  fun toPaymentMethod(value: String): PaymentMethod =
    runCatching { PaymentMethod.valueOf(value) }.getOrDefault(PaymentMethod.SEPARATE)
}
