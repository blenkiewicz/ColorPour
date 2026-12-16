package com.colorpour.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class GameStateTest {
    @Test
    fun tapSelectsDeselectsPoursAndSelectsAnotherTubeOnInvalidPour() {
        val initial = GameState(Board(listOf(listOf(0, 1), listOf(1), emptyList())))
        assertSame(initial, initial.tap(2))

        val selected = initial.tap(0)
        assertEquals(0, selected.selected)
        assertEquals(null, selected.tap(0).selected)

        val poured = selected.tap(1)
        assertEquals(listOf(0), poured.board.tubes[0])
        assertEquals(listOf(1, 1), poured.board.tubes[1])
        assertEquals(1, poured.moves)
        assertEquals(listOf(initial.board), poured.history)
        assertEquals(null, poured.selected)

    }

    @Test
    fun undoRestoresBoardConsumesUndoAndStopsWhenEmpty() {
        val initial = GameState(Board(listOf(listOf(0, 1), listOf(1), emptyList())))
        val moved = initial.tap(0).tap(1)
        val undone = moved.undo()
        assertEquals(initial.board, undone.board)
        assertEquals(0, undone.moves)
        assertEquals(2, undone.undosLeft)
        assertTrue(undone.history.isEmpty())
        assertSame(undone, undone.undo())
    }

    @Test
    fun extraTubeIsGrantedOnceAndPersistsAcrossUndo() {
        val initial = GameState(Board(listOf(listOf(0, 1), listOf(1), emptyList())))
        val moved = initial.tap(0).tap(1)
        val withTube = moved.addTube()
        assertTrue(withTube.extraTubeUsed)
        assertEquals(4, withTube.board.tubes.size)
        assertEquals(4, withTube.history.last().tubes.size)
        assertSame(withTube, withTube.addTube())
        assertEquals(4, withTube.undo().board.tubes.size)
    }

    @Test
    fun rewardedUndosAreAdded() {
        val state = GameState(Board(listOf(emptyList())), undosLeft = 0)
        assertEquals(3, state.addUndos(3).undosLeft)
        assertSame(state, state.addUndos(0))
    }

    @Test
    fun invalidTapOnAnotherNonemptyTubeSelectsIt() {
        val initial = GameState(Board(listOf(listOf(0), listOf(1), emptyList())))
        val selected = initial.tap(0).tap(1)
        assertEquals(1, selected.selected)
        assertFalse(selected.board.hasAnyMove())
    }
}
