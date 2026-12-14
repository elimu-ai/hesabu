package ai.elimu.hesabu.ui

import ai.elimu.hesabu.R
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay

/**
 * The robot from Nya's Space Quest. It hovers, moves its mouth while talking, and dances to
 * celebrate.
 */
@Composable
fun RobotFriend(isTalking: Boolean, isDancing: Boolean, modifier: Modifier = Modifier) {
    var isMouthOpen by remember { mutableStateOf(false) }
    LaunchedEffect(isTalking) {
        while (isTalking) {
            isMouthOpen = !isMouthOpen
            delay(180)
        }
        isMouthOpen = false
    }

    val dance by rememberInfiniteTransition(label = "dance").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(250), RepeatMode.Reverse),
        label = "dance",
    )

    val hover by rememberInfiniteTransition(label = "hover").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_200), RepeatMode.Reverse),
        label = "hover",
    )

    Image(
        painter = painterResource(if (isMouthOpen) R.drawable.robot_open else R.drawable.robot_closed),
        contentDescription = stringResource(R.string.robot_friend),
        modifier = modifier.graphicsLayer {
            translationY = hover * size.height * 0.05f
            if (isDancing) {
                rotationZ = dance * 20f
                scaleX = 1.2f
                scaleY = 1.2f
            }
        },
    )
}
