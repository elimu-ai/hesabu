package ai.elimu.hesabu.ui

import ai.elimu.hesabu.R
import ai.elimu.hesabu.ui.theme.GlowCyan
import ai.elimu.hesabu.ui.theme.PanelBlack
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min

/**
 * A row of [target] slots on a floating platform. The robot hovers above the next slot to be
 * counted and points at it.
 */
@Composable
fun CountingPath(
    target: Int,
    counted: Int,
    isRobotTalking: Boolean,
    isCelebrating: Boolean,
    onRobotTapped: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier) {
        val stepWidth = min(maxWidth / target, 150.dp)
        val pathStart = (maxWidth - stepWidth * target) / 2
        val slotSize = min(stepWidth * 0.75f, maxHeight * 0.32f)
        val robotSize = min(maxHeight * 0.45f, 130.dp)
        val platformHeight = maxHeight * 0.3f
        val slotTop = maxHeight - platformHeight - slotSize * 0.6f

        Image(
            painter = painterResource(R.drawable.platform),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier
                .offset(x = pathStart - 16.dp, y = maxHeight - platformHeight)
                .width(stepWidth * target + 32.dp)
                .height(platformHeight),
        )

        for (number in 1..target) {
            Slot(
                number = number,
                isLit = number <= counted,
                modifier = Modifier
                    .offset(x = pathStart + stepWidth * (number - 1) + (stepWidth - slotSize) / 2, y = slotTop)
                    .size(slotSize),
            )
        }

        val robotStep = counted.coerceAtMost(target - 1)
        val robotX by animateDpAsState(
            targetValue = pathStart + stepWidth * robotStep + (stepWidth - robotSize) / 2,
            animationSpec = tween(500),
            label = "robotStep",
        )

        // A beam of light from the robot to the next slot
        Canvas(
            Modifier
                .offset(x = robotX, y = robotSize * 0.8f)
                .width(robotSize)
                .height((slotTop - robotSize * 0.8f).coerceAtLeast(0.dp))
        ) {
            val beam = Path().apply {
                moveTo(size.width * 0.45f, 0f)
                lineTo(size.width * 0.55f, 0f)
                lineTo(size.width * 0.8f, size.height)
                lineTo(size.width * 0.2f, size.height)
                close()
            }
            drawPath(
                beam,
                Brush.verticalGradient(
                    listOf(GlowCyan.copy(alpha = 0.7f), Color.Transparent),
                    endY = size.height,
                ),
            )
        }

        RobotFriend(
            isTalking = isRobotTalking,
            isDancing = isCelebrating,
            modifier = Modifier
                .offset(x = robotX)
                .size(robotSize)
                .clip(CircleShape)
                .clickable(onClick = onRobotTapped),
        )
    }
}

/** A blank circle which shows its number, on a star, once it has been counted. */
@Composable
private fun Slot(number: Int, isLit: Boolean, modifier: Modifier = Modifier) {
    BoxWithConstraints(
        modifier = modifier
            .clip(CircleShape)
            .background(PanelBlack.copy(alpha = 0.85f))
            .border(4.dp, if (isLit) GlowCyan else Color.White.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (isLit) {
            val fontSize = with(LocalDensity.current) { (maxHeight * 0.45f).toSp() }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.star),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = number.toString(),
                    color = PanelBlack,
                    fontSize = fontSize,
                    fontWeight = FontWeight.Black,
                )
            }
        }
    }
}
