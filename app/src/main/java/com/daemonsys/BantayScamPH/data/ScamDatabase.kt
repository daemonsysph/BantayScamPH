package com.daemonsys.BantayScamPH.data

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.InputStream

/**
 * One reviewed entry from PH Scam DB, trimmed to the fields the app displays.
 * The upstream feed also carries `references`; we deliberately do not store
 * per-entry report links in the UI.
 */
@Serializable
data class ScamEntry(
    val number: String,
    val categories: List<String> = emptyList(),
    val status: String = "reported",
    val riskLevel: String = "medium",
    val verdict: String = "warn",
    val firstReportedAt: String? = null,
    val lastReportedAt: String? = null,
    val reportCount: Int = 0,
    val notes: String? = null,
)

@Serializable
data class ScamDatabase(
    val source: String,
    val sourceUrl: String,
    val license: String,
    val licenseUrl: String,
    val upstreamGeneratedAt: String,
    val schemaVersion: Int,
    val count: Int,
    val entries: List<ScamEntry>,
)

object ScamDatabaseLoader {
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Parses and validates the bundled feed. Validation keeps a corrupt or
     * half-updated asset from being treated as "ready": the repository only
     * marks the list usable when this returns normally.
     */
    fun read(input: InputStream): ScamDatabase {
        val db = json.decodeFromString(ScamDatabase.serializer(), input.readBytes().decodeToString())
        require(db.upstreamGeneratedAt.isNotBlank()) { "PH Scam DB: missing snapshot date" }
        require(db.entries.size == db.count) {
            "PH Scam DB: entry count ${db.entries.size} does not match declared count ${db.count}"
        }
        require(db.entries.all { PhoneNormalizer.isE164(it.number) }) {
            "PH Scam DB: an entry number is not a canonical +63 E.164 number"
        }
        require(db.entries.map { it.number }.distinct().size == db.entries.size) {
            "PH Scam DB: duplicate entry number"
        }
        return db
    }
}
