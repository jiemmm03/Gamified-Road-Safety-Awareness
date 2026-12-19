package com.example.gamifiedroadsafetyawareness.idverification

import java.text.Normalizer
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Reads hints from the text the phone's OCR found on an ID: whether the profile name appears, the
 * date of birth, the expiry date and the last 4 characters of the ID number. The full ID number and
 * the raw text never leave the phone. These are hints for the reviewer only; they approve nothing.
 */
object OcrParser {

    private val MONTHS = mapOf(
        "JAN" to 1, "FEB" to 2, "MAR" to 3, "APR" to 4, "MAY" to 5, "JUN" to 6,
        "JUL" to 7, "AUG" to 8, "SEP" to 9, "SEPT" to 9, "OCT" to 10, "NOV" to 11, "DEC" to 12
    )
    private val BIRTH_LABEL = Regex("BIRTH|\\bDOB\\b|KAPANGANAKAN|BIRTHDATE|BDAY")
    private val EXPIRY_LABEL = Regex("EXPIR|\\bEXP\\b|VALID UNTIL|VALIDITY|VALID THRU")
    private val LTO_LICENSE_NO = Regex("\\b([A-Z]\\d{2})[- ]?(\\d{2})[- ]?(\\d{6})\\b")
    private val LABELLED_ID_NO = Regex("(?:LICENSE|LICENCE|ID|STUDENT|CARD)\\s*(?:NO|NUMBER|#)\\.?\\s*:?\\s*([A-Z0-9-]{5,20})")

    internal data class FoundDate(val date: LocalDate, val start: Int)

    /** Upper-case, accents removed (Ñ → N), single spaces. */
    fun normalize(text: String): String =
        Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .uppercase()
            .replace(Regex("[ \\t]+"), " ")

    fun parse(
        text: String?,
        firstName: String,
        middleName: String?,
        lastName: String,
        profileDob: LocalDate?
    ): DeviceChecks {
        if (text.isNullOrBlank()) return DeviceChecks.NONE
        val norm = normalize(text)
        val letters = norm.count { it.isLetter() }
        val readable = letters >= 20
        if (!readable) return DeviceChecks.NONE.copy(ocrReadable = false)

        val dates = findDates(norm)
        val dob = labelledDate(norm, dates, BIRTH_LABEL)
            ?: dates.firstOrNull { it.date == profileDob }?.date
        val expiry = labelledDate(norm, dates, EXPIRY_LABEL)

        return DeviceChecks(
            ocrReadable = true,
            nameMatch = nameMatch(norm, firstName, middleName, lastName),
            dobFound = dob?.format(DateTimeFormatter.ISO_LOCAL_DATE),
            expiryFound = expiry?.format(DateTimeFormatter.ISO_LOCAL_DATE),
            idNumberLast4 = idNumberLast4(norm)
        )
    }

    /** MATCH if every part of the first and last name appears as a whole word; PARTIAL if some do. */
    fun nameMatch(normalizedText: String, firstName: String, middleName: String?, lastName: String): NameMatch {
        val words = normalizedText.split(Regex("[^A-Z]+")).filter { it.isNotEmpty() }.toSet()
        val required = (tokens(firstName) + tokens(lastName)).distinct()
        if (required.isEmpty()) return NameMatch.UNKNOWN
        val found = required.count { it in words }
        return when (found) {
            required.size -> NameMatch.MATCH
            0 -> NameMatch.NO_MATCH
            else -> NameMatch.PARTIAL
        }
    }

    private fun tokens(name: String?): List<String> =
        normalize(name ?: "").split(Regex("[^A-Z]+")).filter { it.length >= 2 }

    fun idNumberLast4(normalizedText: String): String? {
        LTO_LICENSE_NO.find(normalizedText)?.let { return it.groupValues[3].takeLast(4) }
        val labelled = LABELLED_ID_NO.find(normalizedText)?.groupValues?.get(1)?.replace("-", "") ?: return null
        return labelled.takeIf { it.length >= 5 && it.any(Char::isDigit) }?.takeLast(4)
    }

    /**
     * The first date whose nearest preceding label (same line or the line above) is [label].
     * "Date of Birth 2005/03/14 Expiration Date 2030/03/14" gives 2005-03-14 for birth, 2030-03-14 for expiry.
     */
    private fun labelledDate(text: String, dates: List<FoundDate>, label: Regex): LocalDate? {
        val other = if (label == BIRTH_LABEL) EXPIRY_LABEL else BIRTH_LABEL
        return dates.firstOrNull { found ->
            val before = text.substring(maxOf(0, found.start - 60), found.start)
            val context = before.split('\n').takeLast(2).joinToString(" ")
            val mine = label.findAll(context).lastOrNull()?.range?.last ?: -1
            val theirs = other.findAll(context).lastOrNull()?.range?.last ?: -1
            mine >= 0 && mine > theirs
        }?.date
    }

    /** Finds dates written as 2005/03/14, 2005-03-14, 03/14/2005, 14-03-2005, MAR 14 2005, 14 MAR 2005. */
    internal fun findDates(text: String): List<FoundDate> {
        val found = mutableListOf<FoundDate>()
        Regex("\\b(\\d{4})[/.-](\\d{1,2})[/.-](\\d{1,2})\\b").findAll(text).forEach { m ->
            date(m.groupValues[1].toInt(), m.groupValues[2].toInt(), m.groupValues[3].toInt())?.let { found += FoundDate(it, m.range.first) }
        }
        Regex("\\b(\\d{1,2})[/.-](\\d{1,2})[/.-](\\d{4})\\b").findAll(text).forEach { m ->
            val a = m.groupValues[1].toInt()
            val b = m.groupValues[2].toInt()
            val y = m.groupValues[3].toInt()
            // Philippine documents usually write month first; a first number above 12 must be the day.
            val d = if (a > 12) date(y, b, a) else date(y, a, b)
            d?.let { found += FoundDate(it, m.range.first) }
        }
        val monthNames = MONTHS.keys.joinToString("|")
        Regex("\\b($monthNames)[A-Z]*\\.?\\s+(\\d{1,2}),?\\s+(\\d{4})\\b").findAll(text).forEach { m ->
            date(m.groupValues[3].toInt(), MONTHS.getValue(m.groupValues[1]), m.groupValues[2].toInt())?.let { found += FoundDate(it, m.range.first) }
        }
        Regex("\\b(\\d{1,2})\\s+($monthNames)[A-Z]*\\.?,?\\s+(\\d{4})\\b").findAll(text).forEach { m ->
            date(m.groupValues[3].toInt(), MONTHS.getValue(m.groupValues[2]), m.groupValues[1].toInt())?.let { found += FoundDate(it, m.range.first) }
        }
        return found.sortedBy { it.start }
    }

    private fun date(y: Int, m: Int, d: Int): LocalDate? =
        if (y in 1900..2100) runCatching { LocalDate.of(y, m, d) }.getOrNull() else null
}
