package com.colorpour.app.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyStreakTest {
    @Test
    fun consecutiveDayContinuesTheStreak() {
        assertEquals(6, nextDailyStreak(5, 100L, 101L))
    }

    @Test
    fun sameDayDoesNotChangeTheStreak() {
        assertEquals(5, nextDailyStreak(5, 101L, 101L))
    }

    @Test
    fun aGapStartsANewStreak() {
        assertEquals(1, nextDailyStreak(5, 99L, 101L))
    }
}
