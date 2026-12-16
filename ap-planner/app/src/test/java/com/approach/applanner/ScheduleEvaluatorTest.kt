package com.approach.applanner

import com.approach.applanner.domain.AccessState
import com.approach.applanner.domain.ScheduleEvaluator
import com.approach.applanner.domain.Window
import java.time.DayOfWeek.*
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.*
import org.junit.Test

class ScheduleEvaluatorTest {
    private val ny = ZoneId.of("America/New_York")
    private fun at(s: String, z: ZoneId = ny) = ZonedDateTime.of(java.time.LocalDateTime.parse(s), z)
    private val tiktok = listOf(Window(MONDAY, 19 * 60, 19 * 60 + 30))

    @Test fun blockedBeforeWindow() {
        val s = ScheduleEvaluator.evaluate(tiktok, at("2026-12-14T18:59:00"))
        assertEquals(AccessState.Blocked(at("2026-12-14T19:00:00")), s)
    }
    @Test fun allowedInsideWindow() {
        val s = ScheduleEvaluator.evaluate(tiktok, at("2026-12-14T19:10:00"))
        assertEquals(AccessState.Allowed(at("2026-12-14T19:30:00")), s)
    }
    @Test fun endIsExclusive() {
        assertTrue(ScheduleEvaluator.evaluate(tiktok, at("2026-12-14T19:30:00")) is AccessState.Blocked)
    }
    @Test fun nextWindowIsFollowingWeek() {
        val s = ScheduleEvaluator.evaluate(tiktok, at("2026-12-14T20:00:00")) as AccessState.Blocked
        assertEquals(at("2026-12-21T19:00:00"), s.nextOpen)
    }
    @Test fun overnightWindowAllowedAfterMidnight() {
        val w = listOf(Window(FRIDAY, 23 * 60, 60))
        val s = ScheduleEvaluator.evaluate(w, at("2026-12-19T00:30:00")) // Saturday 00:30
        assertEquals(AccessState.Allowed(at("2026-12-19T01:00:00")), s)
    }
    @Test fun overnightWindowAllowedBeforeMidnight() {
        val w = listOf(Window(FRIDAY, 23 * 60, 60))
        assertTrue(ScheduleEvaluator.evaluate(w, at("2026-12-18T23:30:00")) is AccessState.Allowed)
    }
    @Test fun overlappingAndAdjacentWindowsMerge() {
        val w = listOf(Window(MONDAY, 600, 700), Window(MONDAY, 650, 800), Window(MONDAY, 800, 900))
        val s = ScheduleEvaluator.evaluate(w, at("2026-12-14T10:05:00"))
        assertEquals(AccessState.Allowed(at("2026-12-14T15:00:00")), s)
    }
    @Test fun multipleWindowsSameDay() {
        val w = listOf(Window(MONDAY, 480, 510), Window(MONDAY, 1140, 1200))
        val s = ScheduleEvaluator.evaluate(w, at("2026-12-14T09:00:00")) as AccessState.Blocked
        assertEquals(at("2026-12-14T19:00:00"), s.nextOpen)
    }
    @Test fun timezoneChangeChangesResult() {
        val instant = at("2026-12-14T19:10:00", ny)
        assertTrue(ScheduleEvaluator.evaluate(tiktok, instant) is AccessState.Allowed)
        val tokyo = instant.withZoneSameInstant(ZoneId.of("Asia/Tokyo"))
        assertTrue(ScheduleEvaluator.evaluate(tiktok, tokyo) is AccessState.Blocked)
    }
    @Test fun dstSpringForwardDoesNotCrash() {
        val w = listOf(Window(SUNDAY, 60, 240)) // 01:00-04:00 on 2027-03-14 (02:00 skipped)
        val s = ScheduleEvaluator.evaluate(w, at("2027-03-14T03:30:00"))
        assertTrue(s is AccessState.Allowed)
    }
    @Test fun noWindowsIsBlockedForever() {
        assertEquals(AccessState.Blocked(null), ScheduleEvaluator.evaluate(emptyList(), at("2026-12-14T12:00:00")))
    }
    @Test fun fullDayWindowEndingAtMidnight() {
        val w = listOf(Window(MONDAY, 0, 1440))
        assertEquals(AccessState.Allowed(at("2026-12-15T00:00:00")),
            ScheduleEvaluator.evaluate(w, at("2026-12-14T23:59:00")))
    }
}
