package com.colorpour.app.ui

import com.colorpour.app.domain.Board
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PourDetectionTest {
    @Test
    fun detectsSingleSegmentPour() {
        val old = Board(listOf(listOf(0, 1), listOf(1), emptyList()))
        val new = old.pour(0, 1)

        assertEquals(0 to 1, detectPour(old, new))
    }

    @Test
    fun detectsMultiSegmentPour() {
        val old = Board(listOf(listOf(0, 1, 1), listOf(2, 1), emptyList()))
        val new = old.pour(0, 1)

        assertEquals(0 to 1, detectPour(old, new))
    }

    @Test
    fun detectsPourWhenTargetPrecedesSource() {
        val old = Board(listOf(emptyList(), listOf(0, 1), listOf(1)))
        val new = old.pour(1, 0)

        assertEquals(1 to 0, detectPour(old, new))
    }

    @Test
    fun describesUndoAsTheReverseBoardTransition() {
        val beforePour = Board(listOf(listOf(0, 1), listOf(1), emptyList()))
        val afterPour = beforePour.pour(0, 1)

        assertEquals(1 to 0, detectPour(afterPour, beforePour))
    }

    @Test
    fun ignoresAddedTubeAndIdenticalBoards() {
        val board = Board(listOf(listOf(0, 1), listOf(1), emptyList()))

        assertNull(detectPour(board, board.addEmptyTube()))
        assertNull(detectPour(board, board))
    }
}
