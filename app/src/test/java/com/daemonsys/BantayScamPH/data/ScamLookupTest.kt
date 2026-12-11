package com.daemonsys.BantayScamPH.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScamLookupTest {
    // Fixtures mirror the bundled feed shape without shipping the full dataset
    // in unit tests. The real asset is verified in the APK build.
    private val fixture = """
        {
          "source": "fixture",
          "sourceUrl": "https://example.invalid",
          "license": "MIT",
          "licenseUrl": "https://example.invalid/license",
          "upstreamGeneratedAt": "2026-01-01T00:00:00.000Z",
          "schemaVersion": 2,
          "count": 2,
          "entries": [
            {"number": "+639171234567", "categories": ["spam"], "status": "reported",
             "riskLevel": "medium", "verdict": "warn", "reportCount": 1,
             "lastReportedAt": "2026-01-02"},
            {"number": "+63281234567", "categories": ["robocall"], "status": "reported",
             "riskLevel": "medium", "verdict": "warn", "reportCount": 2,
             "lastReportedAt": "2026-01-03"}
          ]
        }
    """.trimIndent()

    private fun lookup(): ScamLookup {
        val db = ScamDatabaseLoader.read(fixture.byteInputStream())
        return ScamLookup(db)
    }

    @Test
    fun `domestic mobile matches listed entry`() {
        val result = lookup().lookup("0917 123 4567")
        assertTrue(result is LookupResult.Listed)
        val listed = result as LookupResult.Listed
        assertEquals("+639171234567", listed.normalized)
        assertEquals("warn", listed.entry.verdict)
    }

    @Test
    fun `same listed number found through every accepted form`() {
        val expected = "+639171234567"
        for (form in listOf("09171234567", "+63 917 123 4567", "00639171234567", "9171234567")) {
            val result = lookup().lookup(form)
            assertTrue("$form should list", result is LookupResult.Listed)
            assertEquals(expected, (result as LookupResult.Listed).normalized)
        }
    }

    @Test
    fun `landline matches listed entry`() {
        val result = lookup().lookup("02 8123 4567")
        assertTrue(result is LookupResult.Listed)
        assertEquals("+63281234567", (result as LookupResult.Listed).normalized)
    }

    @Test
    fun `unlisted valid number returns not listed with normalized value`() {
        val result = lookup().lookup("+639180000001")
        assertTrue(result is LookupResult.NotListed)
        assertEquals("+639180000001", (result as LookupResult.NotListed).normalized)
    }

    @Test
    fun `invalid input returns invalid reason, never not listed`() {
        val prose = lookup().lookup("not a number")
        assertTrue(prose is LookupResult.Invalid)
        assertEquals(PhoneNormalizer.Reason.HasText, (prose as LookupResult.Invalid).reason)

        val short = lookup().lookup("1326")
        assertEquals(PhoneNormalizer.Reason.TooShort, (short as LookupResult.Invalid).reason)

        val foreign = lookup().lookup("+14155552671")
        assertEquals(PhoneNormalizer.Reason.Foreign, (foreign as LookupResult.Invalid).reason)
    }
}
