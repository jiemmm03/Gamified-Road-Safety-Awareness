package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.model.DateTimeService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class DateTimeServiceTest {
    @Test
    fun defaultTimezoneIsAsiaManila() {
        assertEquals("Asia/Manila", DateTimeService.DEFAULT_TIMEZONE_ID)
    }

    @Test
    fun formatDisplayDateTimeMatchesExpectedPattern() {
        val zone = ZoneId.of("Asia/Manila")
        val millis = LocalDateTime.of(2026, 12, 4, 22, 33)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()

        val formatted = DateTimeService.formatDisplayDateTime(millis)
        assertEquals("December 4, 2026 – 10:33 PM", formatted)
    }

    @Test
    fun demoModeAdjustsDisplayAndRestoresCleanly() {
        val actualBefore = DateTimeService.actualNowMillis()
        val demoState = DateTimeService.setDemoDateTime(
            targetDate = LocalDate.of(2026, 12, 4),
            targetTime = LocalTime.of(22, 33),
            adminUsername = "admin"
        )
        assertTrue(demoState.demoEnabled)
        val formattedNow = DateTimeService.formatDisplayDateTime(actualBefore, demoState)
        assertTrue(formattedNow.startsWith("December 4, 2026"))

        val restored = DateTimeService.resetToActualTime("admin")
        assertFalse(restored.demoEnabled)
        assertEquals(0L, restored.demoOffsetMillis)
    }
}
