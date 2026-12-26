package com.example.mywatchtrace.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

const val THEME_GAME = "Game"

val LocalGameTheme = staticCompositionLocalOf { false }

private val NeonCyan = Color(0xFF35E0FF)
private val NeonPurple = Color(0xFFA259FF)
private val NeonPink = Color(0xFFFF4FA3)

/** background saydamdır: arkasında [gameBackground] çizilir. Pencere ve menü yüzeyleri okunurluk için opaktır. */
internal val GameColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Color(0xFF00222B),
    primaryContainer = Color(0xFF14507A),
    onPrimaryContainer = Color(0xFFD3F6FF),
    secondary = Color(0xFFC9A6FF),
    onSecondary = Color(0xFF2B0B57),
    secondaryContainer = Color(0xFF4A2B8C),
    onSecondaryContainer = Color(0xFFEBDDFF),
    tertiary = NeonPink,
    onTertiary = Color(0xFF3D0020),
    background = Color.Transparent,
    onBackground = Color(0xFFF1F0FF),
    surface = Color(0xFF12122B),
    onSurface = Color(0xFFF1F0FF),
    surfaceVariant = Color(0xFF26264F),
    onSurfaceVariant = Color(0xFFC5C5E6),
    surfaceContainerLowest = Color(0xFF0B0B1E),
    surfaceContainerLow = Color(0xFF14142F),
    surfaceContainer = Color(0xFF181837),
    surfaceContainerHigh = Color(0xFF1D1D41),
    surfaceContainerHighest = Color(0xFF26264F),
    outline = Color(0xFF8583B8),
    outlineVariant = Color(0xFF55538C),
    error = Color(0xFFFF8A9B),
    onError = Color(0xFF4A0010),
    errorContainer = Color(0xFF8C1D3A),
    onErrorContainer = Color(0xFFFFD9DF)
)

@Composable
@ReadOnlyComposable
fun cardContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (LocalGameTheme.current) 0.5f else 0.85f)

@Composable
fun cardBorder(): BorderStroke? = if (LocalGameTheme.current) {
    BorderStroke(
        1.dp,
        Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.55f), NeonPurple.copy(alpha = 0.25f), NeonPink.copy(alpha = 0.45f)))
    )
} else {
    null
}

/** Saydam kartların altında gölge leke gibi göründüğü için oyun temasında gölge yoktur. */
@Composable
@ReadOnlyComposable
fun cardElevationFor(default: Dp): Dp = if (LocalGameTheme.current) 0.dp else default

/** Hareketsiz çizilir, pil tüketmez. */
internal fun Modifier.gameBackground(): Modifier = this
    .fillMaxSize()
    .drawWithCache {
        val base = Brush.verticalGradient(listOf(Color(0xFF0A0A20), Color(0xFF15103A), Color(0xFF0A1230)))
        val glows = listOf(
            Triple(NeonPurple.copy(alpha = 0.42f), Offset(size.width * 0.95f, size.height * 0.10f), size.width * 0.85f),
            Triple(NeonCyan.copy(alpha = 0.30f), Offset(0f, size.height * 0.45f), size.width * 0.80f),
            Triple(NeonPink.copy(alpha = 0.30f), Offset(size.width, size.height * 0.85f), size.width * 0.80f)
        ).map { (color, center, radius) ->
            Brush.radialGradient(listOf(color, Color.Transparent), center, radius)
        }
        val hexagons = hexagonGrid(size, 34.dp.toPx())
        val hexBrush = Brush.linearGradient(
            listOf(NeonCyan.copy(alpha = 0.16f), NeonPurple.copy(alpha = 0.10f), NeonPink.copy(alpha = 0.16f))
        )
        val random = Random(7)
        val stars = List(45) {
            Triple(
                Offset(random.nextFloat() * size.width, random.nextFloat() * size.height),
                (0.6f + random.nextFloat() * 1.2f).dp.toPx(),
                0.25f + random.nextFloat() * 0.45f
            )
        }
        val line = Stroke(1.dp.toPx())
        onDrawBehind {
            drawRect(base)
            glows.forEach { drawRect(it) }
            drawPath(hexagons, hexBrush, style = line)
            stars.forEach { (center, radius, alpha) -> drawCircle(Color.White, radius, center, alpha) }
        }
    }

private fun hexagonGrid(size: Size, radius: Float): Path = Path().apply {
    val stepX = radius * sqrt(3f)
    val stepY = radius * 1.5f
    var row = 0
    while (row * stepY < size.height + radius) {
        var x = if (row % 2 == 0) 0f else stepX / 2
        while (x < size.width + stepX) {
            for (corner in 0..5) {
                val angle = Math.toRadians(60.0 * corner - 90.0)
                val px = x + radius * cos(angle).toFloat()
                val py = row * stepY + radius * sin(angle).toFloat()
                if (corner == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
            x += stepX
        }
        row++
    }
}
