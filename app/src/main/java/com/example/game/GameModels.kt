package com.example.game

import androidx.compose.ui.graphics.Color

/**
 * The three educational game modes available on the Home Screen.
 */
enum class GameMode(val title: String) {
    MATCH_COLOR("Match the Color"),
    GUESS_ANIMAL("Guess the Animal"),
    COUNT_FRUITS("Count the Fruits"),
}

enum class ColorItem(
    val displayName: String,
    val primaryColor: Color,
    val darkBorderColor: Color,
    val tintBackground: Color,
) {
    RED("Red", Color(0xFFFF4D5A), Color(0xFFD92634), Color(0xFFFFEBEE)),
    BLUE("Blue", Color(0xFF2997FF), Color(0xFF006BD6), Color(0xFFE3F2FD)),
    YELLOW("Yellow", Color(0xFFFFD028), Color(0xFFE09F00), Color(0xFFFFF8E1)),
    GREEN("Green", Color(0xFF2ECC71), Color(0xFF1B9E52), Color(0xFFE8F8F0)),
    ORANGE("Orange", Color(0xFFFF8A1F), Color(0xFFD66000), Color(0xFFFFF3E0)),
    PURPLE("Purple", Color(0xFF9B51E0), Color(0xFF6F2AB8), Color(0xFFF3E8FF)),
    PINK("Pink", Color(0xFFFF66B3), Color(0xFFD63384), Color(0xFFFCE4EC)),
    BROWN("Brown", Color(0xFF9C6644), Color(0xFF6F4326), Color(0xFFEFEBE9)),
}

enum class AnimalItem(
    val displayName: String,
    val soundText: String,
    val clueText: String,
    val cardBgColor: Color,
    val accentColor: Color,
) {
    LION(
        displayName = "Lion",
        soundText = "ROAR!",
        clueText = "I am the king of the jungle!",
        cardBgColor = Color(0xFFFFF3CD),
        accentColor = Color(0xFFF59E0B),
    ),
    CAT(
        displayName = "Cat",
        soundText = "MEOW!",
        clueText = "I love to chase yarn and purr!",
        cardBgColor = Color(0xFFFCE7F3),
        accentColor = Color(0xFFEC4899),
    ),
    DOG(
        displayName = "Dog",
        soundText = "WOOF!",
        clueText = "I wag my tail and love to play fetch!",
        cardBgColor = Color(0xFFE0F2FE),
        accentColor = Color(0xFF0284C7),
    ),
    FROG(
        displayName = "Frog",
        soundText = "RIBBIT!",
        clueText = "I am green and hop on lily pads!",
        cardBgColor = Color(0xFFDCFCE7),
        accentColor = Color(0xFF16A34A),
    ),
    DUCK(
        displayName = "Duck",
        soundText = "QUACK!",
        clueText = "I splash and swim in the pond!",
        cardBgColor = Color(0xFFFEF9C3),
        accentColor = Color(0xFFCA8A04),
    ),
    COW(
        displayName = "Cow",
        soundText = "MOO!",
        clueText = "I live on a farm and give fresh milk!",
        cardBgColor = Color(0xFFF1F5F9),
        accentColor = Color(0xFF475569),
    ),
    ELEPHANT(
        displayName = "Elephant",
        soundText = "PAWOO!",
        clueText = "I have big ears and a long trunk!",
        cardBgColor = Color(0xFFE0E7FF),
        accentColor = Color(0xFF4F46E5),
    ),
    MONKEY(
        displayName = "Monkey",
        soundText = "OOH-OOH!",
        clueText = "I swing on trees and love bananas!",
        cardBgColor = Color(0xFFFFEDD5),
        accentColor = Color(0xFFEA580C),
    ),
    OWL(
        displayName = "Owl",
        soundText = "HOOT!",
        clueText = "I stay awake at night in the trees!",
        cardBgColor = Color(0xFFF3E8FF),
        accentColor = Color(0xFF7C3AED),
    ),
    SHEEP(
        displayName = "Sheep",
        soundText = "BAA!",
        clueText = "I have soft, fluffy white wool!",
        cardBgColor = Color(0xFFE6FAF5),
        accentColor = Color(0xFF0D9488),
    ),
}

enum class FruitItem(
    val singularName: String,
    val pluralName: String,
    val cardBgColor: Color,
    val badgeColor: Color,
) {
    APPLE("Apple", "Apples", Color(0xFFFFEBEE), Color(0xFFFF5252)),
    BANANA("Banana", "Bananas", Color(0xFFFFFDE7), Color(0xFFFFC107)),
    ORANGE("Orange", "Oranges", Color(0xFFFFF3E0), Color(0xFFFF9800)),
    STRAWBERRY("Strawberry", "Strawberries", Color(0xFFFCE4EC), Color(0xFFE91E63)),
    GRAPES("Grape", "Grapes", Color(0xFFF3E5F5), Color(0xFF9C27B0)),
    WATERMELON("Watermelon", "Watermelons", Color(0xFFE8F5E9), Color(0xFF4CAF50)),
}

/**
 * Sealed representation of a single question across all 3 game modes.
 * Every question always displays 1 prompt at the top and exactly 3 large visual options below.
 */
sealed interface GameQuestion {
    val promptTitle: String
    val spokenPrompt: String

    data class ColorMatch(
        val targetColor: ColorItem,
        val options: List<ColorItem>,
    ) : GameQuestion {
        override val promptTitle: String = "Tap the ${targetColor.displayName} one!"
        override val spokenPrompt: String = "Find the color ${targetColor.displayName}"
    }

    data class AnimalQuiz(
        val targetAnimal: AnimalItem,
        val options: List<AnimalItem>,
    ) : GameQuestion {
        override val promptTitle: String = "Who says \"${targetAnimal.soundText}\"?"
        override val spokenPrompt: String =
            "${targetAnimal.soundText}. ${targetAnimal.clueText} Who am I?"
    }

    data class FruitCounting(
        val fruit: FruitItem,
        val targetCount: Int,
        val options: List<Int>,
    ) : GameQuestion {
        override val promptTitle: String =
            "How many ${if (targetCount == 1) fruit.singularName else fruit.pluralName}?"
        override val spokenPrompt: String =
            "Count the ${fruit.pluralName}!"
    }
}

sealed interface AnswerFeedback {
    data object Idle : AnswerFeedback
    data class Correct(val earnedStars: Int = 1) : AnswerFeedback
    data class Wrong(val wrongOptionIndex: Int, val attemptId: Int) : AnswerFeedback
}
