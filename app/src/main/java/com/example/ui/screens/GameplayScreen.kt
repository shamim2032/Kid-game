package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.AnimalItem
import com.example.game.AnswerFeedback
import com.example.game.ColorItem
import com.example.game.FunKidsUiState
import com.example.game.GameMode
import com.example.game.GameQuestion
import com.example.ui.components.CartoonAnimalIllustration
import com.example.ui.components.CartoonFruitIllustration
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.CuteColorCharacter
import com.example.ui.theme.BlackBackground
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.CorrectGreenDark
import com.example.ui.theme.DarkPillSurface
import com.example.ui.theme.GrapePurple
import com.example.ui.theme.InkDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueDark
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.SunshineYellowDark
import com.example.ui.theme.WrongAmber
import kotlin.math.roundToInt

@Composable
fun GameplayScreen(
    uiState: FunKidsUiState,
    onOptionSelected: (Int) -> Unit,
    onReplayClue: () -> Unit,
    onToggleMute: () -> Unit,
    onRequestParentGate: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Kid-Safe Navigation: intercept system Back button during active gameplay
    // and open the 3-second Parent Gate so kids don't accidentally leave the game.
    BackHandler(enabled = true) {
        onRequestParentGate()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackBackground),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
            ) {
                // Top Bar: Parent-Lock Exit, Star Score + Streak, Mute Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Surface(
                        onClick = onRequestParentGate,
                        shape = RoundedCornerShape(22.dp),
                        color = Color.White,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .border(2.5.dp, SkyBlue, RoundedCornerShape(22.dp))
                            .testTag("parent_lock_back_button"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.back_locked_hint),
                                tint = SkyBlueDark,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.back_locked_hint),
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyBlueDark,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (uiState.streak >= 2) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = CoralRed,
                                shadowElevation = 3.dp,
                            ) {
                                Text(
                                    text = "${uiState.streak}x!",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }

                        StarScoreBadge(starScore = uiState.starScore)

                        Surface(
                            shape = CircleShape,
                            color = if (uiState.isMuted) Color(0xFFE2E8F0) else SunshineYellow,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .border(
                                    2.5.dp,
                                    if (uiState.isMuted) Color(0xFF94A3B8) else SunshineYellowDark,
                                    CircleShape,
                                ),
                        ) {
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("gameplay_mute_button"),
                            ) {
                                Icon(
                                    imageVector = if (uiState.isMuted) {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    contentDescription = if (uiState.isMuted) {
                                        stringResource(R.string.sound_off)
                                    } else {
                                        stringResource(R.string.sound_on)
                                    },
                                    tint = InkDark,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Mode Pill
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkPillSurface,
                    modifier = Modifier.border(2.dp, SkyBlue.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
                ) {
                    Text(
                        text = "${uiState.activeMode.title} • Round ${uiState.roundNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // TOP QUESTION CARD (1 Question / Visual Prompt)
                val question = uiState.currentQuestion
                if (question != null) {
                    AnimatedContent(
                        targetState = question,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.92f) + fadeIn(tween(220)))
                                .togetherWith(fadeOut(tween(150)))
                        },
                        label = "questionTransition",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) { q ->
                        QuestionPromptCard(
                            question = q,
                            onReplayClue = onReplayClue,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Gentle encouraging feedback banner if wrong answer tapped
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.height(38.dp),
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = uiState.feedback is AnswerFeedback.Wrong,
                            enter = scaleIn() + fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = WrongAmber,
                                shadowElevation = 4.dp,
                            ) {
                                Text(
                                    text = stringResource(R.string.wrong_message),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // BOTTOM 3 LARGE VISUAL OPTIONS
                    OptionsRow(
                        question = question,
                        feedback = uiState.feedback,
                        onOptionSelected = onOptionSelected,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        // Celebratory Stars & Confetti Overlay on Correct Answer
        ConfettiOverlay(visible = uiState.feedback is AnswerFeedback.Correct)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionPromptCard(
    question: GameQuestion,
    onReplayClue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "floatAnim")
    val gentleFloat by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatOffset",
    )

    Surface(
        shape = RoundedCornerShape(32.dp),
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = modifier.border(4.dp, Color(0xFFE0F2FE), RoundedCornerShape(32.dp)),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
        ) {
            Text(
                text = question.promptTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = InkDark,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (question) {
                is GameQuestion.ColorMatch -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(0, gentleFloat.roundToInt()) }
                            .size(164.dp)
                            .background(question.targetColor.tintBackground, CircleShape)
                            .border(4.dp, question.targetColor.primaryColor.copy(alpha = 0.45f), CircleShape),
                    ) {
                        CuteColorCharacter(
                            colorItem = question.targetColor,
                            modifier = Modifier.size(134.dp),
                            showFace = true,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SpeakClueButton(onClick = onReplayClue, label = "Hear Color")
                }

                is GameQuestion.AnimalQuiz -> {
                    // Sound speech bubble + clue text + audio clue button
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = question.targetAnimal.cardBgColor,
                        modifier = Modifier
                            .offset { IntOffset(0, gentleFloat.roundToInt()) }
                            .border(3.dp, question.targetAnimal.accentColor, RoundedCornerShape(28.dp))
                            .padding(2.dp),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 18.dp),
                        ) {
                            Text(
                                text = "\"${question.targetAnimal.soundText}\"",
                                style = MaterialTheme.typography.displayLarge,
                                color = question.targetAnimal.accentColor,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = question.targetAnimal.clueText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = InkDark,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    SpeakClueButton(
                        onClick = onReplayClue,
                        label = stringResource(R.string.tap_to_hear),
                    )
                }

                is GameQuestion.FruitCounting -> {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .background(question.fruit.cardBgColor, RoundedCornerShape(24.dp))
                            .border(2.5.dp, question.fruit.badgeColor.copy(alpha = 0.35f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                            maxItemsInEachRow = 4,
                        ) {
                            repeat(question.targetCount) { index ->
                                val itemFloat = if (index % 2 == 0) gentleFloat else -gentleFloat
                                CartoonFruitIllustration(
                                    fruit = question.fruit,
                                    modifier = Modifier
                                        .size(62.dp)
                                        .offset { IntOffset(0, itemFloat.roundToInt()) },
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    SpeakClueButton(onClick = onReplayClue, label = "Hear Question")
                }
            }
        }
    }
}

@Composable
private fun SpeakClueButton(
    onClick: () -> Unit,
    label: String,
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SkyBlue,
            contentColor = Color.White,
        ),
        modifier = Modifier
            .height(48.dp)
            .testTag("speak_clue_button"),
    ) {
        Icon(
            imageVector = Icons.Rounded.Campaign,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.size(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun OptionsRow(
    question: GameQuestion,
    feedback: AnswerFeedback,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        when (question) {
            is GameQuestion.ColorMatch -> {
                question.options.forEachIndexed { index, colorItem ->
                    val isCorrectSelected =
                        feedback is AnswerFeedback.Correct && colorItem == question.targetColor
                    val isWrongThis =
                        feedback is AnswerFeedback.Wrong && feedback.wrongOptionIndex == index

                    OptionToyCard(
                        isCorrectSelected = isCorrectSelected,
                        isWrongAttempt = isWrongThis,
                        wrongAttemptId = (feedback as? AnswerFeedback.Wrong)?.attemptId ?: 0,
                        cardBg = colorItem.tintBackground,
                        borderColor = colorItem.primaryColor,
                        onClick = { onOptionSelected(index) },
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp)
                            .testTag("option_button_$index"),
                    ) {
                        CuteColorCharacter(
                            colorItem = colorItem,
                            modifier = Modifier.size(74.dp),
                            showFace = false,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = colorItem.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                    }
                }
            }

            is GameQuestion.AnimalQuiz -> {
                question.options.forEachIndexed { index, animal ->
                    val isCorrectSelected =
                        feedback is AnswerFeedback.Correct && animal == question.targetAnimal
                    val isWrongThis =
                        feedback is AnswerFeedback.Wrong && feedback.wrongOptionIndex == index

                    OptionToyCard(
                        isCorrectSelected = isCorrectSelected,
                        isWrongAttempt = isWrongThis,
                        wrongAttemptId = (feedback as? AnswerFeedback.Wrong)?.attemptId ?: 0,
                        cardBg = animal.cardBgColor,
                        borderColor = animal.accentColor,
                        onClick = { onOptionSelected(index) },
                        modifier = Modifier
                            .weight(1f)
                            .height(162.dp)
                            .testTag("option_button_$index"),
                    ) {
                        CartoonAnimalIllustration(
                            animal = animal,
                            modifier = Modifier.size(86.dp),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = animal.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = InkDark,
                        )
                    }
                }
            }

            is GameQuestion.FruitCounting -> {
                val blockAccents = listOf(SkyBlue, GrapePurple, MintGreen)
                question.options.forEachIndexed { index, numberOption ->
                    val isCorrectSelected =
                        feedback is AnswerFeedback.Correct && numberOption == question.targetCount
                    val isWrongThis =
                        feedback is AnswerFeedback.Wrong && feedback.wrongOptionIndex == index
                    val accent = blockAccents[index % blockAccents.size]

                    OptionToyCard(
                        isCorrectSelected = isCorrectSelected,
                        isWrongAttempt = isWrongThis,
                        wrongAttemptId = (feedback as? AnswerFeedback.Wrong)?.attemptId ?: 0,
                        cardBg = Color.White,
                        borderColor = accent,
                        onClick = { onOptionSelected(index) },
                        modifier = Modifier
                            .weight(1f)
                            .height(150.dp)
                            .testTag("option_button_$index"),
                    ) {
                        Text(
                            text = numberOption.toString(),
                            style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                            color = accent,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        // Visual counting dots so young learners can verify the count
                        CountingDotsIndicator(count = numberOption, dotColor = accent)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountingDotsIndicator(
    count: Int,
    dotColor: Color,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
        maxItemsInEachRow = 5,
        modifier = Modifier.padding(horizontal = 6.dp),
    ) {
        repeat(count) {
            Canvas(modifier = Modifier.size(9.dp)) {
                drawCircle(color = dotColor.copy(alpha = 0.8f))
            }
        }
    }
}

@Composable
private fun OptionToyCard(
    isCorrectSelected: Boolean,
    isWrongAttempt: Boolean,
    wrongAttemptId: Int,
    cardBg: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(isWrongAttempt, wrongAttemptId) {
        if (isWrongAttempt) {
            val offsets = listOf(-14f, 14f, -10f, 10f, -5f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(target, tween(45))
            }
        }
    }

    val scale by animateFloatAsState(
        targetValue = when {
            isCorrectSelected -> 1.07f
            isPressed -> 0.93f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "optionScale",
    )

    val activeBorder = if (isCorrectSelected) CorrectGreenDark else borderColor
    val activeBg = if (isCorrectSelected) Color(0xFFDCFCE7) else cardBg

    Box(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .scale(scale)
            .shadow(6.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(activeBorder)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(bottom = 6.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
                .background(activeBg)
                .border(3.dp, Color.White, RoundedCornerShape(26.dp))
                .padding(10.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize(),
            ) {
                content()
            }

            if (isCorrectSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Correct",
                    tint = CorrectGreen,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(28.dp),
                )
            }
        }
    }
}
