package com.example.util

object InputValidators {
  private val ALLOWED_PHONE_CHARS = Regex("^\\+?[0-9\\s\\-()]+$")

  /**
   * Validates an optional phone number for Pakistani mobile/landline and international E.164 formats.
   * Blank values are valid since the phone field is optional.
   */
  fun isValidOptionalPhone(raw: String): Boolean {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return true
    if (!ALLOWED_PHONE_CHARS.matches(trimmed)) return false

    val hasPlus = trimmed.startsWith("+")
    val digits = trimmed.filter { it.isDigit() }
    if (digits.length !in 7..15) return false

    return when {
      hasPlus && digits.startsWith("92") -> {
        val national = digits.removePrefix("92")
        if (national.startsWith("3")) national.length == 10 else national.length in 8..10
      }
      !hasPlus && digits.startsWith("0092") -> {
        val national = digits.removePrefix("0092")
        if (national.startsWith("3")) national.length == 10 else national.length in 8..10
      }
      !hasPlus && digits.startsWith("03") -> digits.length == 11
      !hasPlus && digits.startsWith("0") -> digits.length in 9..11
      else -> digits.length in 7..15
    }
  }
}
