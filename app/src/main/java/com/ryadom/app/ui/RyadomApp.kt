package com.ryadom.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ryadom.app.domain.countdown
import kotlinx.coroutines.delay

@Composable
fun RyadomApp(model: MeetingViewModel) {
    val meeting by model.meeting.collectAsStateWithLifecycle()
    val now by model.now.collectAsStateWithLifecycle()
    var editor by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var demo by rememberSaveable { mutableStateOf(false) }
    val demoProgress = remember { Animatable(0f) }
    val scroll = rememberScrollState()
    val state = meeting?.let { countdown(it, now) }
    val actualProgress by animateFloatAsState(state?.progress ?: 0f, tween(1000, easing = LinearEasing), label = "journey progress")
    LaunchedEffect(demo) {
        demoProgress.snapTo(0f)
        if (demo) { scroll.animateScrollTo(0); demoProgress.animateTo(1f, tween(18000, easing = LinearEasing)); delay(3500); demo = false }
    }
    val visualProgress = if (demo) demoProgress.value else actualProgress
    val arrived = if (demo) demoProgress.value >= 1f else state?.finished == true

    Surface(color = Paper, modifier = Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 24.dp).padding(top = 18.dp, bottom = 24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(Ink), contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.AllInclusive, null, tint = Paper, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(9.dp))
                    Text("рядом", fontFamily = FontFamily.Serif, fontSize = 28.sp, color = Ink, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(22.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Sage).padding(18.dp)) {
                    if (demo) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Демо", fontSize = 12.sp, color = Ink.copy(alpha = .7f), modifier = Modifier.weight(1f))
                            IconButton(onClick = { demo = false }) { Icon(Icons.Outlined.Close, "Завершить просмотр", modifier = Modifier.size(18.dp)) }
                        }
                    }
                    MazeScene(visualProgress, Modifier.fillMaxWidth().height(216.dp).padding(5.dp).testTag("maze"), arrived)
                    Spacer(Modifier.height(13.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        PersonLabel(meeting?.firstName ?: "Ты", Coral, Modifier.weight(1f))
                        Icon(Icons.Outlined.FavoriteBorder, null, tint = Ink.copy(alpha = .4f), modifier = Modifier.size(17.dp))
                        PersonLabel(meeting?.secondName ?: "Твой человек", Lilac, Modifier.weight(1f), true)
                    }
                }
                Spacer(Modifier.height(21.dp))
                Text(if (state?.finished == true) "Вы вместе" else "До встречи", fontSize = 13.sp, color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(Modifier.height(13.dp))
                Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                    contentDescription = state?.let { "До встречи: ${it.days} дней, ${it.hours} часов, ${it.minutes} минут, ${it.seconds} секунд" } ?: "Дата встречи ещё не выбрана"
                }, verticalAlignment = Alignment.Top) {
                    val values = listOf(state?.days, state?.hours, state?.minutes, state?.seconds)
                    val labels = listOf("дней", "часов", "минут", "секунд")
                    values.forEachIndexed { i, value ->
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(value?.toString()?.padStart(2, '0') ?: "—", fontSize = 38.sp, fontWeight = FontWeight.Light, color = Ink, letterSpacing = (-1).sp, maxLines = 1)
                            Text(labels[i], fontSize = 11.sp, color = Muted)
                        }
                        if (i < 3) Text(":", fontSize = 25.sp, color = Color(0xFFC2C9BB), modifier = Modifier.padding(top = 4.dp))
                    }
                }
                Spacer(Modifier.height(23.dp))
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0xFFEEEFE7)).clickable { editor = true }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarMonth, null, tint = Ink, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text(meeting?.dateLabel() ?: "Выбрать дату", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Ink)
                    }
                    if (meeting != null) IconButton(onClick = { editor = true }, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.Edit, "Изменить дату встречи", modifier = Modifier.size(18.dp)) }
                }
                if (meeting == null || state?.finished == true) {
                    Spacer(Modifier.height(15.dp))
                    Button(onClick = { editor = true }, shape = RoundedCornerShape(50), contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp).testTag("editMeeting")) {
                        Text(if (meeting == null) "Назначить встречу" else "Новая встреча", fontSize = 14.sp)
                    }
                }
                TextButton(onClick = { demo = !demo }, modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp).testTag("playDemo")) {
                    Icon(if (demo) Icons.Outlined.Close else Icons.Outlined.PlayArrow, null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (demo) "Закрыть демо" else "Показать встречу", fontSize = 12.sp)
                }
            }
        }
    }
    if (editor) MeetingEditor(meeting, onDismiss = { editor = false }, onSave = model::save, onDelete = { confirmDelete = true })
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text("Убрать встречу?") }, text = { Text("Дата и имена будут удалены с этого устройства. Можно будет выбрать новую встречу.") },
        confirmButton = { TextButton(onClick = { model.clear(); confirmDelete = false; editor = false }) { Text("Убрать") } },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Оставить") } })
}

@Composable
private fun PersonLabel(name: String, color: Color, modifier: Modifier, end: Boolean = false) {
    Row(modifier, horizontalArrangement = if (end) Arrangement.End else Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(name, fontSize = 11.sp, color = Ink, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
    }
}
