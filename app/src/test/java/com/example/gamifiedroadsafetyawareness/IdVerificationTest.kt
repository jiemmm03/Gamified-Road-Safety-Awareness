package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.idverification.DeviceChecks
import com.example.gamifiedroadsafetyawareness.idverification.FlagLabels
import com.example.gamifiedroadsafetyawareness.idverification.ImageQuality
import com.example.gamifiedroadsafetyawareness.idverification.NameMatch
import com.example.gamifiedroadsafetyawareness.idverification.OcrParser
import com.example.gamifiedroadsafetyawareness.idverification.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** Text below is made up for tests; it is not from a real person's ID. */
class IdVerificationTest {

    private val licenseText = """
        REPUBLIC OF THE PHILIPPINES
        DEPARTMENT OF TRANSPORTATION
        LAND TRANSPORTATION OFFICE
        DRIVER'S LICENSE
        Last Name, First Name, Middle Name
        DELA CRUZ, JUAN SANTOS
        Nationality PHL Sex M Date of Birth 2005/03/14
        License No. N01-23-456789 Expiration Date 2030/03/14
    """.trimIndent()

    @Test fun licenseIsParsedIntoHints() {
        val c = OcrParser.parse(licenseText, "Juan", "Santos", "Dela Cruz", LocalDate.of(2005, 3, 14))
        assertTrue(c.ocrReadable)
        assertEquals(NameMatch.MATCH, c.nameMatch)
        assertEquals("2005-03-14", c.dobFound)
        assertEquals("2030-03-14", c.expiryFound)
        assertEquals("6789", c.idNumberLast4)
    }

    @Test fun fullIdNumberIsNeverReturned() {
        val c = OcrParser.parse(licenseText, "Juan", null, "Dela Cruz", null)
        assertEquals(4, c.idNumberLast4!!.length)
        assertFalse(c.toMap().values.any { it.toString().contains("456789") })
    }

    @Test fun accentsAreIgnoredInNames() {
        val text = "STUDENT IDENTIFICATION CARD LEYTE NORMAL UNIVERSITY NAME: JOSE PEÑA STUDENT NO. 2023-00123"
        val c = OcrParser.parse(text, "José", null, "Pena", null)
        assertEquals(NameMatch.MATCH, c.nameMatch)
        assertEquals("0123", c.idNumberLast4)
    }

    @Test fun nameMatchLevels() {
        val norm = OcrParser.normalize("NAME MARIA CLARA REYES SCHOOL")
        assertEquals(NameMatch.MATCH, OcrParser.nameMatch(norm, "Maria Clara", null, "Reyes"))
        assertEquals(NameMatch.PARTIAL, OcrParser.nameMatch(norm, "Maria", null, "Santos"))
        assertEquals(NameMatch.NO_MATCH, OcrParser.nameMatch(norm, "Pedro", null, "Santos"))
        // Whole words only: "ANA" must not match inside "MARIANA".
        assertEquals(NameMatch.NO_MATCH, OcrParser.nameMatch(OcrParser.normalize("MARIANA LOPEZA"), "Ana", null, "Lopez"))
    }

    @Test fun unreadableTextGivesNoHints() {
        assertEquals(DeviceChecks.NONE, OcrParser.parse(null, "A", null, "B", null))
        assertFalse(OcrParser.parse("12 34 AB", "Juan", null, "Cruz", null).ocrReadable)
    }

    @Test fun dateFormats() {
        val dob = LocalDate.of(2006, 7, 4)
        listOf(
            "DATE OF BIRTH 2006-07-04 SOME MORE LETTERS HERE",
            "DATE OF BIRTH 07/04/2006 SOME MORE LETTERS HERE",
            "DATE OF BIRTH JULY 4, 2006 SOME MORE LETTERS HERE",
            "DATE OF BIRTH 4 JUL 2006 SOME MORE LETTERS HERE"
        ).forEach { text ->
            assertEquals(text, "2006-07-04", OcrParser.parse(text, "X", null, "Y", dob).dobFound)
        }
        // A first number above 12 has to be the day.
        assertEquals("2006-07-25", OcrParser.parse("BIRTHDATE 25/07/2006 LETTERS LETTERS LETTERS", "X", null, "Y", null).dobFound)
        // Impossible dates are ignored.
        assertNull(OcrParser.parse("BIRTHDATE 2006/02/30 LETTERS LETTERS LETTERS", "X", null, "Y", null).dobFound)
    }

