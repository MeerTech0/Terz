/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score

val DefaultThemeColor = Color(0xFFC6F26B)
val SystemThemeColor = Color(0xFFED5564)
val LocalGlassTheme = compositionLocalOf { false }

@Composable
fun MetrolistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    glassTheme: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    // Keep Terz's color as the default; system colors are an explicit palette choice.
    val useSystemDynamicColor = (themeColor == SystemThemeColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)

    // Select the appropriate color scheme generation method
    val baseColorScheme = if (useSystemDynamicColor) {
        // Use standard Material 3 dynamic color functions for system wallpaper colors
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        // Use materialKolor only when a specific seed color is provided
        rememberDynamicColorScheme(
            seedColor = if (themeColor == SystemThemeColor) DefaultThemeColor else themeColor,
            isDark = darkTheme,
            specVersion = ColorSpec.SpecVersion.SPEC_2025,
            style = PaletteStyle.TonalSpot // Keep existing style
        )
    }

    val colorScheme = remember(baseColorScheme, pureBlack, darkTheme, glassTheme) {
        when {
            glassTheme -> baseColorScheme.glass(darkTheme)
            darkTheme && pureBlack -> baseColorScheme.pureBlack(true)
            else -> baseColorScheme
        }
    }

    CompositionLocalProvider(LocalGlassTheme provides glassTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content,
        )
    }
}

private fun ColorScheme.glass(darkTheme: Boolean): ColorScheme {
    val tint = if (darkTheme) Color(0xFF6A8C7A) else Color.White
    val outlineColor = if (darkTheme) Color.White else Color(0xFF1B3C32)
    return copy(
        background = Color.Transparent,
        surface = tint.copy(alpha = if (darkTheme) 0.16f else 0.55f),
        surfaceDim = tint.copy(alpha = if (darkTheme) 0.14f else 0.50f),
        surfaceBright = tint.copy(alpha = if (darkTheme) 0.42f else 0.80f),
        surfaceContainerLowest = tint.copy(alpha = if (darkTheme) 0.07f else 0.34f),
        surfaceContainerLow = tint.copy(alpha = if (darkTheme) 0.16f else 0.50f),
        surfaceContainer = tint.copy(alpha = if (darkTheme) 0.27f else 0.63f),
        surfaceContainerHigh = tint.copy(alpha = if (darkTheme) 0.39f else 0.74f),
        surfaceContainerHighest = tint.copy(alpha = if (darkTheme) 0.52f else 0.86f),
        surfaceVariant = tint.copy(alpha = if (darkTheme) 0.34f else 0.68f),
        primaryContainer = primary.copy(alpha = if (darkTheme) 0.24f else 0.20f),
        secondaryContainer = secondary.copy(alpha = if (darkTheme) 0.24f else 0.20f),
        tertiaryContainer = tertiary.copy(alpha = if (darkTheme) 0.24f else 0.20f),
        outline = outlineColor.copy(alpha = if (darkTheme) 0.40f else 0.28f),
        outlineVariant = outlineColor.copy(alpha = if (darkTheme) 0.20f else 0.14f),
    )
}

@Composable
fun GlassBackdrop(darkTheme: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val backdrop = if (darkTheme) {
            listOf(Color(0xFF0B1118), Color(0xFF162522), Color(0xFF0B1018))
        } else {
            listOf(Color(0xFFF3F8F3), Color(0xFFE4F0EA), Color(0xFFE8EAF5))
        }
        drawRect(brush = Brush.verticalGradient(backdrop))

        val upperCenter = Offset(size.width * 0.83f, size.height * 0.18f)
        val upperRadius = size.maxDimension * 0.65f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF9EF054).copy(alpha = if (darkTheme) 0.24f else 0.20f), Color.Transparent),
                center = upperCenter,
                radius = upperRadius,
            ),
            radius = upperRadius,
            center = upperCenter,
        )

        val lowerCenter = Offset(size.width * 0.12f, size.height * 0.87f)
        val lowerRadius = size.maxDimension * 0.58f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFAAA0FF).copy(alpha = if (darkTheme) 0.22f else 0.16f), Color.Transparent),
                center = lowerCenter,
                radius = lowerRadius,
            ),
            radius = lowerRadius,
            center = lowerCenter,
        )
    }
}

fun Bitmap.extractThemeColor(): Color = Color(
    Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .rankedColors(1, DefaultThemeColor.toArgb())
        .first()
)

internal fun Palette.rankedColors(
    desiredColorCount: Int,
    fallbackColor: Int,
): List<Int> = Score.score(
    swatches.associate { it.rgb to it.population },
    desiredColorCount,
    fallbackColor,
    true,
)

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
