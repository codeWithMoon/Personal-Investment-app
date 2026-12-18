package com.example.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
  private val usSymbols = DecimalFormatSymbols(Locale.US)
  private val wholeFormatter = DecimalFormat("#,##0", usSymbols)
  private val decimalFormatter = DecimalFormat("#,##0.00", usSymbols)

  /**
   * Formats PKR currency strictly in LTR numeric style (e.g. "Rs. 25,000" or "-Rs. 5,000")
   * wrapped with Unicode LTR Isolate markers so signs and "Rs." never flip in RTL Urdu layouts.
   */
  fun formatPkr(amount: Double, isolateLtr: Boolean = true): String {
    val absVal = abs(amount)
    val rounded = kotlin.math.round(absVal * 100.0) / 100.0
    val numberPart =
      if (abs(rounded - rounded.toLong()) < 0.005) {
        wholeFormatter.format(rounded.toLong())
      } else {
        decimalFormatter.format(rounded)
      }
    val sign = if (amount < -0.004) "-" else ""
    val formatted = "${sign}Rs. $numberPart"
    return if (isolateLtr) "\u2066$formatted\u2069" else formatted
  }

  fun formatPlainNumber(amount: Double): String {
    val rounded = kotlin.math.round(amount * 100.0) / 100.0
    return if (abs(rounded - rounded.toLong()) < 0.005) {
      rounded.toLong().toString()
    } else {
      String.format(Locale.US, "%.2f", rounded)
    }
  }

  fun formatDate(epochMillis: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy", Locale.US)
    return "\u2066${sdf.format(Date(epochMillis))}\u2069"
  }

  fun formatFileTimestamp(epochMillis: Long = System.currentTimeMillis()): String {
    val sdf = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)
    return sdf.format(Date(epochMillis))
  }
}
