package com.daemonsys.BantayScamPH.data

/**
 * Normalizes Philippine phone input to E.164 (+63...) for lookup.
 *
 * Accepted national-number shapes (no trunk prefix) follow Google's
 * libphonenumber Philippines metadata (libphonenumber-js 1.13.18
 * metadata.full.json, retrieved 2026-12-12; Apache-2.0 licensed data):
 *
 *  - Mobile: 10 digits, 9xx plus the 813 / 817 / 895-898 blocks.
 *  - Landline: Metro Manila 2 + 8 digits, provincial area codes with
 *    6-8 digit subscribers (most common form is 9 digits), and 8xx
 *    areas with longer subscribers (882 / 883 plus 7 digits, 10 total).
 *  - Toll-free: 1800 + 7-9 digits.
 *
 * Input rules:
 *  - Whitespace plus dashes, dots, parentheses, slashes, commas and
 *    semicolons are accepted as separators, so pasted SMS text works.
 *  - Letters and other text (prose, URLs, symbols) are rejected with
 *    [Reason.HasText] instead of being silently stripped.
 *  - More than one number is rejected with [Reason.MultipleNumbers].
 *  - +63..., 0063..., 0... (trunk prefix) and bare national numbers are
 *    all accepted forms of the same number.
 *  - Everything else is rejected with a typed [Reason] so the UI can
 *    explain why, rather than guessing.
 */
object PhoneNormalizer {
    /** PH mobile numbers per libphonenumber metadata (10 digits, no trunk prefix). */
    private val MOBILE =
        Regex("^(?:8(?:1[37]|9[5-8])|9(?:0[5-9]|1[0-24-9]|[235-7]\\d|4[2-9]|8[135-9]|9[1-9]))\\d{7}$")

    /** PH fixed-line numbers per libphonenumber metadata (6-10 digits, no trunk prefix). */
    private val FIXED_LINE =
        Regex("^(?:(?:(?:2[3-8]|3[2-68]|4[2-9]|5[2-6]|6[2-58]|7[24578])\\d{3}|88(?:22\\d\\d|42))\\d{4}|(?:2|8[2-8]\\d\\d)\\d{5})$")

    /** PH toll-free numbers per libphonenumber metadata (no trunk prefix). */
    private val TOLL_FREE = Regex("^1800\\d{7,9}$")

    /** Non-whitespace characters allowed in an entry besides ASCII digits and '+'. */
    private val SEPARATORS = " -./(),;".toCharArray().toHashSet()

    /** The kind of number accepted by [normalize]; the UI can display it. */
    enum class Kind { Mobile, Landline, TollFree }

    /** Why [normalize] rejected an input. The UI maps each reason to a localized message. */
    enum class Reason {
        /** No digits at all. */
        Empty,

        /** Letters or other characters (prose, URLs, symbols). */
        HasText,

        /** More than one number, or a run of digits no PH number reaches. */
        MultipleNumbers,

        /** A complete number for another country. */
        Foreign,

        /** Fewer digits than the shortest Philippine number. */
        TooShort,

        /** A plausible length, but no known Philippine number shape. */
        NotRecognized,
    }

    sealed interface Result {
        data class Ok(val e164: String, val kind: Kind) : Result
        data class Invalid(val reason: Reason) : Result
    }

    fun normalize(raw: String): Result {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return Result.Invalid(Reason.Empty)

        if (trimmed.any { !it.isWhitespace() && it !in '0'..'9' && it != '+' && it !in SEPARATORS }) {
            return Result.Invalid(Reason.HasText)
        }

        // Two long digit runs separated by a comma/semicolon mean two numbers.
        val longRuns = trimmed
            .split(Regex("[,;]+"))
            .count { segment -> segment.count { it in '0'..'9' } >= 8 }
        if (longRuns > 1) return Result.Invalid(Reason.MultipleNumbers)

        val d = trimmed.filter { it in '0'..'9' || it == '+' }
        if (d.isEmpty() || d == "+") return Result.Invalid(Reason.TooShort)
        if (d.count { it == '+' } > 1 || (d.contains('+') && !d.startsWith("+"))) {
            return Result.Invalid(Reason.NotRecognized)
        }

        return when {
            d.startsWith("+63") -> checkNational(d.removePrefix("+63"))
            // Some other country code, complete or not.
            d.startsWith("+") -> Result.Invalid(Reason.Foreign)
            d.startsWith("0063") -> checkNational(d.removePrefix("0063"))
            d.startsWith("00") ->
                if (d.length < 4) Result.Invalid(Reason.TooShort)
                else Result.Invalid(Reason.Foreign)
            d.startsWith("0") -> checkNational(d.removePrefix("0"))
            else -> checkNational(d)
        }
    }

    /** Validates a national number (no trunk prefix) and wraps it in E.164. */
    private fun checkNational(national: String): Result {
        if (national.isEmpty()) return Result.Invalid(Reason.TooShort)
        return when {
            national.length < 6 -> Result.Invalid(Reason.TooShort)
            // Longer than any Philippine number: two numbers or garbage digits.
            national.length > 13 -> Result.Invalid(Reason.MultipleNumbers)
            TOLL_FREE.matches(national) -> Result.Ok("+63$national", Kind.TollFree)
            MOBILE.matches(national) -> Result.Ok("+63$national", Kind.Mobile)
            FIXED_LINE.matches(national) -> Result.Ok("+63$national", Kind.Landline)
            // 8xx areas with longer subscribers, e.g. 882 + 7 digits (Cagayan de Oro).
            national.startsWith("8") && national.length in 9..10 ->
                Result.Ok("+63$national", Kind.Landline)
            // A 7-9 digit 9xx entry is a mobile number missing its last digits.
            national.length in 7..9 && national.startsWith("9") ->
                Result.Invalid(Reason.TooShort)
            else -> Result.Invalid(Reason.NotRecognized)
        }
    }

    /**
     * Whether [value] is a canonical +63 national number, as stored by the
     * bundled list. Landline nationals are 6-10 digits and mobile/toll-free
     * longer, so this is a shape check, not a fixed length.
     */
    fun isE164(value: String): Boolean {
        if (!value.startsWith("+63")) return false
        val national = value.removePrefix("+63")
        if (national.isEmpty() || national.any { it !in '0'..'9' }) return false
        return checkNational(national) is Result.Ok
    }
}
