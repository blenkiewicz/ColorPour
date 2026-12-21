package com.colorpour.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleGenerationTest {
    @Test
    fun generationIsDeterministicBalancedAndStartsWithoutSolvedTubes() {
        val first = generateBoard(colors = 5, seed = 411L)
        val second = generateBoard(colors = 5, seed = 411L)
        assertEquals(first, second)
        assertEquals(2, first.tubes.count { it.isEmpty() })
        assertEquals(4, first.capacity)
        repeat(5) { color ->
            assertEquals(4, first.tubes.flatten().count { it == color })
        }
        assertTrue(first.tubes.none { tube ->
            tube.size == first.capacity && tube.all { it == tube.first() }
        })
    }

    @Test
    fun levelsAndDailyBoardsAllHaveSolutions() {
        for (level in 1..150) {
            val board = levelBoard(level)
            assertBalancedAndUnsolved(board, colorsForLevel(level))
            assertNotNull("Level $level has no solution", solve(board))
        }
        for (epochDay in 20_000L..20_030L) {
            val board = dailyBoard(epochDay)
            assertBalancedAndUnsolved(board, 9)
            assertNotNull("Daily $epochDay has no solution", solve(board))
        }
    }

    @Test
    fun strictModeStartsAtLevelTwentyOneAndDailyBoardsRemainNonStrict() {
        assertEquals(false, levelBoard(20).strict)
        assertEquals(true, levelBoard(21).strict)
        assertEquals(false, dailyBoard(20_000L).strict)
    }

    @Test
    fun solverMovesSolveGeneratedBoard() {
        val initial = generateBoard(colors = 4, seed = 9001L)
        val moves = solve(initial)
        assertNotNull(moves)
        val solved = requireNotNull(moves).fold(initial) { board, (from, to) ->
            assertTrue("Invalid solver move $from -> $to", board.canPour(from, to))
            board.pour(from, to)
        }
        assertTrue(solved.isSolved)
    }

    @Test
    fun solvingAnIntermediateBoardReturnsTheCachedSolutionSuffix() {
        val board = levelBoard(30)
        val solution = requireNotNull(solve(board))
        assertTrue(solution.isNotEmpty())
        val firstMove = solution.first()
        val intermediate = board.pour(firstMove.first, firstMove.second)
        assertEquals(solution.drop(1), solve(intermediate))
    }

    @Test
    fun extremeBoardsOneThroughSixtyAreDeterministicStrictAndSolvable() {
        for (level in 1..60) {
            val board = extremeBoard(level)
            assertEquals("Extreme $level should be deterministic", board, extremeBoard(level))
            assertTrue("Extreme $level should be strict", board.strict)
            assertEquals("Extreme $level should have one spare tube", 1, board.tubes.count { it.isEmpty() })
            val solved = requireNotNull(solve(board)).fold(board) { current, (from, to) ->
                assertTrue("Invalid Extreme $level solver move $from -> $to", current.canPour(from, to))
                current.pour(from, to)
            }
            assertTrue("Extreme $level should solve", solved.isSolved)
        }
    }

    @Test
    fun levelColorBandsAndDailyBoardsAreDeterministic() {
        assertEquals(3, colorsForLevel(-1))
        assertEquals(3, colorsForLevel(1))
        assertEquals(3, colorsForLevel(2))
        assertEquals(4, colorsForLevel(3))
        assertEquals(4, colorsForLevel(5))
        assertEquals(5, colorsForLevel(6))
        assertEquals(5, colorsForLevel(10))
        assertEquals(6, colorsForLevel(11))
        assertEquals(6, colorsForLevel(20))
        assertEquals(7, colorsForLevel(21))
        assertEquals(7, colorsForLevel(35))
        assertEquals(8, colorsForLevel(36))
        assertEquals(8, colorsForLevel(55))
        assertEquals(9, colorsForLevel(56))
        assertEquals(9, colorsForLevel(80))
        assertEquals(10, colorsForLevel(81))
        assertEquals(10, colorsForLevel(120))
        assertEquals(11, colorsForLevel(121))
        assertEquals(11, colorsForLevel(170))
        assertEquals(12, colorsForLevel(171))
        assertEquals(3, levelBoard(0).tubes.flatten().toSet().size)
        assertEquals(dailyBoard(20_000L), dailyBoard(20_000L))
    }

    private fun assertBalancedAndUnsolved(board: Board, colors: Int) {
        repeat(colors) { color ->
            assertEquals(board.capacity, board.tubes.flatten().count { it == color })
        }
        assertTrue(board.tubes.none { tube ->
            tube.size == board.capacity && tube.all { it == tube.first() }
        })
    }
}
