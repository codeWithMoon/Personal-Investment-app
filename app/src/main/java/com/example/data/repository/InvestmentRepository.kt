package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.local.InvestmentEntity
import com.example.data.local.TransactionEntity
import com.example.domain.FinancialCalculator
import com.example.domain.InvestmentSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class InvestmentRepository(private val database: AppDatabase) {
  private val investmentDao = database.investmentDao()
  private val transactionDao = database.transactionDao()

  val investmentSummaries: Flow<List<InvestmentSummary>> =
    combine(
      investmentDao.observeAllInvestments(),
      transactionDao.observeAllTransactions(),
    ) { investments, transactions ->
      val grouped = transactions.groupBy { it.investmentId }
      investments.map { investment ->
        FinancialCalculator.calculateInvestmentSummary(
          investment = investment,
          transactions = grouped[investment.id].orEmpty(),
        )
      }
    }

  suspend fun addInvestment(investment: InvestmentEntity): Long {
    return investmentDao.insertInvestment(investment)
  }

  suspend fun updateInvestment(investment: InvestmentEntity) {
    investmentDao.updateInvestment(investment)
  }

  suspend fun deleteInvestment(investmentId: Long) {
    investmentDao.deleteInvestmentById(investmentId)
  }

  suspend fun addTransaction(transaction: TransactionEntity): Long {
    return transactionDao.insertTransaction(transaction)
  }

  suspend fun updateTransaction(transaction: TransactionEntity) {
    transactionDao.updateTransaction(transaction)
  }

  suspend fun deleteTransaction(transactionId: Long) {
    transactionDao.deleteTransactionById(transactionId)
  }

  suspend fun getAllSnapshot(): Pair<List<InvestmentEntity>, List<TransactionEntity>> {
    return investmentDao.getAllInvestmentsOnce() to transactionDao.getAllTransactionsOnce()
  }

  suspend fun replaceAllData(
    investments: List<InvestmentEntity>,
    transactions: List<TransactionEntity>,
  ) {
    database.withTransaction {
      transactionDao.deleteAllTransactions()
      investmentDao.deleteAllInvestments()
      if (investments.isNotEmpty()) {
        investmentDao.insertInvestments(investments)
      }
      if (transactions.isNotEmpty()) {
        transactionDao.insertTransactions(transactions)
      }
    }
  }
}
