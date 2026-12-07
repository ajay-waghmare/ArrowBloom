package com.aweagle.arrowbloom.ui.hubs

import com.aweagle.arrowbloom.daily.DailyBloom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

class MonthGridTest {

    @Test
    fun usSundayFirstAndDeMondayFirst_andEpochBoundsAndToday() {
        val dec2026 = YearMonth.of(2026, 12) // Dec 1, 2026 is Tuesday
        val today = LocalDate.of(2026, 12, 7)

        val us = MonthGrid.of(
            yearMonth = dec2026,
            locale = Locale.US,
            history = mapOf(LocalDate.of(2026, 12, 3).toEpochDay() to 5),
            today = today,
            repairDay = LocalDate.of(2026, 12, 6).toEpochDay(),
        )
        assertEquals(listOf("S", "M", "T", "W", "T", "F", "S"), us.weekdayHeaders)
        assertNull(us.rows[0][0].date) // Sun
        assertNull(us.rows[0][1].date) // Mon
        assertEquals(1, us.rows[0][2].dayOfMonth) // Tue Dec 1

        val de = MonthGrid.of(
            yearMonth = dec2026,
            locale = Locale.GERMANY,
            history = emptyMap(),
            today = today,
            repairDay = null,
        )
        assertEquals(listOf("M", "D", "M", "D", "F", "S", "S"), de.weekdayHeaders)
        assertNull(de.rows[0][0].date) // Mon
        assertEquals(1, de.rows[0][1].dayOfMonth) // Tue Dec 1

        val oct2026 = YearMonth.of(2026, 10)
        val octGrid = MonthGrid.of(
            yearMonth = oct2026,
            locale = Locale.US,
            history = emptyMap(),
            today = today,
            repairDay = null,
        ).rows.flatten().filter { it.date != null }
        val oct19 = octGrid.first { it.date == DailyBloom.EPOCH.minusDays(1) }
        val oct20 = octGrid.first { it.date == DailyBloom.EPOCH }
        assertTrue(oct19.isBeforeEpoch)
        assertFalse(oct19.isInteractive)
        assertFalse(oct20.isBeforeEpoch)
        assertTrue(oct20.isInteractive)

        val todayCell = us.rows.flatten().first { it.isToday }
        assertEquals(today, todayCell.date)
    }
}
