package com.example.gamifiedroadsafetyawareness.model

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DateTimeState(
    val timezoneId: String = DateTimeService.DEFAULT_TIMEZONE_ID,
    val demoEnabled: Boolean = false,
    val demoOffsetMillis: Long = 0L,
    val updatedBy: String = "",
    val updatedAtUtc: Long = 0L
)

/**
 * Centralized Date and Time Service serving as the single source of truth for
 * all application timestamps, timezone conversion, and reversible demo time adjustments.
 *
 * - Actual database/audit writes always use [actualNowMillis] (UTC).
 * - Display/presentation layers use [formatDisplayDateTime] / [displayMillis],
 *   which apply [DateTimeState.demoOffsetMillis] only when [DateTimeState.demoEnabled] is true.
 */
object DateTimeService {
    const val DEFAULT_TIMEZONE_ID = "Asia/Manila"
    private const val PREFS_NAME = "roadsafe_datetime_prefs"
    private const val KEY_TIMEZONE_ID = "timezone_id"
    private const val KEY_DEMO_ENABLED = "demo_enabled"
    private const val KEY_DEMO_OFFSET_MILLIS = "demo_offset_millis"
    private const val KEY_UPDATED_BY = "updated_by"
    private const val KEY_UPDATED_AT_UTC = "updated_at_utc"

