package com.ryadom.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ryadom.app.domain.Meeting
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingEditor(meeting: Meeting?, onDismiss: () -> Unit, onSave: (String, String, LocalDateTime, ZoneId) -> String?, onDelete: () -> Unit) {
    val context = LocalContext.current
    val zone = remember { meeting?.let { ZoneId.of(it.zoneId) } ?: ZoneId.systemDefault() }
    val initial = remember { meeting?.takeIf { it.meetAt > System.currentTimeMillis() }?.let { Instant.ofEpochMilli(it.meetAt).atZone(zone).toLocalDateTime() } ?: LocalDateTime.now(zone).plusDays(7).withHour(18).withMinute(0) }
    var first by rememberSaveable { mutableStateOf(meeting?.firstName ?: "") }
    var second by rememberSaveable { mutableStateOf(meeting?.secondName ?: "") }
    var day by rememberSaveable { mutableLongStateOf(initial.toLocalDate().toEpochDay()) }
    var minute by rememberSaveable { mutableIntStateOf(initial.hour * 60 + initial.minute) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val date = LocalDate.ofEpochDay(day)
    val time = LocalTime.of(minute / 60, minute % 60)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Paper) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).imePadding().padding(horizontal = 24.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("У встречи есть дата.", fontFamily = FontFamily.Serif, fontSize = 28.sp, color = Ink)
            Text("А у ожидания — маленькая история про вас.", fontSize = 13.sp, color = Muted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(first, { first = it; error = null }, label = { Text("Твоё имя") }, singleLine = true, modifier = Modifier.weight(1f).testTag("firstName"), isError = first.length > 24)
                OutlinedTextField(second, { second = it; error = null }, label = { Text("Имя партнёра") }, singleLine = true, modifier = Modifier.weight(1f).testTag("secondName"), isError = second.length > 24)
            }
            OutlinedButton(onClick = {
                DatePickerDialog(context, { _, year, month, dateOfMonth -> day = LocalDate.of(year, month + 1, dateOfMonth).toEpochDay(); error = null }, date.year, date.monthValue - 1, date.dayOfMonth).show()
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(19.dp)); Spacer(Modifier.width(10.dp))
                Text(date.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))))
            }
            OutlinedButton(onClick = {
                TimePickerDialog(context, { _, hour, minutes -> minute = hour * 60 + minutes; error = null }, time.hour, time.minute, true).show()
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Icon(Icons.Outlined.Schedule, null, Modifier.size(19.dp)); Spacer(Modifier.width(10.dp))
                Text(time.format(DateTimeFormatter.ofPattern("HH:mm")))
            }
            Text("Время встречи: ${zone.id.replace('_', ' ')}. Таймер продолжит отсчёт, даже когда приложение закрыто.", fontSize = 11.sp, lineHeight = 17.sp, color = Muted)
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.testTag("validationError"))
            Button(onClick = {
                error = onSave(first, second, LocalDateTime.of(date, time), zone)
                if (error == null) onDismiss()
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("saveMeeting")) {
                Text(if (meeting == null) "Начать наше ожидание" else "Сохранить встречу", fontWeight = FontWeight.Medium)
            }
            if (meeting != null) TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) { Text("Убрать эту встречу", color = Muted) }
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Вернуться") }
        }
    }
}
