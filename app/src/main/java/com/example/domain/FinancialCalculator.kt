package com.example.domain

import com.example.data.local.InvestmentEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import kotlin.math.roundToLong

data class InvestmentSummary(
  val investment: InvestmentEntity,
  val transactions: List<TransactionEntity>,
  val initialAmount: Double,
  val additionalInvestment: Double,
  val totalCapitalContributed: Double,
  val capitalReturned: Double,
  val remainingCapital: Double,
  val totalProfitReceived: Double,
  val recordedLosses: Double,
  val recordedExpenses: Double,
  val netProfit: Double,
)

data class PortfolioSummary(
  val totalInvested: Double = 0.0,
  val capitalReturned: Double = 0.0,
  val remainingCapital: Double = 0.0,
  val netProfit: Double = 0.0,
  val investmentCount: Int = 0,
)

object FinancialCalculator {

  fun roundCurrency(value: Double): Double {
    return (value * 100.0).roundToLong() / 100.0
  }

  fun calculateInvestmentSummary(
    investment: InvestmentEntity,
    transactions: List<TransactionEntity>,
  ): InvestmentSummary {
    var additional = 0.0
    var capitalReturned = 0.0
    var profitReceived = 0.0
    var losses = 0.0
    var expenses = 0.0

    for (tx in transactions) {
      when (tx.paymentMethod) {
        PaymentMethod.COMBINED -> {
          capitalReturned += tx.capitalReturned
          profitReceived += tx.profitReceived
        }
        PaymentMethod.SEPARATE -> {
          when (tx.transactionType) {
            TransactionType.CAPITAL_RETURNED -> capitalReturned += tx.amount
            TransactionType.PROFIT_RECEIVED -> profitReceived += tx.amount
            TransactionType.LOSS -> losses += tx.amount
            TransactionType.EXPENSE -> expenses += tx.amount
            TransactionType.ADDITIONAL_INVESTMENT -> additional += tx.amount
            TransactionType.COMBINED_PAYMENT -> {
              capitalReturned += tx.capitalReturned
              profitReceived += tx.profitReceived
            }
          }
        }
      }
    }

    val totalContributed = roundCurrency(investment.initialAmount + additional)
    val roundedReturned = roundCurrency(capitalReturned)
    val remaining = roundCurrency(totalContributed - roundedReturned)
    val roundedProfit = roundCurrency(profitReceived)
    val roundedLosses = roundCurrency(losses)
    val roundedExpenses = roundCurrency(expenses)
    val netProfit = roundCurrency(roundedProfit - roundedLosses - roundedExpenses)

    return InvestmentSummary(
      investment = investment,
      transactions = transactions.sortedWith(compareByDescending<TransactionEntity> { it.date }.thenByDescending { it.createdAt }),
      initialAmount = roundCurrency(investment.initialAmount),
      additionalInvestment = roundCurrency(additional),
      totalCapitalContributed = totalContributed,
      capitalReturned = roundedReturned,
      remainingCapital = remaining,
      totalProfitReceived = roundedProfit,
      recordedLosses = roundedLosses,
      recordedExpenses = roundedExpenses,
      netProfit = netProfit,
    )
  }

  fun calculatePortfolioSummary(summaries: List<InvestmentSummary>): PortfolioSummary {
    val totalInvested = roundCurrency(summaries.sumOf { it.totalCapitalContributed })
    val totalReturned = roundCurrency(summaries.sumOf { it.capitalReturned })
    val remaining = roundCurrency(totalInvested - totalReturned)
    val netProfit = roundCurrency(summaries.sumOf { it.netProfit })
    return PortfolioSummary(
      totalInvested = totalInvested,
      capitalReturned = totalReturned,
      remainingCapital = remaining,
      netProfit = netProfit,
      investmentCount = summaries.size,
    )
  }
}
