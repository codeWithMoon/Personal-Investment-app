package com.example

import com.example.data.backup.BackupManager
import com.example.data.local.InvestmentEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.InvestmentCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.domain.FinancialCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FinancialCalculatorAndBackupTest {

  @Test
  fun separateAndCombinedPaymentsProduceIdenticalTotals() {
    val inv =
      InvestmentEntity(
        id = 1L,
        name = "Karachi Mart",
        category = InvestmentCategory.SHOP,
        investmentDate = 1700000000000L,
        initialAmount = 100000.0,
      )

    // Method A: Separate payments (20k capital + 5k profit) + 10k additional + 1k loss + 500 expense
    val separateTxs =
      listOf(
        TransactionEntity(
          id = 1L,
          investmentId = 1L,
          transactionType = TransactionType.ADDITIONAL_INVESTMENT,
          amount = 10000.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700100000000L,
        ),
        TransactionEntity(
          id = 2L,
          investmentId = 1L,
          transactionType = TransactionType.CAPITAL_RETURNED,
          amount = 20000.0,
          capitalReturned = 20000.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700200000000L,
        ),
        TransactionEntity(
          id = 3L,
          investmentId = 1L,
          transactionType = TransactionType.PROFIT_RECEIVED,
          amount = 5000.0,
          profitReceived = 5000.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700200000000L,
        ),
        TransactionEntity(
          id = 4L,
          investmentId = 1L,
          transactionType = TransactionType.LOSS,
          amount = 1000.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700300000000L,
        ),
        TransactionEntity(
          id = 5L,
          investmentId = 1L,
          transactionType = TransactionType.EXPENSE,
          amount = 500.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700400000000L,
        ),
      )

    // Method B: Combined payment (25k total = 20k capital + 5k profit) + same additional/loss/expense
    val combinedTxs =
      listOf(
        TransactionEntity(
          id = 1L,
          investmentId = 1L,
          transactionType = TransactionType.ADDITIONAL_INVESTMENT,
          amount = 10000.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700100000000L,
        ),
        TransactionEntity(
          id = 2L,
          investmentId = 1L,
          transactionType = TransactionType.COMBINED_PAYMENT,
          amount = 25000.0,
          capitalReturned = 20000.0,
          profitReceived = 5000.0,
          paymentMethod = PaymentMethod.COMBINED,
          date = 1700200000000L,
        ),
        TransactionEntity(
          id = 4L,
          investmentId = 1L,
          transactionType = TransactionType.LOSS,
          amount = 1000.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700300000000L,
        ),
        TransactionEntity(
          id = 5L,
          investmentId = 1L,
          transactionType = TransactionType.EXPENSE,
          amount = 500.0,
          paymentMethod = PaymentMethod.SEPARATE,
          date = 1700400000000L,
        ),
      )

    val summaryA = FinancialCalculator.calculateInvestmentSummary(inv, separateTxs)
    val summaryB = FinancialCalculator.calculateInvestmentSummary(inv, combinedTxs)

    assertEquals(110000.0, summaryA.totalCapitalContributed, 0.001)
    assertEquals(20000.0, summaryA.capitalReturned, 0.001)
    assertEquals(90000.0, summaryA.remainingCapital, 0.001)
    assertEquals(5000.0, summaryA.totalProfitReceived, 0.001)
    assertEquals(3500.0, summaryA.netProfit, 0.001)

    assertEquals(summaryA.totalCapitalContributed, summaryB.totalCapitalContributed, 0.001)
    assertEquals(summaryA.capitalReturned, summaryB.capitalReturned, 0.001)
    assertEquals(summaryA.remainingCapital, summaryB.remainingCapital, 0.001)
    assertEquals(summaryA.totalProfitReceived, summaryB.totalProfitReceived, 0.001)
    assertEquals(summaryA.netProfit, summaryB.netProfit, 0.001)
  }

  @Test
  fun csvExportFormatsBomAndEscapedValues() {
    val inv =
      InvestmentEntity(
        id = 7L,
        name = "Ali Dairy, Lahore",
        category = InvestmentCategory.PERSON,
        phone = "03001234567",
        investmentDate = 1700000000000L,
        initialAmount = 50000.0,
        expectedProfitPercentage = 12.5,
        notes = "Monthly profit \"share\"",
      )
    val tx =
      TransactionEntity(
        id = 11L,
        investmentId = 7L,
        transactionType = TransactionType.COMBINED_PAYMENT,
        amount = 25000.0,
        capitalReturned = 20000.0,
        profitReceived = 5000.0,
        paymentMethod = PaymentMethod.COMBINED,
        date = 1700500000000L,
        notes = "First installment",
      )

    val csv = BackupManager.exportToCsv(listOf(inv), listOf(tx))
    assertTrue(csv.startsWith("\uFEFF"))
    assertTrue(csv.contains("\"Ali Dairy, Lahore\""))
    assertTrue(csv.contains("COMBINED_PAYMENT"))
  }
}
