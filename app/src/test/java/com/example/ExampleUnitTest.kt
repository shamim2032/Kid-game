package com.example

import com.example.game.AnimalItem
import com.example.game.ColorItem
import com.example.game.FruitItem
import com.example.game.GameMode
import com.example.game.GameQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun `all game modes and question models are valid`() {
    assertEquals(3, GameMode.entries.size)
    assertTrue(ColorItem.entries.size >= 3)
    assertTrue(AnimalItem.entries.size >= 3)
    assertTrue(FruitItem.entries.size >= 3)

    val colorQ = GameQuestion.ColorMatch(
      targetColor = ColorItem.BLUE,
      options = listOf(ColorItem.RED, ColorItem.BLUE, ColorItem.GREEN),
    )
    assertEquals(3, colorQ.options.size)
    assertTrue(colorQ.promptTitle.contains("Blue"))

    val animalQ = GameQuestion.AnimalQuiz(
      targetAnimal = AnimalItem.LION,
      options = listOf(AnimalItem.LION, AnimalItem.CAT, AnimalItem.DOG),
    )
    assertEquals(3, animalQ.options.size)
    assertTrue(animalQ.promptTitle.contains("ROAR!"))

    val fruitQ = GameQuestion.FruitCounting(
      fruit = FruitItem.APPLE,
      targetCount = 4,
      options = listOf(2, 4, 6),
    )
    assertEquals(3, fruitQ.options.size)
    assertTrue(fruitQ.promptTitle.contains("4") || fruitQ.promptTitle.contains("Apples"))
  }
}
