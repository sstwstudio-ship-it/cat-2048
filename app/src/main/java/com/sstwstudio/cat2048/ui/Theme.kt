package com.sstwstudio.cat2048.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CatPalette {
    val background = Color(0xFFFDF6EC)
    val board = Color(0xFFD8C3A5)
    val emptyCell = Color(0xFFEAE0D5)
    val ink = Color(0xFF5C3B2E)
    val inkSoft = Color(0xFF8A6A52)
    val card = Color(0xFFFFF8EE)
    val button = Color(0xFFC4844A)
    val buttonText = Color(0xFFFFFBF6)
    val outline = Color(0xFFE4CDB4)
    val locked = Color(0xFFE7DDD2)
    val lockedInk = Color(0xFFB7A89A)
}

private val scheme = lightColorScheme(
    primary = CatPalette.button,
    onPrimary = CatPalette.buttonText,
    secondary = Color(0xFF8C5A3C),
    onSecondary = Color.White,
    background = CatPalette.background,
    onBackground = CatPalette.ink,
    surface = CatPalette.card,
    onSurface = CatPalette.ink,
)

@Composable
fun Cat2048Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}
