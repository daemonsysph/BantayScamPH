package com.daemonsys.BantayScamPH.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ScamDatabaseRepository(private val context: Context) {

    data class Loaded(
        val database: ScamDatabase,
        val lookup: ScamLookup,
    )

    @Volatile
    private var cached: Loaded? = null

    suspend fun load(): Loaded = cached ?: withContext(Dispatchers.IO) {
        val database = context.assets.open("data/ph-scam-db.json").use { input ->
            ScamDatabaseLoader.read(input)
        }
        Loaded(database, ScamLookup(database)).also { cached = it }
    }
}
