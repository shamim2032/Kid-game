package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameMode
import com.example.ui.theme.BlackBackground
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CoralRedDark
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LightTextMuted
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.MintLight
import com.example.ui.theme.PeachLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SunshineLight
import com.example.ui.theme.SunshineYellow
import com.example.ui.theme.SunshineYellowDark

@Composable
fun HomeScreen(
    starScore: Int,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BlackBackground),
    ) {
        // Subtle playful accent circles on black background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = SkyBlue.copy(alpha = 0.08f),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.12f, size.height * 0.08f),
            )
            drawCircle(
                color = SunshineYellow.copy(alpha = 0.07f),
                radius = size.width * 0.22f,
                center = Offset(size.width * 0.90f, size.height * 0.18f),
            )
            drawCircle(
                color = MintGreen.copy(alpha = 0.07f),
                radius = size.width * 0.30f,
                center = Offset(size.width * 0.85f, size.height * 0.88f),
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
            ) {
                // Top Header Bar: App Title + Star Score + Mute/Unmute Toggle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = SkyBlue,
                        )
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightTextMuted,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StarScoreBadge(starScore = starScore)

                        Surface(
                            shape = CircleShape,
                            color = if (isMuted) Color(0xFFE2E8F0) else SunshineYellow,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(50.dp)
                                .border(
                                    width = 2.5.dp,
                                    color = if (isMuted) Color(0xFF94A3B8) else SunshineYellowDark,
                                    shape = CircleShape,
                                ),
                        ) {
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_mute_button"),
                            ) {
                                Icon(
                                    imageVector = if (isMuted) {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    },
                                    contentDescription = if (isMuted) {
                                        stringResource(R.string.sound_off)
                                    } else {
                                        stringResource(R.string.sound_on)
                                    },
                                    tint = InkDark,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Cheerful Hero Illustration Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
                        .shadow(8.dp, RoundedCornerShape(28.dp))
                        .clip(RoundedCornerShape(28.dp))
                        .border(4.dp, Color.White, RoundedCornerShape(28.dp)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_home_banner),
                        contentDescription = "Sunny storybook meadow illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.home_choose_game),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Responsive layout: stacked large cards on handheld, 2-column grid on tablets
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val useTwoColumns = maxWidth >= 560.dp
                    if (useTwoColumns) {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                GameModeCard(
                                    mode = GameMode.MATCH_COLOR,
                                    subtitle = stringResource(R.string.mode_color_desc),
                                    imageRes = R.drawable.img_mode_colors,
                                    cardBackground = SunshineLight,
                                    accentColor = SunshineYellowDark,
                                    buttonColor = SunshineYellow,
                                    buttonTextColor = InkDark,
                                    onClick = { onSelectMode(GameMode.MATCH_COLOR) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mode_card_color"),
                                )
                                GameModeCard(
                                    mode = GameMode.GUESS_ANIMAL,
                                    subtitle = stringResource(R.string.mode_animal_desc),
                                    imageRes = R.drawable.img_mode_animals,
                                    cardBackground = MintLight,
                                    accentColor = MintGreenDark,
                                    buttonColor = MintGreen,
                                    buttonTextColor = Color.White,
                                    onClick = { onSelectMode(GameMode.GUESS_ANIMAL) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("mode_card_animal"),
                                )
                            }
                            GameModeCard(
                                mode = GameMode.COUNT_FRUITS,
                                subtitle = stringResource(R.string.mode_fruit_desc),
                                imageRes = R.drawable.img_mode_fruits,
                                cardBackground = PeachLight,
                                accentColor = CoralRedDark,
                                buttonColor = CoralRed,
                                buttonTextColor = Color.White,
                                onClick = { onSelectMode(GameMode.COUNT_FRUITS) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mode_card_fruit"),
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            GameModeCard(
                                mode = GameMode.MATCH_COLOR,
                                subtitle = stringResource(R.string.mode_color_desc),
                                imageRes = R.drawable.img_mode_colors,
                                cardBackground = SunshineLight,
                                accentColor = SunshineYellowDark,
                                buttonColor = SunshineYellow,
                                buttonTextColor = InkDark,
                                onClick = { onSelectMode(GameMode.MATCH_COLOR) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mode_card_color"),
                            )
                            GameModeCard(
                                mode = GameMode.GUESS_ANIMAL,
                                subtitle = stringResource(R.string.mode_animal_desc),
                                imageRes = R.drawable.img_mode_animals,
                                cardBackground = MintLight,
                                accentColor = MintGreenDark,
                                buttonColor = MintGreen,
                                buttonTextColor = Color.White,
                                onClick = { onSelectMode(GameMode.GUESS_ANIMAL) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mode_card_animal"),
                            )
                            GameModeCard(
                                mode = GameMode.COUNT_FRUITS,
                                subtitle = stringResource(R.string.mode_fruit_desc),
                                imageRes = R.drawable.img_mode_fruits,
                                cardBackground = PeachLight,
                                accentColor = CoralRedDark,
                                buttonColor = CoralRed,
                                buttonTextColor = Color.White,
                                onClick = { onSelectMode(GameMode.COUNT_FRUITS) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mode_card_fruit"),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun StarScoreBadge(
    starScore: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(2.5.dp, SunshineYellowDark, RoundedCornerShape(24.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Image(
            painter = painterResource(id = R.drawable.vec_star),
            contentDescription = stringResource(R.string.stars_label),
            modifier = Modifier.size(26.dp),
        )
        Text(
            text = starScore.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = InkDark,
        )
    }
}

@Composable
private fun GameModeCard(
    mode: GameMode,
    subtitle: String,
    imageRes: Int,
    cardBackground: Color,
    accentColor: Color,
    buttonColor: Color,
    buttonTextColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "modeCardScale",
    )

    // Tactile 3D toy-card look with thick bottom border lip
    Box(
        modifier = modifier
            .scale(scale)
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(accentColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(bottom = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(cardBackground)
                .border(3.dp, Color.White, RoundedCornerShape(28.dp))
                .padding(14.dp),
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = mode.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.5.dp, Color.White, RoundedCornerShape(20.dp)),
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .shadow(4.dp, CircleShape)
                    .background(buttonColor, CircleShape)
                    .border(2.dp, Color.White, CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play ${mode.title}",
                    tint = buttonTextColor,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}
