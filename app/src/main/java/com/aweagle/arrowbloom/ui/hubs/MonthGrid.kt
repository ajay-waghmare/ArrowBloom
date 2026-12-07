package com.aweagle.arrowbloom.ui.hubs

import com.aweagle.arrowbloom.daily.DailyBloom
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

data class MonthDayCell(
    val date: LocalDate?,
    val dayOfMonth: Int = 0,
    val stars: Int = 0,
    val isToday: Boolean = false,
    val isFuture: Boolean = false,
    val isBeforeEpoch: Boolean = false,
    val isShielded: Boolean = false,
    val isRepairDay: Boolean = false,
) {
    val isCleared: Boolean get() = stars > 0
    val isTappablePast: Boolean get() = date != null && !isFuture && !isBeforeEpoch && !isToday && !isCleared && !isShielded
    val isInteractive: Boolean get() = date != null && !isFuture && !isBeforeEpoch
}

data class MonthGridModel(
    val weekdayHeaders: List<String>,
    val rows: List<List<MonthDayCell>>,
)

/**
 * Pure locale-aware month calendar builder for Daily Bloom (S6 §3.2).
 */
object MonthGrid {

    fun of(
        yearMonth: YearMonth,
        locale: Locale,
        history: Map<Long, Int>,
        today: LocalDate,
        repairDay: Long?,
        shieldDays: Set<Long> = emptySet(),
        epoch: LocalDate = DailyBloom.EPOCH,
    ): MonthGridModel {
        val firstDow: DayOfWeek = WeekFields.of(locale).firstDayOfWeek
        val headers = (0 until 7).map { offset ->
            firstDow.plus(offset.toLong()).getDisplayName(TextStyle.NARROW, locale)
        }
        val firstOfMonth = yearMonth.atDay(1)
        val leadingEmpty = ((firstOfMonth.dayOfWeek.value - firstDow.value) + 7) % 7
        val daysInMonth = yearMonth.lengthOfMonth()

        val cells = ArrayList<MonthDayCell>(leadingEmpty + daysInMonth + 6)
        repeat(leadingEmpty) { cells.add(MonthDayCell(date = null)) }
        for (dom in 1..daysInMonth) {
            val d = yearMonth.atDay(dom)
            val epochDay = d.toEpochDay()
            val stars = history[epochDay] ?: 0
            val isToday = d == today
            val isFuture = d.isAfter(today)
            val isBeforeEpoch = d.isBefore(epoch)
            val isShielded = stars == 0 && (epochDay in shieldDays)
            val isRepair = stars == 0 && !isShielded && !isToday && !isFuture && !isBeforeEpoch && (repairDay != null && epochDay == repairDay)
            cells.add(
                MonthDayCell(
                    date = d,
                    dayOfMonth = dom,
                    stars = stars,
                    isToday = isToday,
                    isFuture = isFuture,
                    isBeforeEpoch = isBeforeEpoch,
                    isShielded = isShielded,
                    isRepairDay = isRepair,
                ),
            )
        }
        while (cells.size % 7 != 0) {
            cells.add(MonthDayCell(date = null))
        }
        return MonthGridModel(
            weekdayHeaders = headers,
            rows = cells.chunked(7),
        )
    }
}
