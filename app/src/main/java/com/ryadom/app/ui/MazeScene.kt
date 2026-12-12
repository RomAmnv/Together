package com.ryadom.app.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.ryadom.app.domain.Cell
import com.ryadom.app.domain.Maze
import com.ryadom.app.domain.buildMaze
import com.ryadom.app.domain.positionOnRoute
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun MazeScene(progress: Float, modifier: Modifier = Modifier, finished: Boolean = false) {
    val maze = remember { buildMaze() }
    val transition = rememberInfiniteTransition(label = "gentle wandering")
    val phase by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "steps")
    Canvas(modifier.semantics {
        contentDescription = if (finished) "Два героя встретились в центре лабиринта" else "Два героя идут по лабиринту навстречу друг другу. Пройдено ${(progress * 100).toInt()} процентов пути"
    }) {
        val unit = minOf(size.width / maze.width, size.height / maze.height)
        val left = (size.width - unit * maze.width) / 2
        val top = (size.height - unit * maze.height) / 2
        translate(left, top) {
            drawMaze(maze, unit)
            drawRoute(maze.firstRoute, unit, Coral)
            drawRoute(maze.secondRoute, unit, Lilac)
            val center = Offset((maze.meeting.x + .5f) * unit, (maze.meeting.y + .5f) * unit)
            drawCircle(Color(0xFFF9F5E8), unit * .46f, center)
            heart(center, unit * .25f, Color(0xFFB6BBA8))
            val wander = if (finished || progress > .985f) 0f else sin(phase * 2 * PI).toFloat() * .009f
            val p = if (finished) 1f else (progress + wander).coerceIn(0f, .985f)
            val a = positionOnRoute(maze.firstRoute, p)
            val b = positionOnRoute(maze.secondRoute, p)
            val bob = sin(phase * 4 * PI).toFloat() * unit * .035f
            val separation = if (finished) unit * .24f else 0f
            character(Offset((a.x + .5f) * unit - separation, (a.y + .5f) * unit + bob), unit * .41f, Coral, 1f, phase, false)
            character(Offset((b.x + .5f) * unit + separation, (b.y + .5f) * unit - bob), unit * .41f, Lilac, -1f, phase, true)
            if (finished) {
                heart(center + Offset(0f, -unit * .88f - sin(phase * 2 * PI).toFloat() * unit * .07f), unit * .48f, Coral)
                repeat(6) { index ->
                    val angle = index * PI / 3 + phase * .3
                    val radius = unit * (1f + .12f * sin(phase * PI).toFloat())
                    val dot = center + Offset(kotlin.math.cos(angle).toFloat() * radius, sin(angle).toFloat() * radius)
                    drawCircle(if (index % 2 == 0) Coral else Color(0xFFB6C79B), unit * .045f, dot)
                }
            }
        }
    }
}

private fun DrawScope.drawMaze(maze: Maze, u: Float) {
    val walls = Color(0xFF9CAA89)
    val stroke = u * .105f
    for (y in 0 until maze.height) for (x in 0 until maze.width) {
        val cell = Cell(x, y)
        if (x == 5 && y != 4) {
            if (y == 1 || y == 7) {
                val c = Offset((x + .5f) * u, (y + .5f) * u)
                drawLine(Color(0xFFA8B88D), c + Offset(0f, u * .19f), c - Offset(0f, u * .15f), u * .04f)
                drawOval(Color(0xFFB0BF98), c + Offset(-u * .23f, -u * .08f), Size(u * .22f, u * .12f))
                drawOval(Color(0xFFB0BF98), c + Offset(u * .01f, -u * .19f), Size(u * .22f, u * .12f))
            }
            continue
        }
        val px = x * u; val py = y * u
        fun wall(a: Offset, b: Offset) {
            drawLine(Color.White.copy(alpha = .45f), a + Offset(0f, stroke * .8f), b + Offset(0f, stroke * .8f), stroke * 1.5f, StrokeCap.Round)
            drawLine(walls, a, b, stroke, StrokeCap.Round)
        }
        if (!maze.connected(cell, Cell(x, y - 1))) wall(Offset(px, py), Offset(px + u, py))
        if (!maze.connected(cell, Cell(x - 1, y))) wall(Offset(px, py), Offset(px, py + u))
        if (y == maze.height - 1 || x == 5 && y == 4) if (!maze.connected(cell, Cell(x, y + 1))) wall(Offset(px, py + u), Offset(px + u, py + u))
        if (x == maze.width - 1 || x == 4 || x == 5 && y == 4) if (!maze.connected(cell, Cell(x + 1, y))) wall(Offset(px + u, py), Offset(px + u, py + u))
    }
}

