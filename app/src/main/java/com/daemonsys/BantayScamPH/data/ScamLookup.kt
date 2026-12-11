package com.daemonsys.BantayScamPH.data

sealed interface LookupResult {
    /** A valid Philippine number that appears in the bundled list. */
    data class Listed(val entry: ScamEntry, val normalized: String) : LookupResult

    /**
     * A valid Philippine number, checked successfully against a loaded list,
     * with no entry. Absence here is not a clean bill of health.
     */
    data class NotListed(val normalized: String) : LookupResult

    /** The input was not a usable Philippine number; [reason] says why. */
    data class Invalid(val reason: PhoneNormalizer.Reason) : LookupResult
}

/**
 * Exact-match lookup on canonical E.164 numbers. The instance is only ever
 * constructed from a successfully parsed [ScamDatabase], so [LookupResult.NotListed]
 * always means "valid number, loaded list, no match".
 */
class ScamLookup(private val database: ScamDatabase) {
    private val byNumber: Map<String, ScamEntry> =
        database.entries.associateBy { it.number }

    fun lookup(rawInput: String): LookupResult {
        val normalized = when (val n = PhoneNormalizer.normalize(rawInput)) {
            is PhoneNormalizer.Result.Invalid -> return LookupResult.Invalid(n.reason)
            is PhoneNormalizer.Result.Ok -> n.e164
        }
        val entry = byNumber[normalized] ?: return LookupResult.NotListed(normalized)
        return LookupResult.Listed(entry, normalized)
    }
}
