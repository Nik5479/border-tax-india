package com.bordertax.india.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// BorderTax India mockup colours: navy header, orange CTA, white cards.
val Navy = Color(0xFF0A1F44)
val NavyDark = Color(0xFF071733)
val TileNavy = Color(0xFF16294D)
val Orange = Color(0xFFFF8A00)
val OrangeDark = Color(0xFFF07A00)
val BgLight = Color(0xFFF2F5FA)
val CardWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF111827)
val TextGrey = Color(0xFF6B7280)
val Green = Color(0xFF16A34A)
val Red = Color(0xFFDC2626)
val AmberBg = Color(0xFFFFF7E6)
val AmberText = Color(0xFF92400E)

private val LightColors = lightColorScheme(
    primary = Navy,
    secondary = Orange,
    background = BgLight,
    surface = CardWhite,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun BorderTaxTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
