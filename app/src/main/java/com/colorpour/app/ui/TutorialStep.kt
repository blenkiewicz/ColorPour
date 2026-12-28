package com.colorpour.app.ui

enum class TutorialStep(val message: String) {
    PICK_UP("Tap the glowing tube to pick up its top color."),
    POUR_TO_HIGHLIGHTED("Now tap the highlighted tube to pour into it."),
    POUR_VALID("Pour onto the same color or into an empty tube."),
    KEEP_POURING("Nice! Keep pouring until every tube holds one color.")
}

fun tutorialStep(
    move: Pair<Int, Int>?,
    selected: Int?,
    finished: Boolean
): TutorialStep? {
    if (finished) return TutorialStep.KEEP_POURING
    if (move == null) return null
    return when (selected) {
        null -> TutorialStep.PICK_UP
        move.first -> TutorialStep.POUR_TO_HIGHLIGHTED
        else -> TutorialStep.POUR_VALID
    }
}
