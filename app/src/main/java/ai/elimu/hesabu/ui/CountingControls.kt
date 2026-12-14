package ai.elimu.hesabu.ui

import ai.elimu.hesabu.R
import ai.elimu.hesabu.counting.COUNTING_TASKS
import ai.elimu.hesabu.ui.theme.GlowCyan
import ai.elimu.hesabu.ui.theme.MarsOrange
import ai.elimu.hesabu.ui.theme.MetalGray
import ai.elimu.hesabu.ui.theme.PanelBlack
import ai.elimu.hesabu.ui.theme.PanelBlue
import ai.elimu.hesabu.ui.theme.StarYellow
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The large microphone button. */
@Composable
fun MicButton(
    phase: Phase,
    isLoading: Boolean,
    isUnavailable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
        label = "pulse",
    )
    // While loading, the button is dimmed. If loading failed, tapping it tries again.
    val isEnabled = (phase == Phase.READY || phase == Phase.LISTENING) && !isLoading
    val color = when {
        isUnavailable -> MetalGray
        phase == Phase.LISTENING -> MarsOrange
        else -> PanelBlue
    }
    Box(
        modifier = modifier
            .size(96.dp)
            .scale(if (phase == Phase.LISTENING) pulse else 1f)
            .alpha(if (isEnabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(color)
            .border(5.dp, GlowCyan, CircleShape)
            .clickable(enabled = isEnabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(if (isUnavailable) R.drawable.ic_mic_off else R.drawable.ic_mic),
            contentDescription = stringResource(R.string.microphone),
            tint = Color.White,
            modifier = Modifier.size(56.dp),
        )
    }
}

/** One panel per task. Locked tasks are dimmed, and mastered ones turn yellow. */
@Composable
fun TaskSelector(state: CountingUiState, onTaskSelected: (Int) -> Unit, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "unlock").animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(tween(400), RepeatMode.Reverse),
        label = "unlock",
    )
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        COUNTING_TASKS.forEachIndexed { index, task ->
            val isUnlocked = index < state.unlockedCount
            val shape = CutCornerShape(12.dp)
            val description = stringResource(R.string.task, task.target) +
                if (isUnlocked) "" else ", " + stringResource(R.string.task_locked)
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .scale(if (state.newlyUnlockedTask == index) pulse else 1f)
                    .alpha(if (isUnlocked) 1f else 0.35f)
                    .clip(shape)
                    .background(PanelBlack)
                    .border(3.dp, if (index == state.taskIndex) GlowCyan else MetalGray, shape)
                    .clickable(enabled = isUnlocked) { onTaskSelected(index) }
                    .semantics { contentDescription = description },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = task.target.toString(),
                    color = if (state.masteries[index].isMastered) StarYellow else Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
