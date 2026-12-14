package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.ui.components.ParentGateDialog
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.BlackBackground
import com.example.ui.theme.FunKidsTheme

/**
 * Single-activity entry point for "Fun Kids Learning & Puzzle Game".
 *
 * Asset & Audio Customization Guide:
 * - Custom .mp3 sound effects & background music: see [com.example.audio.SoundManager]
 *   and place files in app/src/main/res/raw/.
 * - Custom .png cartoon images: see [com.example.ui.components.CartoonAnimalIllustration]
 *   and place files in app/src/main/res/drawable/.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
        )
        setContent {
            FunKidsTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // Optional kid-safe parent gate on Home Screen too so kids don't accidentally close the app
                BackHandler(enabled = uiState.screen == AppScreen.HOME && !uiState.showParentGate) {
                    viewModel.requestParentGate(forAppExit = true)
                }

                Scaffold(
                    containerColor = BlackBackground,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    modifier = Modifier.fillMaxSize(),
                ) { innerPadding ->
                    Crossfade(
                        targetState = uiState.screen,
                        animationSpec = tween(durationMillis = 260),
                        label = "screenTransition",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) { screen ->
                        when (screen) {
                            AppScreen.HOME -> {
                                HomeScreen(
                                    starScore = uiState.starScore,
                                    isMuted = uiState.isMuted,
                                    onToggleMute = viewModel::toggleMute,
                                    onSelectMode = viewModel::startGame,
                                )
                            }

                            AppScreen.GAMEPLAY -> {
                                GameplayScreen(
                                    uiState = uiState,
                                    onOptionSelected = viewModel::onOptionSelected,
                                    onReplayClue = viewModel::replayCurrentClue,
                                    onToggleMute = viewModel::toggleMute,
                                    onRequestParentGate = {
                                        viewModel.requestParentGate(forAppExit = false)
                                    },
                                )
                            }
                        }
                    }

                    if (uiState.showParentGate) {
                        ParentGateDialog(
                            onConfirmedExit = {
                                if (uiState.parentGateForAppExit) {
                                    viewModel.dismissParentGate()
                                    finish()
                                } else {
                                    viewModel.confirmParentGateToHome()
                                }
                            },
                            onDismiss = viewModel::dismissParentGate,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPaused()
    }
}
