package com.colorpour.app.domain

import kotlin.random.Random

private const val ATTEMPT_SEED_STEP = 1_000_003L
private const val DEFAULT_MAX_STATES = 300_000
private const val SOLUTION_CACHE_LIMIT = 512

private val solutionCache = object : LinkedHashMap<String, List<Pair<Int, Int>>>(128, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<Pair<Int, Int>>>?): Boolean =
        size > SOLUTION_CACHE_LIMIT
}

fun solve(board: Board, maxStates: Int = DEFAULT_MAX_STATES): List<Pair<Int, Int>>? {
    val startKey = board.orderedStateKey()
    synchronized(solutionCache) {
        solutionCache[startKey]?.let { return it }
    }
    if (maxStates <= 0) return null
    if (board.isSolved) return emptyList()

    data class Move(val from: Int, val to: Int, val board: Board, val priority: Int)

    val visited = HashSet<String>()
    val path = ArrayList<Pair<Int, Int>>()
    var states = 0
    var solution: List<Pair<Int, Int>>? = null

    fun orderedMoves(current: Board): List<Move> = buildList {
        for (from in current.tubes.indices) {
            for (to in current.tubes.indices) {
                if (!current.canPour(from, to)) continue
                val next = current.pour(from, to)
                val destination = next.tubes[to]
                val completesTube = destination.size == current.capacity &&
                    destination.all { it == destination.first() }
                val emptiesSource = next.tubes[from].isEmpty()
                val priority = when {
                    completesTube -> 0
                    emptiesSource -> 1
                    current.tubes[to].isNotEmpty() -> 2
                    else -> 3
                }
                add(Move(from, to, next, priority))
            }
        }
    }.sortedWith(compareBy<Move> { it.priority }.thenBy { it.from }.thenBy { it.to })

    fun search(current: Board): Boolean {
        if (current.isSolved) {
            solution = path.toList()
            return true
        }
        if (states >= maxStates) return false
        if (!visited.add(current.canonicalStateKey())) return false
        states++

        val nextCanonicalStates = HashSet<String>()
        for (move in orderedMoves(current)) {
            val nextKey = move.board.canonicalStateKey()
            if (!nextCanonicalStates.add(nextKey) || nextKey in visited) continue
            path.add(move.from to move.to)
            if (search(move.board)) return true
            path.removeAt(path.lastIndex)
            if (states >= maxStates) return false
        }
        return false
    }

    search(board)
    val result = solution ?: return null
    val cacheEntries = ArrayList<Pair<String, List<Pair<Int, Int>>>>(result.size)
    var current = board
    result.forEachIndexed { index, move ->
        cacheEntries += current.orderedStateKey() to result.drop(index)
        current = current.pour(move.first, move.second)
    }
    synchronized(solutionCache) {
        cacheEntries.forEach { (key, suffix) -> solutionCache[key] = suffix }
    }
    return result
}

fun generateBoard(
    colors: Int,
    seed: Long,
    emptyTubes: Int = 2,
    capacity: Int = 4,
    strict: Boolean = false
): Board {
    require(colors > 1 && capacity > 1 && emptyTubes > 0)
    val units = buildList { repeat(colors) { color -> repeat(capacity) { add(color) } } }
    var attempt = 0L
    while (true) {
        val shuffled = units.shuffled(Random(seed + attempt * ATTEMPT_SEED_STEP))
        val tubes = shuffled.chunked(capacity) + List(emptyTubes) { emptyList() }
        val board = Board(tubes, capacity, strict)
        val hasSolvedFullTube = tubes.take(colors).any { tube ->
            tube.size == capacity && tube.all { it == tube.first() }
        }
        if (!hasSolvedFullTube && solve(board) != null) return board
        attempt++
    }
}

fun colorsForLevel(level: Int): Int = when {
    level <= 2 -> 3
    level <= 5 -> 4
    level <= 10 -> 5
    level <= 20 -> 6
    level <= 35 -> 7
    level <= 55 -> 8
    level <= 80 -> 9
    level <= 120 -> 10
    level <= 170 -> 11
    else -> 12
}

fun levelBoard(level: Int): Board =
    generateBoard(
        colorsForLevel(level.coerceAtLeast(1)),
        seed = level.toLong(),
        strict = level >= 21
    )

fun dailyBoard(epochDay: Long): Board = generateBoard(9, seed = epochDay * 7919)

fun extremeColors(level: Int): Int = when {
    level <= 5 -> 5
    level <= 15 -> 6
    level <= 30 -> 7
    else -> 8
}

fun extremeBoard(level: Int): Board = generateBoard(
    colors = extremeColors(level),
    seed = level * 104_729L + 17,
    emptyTubes = 1,
    strict = true
)
