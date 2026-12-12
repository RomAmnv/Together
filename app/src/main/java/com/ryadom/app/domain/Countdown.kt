package com.ryadom.app.domain

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class Meeting(val firstName: String, val secondName: String, val startedAt: Long, val meetAt: Long, val zoneId: String) {
    fun dateLabel(): String = DateTimeFormatter.ofPattern("d MMMM · HH:mm", java.util.Locale.forLanguageTag("ru"))
        .format(Instant.ofEpochMilli(meetAt).atZone(ZoneId.of(zoneId)))
}

data class Countdown(val days: Long, val hours: Long, val minutes: Long, val seconds: Long, val progress: Float, val finished: Boolean)

fun countdown(meeting: Meeting, now: Long): Countdown {
    val remaining = (meeting.meetAt - now).coerceAtLeast(0)
    val seconds = remaining / 1000 + if (remaining % 1000 > 0) 1 else 0
    val duration = (meeting.meetAt - meeting.startedAt).coerceAtLeast(1)
    return Countdown(seconds / 86400, seconds / 3600 % 24, seconds / 60 % 60, seconds % 60,
        if (now >= meeting.meetAt) 1f else ((now - meeting.startedAt).toDouble() / duration).coerceIn(0.0, 1.0).toFloat(), now >= meeting.meetAt)
}

sealed interface MeetingResult {
    data class Valid(val meeting: Meeting) : MeetingResult
    data class Invalid(val message: String) : MeetingResult
}

fun makeMeeting(first: String, second: String, date: LocalDateTime, zone: ZoneId, now: Long, previous: Meeting?): MeetingResult {
    if (first.isBlank() || second.isBlank()) return MeetingResult.Invalid("Напишите, как вас зовут")
    if (first.trim().length > 24 || second.trim().length > 24) return MeetingResult.Invalid("В имени должно быть не больше 24 символов")
    if (zone.rules.getValidOffsets(date).isEmpty()) return MeetingResult.Invalid("Это время пропущено при переводе часов. Выберите другое")
    val target = date.atZone(zone).toInstant().toEpochMilli()
    if (target <= now) return MeetingResult.Invalid("Выберите дату и время в будущем")
    val start = if (previous?.meetAt == target) previous.startedAt else now
    return MeetingResult.Valid(Meeting(first.trim(), second.trim(), start, target, zone.id))
}
