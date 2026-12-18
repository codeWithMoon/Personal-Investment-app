package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.data.model.InvestmentCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType

@Composable
fun InvestmentCategory.localizedLabel(): String {
  return when (this) {
    InvestmentCategory.PERSON -> stringResource(R.string.category_person)
    InvestmentCategory.SHOP -> stringResource(R.string.category_shop)
    InvestmentCategory.COMPANY -> stringResource(R.string.category_company)
    InvestmentCategory.OTHER -> stringResource(R.string.category_other)
  }
}

@Composable
fun TransactionType.localizedLabel(): String {
  return when (this) {
    TransactionType.CAPITAL_RETURNED -> stringResource(R.string.tx_capital_returned)
    TransactionType.PROFIT_RECEIVED -> stringResource(R.string.tx_profit_received)
    TransactionType.LOSS -> stringResource(R.string.tx_loss)
    TransactionType.EXPENSE -> stringResource(R.string.tx_expense)
    TransactionType.ADDITIONAL_INVESTMENT -> stringResource(R.string.tx_additional_investment)
    TransactionType.COMBINED_PAYMENT -> stringResource(R.string.tx_combined_payment)
  }
}

@Composable
fun PaymentMethod.localizedLabel(): String {
  return when (this) {
    PaymentMethod.SEPARATE -> stringResource(R.string.method_separate)
    PaymentMethod.COMBINED -> stringResource(R.string.method_combined)
  }
}
