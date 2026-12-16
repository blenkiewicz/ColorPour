package com.colorpour.app.domain

data class Board(val tubes: List<List<Int>>, val capacity: Int = 4, val strict: Boolean = false) {
    fun topRun(index: Int): Pair<Int, Int>? {
        val tube = tubes.getOrNull(index).orEmpty()
        val color = tube.lastOrNull() ?: return null
        var count = 0
        for (position in tube.lastIndex downTo 0) {
            if (tube[position] != color) break
            count++
        }
        return color to count
    }

    fun canPour(from: Int, to: Int): Boolean {
        if (from == to || from !in tubes.indices || to !in tubes.indices) return false
        val source = tubes[from]
        val target = tubes[to]
        if (source.isEmpty() || target.size >= capacity) return false
        if (source.size == capacity && source.all { it == source.first() }) return false
        if (target.isNotEmpty() && target.last() != source.last()) return false
        if (target.isEmpty() && source.all { it == source.first() }) return false
        if (strict && requireNotNull(topRun(from)).second > capacity - target.size) return false
        return true
    }

    fun pour(from: Int, to: Int): Board {
        if (!canPour(from, to)) return this
        val (color, run) = requireNotNull(topRun(from))
        val count = minOf(run, capacity - tubes[to].size)
        val updated = tubes.toMutableList()
        updated[from] = tubes[from].dropLast(count)
        updated[to] = tubes[to] + List(count) { color }
        return copy(tubes = updated)
    }

    val isSolved: Boolean
        get() = tubes.all { tube ->
            tube.isEmpty() || (tube.size == capacity && tube.all { it == tube.first() })
        }

    fun addEmptyTube(): Board = copy(tubes = tubes + listOf(emptyList()))

    fun hasAnyMove(): Boolean = tubes.indices.any { from ->
        tubes.indices.any { to -> canPour(from, to) }
    }

    internal fun orderedStateKey(): String =
        "${if (strict) "S" else "N"}|$capacity|" + tubes.joinToString("|") { tube -> tube.joinToString(",") }

    internal fun canonicalStateKey(): String =
        "${if (strict) "S" else "N"}|$capacity|" +
            tubes.map { tube -> tube.joinToString(",") }.sorted().joinToString("|")
}
