package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.game.AnswerFeedback
import com.example.game.AppScreen
import com.example.game.GameMode
import com.example.game.GameQuestion
import com.example.game.GameViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches Fun Kids`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Fun Kids", appName)
  }

  @Test
  fun `each game mode generates 3 options and rewards stars without penalty on wrong tap`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = GameViewModel(app)

    GameMode.entries.forEach { mode ->
      vm.startGame(mode)
      val state = vm.uiState.value
      assertEquals(AppScreen.GAMEPLAY, state.screen)
      assertEquals(mode, state.activeMode)

      val question = state.currentQuestion!!
      val (correctIdx, wrongIdx) = when (question) {
        is GameQuestion.ColorMatch -> {
          assertEquals(3, question.options.size)
          val c = question.options.indexOf(question.targetColor)
          val w = question.options.indexOfFirst { it != question.targetColor }
          c to w
        }
        is GameQuestion.AnimalQuiz -> {
          assertEquals(3, question.options.size)
          val c = question.options.indexOf(question.targetAnimal)
          val w = question.options.indexOfFirst { it != question.targetAnimal }
          c to w
        }
        is GameQuestion.FruitCounting -> {
          assertEquals(3, question.options.size)
          val c = question.options.indexOf(question.targetCount)
          val w = question.options.indexOfFirst { it != question.targetCount }
          c to w
        }
      }

      val starsBefore = vm.uiState.value.starScore
      vm.onOptionSelected(wrongIdx)
      assertTrue(vm.uiState.value.feedback is AnswerFeedback.Wrong)
      assertEquals(starsBefore, vm.uiState.value.starScore)

      vm.onOptionSelected(correctIdx)
      assertTrue(vm.uiState.value.feedback is AnswerFeedback.Correct)
      assertEquals(starsBefore + 1, vm.uiState.value.starScore)
    }

    vm.toggleMute()
    assertTrue(vm.uiState.value.isMuted)
    vm.toggleMute()
    assertFalse(vm.uiState.value.isMuted)

    vm.requestParentGate(forAppExit = false)
    assertTrue(vm.uiState.value.showParentGate)
    vm.confirmParentGateToHome()
    assertEquals(AppScreen.HOME, vm.uiState.value.screen)
    assertFalse(vm.uiState.value.showParentGate)
  }
}
