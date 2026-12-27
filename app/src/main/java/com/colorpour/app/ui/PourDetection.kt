package com.colorpour.app.ui

import com.colorpour.app.domain.Board

/**
 * Finds the direction of a single pour represented by two board snapshots.
 *
 * This helper cannot distinguish a pour from its undo; callers should animate only when move count
 * increases.
 */
fun detectPour(old: Board, new: Board): Pair<Int, Int>? {
    if (
        old == new ||
        old.capacity != new.capacity ||
        old.strict != new.strict ||
        old.tubes.size != new.tubes.size
    ) {
        return null
    }

    var source = -1
    var target = -1
    var lostAmount = 0
    var gainedAmount = 0
    for (index in old.tubes.indices) {
        val before = old.tubes[index]
        val after = new.tubes[index]
        when {
            before.size > after.size -> {
                if (source != -1 || before.dropLast(before.size - after.size) != after) return null
                source = index
                lostAmount = before.size - after.size
            }
            after.size > before.size -> {
                if (target != -1 || after.take(before.size) != before) return null
                target = index
                gainedAmount = after.size - before.size
            }
            before != after -> return null
        }
    }

    if (source == -1 || target == -1 || lostAmount <= 0 || lostAmount != gainedAmount) return null
    val moved = old.tubes[source].takeLast(lostAmount)
    if (moved.any { it != moved.first() } || new.tubes[target].takeLast(lostAmount) != moved) return null
    return source to target
}
