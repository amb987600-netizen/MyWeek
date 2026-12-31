package com.myweek.planner

import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.EisenhowerQuadrant
import com.myweek.planner.data.model.TaskEntity
import com.myweek.planner.data.model.TaskPriority
import com.myweek.planner.data.preferences.FeatureToggles
import com.myweek.planner.ui.theme.stringsFor
import com.myweek.planner.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class MyWeekUnitTest {

    @Test
    fun weekAlwaysStartsOnSaturdayAndEndsOnFriday() {
        val sampleDates = listOf(
            LocalDate.of(2026, 12, 31), // Thursday
            LocalDate.of(2026, 12, 26), // Saturday
            LocalDate.of(2027, 1, 1),   // Friday
            LocalDate.of(2026, 12, 28)  // Monday
        )
        for (d in sampleDates) {
            val start = DateUtils.weekStartSaturday(d)
            assertEquals(DayOfWeek.SATURDAY, start.dayOfWeek)
            val days = DateUtils.weekDays(start)
            assertEquals(7, days.size)
            assertEquals(DayOfWeek.SATURDAY, days.first().dayOfWeek)
            assertEquals(DayOfWeek.FRIDAY, days.last().dayOfWeek)
        }
    }

    @Test
    fun bilingualStringsProvideBothEnglishAndArabic() {
        val en = stringsFor(AppLanguage.EN)
        val ar = stringsFor(AppLanguage.AR)
        assertNotEquals(en.weeklyPlanner, ar.weeklyPlanner)
        assertNotEquals(en.eisenhowerMatrix, ar.eisenhowerMatrix)
        assertNotEquals(en.settings, ar.settings)
        assertTrue(en.videoDescriptionBody.isNotBlank())
        assertTrue(ar.videoDescriptionBody.isNotBlank())
    }

    @Test
    fun taskEntitySupportsSingleRecordForWeekAndMatrix() {
        val task = TaskEntity(
            id = 42L,
            title = "Prepare report",
            dateEpochDay = LocalDate.of(2026, 12, 31).toEpochDay(),
            priority = TaskPriority.HIGH.level,
            quadrant = EisenhowerQuadrant.IMPORTANT_URGENT.code,
            isPinned = true,
            colorKey = "blue",
            isHighlighted = true
        )
        assertEquals(42L, task.id)
        assertEquals(1, task.quadrant)
        assertTrue(task.isPinned)
        assertTrue(task.isHighlighted)
        assertFalse(task.isDeleted)
    }

    @Test
    fun featureTogglesDefaultToSafeValues() {
        val toggles = FeatureToggles()
        assertTrue(toggles.weeklyPlanner)
        assertTrue(toggles.eisenhowerMatrix)
        assertTrue(toggles.weeklyWidget)
        assertTrue(toggles.eisenhowerWidget)
        assertFalse(toggles.appLock)
        assertFalse(toggles.automaticBackup)
    }

    @Test
    fun formatTimeMinutesFormatsZeroPadded24Hour() {
        assertEquals("00:05", DateUtils.formatTimeMinutes(5))
        assertEquals("09:30", DateUtils.formatTimeMinutes(9 * 60 + 30))
        assertEquals("23:59", DateUtils.formatTimeMinutes(23 * 60 + 59))
        assertEquals(null, DateUtils.formatTimeMinutes(null))
    }
}
