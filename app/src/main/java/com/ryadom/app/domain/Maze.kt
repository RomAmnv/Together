package com.ryadom.app.domain

import java.util.Random

data class Cell(val x: Int, val y: Int)
data class Maze(val width: Int, val height: Int, val passages: Map<Cell, Set<Cell>>, val firstRoute: List<Cell>, val secondRoute: List<Cell>) {
    val meeting: Cell get() = firstRoute.last()
    fun connected(a: Cell, b: Cell): Boolean = passages[a]?.contains(b) == true
}

fun buildMaze(): Maze {
    val width = 11; val height = 9; val center = Cell(5, 4)
    val passages = mutableMapOf<Cell, MutableSet<Cell>>()
    fun connect(a: Cell, b: Cell) {
        passages.getOrPut(a) { mutableSetOf() }.add(b)
        passages.getOrPut(b) { mutableSetOf() }.add(a)
    }
    fun half(min: Int, max: Int, seed: Long) {
        val random = Random(seed)
        val visited = mutableSetOf<Cell>()
        fun visit(cell: Cell) {
            visited.add(cell)
            val candidates = listOf(Cell(cell.x - 1, cell.y), Cell(cell.x + 1, cell.y), Cell(cell.x, cell.y - 1), Cell(cell.x, cell.y + 1)).shuffled(random)
            for (next in candidates) if (next.x in min..max && next.y in 0 until height && next !in visited) {
                connect(cell, next); visit(next)
            }
        }
        visit(Cell(min, 4))
    }
    half(0, 4, 25)
    val firstHalf = passages.mapValues { it.value.toSet() }.toMap()
    fun opposite(cell: Cell) = Cell(width - 1 - cell.x, height - 1 - cell.y)
    firstHalf.forEach { (cell, neighbors) -> neighbors.forEach { connect(opposite(cell), opposite(it)) } }
    connect(Cell(4, 4), center); connect(Cell(6, 4), center)
    fun route(start: Cell): List<Cell> {
        val parents = mutableMapOf<Cell, Cell?>(start to null)
        val queue = ArrayDeque<Cell>(); queue.add(start)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            if (current == center) break
            for (next in passages[current].orEmpty()) if (next !in parents) { parents[next] = current; queue.add(next) }
        }
        val result = mutableListOf(center)
        while (result.last() != start) result.add(requireNotNull(parents[result.last()]))
        return result.reversed()
    }
    return Maze(width, height, passages.mapValues { it.value.toSet() }, route(Cell(0, 4)), route(Cell(10, 4)))
}

data class RoutePoint(val x: Float, val y: Float)
fun positionOnRoute(route: List<Cell>, progress: Float): RoutePoint {
    require(route.isNotEmpty())
    val index = progress.coerceIn(0f, 1f) * (route.size - 1)
    val lower = index.toInt(); val upper = (lower + 1).coerceAtMost(route.lastIndex)
    val fraction = index - lower
    return RoutePoint(route[lower].x + (route[upper].x - route[lower].x) * fraction, route[lower].y + (route[upper].y - route[lower].y) * fraction)
}
