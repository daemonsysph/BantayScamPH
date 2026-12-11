package com.daemonsys.BantayScamPH.data

import org.junit.Assert.assertEquals
import org.junit.Test
import com.daemonsys.BantayScamPH.data.PhoneNormalizer.Reason
import com.daemonsys.BantayScamPH.data.PhoneNormalizer.Result
import com.daemonsys.BantayScamPH.data.PhoneNormalizer.Kind

private fun ok(raw: String): Result.Ok =
    (PhoneNormalizer.normalize(raw) as Result.Ok)

private fun reason(raw: String): Reason =
    (PhoneNormalizer.normalize(raw) as Result.Invalid).reason

class PhoneNormalizerTest {
    // --- Accepted mobile forms -------------------------------------------

    @Test
    fun `domestic mobile gains country code`() {
        val result = ok("0917 123 4567")
        assertEquals("+639171234567", result.e164)
        assertEquals(Kind.Mobile, result.kind)
    }

    @Test
    fun `domestic mobile without separators is accepted`() {
        assertEquals("+639171234567", ok("09171234567").e164)
    }

    @Test
    fun `international mobile is accepted`() {
        assertEquals("+639171234567", ok("+63 917 123 4567").e164)
    }

    @Test
    fun `bare mobile without zero is accepted`() {
        assertEquals("+639171234567", ok("9171234567").e164)
    }

    @Test
    fun `intl prefix with leading zero is handled`() {
        assertEquals("+639171234567", ok("00639171234567").e164)
    }

    @Test
    fun `mobile blocks from the numbering plan are accepted`() {
        assertEquals("+639051234567", ok("0905 123 4567").e164) // 905
        assertEquals("+638131234567", ok("0813 123 4567").e164)  // 813
        assertEquals("+638981234567", ok("8981234567").e164)     // 898
    }

    @Test
    fun `unassigned mobile block is rejected`() {
        assertEquals(Reason.NotRecognized, reason("9131234567")) // 913 is not assigned
    }

    // --- Accepted landline forms ------------------------------------------

    @Test
    fun `metro manila landline with trunk prefix`() {
        val result = ok("02 8123 4567")
        assertEquals("+63281234567", result.e164)
        assertEquals(Kind.Landline, result.kind)
    }

    @Test
    fun `provincial landline with two digit area code`() {
        assertEquals("+63344165567", ok("034 416 5567").e164) // Cebu, 34 + 7 digits
    }

    @Test
    fun `davao landline with 888 area`() {
        assertEquals("+63888123456", ok("0888 123 456").e164)
    }

    @Test
    fun `cagayan de oro landline nine digits`() {
        assertEquals("+63882123456", ok("0882 123 456").e164)
    }

    @Test
    fun `three digit 8xx area with seven digit subscriber`() {
        assertEquals("+638821234567", ok("0882 123 4567").e164)
        assertEquals("+638831234567", ok("883 123 4567").e164)
    }

    @Test
    fun `legacy six digit manila number`() {
        assertEquals("+63232345", ok("232345").e164)
    }

    @Test
    fun `toll free number is accepted`() {
        val result = ok("1800 123 4567")
        assertEquals("+6318001234567", result.e164)
        assertEquals(Kind.TollFree, result.kind)
    }

    // --- Rejections --------------------------------------------------------

    @Test
    fun `landline without area code is rejected`() {
        assertEquals(Reason.NotRecognized, reason("81234567"))
    }

    @Test
    fun `too short mobile is rejected`() {
        assertEquals(Reason.TooShort, reason("0917123456"))
    }

    @Test
    fun `hotline short code is too short to look up`() {
        assertEquals(Reason.TooShort, reason("1326"))
        assertEquals(Reason.TooShort, reason("1682"))
    }

    @Test
    fun `empty input is rejected`() {
        assertEquals(Reason.Empty, reason("   "))
        assertEquals(Reason.Empty, reason(""))
    }

