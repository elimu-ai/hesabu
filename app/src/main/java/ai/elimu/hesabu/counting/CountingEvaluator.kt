package ai.elimu.hesabu.counting

/**
 * @param counted The highest number reached in the correct order.
 * @param isWrong Whether a number was said out of order.
 */
data class CountingProgress(val counted: Int, val isWrong: Boolean = false)

object CountingEvaluator {

    /**
     * Continues a count from [alreadyCounted] towards [target]. Repeating the previous number and
     * starting again from 1 are allowed. Anything said after reaching the target is ignored.
     */
    fun evaluate(alreadyCounted: Int, target: Int, numbers: List<Int>): CountingProgress {
        var counted = alreadyCounted
        for (number in numbers) {
            if (counted >= target) break
            when (number) {
                counted + 1 -> counted = number
                counted -> Unit
                1 -> counted = 1
                else -> return CountingProgress(counted, isWrong = true)
            }
        }
        return CountingProgress(counted)
    }

    /**
     * Picks the most favourable of the recognizer's alternative transcripts, since recognition of
     * young children's speech is unreliable.
     */
    fun evaluateBest(alreadyCounted: Int, target: Int, transcripts: List<String>): CountingProgress =
        transcripts
            .map { evaluate(alreadyCounted, target, HindiNumberParser.parse(it)) }
            .maxWithOrNull(compareBy<CountingProgress> { it.counted }.thenBy { !it.isWrong })
            ?: CountingProgress(alreadyCounted)
}
