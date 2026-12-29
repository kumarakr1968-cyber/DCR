package com.example.model

import androidx.compose.runtime.Immutable
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Immutable
data class CalendarDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
) : Comparable<CalendarDate> {

    fun toIsoKey(): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    private fun toCalendar(): Calendar = Calendar.getInstance().apply {
        clear()
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
        set(Calendar.HOUR_OF_DAY, 12)
    }

    /** 0 = Sunday, 1 = Monday, ..., 6 = Saturday */
    fun dayOfWeekIndex(): Int = (toCalendar().get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY)

    fun isWeekend(): Boolean {
        val idx = dayOfWeekIndex()
        return idx == 0 || idx == 6
    }

    fun isSunday(): Boolean = dayOfWeekIndex() == 0

    fun plusDays(days: Int): CalendarDate {
        val cal = toCalendar()
        cal.add(Calendar.DAY_OF_MONTH, days)
        return fromCalendar(cal)
    }

    fun startOfWeek(): CalendarDate = plusDays(-dayOfWeekIndex())

    fun weekDates(): List<CalendarDate> {
        val start = startOfWeek()
        return (0 until 7).map { start.plusDays(it) }
    }

    fun englishMonthYear(): String = "${ENGLISH_MONTHS[month - 1]} $year"

    fun tamilMonthYear(): String = "${TAMIL_MONTHS[month - 1]} $year"

    fun shortEnglishMonth(): String = ENGLISH_MONTHS_SHORT[month - 1]

    fun englishFullDate(): String = "$day ${ENGLISH_MONTHS[month - 1]} $year"

    fun tamilFullDate(): String = "$day ${TAMIL_MONTHS[month - 1]} $year"

    fun englishWeekday(): String = ENGLISH_WEEKDAYS[dayOfWeekIndex()]

    fun tamilWeekday(): String = TAMIL_WEEKDAYS[dayOfWeekIndex()]

    fun matchesQuery(query: String): Boolean {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) return true
        return toIsoKey().contains(q) ||
            englishFullDate().lowercase(Locale.getDefault()).contains(q) ||
            tamilFullDate().lowercase(Locale.getDefault()).contains(q) ||
            englishWeekday().lowercase(Locale.getDefault()).contains(q) ||
            tamilWeekday().lowercase(Locale.getDefault()).contains(q) ||
            shortEnglishMonth().lowercase(Locale.getDefault()).contains(q)
    }

    override fun compareTo(other: CalendarDate): Int =
        compareValuesBy(this, other, { it.year }, { it.month }, { it.day })

    companion object {
        val TAMIL_WEEKDAYS_SHORT = listOf("ஞா", "தி", "செ", "பு", "வி", "வெ", "ச")
        val ENGLISH_WEEKDAYS_SHORT = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

        private val ENGLISH_WEEKDAYS = listOf(
            "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday",
        )
        private val TAMIL_WEEKDAYS = listOf(
            "ஞாயிற்றுக்கிழமை",
            "திங்கட்கிழமை",
            "செவ்வாய்க்கிழமை",
            "புதன்கிழமை",
            "வியாழக்கிழமை",
            "வெள்ளிக்கிழமை",
            "சனிக்கிழமை",
        )
        private val ENGLISH_MONTHS = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        )
        private val ENGLISH_MONTHS_SHORT = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
        )
        private val TAMIL_MONTHS = listOf(
            "ஜனவரி", "பிப்ரவரி", "மார்ச்", "ஏப்ரல்", "மே", "ஜூன்",
            "ஜூலை", "ஆகஸ்ட்", "செப்டம்பர்", "அக்டோபர்", "நவம்பர்", "டிசம்பர்",
        )

        fun today(): CalendarDate = fromCalendar(Calendar.getInstance())

        private fun fromCalendar(cal: Calendar): CalendarDate = CalendarDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
        )

        fun fromIsoKey(key: String): CalendarDate? {
            val parts = key.split("-")
            if (parts.size != 3) return null
            val year = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
            val day = parts[2].toIntOrNull()?.takeIf { it in 1..31 } ?: return null
            return CalendarDate(year, month, day)
        }
    }
}

@Immutable
data class YearMonthValue(
    val year: Int,
    val month: Int, // 1..12
) {
    fun plusMonths(delta: Int): YearMonthValue {
        val cal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        return YearMonthValue(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
        )
    }

    fun englishTitle(): String = CalendarDate(year, month, 1).englishMonthYear()

    fun tamilTitle(): String = CalendarDate(year, month, 1).tamilMonthYear()

    fun monthGridDates(): List<CalendarDate> {
        val firstOfMonth = CalendarDate(year, month, 1)
        val gridStart = firstOfMonth.plusDays(-firstOfMonth.dayOfWeekIndex())
        return (0 until 42).map { gridStart.plusDays(it) }
    }

    companion object {
        fun fromDate(date: CalendarDate): YearMonthValue = YearMonthValue(date.year, date.month)
    }
}

fun formatUpdatedTime(epochMillis: Long): String {
    val formatter = SimpleDateFormat("h:mm a", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}

fun formatUpdatedDateTime(epochMillis: Long): String {
    val formatter = SimpleDateFormat("d MMM, h:mm a", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}
