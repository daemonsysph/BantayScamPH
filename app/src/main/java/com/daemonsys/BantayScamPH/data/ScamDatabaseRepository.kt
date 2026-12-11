package com.daemonsys.BantayScamPH.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Loads the bundled PH Scam DB asset.
 *
 * Loading is single-flight: concurrent callers share one read instead of
 * racing on the asset. The list is marked ready only after a successful
 * parse; a failure is not cached, so the next call retries from scratch.
 */
class ScamDatabaseRepository(private val context: Context) {

    data class Loaded(
        val database: ScamDatabase,
        val lookup: ScamLookup,
    )

    private val mutex = Mutex()
    @Volatile
    private var ready: Loaded? = null

    suspend fun load(): Result<Loaded> = mutex.withLock {
        ready?.let { return@withLock Result.success(it) }
        withContext(Dispatchers.IO) {
            try {
                val database = context.assets.open("data/ph-scam-db.json").use { input ->
                    ScamDatabaseLoader.read(input)
                }
                val loaded = Loaded(database, ScamLookup(database))
                ready = loaded
                Result.success(loaded)
            } catch (e: Exception) {
                // Leave `ready` unset so the next call retries.
                Result.failure(e)
            }
        }
    }
}
