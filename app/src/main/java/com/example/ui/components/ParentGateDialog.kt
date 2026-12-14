package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import kotlinx.coroutines.launch

/**
 * Kid-Safe Parent Gate dialog:
 * Prevents children from accidentally exiting active gameplay via Back button.
 * Requires holding the circular button continuously for 3 seconds to exit.
 */
@Composable
fun ParentGateDialog(
    onConfirmedExit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val holdProgress = remember { Animatable(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var releasedEarly by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false),
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = Color.White,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(4.dp, SkyBlue, RoundedCornerShape(32.dp)),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .background(SkyBlue.copy(alpha = 0.15f), CircleShape),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = stringResource(R.string.parent_gate_title),
                        tint = SkyBlueDark,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.parent_gate_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDark,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.parent_gate_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(22.dp))

                // Circular 3-second Hold-to-Exit button
                val secondsLeft = ((1f - holdProgress.value) * 3f).coerceIn(0f, 3f)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(if (isHolding) CoralRed else CoralRed.copy(alpha = 0.90f))
                        .testTag("parent_gate_hold_button")
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    isHolding = true
                                    releasedEarly = false
                                    val animJob = scope.launch {
                                        holdProgress.snapTo(0f)
                                        holdProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(
                                                durationMillis = 3000,
                                                easing = LinearEasing,
                                            ),
                                        )
                                        if (holdProgress.value >= 0.99f) {
                                            onConfirmedExit()
                                        }
                                    }
                                    val released = tryAwaitRelease()
                                    isHolding = false
                                    if (released && holdProgress.value < 0.99f) {
                                        animJob.cancel()
                                        releasedEarly = true
                                        scope.launch {
                                            holdProgress.animateTo(0f, tween(200))
                                        }
                                    } else if (!released) {
                                        animJob.cancel()
                                        scope.launch {
                                            holdProgress.animateTo(0f, tween(200))
                                        }
                                    }
                                },
                            )
                        },
                ) {
                    Canvas(modifier = Modifier.size(134.dp)) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.25f),
                            style = Stroke(width = 10.dp.toPx()),
                        )
                        drawArc(
                            color = Color.White,
                            startAngle = -90f,
                            sweepAngle = 360f * holdProgress.value,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isHolding) "${secondsLeft.toInt() + 1}s" else "3s",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                        )
                        Text(
                            text = if (isHolding) {
                                stringResource(R.string.parent_gate_keep_holding)
                            } else {
                                stringResource(R.string.parent_gate_hold)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                if (releasedEarly) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Hold for a full 3 seconds to exit!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralRedDark,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("parent_gate_cancel_button"),
                ) {
                    Text(
                        text = stringResource(R.string.parent_gate_cancel),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