private fun DrawScope.drawRoute(route: List<Cell>, u: Float, color: Color) {
    val path = Path().apply { route.forEachIndexed { i, c -> if (i == 0) moveTo((c.x + .5f) * u, (c.y + .5f) * u) else lineTo((c.x + .5f) * u, (c.y + .5f) * u) } }
    drawPath(path, color.copy(alpha = .48f), style = Stroke(u * .055f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(u * .04f, u * .19f))))
}

private fun DrawScope.character(center: Offset, radius: Float, color: Color, direction: Float, phase: Float, sprout: Boolean) {
    translate(center.x, center.y) {
        drawOval(Color(0xFF526242).copy(alpha = .12f), Offset(-radius * .85f, radius * .62f), Size(radius * 1.7f, radius * .35f))
        val step = sin(phase * 4 * PI).toFloat() * radius * .10f
        drawLine(Ink, Offset(-radius * .35f, radius * .5f), Offset(-radius * .35f - step, radius * .85f), radius * .14f, StrokeCap.Round)
        drawLine(Ink, Offset(radius * .35f, radius * .5f), Offset(radius * .35f + step, radius * .85f), radius * .14f, StrokeCap.Round)
        drawRoundRect(color, Offset(-radius, -radius * .86f), Size(radius * 2, radius * 1.55f), CornerRadius(radius * .76f))
        if (sprout) {
            drawLine(Ink.copy(alpha = .65f), Offset(0f, -radius * .8f), Offset(radius * .12f, -radius * 1.18f), radius * .08f, StrokeCap.Round)
            drawOval(Color(0xFF7B9C75), Offset(radius * .08f, -radius * 1.2f), Size(radius * .55f, radius * .25f))
        } else {
            drawCircle(color, radius * .26f, Offset(-radius * .53f, -radius * .86f))
            drawCircle(color, radius * .26f, Offset(radius * .53f, -radius * .86f))
        }
        val look = radius * .10f * direction
        for (eye in listOf(-.31f, .31f)) {
            drawOval(Ink, Offset(radius * eye + look - radius * .065f, -radius * .25f), Size(radius * .13f, radius * .22f))
        }
        drawCircle(Color(0xFFF8E5D8).copy(alpha = .7f), radius * .15f, Offset(-radius * .56f, radius * .08f))
        drawCircle(Color(0xFFF8E5D8).copy(alpha = .7f), radius * .15f, Offset(radius * .56f, radius * .08f))
        drawArc(Ink, 5f, 170f, false, Offset(-radius * .15f + look, -radius * .02f), Size(radius * .3f, radius * .19f), style = Stroke(radius * .055f, cap = StrokeCap.Round))
        drawLine(color, Offset(-radius * .85f, radius * .1f), Offset(-radius * 1.13f, radius * (.26f + step / radius)), radius * .16f, StrokeCap.Round)
        drawLine(color, Offset(radius * .85f, radius * .1f), Offset(radius * 1.13f, radius * (.26f - step / radius)), radius * .16f, StrokeCap.Round)
    }
}

private fun DrawScope.heart(center: Offset, radius: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + radius * .7f)
        cubicTo(center.x - radius * 1.5f, center.y - radius * .1f, center.x - radius * .6f, center.y - radius, center.x, center.y - radius * .35f)
        cubicTo(center.x + radius * .6f, center.y - radius, center.x + radius * 1.5f, center.y - radius * .1f, center.x, center.y + radius * .7f)
        close()
    }
    drawPath(path, color)
}