    @Test
    fun `non philippine number is rejected`() {
        assertEquals(Reason.Foreign, reason("+14155552671"))
        assertEquals(Reason.Foreign, reason("+49 30 123456"))
        assertEquals(Reason.Foreign, reason("0044 20 7946 0000"))
    }

    @Test
    fun `embedded prose is rejected instead of stripped`() {
        assertEquals(Reason.HasText, reason("call 0917 123 4567 now"))
        assertEquals(Reason.HasText, reason("0917 123 4567 (spam?)"))
    }

    @Test
    fun `urls are rejected`() {
        assertEquals(Reason.HasText, reason("https://wgtechlabs.com/09171234567"))
        assertEquals(Reason.HasText, reason("tel:+639171234567"))
    }

    @Test
    fun `two comma separated numbers are rejected`() {
        assertEquals(Reason.MultipleNumbers, reason("09171234567, 09189999999"))
    }

    @Test
    fun `two space separated numbers are rejected`() {
        assertEquals(Reason.MultipleNumbers, reason("09171234567 09189999999"))
    }

    @Test
    fun `digits past the longest valid length are rejected`() {
        assertEquals(Reason.MultipleNumbers, reason("0917123456709189999999"))
    }

    @Test
    fun `plus sign must lead the entry`() {
        assertEquals(Reason.NotRecognized, reason("0917 123 + 4567"))
    }

    @Test
    fun `twelve digit entry that matches no ph shape`() {
        assertEquals(Reason.NotRecognized, reason("91712345678"))
    }

    @Test
    fun `ten digit non mobile start is not a valid ph number`() {
        assertEquals(Reason.NotRecognized, reason("2812345678"))
    }

    @Test
    fun `unicode digits are treated as text`() {
        assertEquals(Reason.HasText, reason("０９１７１２３４５６７"))
    }

    @Test
    fun `incomplete intl prefix`() {
        assertEquals(Reason.TooShort, reason("+63"))
        assertEquals(Reason.TooShort, reason("00"))
    }

    // --- QA regression battery (paste realism) -----------------------------

    @Test
    fun `listed caution number is accepted in every form`() {
        for (form in listOf("0917 100 9579", "+63 917 100 9579", "9171009579", "00639171009579")) {
            assertEquals("$form should normalize", "+639171009579", ok(form).e164)
        }
    }

    @Test
    fun `pasted sms with trailing newline is tolerated`() {
        assertEquals("+639171009579", ok("0917 100 9579\n").e164)
    }

    @Test
    fun `two pasted numbers on separate lines are rejected`() {
        assertEquals(Reason.MultipleNumbers, reason("09171009579\n09189999999"))
    }

    @Test
    fun `semicolon separated numbers are rejected`() {
        assertEquals(Reason.MultipleNumbers, reason("09171009579; 09189999999"))
    }

    @Test
    fun `singapore number is foreign`() {
        assertEquals(Reason.Foreign, reason("+65 6123 4567"))
    }

    @Test
    fun `intl dialed us number is foreign`() {
        assertEquals(Reason.Foreign, reason("001 415 555 0100"))
    }

    @Test
    fun `unassigned 900 mobile block is rejected`() {
        assertEquals(Reason.NotRecognized, reason("0900 555 1234"))
    }

    @Test
    fun `eighty eight twenty two area with six digit subscriber`() {
        assertEquals("+638822123456", ok("8822 123 456").e164)
    }

    @Test
    fun `twelve digit 8xx run is not a ph shape`() {
        assertEquals(Reason.NotRecognized, reason("8822 1234 5678"))
    }

    @Test
    fun `thirteen digit toll free is accepted`() {
        val result = ok("1800 123 456 789")
        assertEquals("+631800123456789", result.e164)
        assertEquals(Kind.TollFree, result.kind)
    }

    @Test
    fun `trunk zero mistyped as 063 is rejected`() {
        assertEquals(Reason.NotRecognized, reason("0639171234567"))
    }

    @Test
    fun `lone plus sign is too short`() {
        assertEquals(Reason.TooShort, reason("+"))
    }
}
