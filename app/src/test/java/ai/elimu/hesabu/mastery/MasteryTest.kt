package ai.elimu.hesabu.mastery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MasteryTest {

    private fun succeed(times: Int) =
        (1..times).fold(Mastery()) { mastery, _ -> mastery.afterSuccess(wasHelped = false) }

    @Test
    fun consecutiveSuccessesLeadToMastery() {
        assertFalse(succeed(MASTERY_STREAK - 1).isMastered)
        assertTrue(succeed(MASTERY_STREAK).isMastered)
    }

    @Test
    fun aMistakeResetsTheStreakButNotMastery() {
        assertEquals(Mastery(streak = 0, isMastered = true), succeed(MASTERY_STREAK).afterMistake())
    }

    @Test
    fun helpedSuccessesDoNotCount() {
        assertEquals(Mastery(), Mastery().afterSuccess(wasHelped = true))
    }

    @Test
    fun masteringATaskUnlocksTheNextOne() {
        val mastered = succeed(MASTERY_STREAK)
        assertEquals(1, unlockedTaskCount(listOf(Mastery(), Mastery(), Mastery())))
        assertEquals(2, unlockedTaskCount(listOf(mastered, Mastery(), Mastery())))
        assertEquals(3, unlockedTaskCount(listOf(mastered, mastered, mastered)))
    }
}
