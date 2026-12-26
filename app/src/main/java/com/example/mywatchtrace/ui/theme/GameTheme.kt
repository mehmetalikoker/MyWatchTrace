package com.example.mywatchtrace.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Saydam kartlı temalar. [key] ayarlarda ve yedekte saklanır, değiştirilmemelidir.
 * Renk şemasında background saydamdır: arkasında [gameBackground] çizilir.
 * Pencere ve menü yüzeyleri okunurluk için opaktır.
 */
enum class GamePalette(
    val key: String,
    val label: String,
    /** Kenarlık, desen ve ışıklarda kullanılan üç vurgu rengi. */
    internal val accents: List<Color>,
    internal val backdrop: List<Color>,
    internal val colorScheme: ColorScheme
) {
    NEON(
        key = "Game",
        label = "Oyun",
        accents = listOf(Color(0xFF35E0FF), Color(0xFFA259FF), Color(0xFFFF4FA3)),
        backdrop = listOf(Color(0xFF0A0A20), Color(0xFF15103A), Color(0xFF0A1230)),
        colorScheme = gameColorScheme(
            primary = Color(0xFF35E0FF), onPrimary = Color(0xFF00222B),
            primaryContainer = Color(0xFF14507A), onPrimaryContainer = Color(0xFFD3F6FF),
            secondary = Color(0xFFC9A6FF), secondaryContainer = Color(0xFF4A2B8C), onSecondaryContainer = Color(0xFFEBDDFF),
            tertiary = Color(0xFFFF4FA3),
            onSurface = Color(0xFFF1F0FF), onSurfaceVariant = Color(0xFFC5C5E6),
            surface = Color(0xFF12122B), surfaceHigh = Color(0xFF1D1D41), surfaceVariant = Color(0xFF26264F),
            outline = Color(0xFF8583B8), outlineVariant = Color(0xFF55538C)
        )
    ),
    EMERALD(
        key = "GameEmerald",
        label = "Zümrüt",
        accents = listOf(Color(0xFF3DF5A6), Color(0xFF12B5A5), Color(0xFFB6F25C)),
        backdrop = listOf(Color(0xFF04140F), Color(0xFF07281F), Color(0xFF051A1C)),
        colorScheme = gameColorScheme(
            primary = Color(0xFF3DF5A6), onPrimary = Color(0xFF00291A),
            primaryContainer = Color(0xFF0E5C44), onPrimaryContainer = Color(0xFFCFFFE8),
            secondary = Color(0xFF7FE0D3), secondaryContainer = Color(0xFF0F5A55), onSecondaryContainer = Color(0xFFD2FBF5),
            tertiary = Color(0xFFB6F25C),
            onSurface = Color(0xFFECFFF6), onSurfaceVariant = Color(0xFFB9D9CB),
            surface = Color(0xFF0A1F18), surfaceHigh = Color(0xFF123027), surfaceVariant = Color(0xFF1B4135),
            outline = Color(0xFF6FA08D), outlineVariant = Color(0xFF3B6656)
        )
    ),
    GOLD(
        key = "GameGold",
        label = "Altın",
        accents = listOf(Color(0xFFFFD36B), Color(0xFFC98A2B), Color(0xFFFFF0C2)),
        backdrop = listOf(Color(0xFF0D0B08), Color(0xFF1D160B), Color(0xFF100D0A)),
        colorScheme = gameColorScheme(
            primary = Color(0xFFFFD36B), onPrimary = Color(0xFF2E2000),
            primaryContainer = Color(0xFF65490F), onPrimaryContainer = Color(0xFFFFEFC9),
            secondary = Color(0xFFE5C58B), secondaryContainer = Color(0xFF5E4620), onSecondaryContainer = Color(0xFFFFE9C4),
            tertiary = Color(0xFFFFF0C2),
            onSurface = Color(0xFFFFF9EC), onSurfaceVariant = Color(0xFFDCCFB4),
            surface = Color(0xFF19140C), surfaceHigh = Color(0xFF282014), surfaceVariant = Color(0xFF3A2E1B),
            outline = Color(0xFFA48F66), outlineVariant = Color(0xFF66563A)
        )
    ),
    LAVA(
        key = "GameLava",
        label = "Lav",
        accents = listOf(Color(0xFFFF9440), Color(0xFFFF3D3D), Color(0xFFFFC94D)),
        backdrop = listOf(Color(0xFF160606), Color(0xFF2E0B0E), Color(0xFF1A0808)),
        colorScheme = gameColorScheme(
            primary = Color(0xFFFF9F55), onPrimary = Color(0xFF341300),
            primaryContainer = Color(0xFF7A2F12), onPrimaryContainer = Color(0xFFFFE0CC),
            secondary = Color(0xFFFFB4A0), secondaryContainer = Color(0xFF7C2422), onSecondaryContainer = Color(0xFFFFDDD6),
            tertiary = Color(0xFFFFC94D),
            onSurface = Color(0xFFFFF2EE), onSurfaceVariant = Color(0xFFE3C4BC),
            surface = Color(0xFF210E0E), surfaceHigh = Color(0xFF331717), surfaceVariant = Color(0xFF4A2222),
            outline = Color(0xFFB07F76), outlineVariant = Color(0xFF734641)
        )
    );

    companion object {
        fun fromKey(key: String): GamePalette? = entries.find { it.key == key }
    }
}

