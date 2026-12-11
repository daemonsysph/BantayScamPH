package com.daemonsys.BantayScamPH.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNormalizerTest {
    @Test
    fun `domestic mobile gains country code`() {
        assertEquals("+639171234567", (PhoneNormalizer.normalize("0917 123 4567") as PhoneNormalizer.Result.Ok).e164)
    }

    @Test
    fun `international mobile is accepted`() {
        assertEquals("+639171234567", (PhoneNormalizer.normalize("+63 917 123 4567") as PhoneNormalizer.Result.Ok).e164)
    }

    @Test
    fun `intl prefix with leading zero is handled`() {
        assertEquals("+639171234567", (PhoneNormalizer.normalize("00639171234567") as PhoneNormalizer.Result.Ok).e164)
    }

    @Test
    fun `too short mobile is rejected`() {
        assertTrue(PhoneNormalizer.normalize("0917123456") is PhoneNormalizer.Result.Invalid)
    }

    @Test
    fun `bare mobile without zero is accepted`() {
        assertEquals("+639171234567", (PhoneNormalizer.normalize("9171234567") as PhoneNormalizer.Result.Ok).e164)
    }

    @Test
    fun `landline requires area code`() {
        assertEquals("+63281234567", (PhoneNormalizer.normalize("02 8123 4567") as PhoneNormalizer.Result.Ok).e164)
    }

    @Test
    fun `landline without area code is rejected`() {
        assertTrue(PhoneNormalizer.normalize("81234567") is PhoneNormalizer.Result.Invalid)
    }

    @Test
    fun `empty input is rejected`() {
        assertTrue(PhoneNormalizer.normalize("   ") is PhoneNormalizer.Result.Invalid)
    }

    @Test
    fun `non philippine number is rejected`() {
        assertTrue(PhoneNormalizer.normalize("+14155552671") is PhoneNormalizer.Result.Invalid)
    }
}
