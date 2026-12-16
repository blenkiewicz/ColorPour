package com.colorpour.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {
    @Test
    fun topRunReturnsTopColorAndItsContiguousCount() {
        val board = Board(listOf(listOf(2, 1, 1, 1), emptyList()))
        assertEquals(1 to 3, board.topRun(0))
        assertNull(board.topRun(1))
        assertNull(board.topRun(2))
    }

    @Test
    fun poursOnlyMatchingTopRunsAndMovesOnlyAvailableSpace() {
        val board = Board(listOf(listOf(2, 1, 1), listOf(0, 1, 1), emptyList()))
        assertTrue(board.canPour(0, 1))
        val poured = board.pour(0, 1)
        assertEquals(listOf(2, 1), poured.tubes[0])
        assertEquals(listOf(0, 1, 1, 1), poured.tubes[1])
        val incompatible = Board(listOf(listOf(0), listOf(1), emptyList()))
        assertSame(incompatible, incompatible.pour(0, 1))
    }

    @Test
    fun rejectsSolvedSourcesAndPointlessMovesButAllowsMixedSourceToEmpty() {
        val board = Board(
            listOf(
                listOf(0, 0, 0, 0),
                listOf(1, 1),
                emptyList(),
                listOf(2, 1)
            )
        )
        assertFalse(board.canPour(0, 1))
        assertFalse(board.canPour(1, 2))
        assertTrue(board.canPour(3, 2))
        assertFalse(board.canPour(1, 1))
        assertFalse(board.canPour(-1, 0))
        assertFalse(board.canPour(0, 4))
    }

    @Test
    fun strictPoursRequireTheWholeTopRunToFit() {
        val source = listOf(listOf(0, 1, 1), listOf(2, 1, 1))
        assertTrue(Board(source, capacity = 4).canPour(0, 1))
        assertFalse(Board(source, capacity = 4, strict = true).canPour(0, 1))

        val exactFit = Board(listOf(listOf(0, 1, 1), listOf(2, 1)), capacity = 4, strict = true)
        assertTrue(exactFit.canPour(0, 1))
    }

    @Test
    fun strictModeIsPreservedByAddedTubesAndDistinguishedInStateKeys() {
        val normal = Board(listOf(listOf(0, 1), listOf(1)), strict = false)
        val strict = normal.copy(strict = true)

        assertTrue(strict.addEmptyTube().strict)
        assertNotEquals(normal.orderedStateKey(), strict.orderedStateKey())
        assertNotEquals(normal.canonicalStateKey(), strict.canonicalStateKey())
    }

    @Test
    fun solvedBoardRequiresEveryNonemptyTubeToBeFullAndSingleColor() {
        assertTrue(Board(listOf(listOf(0, 0, 0, 0), emptyList(), listOf(2, 2, 2, 2))).isSolved)
        assertFalse(Board(listOf(listOf(0, 0, 0), emptyList())).isSolved)
        assertFalse(Board(listOf(listOf(0, 1, 0, 0))).isSolved)
    }

    @Test
    fun addingTubeAndMoveAvailabilityAreImmutable() {
        val board = Board(listOf(listOf(0, 1), listOf(1), emptyList()))
        val expanded = board.addEmptyTube()
        assertEquals(3, board.tubes.size)
        assertEquals(4, expanded.tubes.size)
        assertTrue(expanded.tubes.last().isEmpty())
        assertNotSame(board, expanded)
        assertTrue(board.hasAnyMove())
        assertFalse(Board(listOf(listOf(0, 0, 0, 0), emptyList())).hasAnyMove())
    }
}
