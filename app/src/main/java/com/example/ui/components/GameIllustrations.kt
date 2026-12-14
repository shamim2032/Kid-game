package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.game.AnimalItem
import com.example.game.ColorItem
import com.example.game.FruitItem
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom cartoon illustrations drawn cleanly with Compose Canvas so every game mode compiles
 * immediately with zero missing asset errors.
 *
 * ============================================================================
 * HOW TO REPLACE WITH YOUR OWN CUSTOM .PNG CARTOON IMAGES:
 * ============================================================================
 * 1. Place your custom .png images in:
 *      app/src/main/res/drawable/
 *    Example filenames (lowercase letters, digits, underscores only):
 *      - app/src/main/res/drawable/animal_lion.png
 *      - app/src/main/res/drawable/animal_cat.png
 *      - app/src/main/res/drawable/fruit_apple.png
 *      - app/src/main/res/drawable/fruit_banana.png
 * 2. In the Composables below, replace the Canvas block with:
 *      Image(
 *          painter = painterResource(id = R.drawable.animal_lion),
 *          contentDescription = animal.displayName,
 *          modifier = modifier,
 *          contentScale = ContentScale.Fit
 *      )
 * ============================================================================
 */

@Composable
fun CuteColorCharacter(
    colorItem: ColorItem,
    modifier: Modifier = Modifier.size(110.dp),
    showFace: Boolean = true,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.42f

        // Soft drop shadow
        drawCircle(
            color = colorItem.darkBorderColor.copy(alpha = 0.25f),
            radius = r * 1.03f,
            center = Offset(cx, cy + r * 0.1f),
        )

        // Cute paint-blob / scalloped circle shape
        val blobPath = Path().apply {
            val lobes = 8
            val steps = 72
            for (i in 0..steps) {
                val angle = (i.toFloat() / steps) * (2f * Math.PI.toFloat())
                val wobble = 1f + 0.08f * cos(lobes * angle)
                val px = cx + r * wobble * cos(angle)
                val py = cy + r * wobble * sin(angle)
                if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(path = blobPath, color = colorItem.primaryColor)
        drawPath(
            path = blobPath,
            color = colorItem.darkBorderColor,
            style = Stroke(width = r * 0.1f, join = StrokeJoin.Round),
        )

        // Glossy top-left shine
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = r * 0.18f,
            center = Offset(cx - r * 0.36f, cy - r * 0.36f),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.35f),
            radius = r * 0.08f,
            center = Offset(cx - r * 0.16f, cy - r * 0.50f),
        )

        if (showFace) {
            val eyeColor = if (colorItem == ColorItem.BROWN) Color(0xFF2B1810) else Color(0xFF1E293B)
            // Eyes
            drawCircle(eyeColor, radius = r * 0.10f, center = Offset(cx - r * 0.26f, cy - r * 0.06f))
            drawCircle(eyeColor, radius = r * 0.10f, center = Offset(cx + r * 0.26f, cy - r * 0.06f))
            // Eye sparkles
            drawCircle(Color.White, radius = r * 0.038f, center = Offset(cx - r * 0.29f, cy - r * 0.10f))
            drawCircle(Color.White, radius = r * 0.038f, center = Offset(cx + r * 0.23f, cy - r * 0.10f))
            // Rosy cheeks
            drawCircle(
                color = Color(0xFFFF8FA3).copy(alpha = 0.55f),
                radius = r * 0.11f,
                center = Offset(cx - r * 0.42f, cy + r * 0.14f),
            )
            drawCircle(
                color = Color(0xFFFF8FA3).copy(alpha = 0.55f),
                radius = r * 0.11f,
                center = Offset(cx + r * 0.42f, cy + r * 0.14f),
            )
            // Happy smile arc
            drawArc(
                color = eyeColor,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.22f, cy - r * 0.02f),
                size = Size(r * 0.44f, r * 0.32f),
                style = Stroke(width = r * 0.08f, cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
fun CartoonAnimalIllustration(
    animal: AnimalItem,
    modifier: Modifier = Modifier.size(92.dp),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.38f

        when (animal) {
            AnimalItem.LION -> drawLion(cx, cy, r)
            AnimalItem.CAT -> drawCat(cx, cy, r)
            AnimalItem.DOG -> drawDog(cx, cy, r)
            AnimalItem.FROG -> drawFrog(cx, cy, r)
            AnimalItem.DUCK -> drawDuck(cx, cy, r)
            AnimalItem.COW -> drawCow(cx, cy, r)
            AnimalItem.ELEPHANT -> drawElephant(cx, cy, r)
            AnimalItem.MONKEY -> drawMonkey(cx, cy, r)
            AnimalItem.OWL -> drawOwl(cx, cy, r)
            AnimalItem.SHEEP -> drawSheep(cx, cy, r)
        }
    }
}

private fun DrawScope.drawCuteEyesAndSmile(
    cx: Float,
    cy: Float,
    r: Float,
    eyeOffsetX: Float = 0.32f,
    eyeOffsetY: Float = -0.08f,
    smileY: Float = 0.12f,
) {
    val ink = Color(0xFF1E293B)
    drawCircle(ink, radius = r * 0.11f, center = Offset(cx - r * eyeOffsetX, cy + r * eyeOffsetY))
    drawCircle(ink, radius = r * 0.11f, center = Offset(cx + r * eyeOffsetX, cy + r * eyeOffsetY))
    drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx - r * (eyeOffsetX + 0.03f), cy + r * (eyeOffsetY - 0.04f)))
    drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx + r * (eyeOffsetX - 0.03f), cy + r * (eyeOffsetY - 0.04f)))
    drawArc(
        color = ink,
        startAngle = 15f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.22f, cy + r * smileY),
        size = Size(r * 0.44f, r * 0.26f),
        style = Stroke(width = r * 0.08f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawLion(cx: Float, cy: Float, r: Float) {
    // Fluffy orange mane
    val maneColor = Color(0xFFEA580C)
    for (i in 0 until 12) {
        val a = (i / 12f) * 2f * Math.PI.toFloat()
        drawCircle(maneColor, radius = r * 0.36f, center = Offset(cx + r * 0.85f * cos(a), cy + r * 0.85f * sin(a)))
    }
    // Ears
    drawCircle(Color(0xFFFBBF24), radius = r * 0.28f, center = Offset(cx - r * 0.72f, cy - r * 0.68f))
    drawCircle(Color(0xFFFBBF24), radius = r * 0.28f, center = Offset(cx + r * 0.72f, cy - r * 0.68f))
    // Golden face
    drawCircle(Color(0xFFFCD34D), radius = r * 0.90f, center = Offset(cx, cy))
    // Snout
    drawOval(Color(0xFFFEF3C7), topLeft = Offset(cx - r * 0.34f, cy + r * 0.06f), size = Size(r * 0.68f, r * 0.44f))
    drawCuteEyesAndSmile(cx, cy, r, smileY = 0.16f)
    // Little triangle nose
    drawCircle(Color(0xFF9A3412), radius = r * 0.11f, center = Offset(cx, cy + r * 0.10f))
}

private fun DrawScope.drawCat(cx: Float, cy: Float, r: Float) {
    val fur = Color(0xFFFF85A1)
    val innerEar = Color(0xFFFFC2D1)
    // Pointed ears
    val leftEar = Path().apply {
        moveTo(cx - r * 0.85f, cy - r * 0.15f)
        lineTo(cx - r * 0.78f, cy - r * 1.08f)
        lineTo(cx - r * 0.18f, cy - r * 0.70f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + r * 0.85f, cy - r * 0.15f)
        lineTo(cx + r * 0.78f, cy - r * 1.08f)
        lineTo(cx + r * 0.18f, cy - r * 0.70f)
        close()
    }
    drawPath(leftEar, fur)
    drawPath(rightEar, fur)
    drawCircle(innerEar, radius = r * 0.16f, center = Offset(cx - r * 0.56f, cy - r * 0.68f))
    drawCircle(innerEar, radius = r * 0.16f, center = Offset(cx + r * 0.56f, cy - r * 0.68f))
    // Face
    drawCircle(fur, radius = r * 0.92f, center = Offset(cx, cy + r * 0.05f))
    drawCircle(Color(0xFFFFE5EC), radius = r * 0.35f, center = Offset(cx, cy + r * 0.32f))
    drawCuteEyesAndSmile(cx, cy + r * 0.04f, r, smileY = 0.18f)
    drawCircle(Color(0xFFDB2777), radius = r * 0.10f, center = Offset(cx, cy + r * 0.12f))
    // Whiskers
    val whiskerColor = Color(0xFF831843)
    drawLine(whiskerColor, Offset(cx - r * 0.45f, cy + r * 0.14f), Offset(cx - r * 0.98f, cy + r * 0.05f), strokeWidth = r * 0.05f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(cx - r * 0.45f, cy + r * 0.25f), Offset(cx - r * 0.98f, cy + r * 0.32f), strokeWidth = r * 0.05f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(cx + r * 0.45f, cy + r * 0.14f), Offset(cx + r * 0.98f, cy + r * 0.05f), strokeWidth = r * 0.05f, cap = StrokeCap.Round)
    drawLine(whiskerColor, Offset(cx + r * 0.45f, cy + r * 0.25f), Offset(cx + r * 0.98f, cy + r * 0.32f), strokeWidth = r * 0.05f, cap = StrokeCap.Round)
}

private fun DrawScope.drawDog(cx: Float, cy: Float, r: Float) {
    val earColor = Color(0xFF8D5524)
    val fur = Color(0xFFD99B66)
    // Floppy ears
    drawOval(earColor, topLeft = Offset(cx - r * 1.18f, cy - r * 0.50f), size = Size(r * 0.52f, r * 1.05f))
    drawOval(earColor, topLeft = Offset(cx + r * 0.66f, cy - r * 0.50f), size = Size(r * 0.52f, r * 1.05f))
    // Face
    drawCircle(fur, radius = r * 0.90f, center = Offset(cx, cy))
    // Snout patch
    drawOval(Color(0xFFFFF3E0), topLeft = Offset(cx - r * 0.40f, cy + r * 0.04f), size = Size(r * 0.80f, r * 0.55f))
    drawCuteEyesAndSmile(cx, cy, r, smileY = 0.20f)
    // Big puppy nose
    drawOval(Color(0xFF1E293B), topLeft = Offset(cx - r * 0.16f, cy + r * 0.02f), size = Size(r * 0.32f, r * 0.22f))
}

private fun DrawScope.drawFrog(cx: Float, cy: Float, r: Float) {
    val green = Color(0xFF4ADE80)
    val darkGreen = Color(0xFF16A34A)
    // Pop-up eyes on top
    drawCircle(green, radius = r * 0.36f, center = Offset(cx - r * 0.50f, cy - r * 0.66f))
    drawCircle(green, radius = r * 0.36f, center = Offset(cx + r * 0.50f, cy - r * 0.66f))
    drawCircle(Color.White, radius = r * 0.24f, center = Offset(cx - r * 0.50f, cy - r * 0.66f))
    drawCircle(Color.White, radius = r * 0.24f, center = Offset(cx + r * 0.50f, cy - r * 0.66f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.13f, center = Offset(cx - r * 0.50f, cy - r * 0.66f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.13f, center = Offset(cx + r * 0.50f, cy - r * 0.66f))
    // Wide oval frog head
    drawOval(green, topLeft = Offset(cx - r * 1.02f, cy - r * 0.52f), size = Size(r * 2.04f, r * 1.42f))
    // Cheeks
    drawCircle(Color(0xFFFDA4AF), radius = r * 0.16f, center = Offset(cx - r * 0.62f, cy + r * 0.16f))
    drawCircle(Color(0xFFFDA4AF), radius = r * 0.16f, center = Offset(cx + r * 0.62f, cy + r * 0.16f))
    // Big happy grin
    drawArc(
        color = darkGreen,
        startAngle = 12f,
        sweepAngle = 156f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.54f, cy - r * 0.06f),
        size = Size(r * 1.08f, r * 0.56f),
        style = Stroke(width = r * 0.09f, cap = StrokeCap.Round),
    )
}

private fun DrawScope.drawDuck(cx: Float, cy: Float, r: Float) {
    val yellow = Color(0xFFFACC15)
    // Little top feather tuft
    drawCircle(yellow, radius = r * 0.20f, center = Offset(cx, cy - r * 0.94f))
    // Head
    drawCircle(yellow, radius = r * 0.90f, center = Offset(cx, cy))
    // Eyes
    drawCircle(Color(0xFF1E293B), radius = r * 0.11f, center = Offset(cx - r * 0.34f, cy - r * 0.18f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.11f, center = Offset(cx + r * 0.34f, cy - r * 0.18f))
    drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx - r * 0.37f, cy - r * 0.22f))
    drawCircle(Color.White, radius = r * 0.04f, center = Offset(cx + r * 0.31f, cy - r * 0.22f))
    // Orange duck beak
    drawOval(Color(0xFFF97316), topLeft = Offset(cx - r * 0.42f, cy + r * 0.05f), size = Size(r * 0.84f, r * 0.42f))
    drawLine(Color(0xFFC2410C), Offset(cx - r * 0.30f, cy + r * 0.25f), Offset(cx + r * 0.30f, cy + r * 0.25f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
}

private fun DrawScope.drawCow(cx: Float, cy: Float, r: Float) {
    // Horns & ears
    drawCircle(Color(0xFFCBD5E1), radius = r * 0.18f, center = Offset(cx - r * 0.56f, cy - r * 0.86f))
    drawCircle(Color(0xFFCBD5E1), radius = r * 0.18f, center = Offset(cx + r * 0.56f, cy - r * 0.86f))
    drawOval(Color(0xFF334155), topLeft = Offset(cx - r * 1.15f, cy - r * 0.62f), size = Size(r * 0.46f, r * 0.30f))
    drawOval(Color(0xFF334155), topLeft = Offset(cx + r * 0.69f, cy - r * 0.62f), size = Size(r * 0.46f, r * 0.30f))
    // White face with black spot
    drawCircle(Color.White, radius = r * 0.90f, center = Offset(cx, cy))
    drawCircle(Color(0xFF334155), radius = r * 0.90f, center = Offset(cx, cy), style = Stroke(width = r * 0.07f))
    drawCircle(Color(0xFF334155), radius = r * 0.32f, center = Offset(cx - r * 0.38f, cy - r * 0.42f))
    // Big pink snout
    drawOval(Color(0xFFFBCFE8), topLeft = Offset(cx - r * 0.58f, cy + r * 0.08f), size = Size(r * 1.16f, r * 0.62f))
    drawCircle(Color(0xFFDB2777), radius = r * 0.08f, center = Offset(cx - r * 0.24f, cy + r * 0.30f))
    drawCircle(Color(0xFFDB2777), radius = r * 0.08f, center = Offset(cx + r * 0.24f, cy + r * 0.30f))
    drawCuteEyesAndSmile(cx, cy - r * 0.06f, r, eyeOffsetY = -0.14f, smileY = 0.44f)
}

private fun DrawScope.drawElephant(cx: Float, cy: Float, r: Float) {
    val grey = Color(0xFF94A3B8)
    val pink = Color(0xFFFDA4AF)
    // Giant ears
    drawOval(grey, topLeft = Offset(cx - r * 1.32f, cy - r * 0.62f), size = Size(r * 0.72f, r * 1.15f))
    drawOval(grey, topLeft = Offset(cx + r * 0.60f, cy - r * 0.62f), size = Size(r * 0.72f, r * 1.15f))
    drawOval(pink, topLeft = Offset(cx - r * 1.18f, cy - r * 0.44f), size = Size(r * 0.46f, r * 0.80f))
    drawOval(pink, topLeft = Offset(cx + r * 0.72f, cy - r * 0.44f), size = Size(r * 0.46f, r * 0.80f))
    // Head
    drawCircle(grey, radius = r * 0.84f, center = Offset(cx, cy - r * 0.04f))
    // Eyes
    drawCircle(Color(0xFF1E293B), radius = r * 0.10f, center = Offset(cx - r * 0.32f, cy - r * 0.22f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.10f, center = Offset(cx + r * 0.32f, cy - r * 0.22f))
    // Curved cute trunk
    val trunk = Path().apply {
        moveTo(cx, cy - r * 0.02f)
        cubicTo(cx, cy + r * 0.55f, cx + r * 0.45f, cy + r * 0.85f, cx + r * 0.55f, cy + r * 0.45f)
    }
    drawPath(trunk, color = grey, style = Stroke(width = r * 0.32f, cap = StrokeCap.Round))
}

private fun DrawScope.drawMonkey(cx: Float, cy: Float, r: Float) {
    val brown = Color(0xFF92400E)
    val tan = Color(0xFFFDE68A)
    // Big round ears
    drawCircle(brown, radius = r * 0.34f, center = Offset(cx - r * 0.90f, cy - r * 0.08f))
    drawCircle(brown, radius = r * 0.34f, center = Offset(cx + r * 0.90f, cy - r * 0.08f))
    drawCircle(tan, radius = r * 0.20f, center = Offset(cx - r * 0.90f, cy - r * 0.08f))
    drawCircle(tan, radius = r * 0.20f, center = Offset(cx + r * 0.90f, cy - r * 0.08f))
    // Head
    drawCircle(brown, radius = r * 0.88f, center = Offset(cx, cy))
    // Tan heart-like mask
    drawCircle(tan, radius = r * 0.38f, center = Offset(cx - r * 0.24f, cy - r * 0.14f))
    drawCircle(tan, radius = r * 0.38f, center = Offset(cx + r * 0.24f, cy - r * 0.14f))
    drawOval(tan, topLeft = Offset(cx - r * 0.58f, cy - r * 0.02f), size = Size(r * 1.16f, r * 0.72f))
    drawCuteEyesAndSmile(cx, cy, r, smileY = 0.22f)
}

private fun DrawScope.drawOwl(cx: Float, cy: Float, r: Float) {
    val purple = Color(0xFF7C3AED)
    val cream = Color(0xFFEDE9FE)
    // Ear tufts
    val lTuft = Path().apply {
        moveTo(cx - r * 0.78f, cy - r * 0.35f)
        lineTo(cx - r * 0.85f, cy - r * 1.02f)
        lineTo(cx - r * 0.25f, cy - r * 0.75f)
        close()
    }
    val rTuft = Path().apply {
        moveTo(cx + r * 0.78f, cy - r * 0.35f)
        lineTo(cx + r * 0.85f, cy - r * 1.02f)
        lineTo(cx + r * 0.25f, cy - r * 0.75f)
        close()
    }
    drawPath(lTuft, purple)
    drawPath(rTuft, purple)
    // Body/head
    drawCircle(purple, radius = r * 0.90f, center = Offset(cx, cy))
    // Big owl eyes
    drawCircle(cream, radius = r * 0.36f, center = Offset(cx - r * 0.34f, cy - r * 0.12f))
    drawCircle(cream, radius = r * 0.36f, center = Offset(cx + r * 0.34f, cy - r * 0.12f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.16f, center = Offset(cx - r * 0.34f, cy - r * 0.12f))
    drawCircle(Color(0xFF1E293B), radius = r * 0.16f, center = Offset(cx + r * 0.34f, cy - r * 0.12f))
    drawCircle(Color.White, radius = r * 0.06f, center = Offset(cx - r * 0.38f, cy - r * 0.17f))
    drawCircle(Color.White, radius = r * 0.06f, center = Offset(cx + r * 0.30f, cy - r * 0.17f))
    // Orange beak
    val beak = Path().apply {
        moveTo(cx - r * 0.18f, cy + r * 0.06f)
        lineTo(cx + r * 0.18f, cy + r * 0.06f)
        lineTo(cx, cy + r * 0.34f)
        close()
    }
    drawPath(beak, Color(0xFFF59E0B))
}

private fun DrawScope.drawSheep(cx: Float, cy: Float, r: Float) {
    val wool = Color.White
    val outline = Color(0xFFCBD5E1)
    // Ears
    drawOval(Color(0xFF475569), topLeft = Offset(cx - r * 1.10f, cy - r * 0.24f), size = Size(r * 0.44f, r * 0.26f))
    drawOval(Color(0xFF475569), topLeft = Offset(cx + r * 0.66f, cy - r * 0.24f), size = Size(r * 0.44f, r * 0.26f))
    // Fluffy wool cloud puffs
    for (i in 0 until 8) {
        val a = (i / 8f) * 2f * Math.PI.toFloat()
        drawCircle(outline, radius = r * 0.44f, center = Offset(cx + r * 0.62f * cos(a), cy + r * 0.62f * sin(a)))
    }
    for (i in 0 until 8) {
        val a = (i / 8f) * 2f * Math.PI.toFloat()
        drawCircle(wool, radius = r * 0.40f, center = Offset(cx + r * 0.62f * cos(a), cy + r * 0.62f * sin(a)))
    }
    // Inner face
    drawOval(Color(0xFFFFE4C4), topLeft = Offset(cx - r * 0.56f, cy - r * 0.42f), size = Size(r * 1.12f, r * 0.96f))
    // Top wool puff
    drawCircle(wool, radius = r * 0.34f, center = Offset(cx, cy - r * 0.58f))
    drawCuteEyesAndSmile(cx, cy + r * 0.06f, r * 0.85f, smileY = 0.20f)
}

@Composable
fun CartoonFruitIllustration(
    fruit: FruitItem,
    modifier: Modifier = Modifier.size(64.dp),
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.38f

        when (fruit) {
            FruitItem.APPLE -> {
                // Stem & green leaf
                drawLine(Color(0xFF78350F), Offset(cx, cy - r * 0.72f), Offset(cx + r * 0.08f, cy - r * 1.10f), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
                drawOval(Color(0xFF22C55E), topLeft = Offset(cx + r * 0.05f, cy - r * 1.12f), size = Size(r * 0.52f, r * 0.28f))
                // Plump red apple body
                drawCircle(Color(0xFFEF4444), radius = r * 0.76f, center = Offset(cx - r * 0.22f, cy + r * 0.08f))
                drawCircle(Color(0xFFEF4444), radius = r * 0.76f, center = Offset(cx + r * 0.22f, cy + r * 0.08f))
                drawCircle(Color.White.copy(alpha = 0.40f), radius = r * 0.16f, center = Offset(cx - r * 0.42f, cy - r * 0.22f))
                drawCuteEyesAndSmile(cx, cy + r * 0.10f, r * 0.72f, smileY = 0.16f)
            }

            FruitItem.BANANA -> {
                val bananaPath = Path().apply {
                    moveTo(cx - r * 0.65f, cy - r * 0.70f)
                    quadraticTo(cx + r * 0.95f, cy - r * 0.15f, cx - r * 0.55f, cy + r * 0.85f)
                    quadraticTo(cx + r * 0.20f, cy + r * 0.05f, cx - r * 0.65f, cy - r * 0.70f)
                    close()
                }
                drawPath(bananaPath, Color(0xFFFACC15))
                drawPath(bananaPath, Color(0xFFCA8A04), style = Stroke(width = r * 0.08f, join = StrokeJoin.Round))
                // Stem tip
                drawCircle(Color(0xFF78350F), radius = r * 0.10f, center = Offset(cx - r * 0.65f, cy - r * 0.70f))
            }

            FruitItem.ORANGE -> {
                drawOval(Color(0xFF22C55E), topLeft = Offset(cx, cy - r * 1.10f), size = Size(r * 0.48f, r * 0.26f))
                drawCircle(Color(0xFFFF8C00), radius = r * 0.86f, center = Offset(cx, cy + r * 0.06f))
                drawCircle(Color(0xFFE65100), radius = r * 0.86f, center = Offset(cx, cy + r * 0.06f), style = Stroke(width = r * 0.07f))
                drawCircle(Color.White.copy(alpha = 0.35f), radius = r * 0.18f, center = Offset(cx - r * 0.36f, cy - r * 0.28f))
                drawCuteEyesAndSmile(cx, cy + r * 0.08f, r * 0.76f, smileY = 0.16f)
            }

            FruitItem.STRAWBERRY -> {
                // Green crown leaves
                drawOval(Color(0xFF16A34A), topLeft = Offset(cx - r * 0.50f, cy - r * 0.98f), size = Size(r * 1.00f, r * 0.34f))
                val berry = Path().apply {
                    moveTo(cx - r * 0.78f, cy - r * 0.45f)
                    cubicTo(cx - r * 0.88f, cy + r * 0.35f, cx - r * 0.22f, cy + r * 0.95f, cx, cy + r * 0.95f)
                    cubicTo(cx + r * 0.22f, cy + r * 0.95f, cx + r * 0.88f, cy + r * 0.35f, cx + r * 0.78f, cy - r * 0.45f)
                    quadraticTo(cx, cy - r * 0.78f, cx - r * 0.78f, cy - r * 0.45f)
                    close()
                }
                drawPath(berry, Color(0xFFF43F5E))
                // Yellow seeds
                drawCircle(Color(0xFFFEF08A), radius = r * 0.06f, center = Offset(cx - r * 0.35f, cy - r * 0.18f))
                drawCircle(Color(0xFFFEF08A), radius = r * 0.06f, center = Offset(cx + r * 0.35f, cy - r * 0.18f))
                drawCircle(Color(0xFFFEF08A), radius = r * 0.06f, center = Offset(cx, cy + r * 0.55f))
                drawCuteEyesAndSmile(cx, cy + r * 0.12f, r * 0.65f, smileY = 0.16f)
            }

            FruitItem.GRAPES -> {
                drawLine(Color(0xFF78350F), Offset(cx, cy - r * 0.72f), Offset(cx, cy - r * 1.08f), strokeWidth = r * 0.12f, cap = StrokeCap.Round)
                drawOval(Color(0xFF22C55E), topLeft = Offset(cx + r * 0.02f, cy - r * 1.06f), size = Size(r * 0.45f, r * 0.24f))
                val grape = Color(0xFF9333EA)
                val positions = listOf(
                    Offset(cx - r * 0.35f, cy - r * 0.32f),
                    Offset(cx + r * 0.35f, cy - r * 0.32f),
                    Offset(cx, cy - r * 0.32f),
                    Offset(cx - r * 0.22f, cy + r * 0.12f),
                    Offset(cx + r * 0.22f, cy + r * 0.12f),
                    Offset(cx, cy + r * 0.56f),
                )
                positions.forEach { pos ->
                    drawCircle(grape, radius = r * 0.32f, center = pos)
                    drawCircle(Color(0xFF6B21A8), radius = r * 0.32f, center = pos, style = Stroke(width = r * 0.05f))
                    drawCircle(Color.White.copy(alpha = 0.35f), radius = r * 0.08f, center = Offset(pos.x - r * 0.10f, pos.y - r * 0.10f))
                }
            }

            FruitItem.WATERMELON -> {
                // Green rind + red slice wedge
                drawArc(
                    color = Color(0xFF16A34A),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - r * 0.96f, cy - r * 0.46f),
                    size = Size(r * 1.92f, r * 1.66f),
                )
                drawArc(
                    color = Color(0xFFFF4D6D),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - r * 0.80f, cy - r * 0.42f),
                    size = Size(r * 1.60f, r * 1.38f),
                )
                drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx - r * 0.32f, cy + r * 0.06f))
                drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx + r * 0.32f, cy + r * 0.06f))
                drawCircle(Color(0xFF1E293B), radius = r * 0.06f, center = Offset(cx, cy + r * 0.30f))
            }
        }
    }
}
