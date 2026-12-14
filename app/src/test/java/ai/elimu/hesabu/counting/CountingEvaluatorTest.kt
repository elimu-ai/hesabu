package ai.elimu.hesabu.counting

import org.junit.Assert.assertEquals
import org.junit.Test

class CountingEvaluatorTest {

    @Test
    fun countsInOrder() {
        assertEquals(CountingProgress(3), CountingEvaluator.evaluate(0, 3, listOf(1, 2, 3)))
    }

    @Test
    fun continuesAnEarlierCount() {
        assertEquals(CountingProgress(3), CountingEvaluator.evaluate(1, 3, listOf(2, 3)))
    }

    @Test
    fun allowsRepeatsAndIgnoresNumbersAfterTheTarget() {
        assertEquals(CountingProgress(2), CountingEvaluator.evaluate(0, 2, listOf(1, 1, 2, 3)))
    }

    @Test
    fun allowsStartingAgainFromOne() {
        assertEquals(CountingProgress(3), CountingEvaluator.evaluate(2, 3, listOf(1, 2, 3)))
    }

    @Test
    fun flagsSkippedNumbers() {
        assertEquals(
            CountingProgress(1, isWrong = true),
            CountingEvaluator.evaluate(0, 3, listOf(1, 3)),
        )
    }

    @Test
    fun picksTheMostFavourableTranscript() {
        assertEquals(
            CountingProgress(2),
            CountingEvaluator.evaluateBest(0, 2, listOf("एक तीन", "एक दो")),
        )
    }
}
