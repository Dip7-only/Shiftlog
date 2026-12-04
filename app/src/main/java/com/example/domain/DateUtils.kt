package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * MinSdk-24 safe, timezone-stable date helpers using canonical ISO "yyyy-MM-dd" strings.
 */
object DateUtils {
    private val MONTH_SHORT_NAMES = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val MONTH_FULL_NAMES = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    fun todayIso(): String {
        val cal = Calendar.getInstance()
        return formatIso(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    /** 1-based month (1..12) */
    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    fun formatIso(year: Int, month1Based: Int, day: Int): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month1Based, day)
    }

    fun monthPrefix(year: Int, month1Based: Int): String {
        return String.format(Locale.US, "%04d-%02d", year, month1Based)
    }

    fun isValidIsoDate(dateStr: String): Boolean {
        val parts = parseIsoParts(dateStr) ?: return false
        val (y, m, d) = parts
        if (y < 1970 || y > 2100 || m !in 1..12 || d !in 1..31) return false
        val cal = Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m - 1)
            set(Calendar.DAY_OF_MONTH, d)
        }
        return try {
            cal.time
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Returns Triple(year, month1Based, day) or null */
    fun parseIsoParts(dateStr: String): Triple<Int, Int, Int>? {
        val trimmed = dateStr.trim()
        if (trimmed.length != 10 || trimmed[4] != '-' || trimmed[7] != '-') return null
        val y = trimmed.substring(0, 4).toIntOrNull() ?: return null
        val m = trimmed.substring(5, 7).toIntOrNull() ?: return null
        val d = trimmed.substring(8, 10).toIntOrNull() ?: return null
        return Triple(y, m, d)
    }

    /** Format "2026-11-29" -> "29 Nov 2026" (matches en-GB formatting in SHIFTLOG.html) */
    fun formatDisplayDate(isoDate: String): String {
        val parts = parseIsoParts(isoDate) ?: return isoDate
        val (y, m, d) = parts
        val monthName = MONTH_SHORT_NAMES.getOrNull(m - 1) ?: return isoDate
        return String.format(Locale.US, "%d %s %04d", d, monthName, y)
    }

    /** Returns Pair(dayString, shortMonthString) for the .dt date tile (e.g., "29" to "Nov") */
    fun dayAndMonthBadge(isoDate: String): Pair<String, String> {
        val parts = parseIsoParts(isoDate) ?: return "—" to ""
        val monthName = MONTH_SHORT_NAMES.getOrNull(parts.second - 1) ?: ""
        return parts.third.toString() to monthName
    }

    /** Format "2026-11-29" -> "29 Nov" */
    fun formatShortDate(isoDate: String): String {
        val parts = parseIsoParts(isoDate) ?: return isoDate
        val (_, m, d) = parts
        val monthName = MONTH_SHORT_NAMES.getOrNull(m - 1) ?: return isoDate
        return String.format(Locale.US, "%d %s", d, monthName)
    }

    fun formatMonthYear(year: Int, month1Based: Int): String {
        val monthName = MONTH_FULL_NAMES.getOrNull(month1Based - 1) ?: return "$year"
        return "$monthName $year"
    }

    fun shortMonthName(month1Based: Int): String {
        return MONTH_SHORT_NAMES.getOrNull(month1Based - 1) ?: ""
    }

    fun daysInMonth(year: Int, month1Based: Int): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Monday = 0, Tuesday = 1, ..., Sunday = 6 (matches MTWTFSS grid in SHIFTLOG.html) */
    fun firstDayOfMonthMondayOffset(year: Int, month1Based: Int): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1Based - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
    }

    /** Convert UTC millis returned by Material3 DatePicker into canonical "yyyy-MM-dd". */
    fun utcMillisToIso(utcMillis: Long): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return formatIso(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /** Convert canonical "yyyy-MM-dd" into UTC midnight millis for Material3 DatePicker. */
    fun isoToUtcMillis(isoDate: String): Long {
        val parts = parseIsoParts(isoDate) ?: parseIsoParts(todayIso())!!
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(Calendar.YEAR, parts.first)
            set(Calendar.MONTH, parts.second - 1)
            set(Calendar.DAY_OF_MONTH, parts.third)
        }
        return cal.timeInMillis
    }

    fun monthRange(year: Int, month1Based: Int): Pair<String, String> {
        val maxDay = daysInMonth(year, month1Based)
        return formatIso(year, month1Based, 1) to formatIso(year, month1Based, maxDay)
    }

    fun yearRange(year: Int): Pair<String, String> {
        return formatIso(year, 1, 1) to formatIso(year, 12, 31)
    }

    fun isDateInRange(isoDate: String, startIso: String?, endIso: String?): Boolean {
        if (!startIso.isNullOrBlank() && isoDate < startIso) return false
        if (!endIso.isNullOrBlank() && isoDate > endIso) return false
        return true
    }

    /** 5-bucket weekly index matching SHIFTLOG.html: Days 1-7 (0), 8-14 (1), 15-21 (2), 22-28 (3), 29+ (4) */
    fun weekOfMonthFiveBucket(isoDate: String): Int {
        val day = parseIsoParts(isoDate)?.third ?: 1
        return ((day - 1) / 7).coerceIn(0, 4)
    }

    fun formatTimestampShort(epochMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
        return sdf.format(Date(epochMillis))
    }

    fun exportFileTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    /** Adds [deltaDays] to an ISO "yyyy-MM-dd" date string safely on API 24+. */
    fun addDays(isoDate: String, deltaDays: Int): String {
        val parts = parseIsoParts(isoDate) ?: parseIsoParts(todayIso())!!
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, parts.first)
            set(Calendar.MONTH, parts.second - 1)
            set(Calendar.DAY_OF_MONTH, parts.third)
            add(Calendar.DAY_OF_MONTH, deltaDays)
        }
        return formatIso(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    /** Returns Pair(mondayIso, sundayIso) for the Monday-to-Sunday week containing [anchorIso]. */
    fun weekRangeContaining(anchorIso: String): Pair<String, String> {
        val parts = parseIsoParts(anchorIso) ?: parseIsoParts(todayIso())!!
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, parts.first)
            set(Calendar.MONTH, parts.second - 1)
            set(Calendar.DAY_OF_MONTH, parts.third)
        }
        val offsetFromMonday = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            else -> 6
        }
        val startIso = addDays(anchorIso, -offsetFromMonday)
        val endIso = addDays(startIso, 6)
        return startIso to endIso
    }

    /** Shifts (year, month1Based) by [deltaMonths]. */
    fun shiftYearMonth(year: Int, month1Based: Int, deltaMonths: Int): Pair<Int, Int> {
        var m = month1Based + deltaMonths
        var y = year
        while (m > 12) {
            m -= 12
            y += 1
        }
        while (m < 1) {
            m += 12
            y -= 1
        }
        return y.coerceIn(2000, 2100) to m
    }

    /** Inclusive count of calendar days between [startIso] and [endIso] (minimum 1). */
    fun daysBetweenInclusive(startIso: String, endIso: String): Int {
        if (endIso < startIso) return 1
        val startMs = isoToUtcMillis(startIso)
        val endMs = isoToUtcMillis(endIso)
        val diff = ((endMs - startMs) / 86_400_000L).toInt()
        return (diff + 1).coerceAtLeast(1)
    }

    /** Enumerates up to [maxDays] consecutive ISO dates starting at [startIso] through [endIso]. */
    fun enumerateDaysInRange(startIso: String, endIso: String, maxDays: Int = 62): List<String> {
        if (endIso < startIso) return listOf(startIso)
        val count = daysBetweenInclusive(startIso, endIso).coerceAtMost(maxDays)
        return (0 until count).map { addDays(startIso, it) }
    }

    /** Returns short day-of-week label ("Mon".."Sun") for an ISO date. */
    fun shortDayOfWeek(isoDate: String): String {
        val parts = parseIsoParts(isoDate) ?: return ""
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, parts.first)
            set(Calendar.MONTH, parts.second - 1)
            set(Calendar.DAY_OF_MONTH, parts.third)
        }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }
    }

    fun formatMonthShortYear(year: Int, month1Based: Int): String {
        return "${shortMonthName(month1Based)} $year"
    }
}
