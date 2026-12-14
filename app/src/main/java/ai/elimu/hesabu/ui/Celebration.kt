package ai.elimu.hesabu.ui

import ai.elimu.hesabu.R
import ai.elimu.hesabu.mastery.MASTERY_STREAK
import ai.elimu.hesabu.ui.theme.GlowCyan
import ai.elimu.hesabu.ui.theme.MarsOrange
import ai.elimu.hesabu.ui.theme.MetalGray
import ai.elimu.hesabu.ui.theme.StarYellow
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlin.random.Random

private val confettiColors = listOf(GlowCyan, MarsOrange, StarYellow, Color.White)

private data class Confetto(
    val x: Float,
    val delay: Float,
    val speed: Float,
    val spin: Float,
    val color: Color,
)

/** Confetti falling once over the whole screen. */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val pieces = remember {
        List(120) {
            Confetto(
                x = Random.nextFloat(),
                delay = Random.nextFloat() * 0.5f,
                speed = 1f + Random.nextFloat(),
                spin = Random.nextFloat() * 720f,
                color = confettiColors.random(),
            )
        }
    }
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        time.animateTo(1.6f, tween(3_200, easing = LinearEasing))
    }

    Canvas(modifier.fillMaxSize()) {
        val pieceSize = Size(8.dp.toPx(), 14.dp.toPx())
        pieces.forEach { piece ->
            val progress = (time.value - piece.delay) * piece.speed
            if (progress <= 0f) return@forEach
            val topLeft = Offset(piece.x * size.width, progress * size.height - pieceSize.height)
            rotate(piece.spin * progress, pivot = topLeft + Offset(pieceSize.width / 2, pieceSize.height / 2)) {
                drawRect(piece.color, topLeft, pieceSize)
            }
        }
    }
}

/** A jar which fills with one star per consecutive success. A full jar means mastery. */
@Composable
fun StarJar(stars: Int, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        // Lid
        Box(
            Modifier
                .width(40.dp)
                .height(8.dp)
                .background(MetalGray, RoundedCornerShape(3.dp))
        )
        Column(
            modifier = Modifier
                .width(56.dp)
                .height(32.dp * MASTERY_STREAK + 12.dp)
                .background(Color.White.copy(alpha = 0.12f), shape)
                .border(3.dp, GlowCyan.copy(alpha = 0.7f), shape)
                .padding(bottom = 6.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Filled from the bottom up
            for (position in MASTERY_STREAK downTo 1) {
                val scale by animateFloatAsState(
                    targetValue = if (position <= stars) 1f else 0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow),
                    label = "star",
                )
                Image(
                    painter = painterResource(R.drawable.star),
                    contentDescription = null,
                    modifier = Modifier
                        .size(32.dp)
                        .scale(scale.coerceAtLeast(0f)),
                )
            }
        }
    }
}
