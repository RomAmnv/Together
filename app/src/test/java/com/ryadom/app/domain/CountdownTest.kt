package com.ryadom.app.domain

import org.junit.Assert.*
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class CountdownTest {
    private val now = Instant.parse("2026-11-26T12:00:00Z").toEpochMilli()
    private val zone = ZoneId.of("Europe/Moscow")
    private fun meeting(start: Long = now, target: Long = now + 90061000) = Meeting("Аня", "Саша", start, target, zone.id)

    @Test fun decomposesDaysHoursMinutesSeconds() {
        val c = countdown(meeting(), now)
        assertEquals(1L, c.days); assertEquals(1L, c.hours); assertEquals(1L, c.minutes); assertEquals(1L, c.seconds)
        assertFalse(c.finished)
    }
    @Test fun doesNotShowZeroBeforeDeadline() {
        val c = countdown(meeting(), now + 90060999)
        assertEquals(1L, c.seconds); assertFalse(c.finished)
    }
    @Test fun finishesExactlyAtDeadlineWithoutNegativeNumbers() {
        for (time in listOf(now + 90061000, now + 200000000)) {
            val c = countdown(meeting(), time)
            assertTrue(c.finished); assertEquals(0L, c.days + c.hours + c.minutes + c.seconds); assertEquals(1f, c.progress, 0f)
        }
    }
    @Test fun progressUsesWallClockInsteadOfNumberOfTicks() {
        val c = countdown(meeting(target = now + 100000), now + 75000)
        assertEquals(.75f, c.progress, 0f); assertEquals(25L, c.seconds)
    }
    @Test fun backwardsClockCannotProduceNegativeProgress() { assertEquals(0f, countdown(meeting(), now - 10000).progress, 0f) }
    @Test fun zeroDurationCannotDivideByZero() { assertEquals(1f, countdown(meeting(target = now), now).progress, 0f) }
    @Test fun rejectsBlankNamesAndPastDates() {
        val future = LocalDateTime.of(2026, 12, 1, 18, 0)
        assertTrue(makeMeeting(" ", "Саша", future, zone, now, null) is MeetingResult.Invalid)
        assertTrue(makeMeeting("Аня", "", future, zone, now, null) is MeetingResult.Invalid)
        assertTrue(makeMeeting("Аня", "Саша", LocalDateTime.of(2026, 11, 25, 12, 0), zone, now, null) is MeetingResult.Invalid)
    }
    @Test fun rejectsOverlongNames() { assertTrue(makeMeeting("я".repeat(25), "Саша", LocalDateTime.of(2026, 12, 1, 18, 0), zone, now, null) is MeetingResult.Invalid) }
    @Test fun trimsNamesAndUsesSpecifiedTimeZone() {
        val result = makeMeeting(" Аня ", " Саша ", LocalDateTime.of(2026, 12, 1, 18, 0), zone, now, null) as MeetingResult.Valid
        assertEquals("Аня", result.meeting.firstName)
        assertEquals(Instant.parse("2026-12-01T15:00:00Z").toEpochMilli(), result.meeting.meetAt)
    }
    @Test fun editingNamesPreservesJourneyStart() {
        val date = LocalDateTime.of(2026, 12, 1, 18, 0)
        val old = (makeMeeting("Аня", "Саша", date, zone, now, null) as MeetingResult.Valid).meeting
        val changed = (makeMeeting("Анна", "Саша", date, zone, now + 10000, old) as MeetingResult.Valid).meeting
        assertEquals(old.startedAt, changed.startedAt)
    }
    @Test fun changingDeadlineStartsANewJourney() {
        val old = meeting()
        val changed = (makeMeeting("Аня", "Саша", LocalDateTime.of(2026, 12, 1, 18, 0), zone, now + 10000, old) as MeetingResult.Valid).meeting
        assertEquals(now + 10000, changed.startedAt)
    }
    @Test fun rejectsNonexistentDaylightSavingTime() {
        val result = makeMeeting("Аня", "Саша", LocalDateTime.of(2027, 3, 28, 2, 30), ZoneId.of("Europe/Berlin"), now, null)
        assertTrue(result is MeetingResult.Invalid)
    }
}
