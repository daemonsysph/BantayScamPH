package com.daemonsys.BantayScamPH.data

/**
 * Normalizes Philippine phone input to E.164 (+63...) for lookup.
 *
 * Rules:
 *  - Strip spaces, dashes, parentheses and dots.
 *  - +63 / 0063 prefix -> E.164 as-is if it is a complete number.
 *  - Leading 0 (e.g. 09171234567) -> keep the zero, match, then prepend 63.
 *  - A bare 10-digit number starting with 9 is treated as a mobile.
 *  - Anything else is rejected; the UI shows why, rather than guessing.
 */
object PhoneNormalizer {
    private val E164 = Regex("^\\+63\\d{10}$")
    private val NATIONAL_MOBILE = Regex("^09\\d{9}$")          // 09171234567 (10 digits)
    private val NATIONAL_STD = Regex("^0(?!9)\\d{9}$")         // 02..., 08... (not a mobile)
    private val PLAIN_MOBILE = Regex("^9\\d{9}$")              // 9171234567
    private val PLAIN_STD = Regex("^8\\d{9}$")                 // 81234567 (no area code, unusable)

    sealed interface Result {
        data class Ok(val e164: String) : Result
        data class Invalid(val reason: String) : Result
    }

    fun normalize(raw: String): Result {
        val digits = raw.filter { it.isDigit() || it == '+' }
        if (digits.isEmpty()) return Result.Invalid("Enter a phone number.")

        if (digits.startsWith("+63")) {
            val candidate = digits
            return if (E164.matches(candidate)) Result.Ok(candidate)
            else Result.Invalid("That does not look like a complete Philippine number.")
        }

        if (digits.startsWith("0063")) {
            val candidate = "+63" + digits.removePrefix("0063")
            return if (E164.matches(candidate)) Result.Ok(candidate)
            else Result.Invalid("That does not look like a complete Philippine number.")
        }

        if (digits.startsWith("0")) {
            return when {
                NATIONAL_MOBILE.matches(digits) -> Result.Ok("+63${digits.removePrefix("0")}")
                NATIONAL_STD.matches(digits) -> Result.Ok("+63${digits.removePrefix("0")}")
                else -> Result.Invalid("Use a full number, including the area code for landlines.")
            }
        }

        return when {
            PLAIN_MOBILE.matches(digits) -> Result.Ok("+63$digits")
            PLAIN_STD.matches(digits) -> Result.Invalid("Landlines need their area code, e.g. 02 8123 4567.")
            else -> Result.Invalid("Use a Philippine mobile or landline number.")
        }
    }

    fun isE164(value: String): Boolean = E164.matches(value)
}
