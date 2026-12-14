package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.StarGold
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startYFraction: Float,
    val speedMultiplier: Float,
    val driftX: Float,
    val sizeDp: Float,
    val color: Color,
    val isStar: Boolean,
    val rotationSpeed: Float,
)

@Composable
fun ConfettiOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val progress = remember { Animatable(0f) }

    val pieces = remember {
        val palette = listOf(
            Color(0xFFFF4D5A),
            Color(0xFFFFD028),
            Color(0xFF29B6F6),
            Color(0xFF22C55E),
            Color(0xFF9B51E0),
            Color(0xFFFF8A1F),
            Color(0xFFFF66B3),
        )
        val rng = Random(42)
        List(44) { idx ->
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startYFraction = -0.15f - rng.nextFloat() * 0.35f,
                speedMultiplier = 0.85f + rng.nextFloat() * 0.7f,
                driftX = (rng.nextFloat() - 0.5f) * 0.16f,
                sizeDp = 10f + rng.nextFloat() * 12f,
                color = palette[idx % palette.size],
                isStar = idx % 3 == 0,
                rotationSpeed = (rng.nextFloat() - 0.5f) * 540f,
            )
        }
    }

    LaunchedEffect(visible) {
        if (visible) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1400, easing = LinearEasing),
            )
        } else {
            progress.snapTo(0f)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (visible) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = progress.value
                val w = size.width
                val h = size.height

                pieces.forEach { piece ->
                    val px = w * (piece.xFraction + piece.driftX * sin(t * 6f))
                    val py = h * (piece.startYFraction + t * 1.35f * piece.speedMultiplier)
                    val s = piece.sizeDp.dp.toPx()
                    val alpha = (1f - (t - 0.7f).coerceAtLeast(0f) / 0.3f).coerceIn(0f, 1f)

                    rotate(degrees = t * piece.rotationSpeed, pivot = Offset(px, py)) {
                        if (piece.isStar) {
                            val starPath = Path().apply {
                                val outer = s * 0.75f
                                val inner = s * 0.35f
                                for (i in 0 until 10) {
                                    val r = if (i % 2 == 0) outer else inner
                                    val angle = Math.toRadians((i * 36.0) - 90.0)
                                    val sx = px + (r * cos(angle)).toFloat()
                                    val sy = py + (r * sin(angle)).toFloat()
                                    if (i == 0) moveTo(sx, sy) else lineTo(sx, sy)
                                }
                                close()
                            }
                            drawPath(starPath, color = piece.color.copy(alpha = alpha))
                        } else {
                            drawRect(
                                color = piece.color.copy(alpha = alpha),
                                topLeft = Offset(px - s / 2f, py - s * 0.35f),
                                size = Size(s, s * 0.65f),
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            ) + fadeIn(tween(150)),
            exit = scaleOut(tween(150, easing = FastOutSlowInEasing)) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .shadow(16.dp, RoundedCornerShape(32.dp))
                    .background(CorrectGreen, RoundedCornerShape(32.dp))
                    .border(4.dp, CorrectGreenDark, RoundedCornerShape(32.dp))
                    .padding(horizontal = 26.dp, vertical = 16.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = StarGold,
                    modifier = Modifier.size(38.dp),
                )
                Text(
                    text = stringResource(R.string.correct_message),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
            }
        }
    }
}