    @Test fun unlabelledDateUsedOnlyWhenItEqualsProfile() {
        val text = "SOME SCHOOL NAME CARD HOLDER 2006/07/04 ISSUED 2024/06/01"
        assertEquals("2006-07-04", OcrParser.parse(text, "X", null, "Y", LocalDate.of(2006, 7, 4)).dobFound)
        assertNull(OcrParser.parse(text, "X", null, "Y", LocalDate.of(2001, 1, 1)).dobFound)
    }

    @Test fun combineKeepsBestReading() {
        val front = DeviceChecks(true, NameMatch.PARTIAL, null, "2030-01-01", null)
        val back = DeviceChecks(true, NameMatch.MATCH, "2005-01-01", "2031-01-01", "1234")
        val c = DeviceChecks.combine(front, back)
        assertEquals(NameMatch.MATCH, c.nameMatch)
        assertEquals("2005-01-01", c.dobFound)
        assertEquals("2030-01-01", c.expiryFound)
        assertEquals("1234", c.idNumberLast4)
        assertEquals(front, DeviceChecks.combine(front, null))
    }

    @Test fun flatImageIsBlockedAsBlurry() {
        val w = 100; val h = 60
        val gray = IntArray(w * h) { 128 }
        val r = ImageQuality.assess(1200, 760, gray, w, h)
        assertEquals(0.0, r.blurVariance, 0.0001)
        assertTrue(ImageQuality.Issue.VERY_BLURRY in r.blocking)
        assertFalse(r.canSubmit)
    }

    @Test fun sharpImagePasses() {
        val w = 100; val h = 60
        val gray = IntArray(w * h) { i -> if ((i % w + i / w) % 2 == 0) 40 else 200 } // checkerboard
        val r = ImageQuality.assess(1600, 1000, gray, w, h)
        assertTrue(r.blurVariance > 1000)
        assertTrue(r.canSubmit)
        assertTrue(r.warnings.isEmpty())
    }

    @Test fun smallDarkAndBrightImages() {
        val w = 50; val h = 30
        val checker = { lo: Int, hi: Int -> IntArray(w * h) { i -> if ((i % w + i / w) % 2 == 0) lo else hi } }
        val small = ImageQuality.assess(500, 300, checker(40, 200), w, h)
        assertTrue(ImageQuality.Issue.TOO_SMALL in small.blocking)
        assertTrue(ImageQuality.Issue.TOO_DARK in ImageQuality.assess(1200, 800, checker(0, 60), w, h).warnings)
        assertTrue(ImageQuality.Issue.TOO_BRIGHT in ImageQuality.assess(1200, 800, checker(225, 255), w, h).warnings)
    }

    @Test fun grayConversion() {
        val gray = ImageQuality.toGray(intArrayOf(0xFFFFFFFF.toInt(), 0xFF000000.toInt(), 0xFFFF0000.toInt()))
        assertEquals(255, gray[0]); assertEquals(0, gray[1]); assertEquals(76, gray[2])
    }

    @Test fun statusAndFlagLabels() {
        assertEquals(VerificationStatus.NOT_SUBMITTED, VerificationStatus.from("nonsense"))
        assertEquals(VerificationStatus.UNDER_REVIEW, VerificationStatus.from("UNDER_REVIEW"))
        assertFalse(VerificationStatus.APPROVED.canSubmit)
        assertTrue(VerificationStatus.REJECTED.canSubmit)
        assertTrue(FlagLabels.isSuspicious("SAME_IMAGE_USED_BY_ANOTHER_ACCOUNT"))
        assertFalse(FlagLabels.isSuspicious("BLURRY_FRONT"))
        assertEquals("Some new flag", FlagLabels.label("SOME_NEW_FLAG"))
    }
}
