package com.myweek.planner.util

import com.myweek.planner.data.model.AppLanguage
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateUtils {
    /**
     * Week starts on Saturday and ends on Friday.
     */
    fun weekStartSaturday(date: LocalDate = LocalDate.now()): LocalDate {
        var current = date
        while (current.dayOfWeek != DayOfWeek.SATURDAY) {
            current = current.minusDays(1)
        }
        return current
    }

    /**
     * Returns the 7 days of the week starting from Saturday (0..6).
     */
    fun weekDays(saturdayStart: LocalDate): List<LocalDate> {
        return (0L..6L).map { saturdayStart.plusDays(it) }
    }

    fun localeFor(language: AppLanguage): Locale {
        return if (language == AppLanguage.AR) Locale("ar") else Locale.ENGLISH
    }

    fun dayName(date: LocalDate, language: AppLanguage): String {
        return date.dayOfWeek.getDisplayName(TextStyle.FULL, localeFor(language))
    }

    fun shortDate(date: LocalDate, language: AppLanguage): String {
        val pattern = if (language == AppLanguage.AR) "d MMM" else "MMM d"
        return date.format(DateTimeFormatter.ofPattern(pattern, localeFor(language)))
    }

    fun fullDate(date: LocalDate, language: AppLanguage): String {
        val pattern = if (language == AppLanguage.AR) "EEEE، d MMMM yyyy" else "EEEE, MMM d, yyyy"
        return date.format(DateTimeFormatter.ofPattern(pattern, localeFor(language)))
    }

    fun monthYear(date: LocalDate, language: AppLanguage): String {
        val pattern = "MMMM yyyy"
        return date.format(DateTimeFormatter.ofPattern(pattern, localeFor(language)))
    }

    fun formatTimeMinutes(minutes: Int?): String? {
        if (minutes == null) return null
        val h = (minutes / 60).coerceIn(0, 23)
        val m = (minutes % 60).coerceIn(0, 59)
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    fun weekRangeLabel(saturdayStart: LocalDate, language: AppLanguage): String {
        val fridayEnd = saturdayStart.plusDays(6)
        return "${shortDate(saturdayStart, language)} – ${shortDate(fridayEnd, language)}"
    }
}
