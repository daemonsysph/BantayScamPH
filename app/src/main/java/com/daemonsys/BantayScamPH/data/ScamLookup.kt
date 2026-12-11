package com.daemonsys.BantayScamPH.data

sealed interface LookupResult {
    data class NotListed(val normalized: String) : LookupResult
    data class Listed(val entry: ScamEntry, val normalized: String) : LookupResult
}

class ScamLookup(private val database: ScamDatabase) {
    private val byNumber: Map<String, ScamEntry> =
        database.entries.associateBy { it.number }

    fun lookup(rawInput: String): LookupResult {
        val normalized = when (val n = PhoneNormalizer.normalize(rawInput)) {
            is PhoneNormalizer.Result.Invalid -> return LookupResult.NotListed(normalizeOrEmpty(rawInput))
            is PhoneNormalizer.Result.Ok -> n.e164
        }
        val entry = byNumber[normalized] ?: return LookupResult.NotListed(normalized)
        return LookupResult.Listed(entry, normalized)
    }

    private fun normalizeOrEmpty(raw: String): String =
        when (val n = PhoneNormalizer.normalize(raw)) {
            is PhoneNormalizer.Result.Ok -> n.e164
            is PhoneNormalizer.Result.Invalid -> ""
        }
}
