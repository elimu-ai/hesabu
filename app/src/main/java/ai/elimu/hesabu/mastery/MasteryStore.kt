package ai.elimu.hesabu.mastery

import ai.elimu.hesabu.counting.CountingTask
import android.content.Context
import androidx.core.content.edit

/** Keeps the mastery of each task on the device. */
class MasteryStore(context: Context) {

    private val preferences = context.getSharedPreferences("mastery", Context.MODE_PRIVATE)

    fun load(task: CountingTask) = Mastery(
        streak = preferences.getInt("streak_${task.target}", 0),
        isMastered = preferences.getBoolean("mastered_${task.target}", false),
    )

    fun save(task: CountingTask, mastery: Mastery) {
        preferences.edit {
            putInt("streak_${task.target}", mastery.streak)
            putBoolean("mastered_${task.target}", mastery.isMastered)
        }
    }
}
