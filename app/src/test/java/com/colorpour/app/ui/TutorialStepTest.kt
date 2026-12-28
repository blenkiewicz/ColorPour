package com.colorpour.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TutorialStepTest {
    private val suggestedMove = 1 to 3

    @Test
    fun promptsToPickUpWhenNoTubeIsSelected() {
        assertEquals(TutorialStep.PICK_UP, tutorialStep(suggestedMove, null, finished = false))
    }

    @Test
    fun promptsForSuggestedTargetWhenSourceIsSelected() {
        assertEquals(TutorialStep.POUR_TO_HIGHLIGHTED, tutorialStep(suggestedMove, 1, finished = false))
    }

    @Test
    fun explainsValidPoursWhenAnotherTubeIsSelected() {
        assertEquals(TutorialStep.POUR_VALID, tutorialStep(suggestedMove, 2, finished = false))
    }

    @Test
    fun keepsFollowUpAfterTutorialFinishes() {
        assertEquals(TutorialStep.KEEP_POURING, tutorialStep(null, null, finished = true))
    }

    @Test
    fun hidesWhenTutorialIsInactive() {
        assertNull(tutorialStep(null, null, finished = false))
    }
}
