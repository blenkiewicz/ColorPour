package com.colorpour.app.domain

data class GameState(
    val board: Board,
    val selected: Int? = null,
    val history: List<Board> = emptyList(),
    val undosLeft: Int = 3,
    val extraTubeUsed: Boolean = false,
    val moves: Int = 0
) {
    fun tap(index: Int): GameState {
        if (index !in board.tubes.indices) return this
        val current = selected
        if (current == null) {
            return if (board.tubes[index].isNotEmpty()) copy(selected = index) else this
        }
        if (current == index) return copy(selected = null)
        if (board.canPour(current, index)) {
            return copy(
                board = board.pour(current, index),
                selected = null,
                history = history + board,
                moves = moves + 1
            )
        }
        return if (board.tubes[index].isNotEmpty()) copy(selected = index) else copy(selected = null)
    }

    fun undo(): GameState {
        if (undosLeft <= 0 || history.isEmpty()) return this
        return copy(
            board = history.last(),
            selected = null,
            history = history.dropLast(1),
            undosLeft = undosLeft - 1,
            moves = (moves - 1).coerceAtLeast(0)
        )
    }

    fun addTube(): GameState {
        if (extraTubeUsed) return this
        return copy(
            board = board.addEmptyTube(),
            selected = null,
            history = history.map { it.addEmptyTube() },
            extraTubeUsed = true
        )
    }

    fun addUndos(n: Int): GameState = if (n > 0) copy(undosLeft = undosLeft + n) else this
}
