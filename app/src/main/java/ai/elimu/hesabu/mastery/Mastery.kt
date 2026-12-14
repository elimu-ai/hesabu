package ai.elimu.hesabu.mastery

/** Number of consecutive successes, without help, required to master a task. */
const val MASTERY_STREAK = 3

/** A child's mastery of one task. A task stays mastered after later mistakes. */
data class Mastery(val streak: Int = 0, val isMastered: Boolean = false) {

    fun afterSuccess(wasHelped: Boolean): Mastery {
        // Repeating after the robot does not show that the child can count independently
        if (wasHelped) return this
        val newStreak = (streak + 1).coerceAtMost(MASTERY_STREAK)
        return Mastery(newStreak, isMastered || newStreak == MASTERY_STREAK)
    }

    fun afterMistake(): Mastery = copy(streak = 0)
}

/** The first task is always unlocked; each mastered task unlocks the next one. */
fun unlockedTaskCount(masteries: List<Mastery>): Int =
    (masteries.takeWhile { it.isMastered }.size + 1).coerceAtMost(masteries.size)