    private val displayDateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM d, yyyy – h:mm a", Locale.ENGLISH)
    private val displayDateTimeSecondsFormatter =
        DateTimeFormatter.ofPattern("MMMM d, yyyy – h:mm:ss a", Locale.ENGLISH)
    private val displayDateFormatter =
        DateTimeFormatter.ofPattern("MMMM d, yyyy", Locale.ENGLISH)
    private val displayTimeFormatter =
        DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH)
    private val exportDateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)

    private var prefs: SharedPreferences? = null

    private val _state = MutableStateFlow(DateTimeState())
    val state: StateFlow<DateTimeState> = _state.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        val appPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = appPrefs
        _state.value = DateTimeState(
            timezoneId = appPrefs.getString(KEY_TIMEZONE_ID, DEFAULT_TIMEZONE_ID) ?: DEFAULT_TIMEZONE_ID,
            demoEnabled = appPrefs.getBoolean(KEY_DEMO_ENABLED, false),
            demoOffsetMillis = appPrefs.getLong(KEY_DEMO_OFFSET_MILLIS, 0L),
            updatedBy = appPrefs.getString(KEY_UPDATED_BY, "") ?: "",
            updatedAtUtc = appPrefs.getLong(KEY_UPDATED_AT_UTC, 0L)
        )
    }

    /** Always returns the true UTC epoch milliseconds for backend/database writes. */
    fun actualNowMillis(): Long = System.currentTimeMillis()

    /** Returns the configured display [ZoneId], defaulting to Asia/Manila (UTC+8). */
    fun currentZoneId(currentState: DateTimeState = _state.value): ZoneId {
        return try {
            ZoneId.of(currentState.timezoneId)
        } catch (_: Exception) {
            ZoneId.of(DEFAULT_TIMEZONE_ID)
        }
    }

    /**
     * Converts an actual UTC timestamp into the effective display timestamp.
     * When demo mode is disabled, returns [actualUtcMillis] unchanged.
     */
    fun displayMillis(actualUtcMillis: Long, currentState: DateTimeState = _state.value): Long {
        if (actualUtcMillis <= 0L) return 0L
        return if (currentState.demoEnabled) {
            (actualUtcMillis + currentState.demoOffsetMillis).coerceAtLeast(1L)
        } else {
            actualUtcMillis
        }
    }

    fun formatDisplayDateTime(
        actualUtcMillis: Long,
        currentState: DateTimeState = _state.value,
        fallback: String = "—"
    ): String {
        if (actualUtcMillis <= 0L) return fallback
        val effective = displayMillis(actualUtcMillis, currentState)
        return Instant.ofEpochMilli(effective)
            .atZone(currentZoneId(currentState))
            .format(displayDateTimeFormatter)
    }

    fun formatDisplayDateTimeWithSeconds(
        actualUtcMillis: Long,
        currentState: DateTimeState = _state.value,
        fallback: String = "—"
    ): String {
        if (actualUtcMillis <= 0L) return fallback
        val effective = displayMillis(actualUtcMillis, currentState)
        return Instant.ofEpochMilli(effective)
            .atZone(currentZoneId(currentState))
            .format(displayDateTimeSecondsFormatter)
    }

    fun formatDisplayDate(
        actualUtcMillis: Long,
        currentState: DateTimeState = _state.value,
        fallback: String = "—"
    ): String {
        if (actualUtcMillis <= 0L) return fallback
        val effective = displayMillis(actualUtcMillis, currentState)
        return Instant.ofEpochMilli(effective)
            .atZone(currentZoneId(currentState))
            .format(displayDateFormatter)
    }

    fun formatDisplayTime(
        actualUtcMillis: Long,
        currentState: DateTimeState = _state.value,
        fallback: String = "—"
    ): String {
        if (actualUtcMillis <= 0L) return fallback
        val effective = displayMillis(actualUtcMillis, currentState)
        return Instant.ofEpochMilli(effective)
            .atZone(currentZoneId(currentState))
            .format(displayTimeFormatter)
    }

    fun formatExportDateTime(
        actualUtcMillis: Long,
        currentState: DateTimeState = _state.value
    ): String {
        if (actualUtcMillis <= 0L) return ""
        val effective = displayMillis(actualUtcMillis, currentState)
        return Instant.ofEpochMilli(effective)
            .atZone(currentZoneId(currentState))
            .format(exportDateTimeFormatter)
    }

    /**
     * Enables demo mode by computing the offset between [targetDate] + [targetTime]
     * in the configured timezone and the current actual UTC time.
     */
    fun setDemoDateTime(
        targetDate: LocalDate,
        targetTime: LocalTime,
        adminUsername: String
    ): DateTimeState {
        val zone = currentZoneId()
        val targetInstant = LocalDateTime.of(targetDate, targetTime).atZone(zone).toInstant()
        val now = actualNowMillis()
        val offset = targetInstant.toEpochMilli() - now
        val newState = _state.value.copy(
            demoEnabled = true,
            demoOffsetMillis = offset,
            updatedBy = adminUsername,
            updatedAtUtc = now
        )
        persistAndEmit(newState)
        return newState
    }

    /** Disables demo mode and restores actual timestamp displays. */
    fun resetToActualTime(adminUsername: String): DateTimeState {
        val newState = _state.value.copy(
            demoEnabled = false,
            demoOffsetMillis = 0L,
            updatedBy = adminUsername,
            updatedAtUtc = actualNowMillis()
        )
        persistAndEmit(newState)
        return newState
    }

    /** Updates the configured display timezone (e.g. "Asia/Manila"). */
    fun setTimezone(timezoneId: String, adminUsername: String): DateTimeState {
        val validZone = try {
            ZoneId.of(timezoneId).id
        } catch (_: Exception) {
            DEFAULT_TIMEZONE_ID
        }
        val newState = _state.value.copy(
            timezoneId = validZone,
            updatedBy = adminUsername,
            updatedAtUtc = actualNowMillis()
        )
        persistAndEmit(newState)
        return newState
    }

    /** Applies a remote configuration received from Firestore without echoing back. */
    fun applyRemoteState(remote: DateTimeState) {
        persistAndEmit(remote)
    }

    private fun persistAndEmit(newState: DateTimeState) {
        _state.value = newState
        prefs?.edit()
            ?.putString(KEY_TIMEZONE_ID, newState.timezoneId)
            ?.putBoolean(KEY_DEMO_ENABLED, newState.demoEnabled)
            ?.putLong(KEY_DEMO_OFFSET_MILLIS, newState.demoOffsetMillis)
            ?.putString(KEY_UPDATED_BY, newState.updatedBy)
            ?.putLong(KEY_UPDATED_AT_UTC, newState.updatedAtUtc)
            ?.apply()
    }
}
