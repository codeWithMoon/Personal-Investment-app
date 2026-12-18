package com.example.data.backup

import com.example.data.local.InvestmentEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.InvestmentCategory
import com.example.data.model.PaymentMethod
import com.example.data.model.TransactionType
import com.example.domain.FinancialCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
  val investments: List<InvestmentEntity>,
  val transactions: List<TransactionEntity>,
)

object BackupManager {

  private const val BACKUP_VERSION = 1

  fun exportToJson(
    investments: List<InvestmentEntity>,
    transactions: List<TransactionEntity>,
  ): String {
    val root = JSONObject()
    root.put("app", "Amanah Invest")
    root.put("version", BACKUP_VERSION)
    root.put("exportedAt", System.currentTimeMillis())

    val invArray = JSONArray()
    for (inv in investments) {
      val obj = JSONObject()
      obj.put("id", inv.id)
      obj.put("name", inv.name)
      obj.put("category", inv.category.name)
      obj.put("phone", inv.phone)
      obj.put("investmentDate", inv.investmentDate)
      obj.put("initialAmount", inv.initialAmount)
      if (inv.expectedProfitPercentage != null) {
        obj.put("expectedProfitPercentage", inv.expectedProfitPercentage)
      } else {
        obj.put("expectedProfitPercentage", JSONObject.NULL)
      }
      obj.put("notes", inv.notes)
      obj.put("createdAt", inv.createdAt)
      invArray.put(obj)
    }
    root.put("investments", invArray)

    val txArray = JSONArray()
    for (tx in transactions) {
      val obj = JSONObject()
      obj.put("id", tx.id)
      obj.put("investmentId", tx.investmentId)
      obj.put("transactionType", tx.transactionType.name)
      obj.put("amount", tx.amount)
      obj.put("capitalReturned", tx.capitalReturned)
      obj.put("profitReceived", tx.profitReceived)
      obj.put("paymentMethod", tx.paymentMethod.name)
      obj.put("date", tx.date)
      obj.put("notes", tx.notes)
      obj.put("createdAt", tx.createdAt)
      txArray.put(obj)
    }
    root.put("transactions", txArray)

    return root.toString(2)
  }

  fun parseBackupJson(jsonString: String): BackupPayload {
    val root = JSONObject(jsonString)
    val invArray = root.getJSONArray("investments")
    val txArray = root.getJSONArray("transactions")

    val investments = mutableListOf<InvestmentEntity>()
    val idRemap = mutableMapOf<Long, Long>()
    var nextFallbackId = 1L

    for (i in 0 until invArray.length()) {
      val obj = invArray.getJSONObject(i)
      val rawId = obj.optLong("id", 0L)
      val finalId = if (rawId > 0L) rawId else nextFallbackId++
      idRemap[rawId] = finalId

      val name = obj.getString("name").trim()
      require(name.isNotEmpty()) { "Investment name cannot be empty" }

      val category =
        runCatching { InvestmentCategory.valueOf(obj.optString("category", "OTHER")) }
          .getOrDefault(InvestmentCategory.OTHER)

      val expectedPct =
        if (obj.isNull("expectedProfitPercentage")) null
        else obj.optDouble("expectedProfitPercentage")

      investments.add(
        InvestmentEntity(
          id = finalId,
          name = name,
          category = category,
          phone = obj.optString("phone", ""),
          investmentDate = obj.optLong("investmentDate", System.currentTimeMillis()),
          initialAmount = FinancialCalculator.roundCurrency(obj.getDouble("initialAmount")),
          expectedProfitPercentage = expectedPct,
          notes = obj.optString("notes", ""),
          createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
        )
      )
    }

    val validIds = investments.map { it.id }.toSet()
    val transactions = mutableListOf<TransactionEntity>()

    for (i in 0 until txArray.length()) {
      val obj = txArray.getJSONObject(i)
      val rawInvId = obj.getLong("investmentId")
      val mappedInvId = idRemap[rawInvId] ?: rawInvId
      if (!validIds.contains(mappedInvId)) continue

      val txType =
        runCatching { TransactionType.valueOf(obj.getString("transactionType")) }
          .getOrThrow()
      val method =
        runCatching { PaymentMethod.valueOf(obj.optString("paymentMethod", "SEPARATE")) }
          .getOrDefault(PaymentMethod.SEPARATE)

      transactions.add(
        TransactionEntity(
          id = obj.optLong("id", 0L).coerceAtLeast(0L),
          investmentId = mappedInvId,
          transactionType = txType,
          amount = FinancialCalculator.roundCurrency(obj.getDouble("amount")),
          capitalReturned = FinancialCalculator.roundCurrency(obj.optDouble("capitalReturned", 0.0)),
          profitReceived = FinancialCalculator.roundCurrency(obj.optDouble("profitReceived", 0.0)),
          paymentMethod = method,
          date = obj.optLong("date", System.currentTimeMillis()),
          notes = obj.optString("notes", ""),
          createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
        )
      )
    }

    return BackupPayload(investments = investments, transactions = transactions)
  }

  fun exportToCsv(
    investments: List<InvestmentEntity>,
    transactions: List<TransactionEntity>,
  ): String {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val sb = StringBuilder()
    // UTF-8 BOM for proper Urdu & Unicode rendering in Excel
    sb.append('\uFEFF')
    sb.appendLine(
      "RecordType,InvestmentID,InvestmentName,Category,Phone,Date,TransactionType,PaymentMethod,AmountPKR,CapitalReturnedPKR,ProfitReceivedPKR,ExpectedProfitPct,Notes"
    )

    val invMap = investments.associateBy { it.id }

    for (inv in investments) {
      val row =
        listOf(
          "INVESTMENT",
          inv.id.toString(),
          inv.name,
          inv.category.name,
          inv.phone,
          dateFormat.format(Date(inv.investmentDate)),
          "INITIAL_INVESTMENT",
          "SEPARATE",
          formatCsvNumber(inv.initialAmount),
          "0",
          "0",
          inv.expectedProfitPercentage?.let { formatCsvNumber(it) } ?: "",
          inv.notes,
        )
      sb.appendLine(row.joinToString(",") { escapeCsv(it) })
    }

    for (tx in transactions) {
      val inv = invMap[tx.investmentId]
      val row =
        listOf(
          "TRANSACTION",
          tx.investmentId.toString(),
          inv?.name ?: "",
          inv?.category?.name ?: "",
          inv?.phone ?: "",
          dateFormat.format(Date(tx.date)),
          tx.transactionType.name,
          tx.paymentMethod.name,
          formatCsvNumber(tx.amount),
          formatCsvNumber(tx.capitalReturned),
          formatCsvNumber(tx.profitReceived),
          "",
          tx.notes,
        )
      sb.appendLine(row.joinToString(",") { escapeCsv(it) })
    }

    return sb.toString()
  }

  private fun formatCsvNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
      value.toLong().toString()
    } else {
      String.format(Locale.US, "%.2f", value)
    }
  }

  private fun escapeCsv(value: String): String {
    val needsQuotes =
      value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
    val escaped = value.replace("\"", "\"\"")
    return if (needsQuotes) "\"$escaped\"" else escaped
  }
}
