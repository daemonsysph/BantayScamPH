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

    fun read(input: InputStream): ScamDatabase =
        json.decodeFromString(ScamDatabase.serializer(), input.readBytes().decodeToString())
}
