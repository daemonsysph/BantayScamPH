package com.daemonsys.BantayScamPH.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ScamDatabaseLoaderTest {
    private val good = """
        {
          "source": "fixture",
          "sourceUrl": "https://example.invalid",
          "license": "MIT",
          "licenseUrl": "https://example.invalid/license",
          "upstreamGeneratedAt": "2026-01-01T00:00:00.000Z",
          "schemaVersion": 2,
          "count": 2,
          "entries": [
            {"number": "+639171234567", "status": "reported", "verdict": "warn"},
            {"number": "+63281234567", "status": "reported", "verdict": "warn"}
          ]
        }
    """.trimIndent()

    @Test
    fun `well formed feed parses and validates`() {
        val db = ScamDatabaseLoader.read(good.byteInputStream())
        assertEquals(2, db.entries.size)
        assertEquals("2026-01-01T00:00:00.000Z", db.upstreamGeneratedAt)
    }

    @Test
    fun `mismatched declared count fails the load`() {
        try {
            ScamDatabaseLoader.read(good.replace("\"count\": 2", "\"count\": 3").byteInputStream())
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("count"))
        }
    }

    @Test
    fun `non canonical entry number fails the load`() {
        val bad = good.replace("+639171234567", "09171234567")
        try {
            ScamDatabaseLoader.read(bad.byteInputStream())
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("E.164"))
        }
    }

    @Test
    fun `duplicate entry number fails the load`() {
        val dup = good.replace("+63281234567", "+639171234567")
        try {
            ScamDatabaseLoader.read(dup.byteInputStream())
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("duplicate"))
        }
    }

    @Test
    fun `missing snapshot date fails the load`() {
        val noDate = good.replace("\"upstreamGeneratedAt\": \"2026-01-01T00:00:00.000Z\"", "\"upstreamGeneratedAt\": \"\"")
        try {
            ScamDatabaseLoader.read(noDate.byteInputStream())
            fail("expected IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("snapshot date"))
        }
    }

    @Test
    fun `malformed json throws so the repository reports unavailable`() {
        try {
            ScamDatabaseLoader.read("{ not json".byteInputStream())
            fail("expected a decode exception")
        } catch (e: Exception) {
            assertTrue(e is IllegalArgumentException || e is IllegalStateException || e is RuntimeException)
        }
    }
}
