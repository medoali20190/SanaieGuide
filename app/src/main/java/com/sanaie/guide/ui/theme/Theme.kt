package com.sanaie.guide.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Proportional spacing & radius scale derived from the Golden Ratio (φ ≈ 1.618).
 * Each step scales by ~1.618x: 4 -> 6 -> 10 -> 16 -> 26 -> 42.
 */
object GoldenRatio {
    const val PHI = 1.618f
    val Xxs = 4.dp
    val Xs = 6.dp
    val Sm = 10.dp
    val Md = 16.dp
    val Lg = 26.dp
    val Xl = 42.dp

    val CardRadius = 16.dp
    val ControlRadius = 10.dp
    val ResultRadius = 16.dp
}

val BrandNavy = Color(0xFF1E3A5F)
val BrandNavyDark = Color(0xFF152A46)
val BrandAmber = Color(0xFFD97706)
val BrandAmberSoft = Color(0xFFFEF3C7)

@Composable
fun topBarContainerColor(): Color =
    if (MaterialTheme.colorScheme.background == Color(0xFF0B0C0E)) Color(0xFF141518)
    else BrandNavy

@Composable
fun topBarContentColor(): Color = Color.White

private val LightColors = lightColorScheme(
    primary = BrandNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3ECF7),
    onPrimaryContainer = BrandNavyDark,
    secondary = BrandAmber,
    onSecondary = Color.White,
    secondaryContainer = BrandAmberSoft,
    onSecondaryContainer = Color(0xFF78350F),
    background = Color(0xFFF4F6F9),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEDF1F5),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF08101C),
    primaryContainer = Color(0xFF141518),
    onPrimaryContainer = Color(0xFFF4F4F5),
    secondary = Color(0xFFF59E0B),
    onSecondary = Color(0xFF1C1100),
    secondaryContainer = Color(0xFF221A0D),
    onSecondaryContainer = Color(0xFFFDE68A),
    background = Color(0xFF0B0C0E),
    onBackground = Color(0xFFF4F4F5),
    surface = Color(0xFF141518),
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF1B1D21),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF26292E),
    error = Color(0xFFF87171),
    onError = Color(0xFF2B0A0A),
    errorContainer = Color(0xFF2A1416),
    onErrorContainer = Color(0xFFFECACA)
)

// High-contrast light surfaces used strictly for input fields & total card so black numbers stay crisp in both modes.
val NumberFieldSurface = Color(0xFFF1F5F9)
val ResultCardSurface = Color(0xFFE3ECF7)
val ResultCardBorder = Color(0xFF93B5DC)
val ResultCardLabel = Color(0xFF334155)
val ResultCardInk = Color(0xFF0F172A)

private val AppTypography = Typography(
    headlineSmall = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, lineHeight = 32.sp),
    titleLarge = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Bold, lineHeight = 28.sp),
    titleMedium = TextStyle(fontSize = 17.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp),
    titleSmall = TextStyle(fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 24.sp),
    bodyLarge = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Normal, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal, lineHeight = 24.sp),
    bodySmall = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Normal, lineHeight = 22.sp),
    labelLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 22.sp),
    labelMedium = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp),
    labelSmall = TextStyle(fontSize = 12.5.sp, fontWeight = FontWeight.Medium, lineHeight = 18.sp)
)

@Composable
fun SanaieGuideTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