/** null ise klasik tema kullanılıyordur. */
val LocalGamePalette = staticCompositionLocalOf<GamePalette?> { null }

private fun gameColorScheme(
    primary: Color, onPrimary: Color, primaryContainer: Color, onPrimaryContainer: Color,
    secondary: Color, secondaryContainer: Color, onSecondaryContainer: Color,
    tertiary: Color,
    onSurface: Color, onSurfaceVariant: Color,
    surface: Color, surfaceHigh: Color, surfaceVariant: Color,
    outline: Color, outlineVariant: Color
): ColorScheme = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = primaryContainer,
    onPrimaryContainer = onPrimaryContainer,
    secondary = secondary,
    onSecondary = surface,
    secondaryContainer = secondaryContainer,
    onSecondaryContainer = onSecondaryContainer,
    tertiary = tertiary,
    onTertiary = surface,
    background = Color.Transparent,
    onBackground = onSurface,
    surface = surface,
    onSurface = onSurface,
    surfaceVariant = surfaceVariant,
    onSurfaceVariant = onSurfaceVariant,
    surfaceContainerLowest = surface,
    surfaceContainerLow = surface,
    surfaceContainer = lerp(surface, surfaceHigh, 0.5f),
    surfaceContainerHigh = surfaceHigh,
    surfaceContainerHighest = surfaceVariant,
    outline = outline,
    outlineVariant = outlineVariant,
    error = Color(0xFFFF8A9B),
    onError = Color(0xFF4A0010),
    errorContainer = Color(0xFF8C1D3A),
    onErrorContainer = Color(0xFFFFD9DF)
)

@Composable
@ReadOnlyComposable
fun cardContainerColor(): Color =
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (LocalGamePalette.current != null) 0.5f else 0.85f)

@Composable
fun cardBorder(): BorderStroke? = LocalGamePalette.current?.let { palette ->
    val (first, second, third) = palette.accents
    BorderStroke(
        1.dp,
        Brush.linearGradient(listOf(first.copy(alpha = 0.55f), second.copy(alpha = 0.25f), third.copy(alpha = 0.45f)))
    )
}

/** Saydam kartların altında gölge leke gibi göründüğü için oyun temasında gölge yoktur. */
@Composable
@ReadOnlyComposable
fun cardElevationFor(default: Dp): Dp = if (LocalGamePalette.current != null) 0.dp else default

/** Hareketsiz çizilir, pil tüketmez. */
internal fun Modifier.gameBackground(palette: GamePalette): Modifier = this
    .fillMaxSize()
    .drawWithCache {
        val base = Brush.verticalGradient(palette.backdrop)
        val (first, second, third) = palette.accents
        val glows = listOf(
            Triple(second.copy(alpha = 0.42f), Offset(size.width * 0.95f, size.height * 0.10f), size.width * 0.85f),
            Triple(first.copy(alpha = 0.30f), Offset(0f, size.height * 0.45f), size.width * 0.80f),
            Triple(third.copy(alpha = 0.30f), Offset(size.width, size.height * 0.85f), size.width * 0.80f)
        ).map { (color, center, radius) ->
            Brush.radialGradient(listOf(color, Color.Transparent), center, radius)
        }
        val hexagons = hexagonGrid(size, 34.dp.toPx())
        val hexBrush = Brush.linearGradient(
            listOf(first.copy(alpha = 0.16f), second.copy(alpha = 0.10f), third.copy(alpha = 0.16f))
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
