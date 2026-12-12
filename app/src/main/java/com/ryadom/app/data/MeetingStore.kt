package com.ryadom.app.data

import android.content.Context
import com.ryadom.app.domain.Meeting
import org.json.JSONObject

class MeetingStore(context: Context) {
    private val preferences = context.getSharedPreferences("meeting", Context.MODE_PRIVATE)
    fun load(): Meeting? {
        val text = preferences.getString("current", null) ?: return null
        return runCatching {
            val json = JSONObject(text)
            Meeting(json.getString("first"), json.getString("second"), json.getLong("start"), json.getLong("target"), json.getString("zone")).also {
                require(it.firstName.isNotBlank() && it.secondName.isNotBlank() && it.meetAt > it.startedAt)
                java.time.ZoneId.of(it.zoneId)
            }
        }.getOrNull()
    }
    fun save(meeting: Meeting) {
        val json = JSONObject().put("first", meeting.firstName).put("second", meeting.secondName)
            .put("start", meeting.startedAt).put("target", meeting.meetAt).put("zone", meeting.zoneId)
        preferences.edit().putString("current", json.toString()).apply()
    }
    fun clear() { preferences.edit().remove("current").apply() }
}
