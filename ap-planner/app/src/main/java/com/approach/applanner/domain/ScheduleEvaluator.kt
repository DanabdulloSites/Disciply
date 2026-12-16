package com.approach.applanner.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** A weekly window. If endMin <= startMin it crosses midnight into the next day. endMin may be 1440. */
data class Window(val day: DayOfWeek, val startMin: Int, val endMin: Int) {
    init {
        require(startMin in 0..1439) { "startMin out of range" }
        require(endMin in 1..1440) { "endMin out of range" }
        require(startMin != endMin) { "empty window" }
    }
}

sealed interface AccessState {
    data class Allowed(val until: ZonedDateTime) : AccessState
    data class Blocked(val nextOpen: ZonedDateTime?) : AccessState
}

/** Pure function of (persisted windows, now, zone). No stored "current state". */
object ScheduleEvaluator {

    private data class Span(val start: ZonedDateTime, val end: ZonedDateTime)

    fun evaluate(windows: List<Window>, now: ZonedDateTime): AccessState {
        val spans = merge(expand(windows, now.toLocalDate(), now.zone))
        spans.firstOrNull { now >= it.start && now < it.end }?.let { return AccessState.Allowed(it.end) }
        return AccessState.Blocked(spans.firstOrNull { it.start > now }?.start)
    }

    private fun expand(windows: List<Window>, today: LocalDate, zone: ZoneId): List<Span> {
        val out = mutableListOf<Span>()
        // yesterday catches windows that crossed midnight; +8 days guarantees a next window within a week
        for (offset in -1L..8L) {
            val d = today.plusDays(offset)
            for (w in windows.filter { it.day == d.dayOfWeek }) {
                val start = d.atStartOfDay().plusMinutes(w.startMin.toLong()).atZone(zone)
                val endDay = if (w.endMin > w.startMin) d else d.plusDays(1)
                val end = endDay.atStartOfDay().plusMinutes(w.endMin.toLong()).atZone(zone)
                if (end > start) out += Span(start, end)
            }
        }
        return out
    }

    private fun merge(spans: List<Span>): List<Span> {
        val sorted = spans.sortedBy { it.start }
        val res = mutableListOf<Span>()
        for (s in sorted) {
            val last = res.lastOrNull()
            if (last != null && s.start <= last.end) {
                if (s.end > last.end) res[res.lastIndex] = Span(last.start, s.end)
            } else res += s
        }
        return res
    }
}
