package com.ryadom.app.domain

import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

class MazeTest {
    private val maze = buildMaze()
    @Test fun charactersCanMeetOnlyAtDestination() {
        assertEquals(Cell(5, 4), maze.firstRoute.last())
        assertEquals(maze.firstRoute.last(), maze.secondRoute.last())
        assertEquals(setOf(maze.meeting), maze.firstRoute.toSet().intersect(maze.secondRoute.toSet()))
    }
    @Test fun routesStayInsideMazeAndNeverCrossWalls() {
        for (route in listOf(maze.firstRoute, maze.secondRoute)) {
            assertTrue("Both journeys must wind through the maze", route.size > 12)
            for (cell in route) { assertTrue(cell.x in 0 until maze.width); assertTrue(cell.y in 0 until maze.height) }
            for ((a, b) in route.zipWithNext()) {
                assertEquals(1, abs(a.x - b.x) + abs(a.y - b.y))
                assertTrue(maze.connected(a, b)); assertTrue(maze.connected(b, a))
            }
        }
    }
    @Test fun bothCharactersTravelTheSameDistance() { assertEquals(maze.firstRoute.size, maze.secondRoute.size) }
    @Test fun interpolatesAlongCorridorsAndClampsProgress() {
        val route = listOf(Cell(0, 0), Cell(1, 0), Cell(1, 1))
        assertEquals(RoutePoint(.5f, 0f), positionOnRoute(route, .25f))
        assertEquals(RoutePoint(0f, 0f), positionOnRoute(route, -2f))
        assertEquals(RoutePoint(1f, 1f), positionOnRoute(route, 2f))
    }
    @Test fun mazeIsStableAcrossAppRestarts() { assertEquals(maze, buildMaze()) }
}
