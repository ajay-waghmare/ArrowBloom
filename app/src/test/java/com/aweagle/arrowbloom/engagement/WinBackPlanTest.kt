package com.aweagle.arrowbloom.engagement

import com.aweagle.arrowbloom.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class WinBackPlanTest {

    private val zone = ZoneOffset.UTC
    private val today = LocalDate.of(2026, 12, 7)
    private val nowMs = today.atTime(10, 0).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun oneNoticePerDay_andWinBackAtDayPlusThree() {
        val plan = WinBackScheduler.plan(
            notificationsOn = true,
            hasPermission = true,
            reminderMinute = WinBackScheduler.REMINDER_USUAL_MINUTE,
            playHoursCsv = "19,19,19",
            dailyStreak = 1,
            lastDailyDay = today.toEpochDay(),
            nowMs = nowMs,
            zone = zone,
        )
        assertEquals(2, plan.size)
        val days = plan.map { Instant.ofEpochMilli(it.triggerAtMillis).atZone(zone).toLocalDate() }
        assertEquals(listOf(today.plusDays(1), today.plusDays(3)), days)
        assertEquals(days.distinct().size, days.size)
        assertEquals(PlannedNotice.Kind.DAILY_CHALLENGE, plan[0].kind)
        assertEquals(PlannedNotice.Kind.WIN_BACK, plan[1].kind)
    }

    @Test
    fun streakGuardOnlyFromStreakThree_andDailyNumberArgSet() {
        val streak2 = WinBackScheduler.plan(
            notificationsOn = true,
            hasPermission = true,
            reminderMinute = -1,
            playHoursCsv = "",
            dailyStreak = 2,
            lastDailyDay = today.toEpochDay(),
            nowMs = nowMs,
            zone = zone,
        )
        assertEquals(PlannedNotice.Kind.DAILY_CHALLENGE, streak2[0].kind)
        assertEquals(R.string.notif_daily_text_streak, streak2[0].textRes)

        val streak3 = WinBackScheduler.plan(
            notificationsOn = true,
            hasPermission = true,
            reminderMinute = -1,
            playHoursCsv = "",
            dailyStreak = 3,
            lastDailyDay = today.toEpochDay(),
            nowMs = nowMs,
            zone = zone,
        )
        assertEquals(PlannedNotice.Kind.STREAK_GUARD, streak3[0].kind)
        assertEquals(3, streak3[0].streakArg)
    }

    @Test
    fun reminderMinuteUsedWhenSet_andEmptyWhenOff() {
        val custom = WinBackScheduler.plan(
            notificationsOn = true,
            hasPermission = true,
            reminderMinute = 8 * 60 + 45,
            playHoursCsv = "19,19,19",
            dailyStreak = 0,
            lastDailyDay = -1L,
            nowMs = nowMs,
            zone = zone,
        )
        val dt = Instant.ofEpochMilli(custom[0].triggerAtMillis).atZone(zone)
        assertEquals(8, dt.hour)
        assertEquals(45, dt.minute)

        val off = WinBackScheduler.plan(
            notificationsOn = false,
            hasPermission = true,
            reminderMinute = 8 * 60 + 45,
            playHoursCsv = "",
            dailyStreak = 5,
            lastDailyDay = today.toEpochDay(),
            nowMs = nowMs,
            zone = zone,
        )
        assertTrue(off.isEmpty())

        val offMinute = WinBackScheduler.plan(
            notificationsOn = true,
            hasPermission = true,
            reminderMinute = WinBackScheduler.REMINDER_OFF_MINUTE,
            playHoursCsv = "",
            dailyStreak = 5,
            lastDailyDay = today.toEpochDay(),
            nowMs = nowMs,
            zone = zone,
        )
        assertTrue(offMinute.isEmpty())
    }
}
