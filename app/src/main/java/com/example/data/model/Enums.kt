package com.example.data.model

enum class InvestmentCategory {
  PERSON,
  SHOP,
  COMPANY,
  OTHER,
}

enum class TransactionType {
  CAPITAL_RETURNED,
  PROFIT_RECEIVED,
  LOSS,
  EXPENSE,
  ADDITIONAL_INVESTMENT,
  COMBINED_PAYMENT,
}

enum class PaymentMethod {
  SEPARATE,
  COMBINED,
}

enum class AppLanguage(val code: String) {
  URDU("ur"),
  ENGLISH("en");

  companion object {
    fun fromCode(code: String?): AppLanguage {
      return entries.firstOrNull { it.code == code } ?: URDU
    }
  }
}
