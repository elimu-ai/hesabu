package ai.elimu.hesabu.counting

/** "Count from 1 to [target]". */
data class CountingTask(val target: Int)

/** The tasks in the order in which they are unlocked. */
val COUNTING_TASKS = listOf(CountingTask(2), CountingTask(3), CountingTask(4))
