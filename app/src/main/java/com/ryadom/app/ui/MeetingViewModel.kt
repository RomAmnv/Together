package com.ryadom.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ryadom.app.data.MeetingStore
import com.ryadom.app.domain.Meeting
import com.ryadom.app.domain.MeetingResult
import com.ryadom.app.domain.makeMeeting
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MeetingViewModel(application: Application) : AndroidViewModel(application) {
    private val store = MeetingStore(application)
    private val _meeting = MutableStateFlow(store.load())
    val meeting = _meeting.asStateFlow()
    private val _now = MutableStateFlow(System.currentTimeMillis())
    val now = _now.asStateFlow()
    init {
        viewModelScope.launch { while (true) { _now.value = System.currentTimeMillis(); delay(1000) } }
    }
    fun save(first: String, second: String, date: LocalDateTime, zone: ZoneId): String? {
        return when (val result = makeMeeting(first, second, date, zone, System.currentTimeMillis(), _meeting.value)) {
            is MeetingResult.Invalid -> result.message
            is MeetingResult.Valid -> { store.save(result.meeting); _meeting.value = result.meeting; null }
        }
    }
    fun clear() { store.clear(); _meeting.value = null }
}
