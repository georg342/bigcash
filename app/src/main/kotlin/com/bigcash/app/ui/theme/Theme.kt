package com.bigcash.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bigcash.core.model.ThemeMode

/**
 * Asphalt: instrument-grade ledger surface. Neutral ground, panels cut by one hairline, and exactly
 * four semantic signals. No gradients, no blur, no shadows.
 */
object Asfalto {
    const val Income = 0xFF2ED47A
    const val Expense = 0xFFFF6240
    const val Partial = 0xFFF0B23C
    const val Failed = 0xFF7C8A99
}

/** One resolved mode of the Asphalt world. */
data class AsfaltoColors(
    val ground: Color,
    val panel: Color,
    val raised: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val ink: Color,
    val sub: Color,
    val income: Color,
    val expense: Color,
    val partial: Color,
    val failed: Color,
    val band: Color,
    val isDark: Boolean,
)

val AsfaltoDark = AsfaltoColors(
    ground = Color(0xFF0B0F14),
    panel = Color(0xFF141B23),
    raised = Color(0xFF1A222C),
    hairline = Color(0xFF22303C),
    hairlineStrong = Color(0xFF31404F),
    ink = Color(0xFFE8EDF2),
    sub = Color(0xFF97A3B0),
    income = Color(0xFF2ED47A),
    expense = Color(0xFFFF6240),
    partial = Color(0xFFF0B23C),
    failed = Color(0xFF7C8A99),
    band = Color(0xFF101A20),
    isDark = true,
)

val AsfaltoLight = AsfaltoColors(
    ground = Color(0xFFF4F6F8),
    panel = Color(0xFFFFFFFF),
    raised = Color(0xFFEDF0F3),
    hairline = Color(0xFFE3E7EC),
    hairlineStrong = Color(0xFFCBD2D9),
    ink = Color(0xFF0F1620),
    sub = Color(0xFF5B6672),
    income = Color(0xFF0B7A45),
    expense = Color(0xFFC4361A),
    partial = Color(0xFF8A5A00),
    failed = Color(0xFF66707C),
    band = Color(0xFFEAF1EE),
    isDark = false,
)

/** Measures every screen is laid out on: one rhythm, no per-screen spacing. */
object AsfaltoDims {
    val screenPadding = 16.dp
    val rowMinHeight = 56.dp
    val railWidth = 20.dp
    val cardRadius = 14.dp
    val chipRadius = 8.dp
    val gap = 12.dp
}

/** Monospace carries every amount, timestamp and count; Roboto carries words. */
object AsfaltoType {
    val money = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum",
    )
    val moneyRow = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum",
    )
    val stamp = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    )
    val label = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.6.sp,
    )
}

val LocalAsfalto = staticCompositionLocalOf { AsfaltoDark }

/**
 * Compatibility surface for the screens not yet ported: the same property names the Liquid Glass
 * components read, now resolved from Asphalt. Removed screen by screen.
 */
object GlassColors {
    val Mint = AsfaltoDark.income
    val Periwinkle = Color(0xFF6E8BB5)
    val Pink = Color(0xFFB07C93)
    val Amber = AsfaltoDark.partial
    val Ink = AsfaltoDark.ground
    val DeepInk = AsfaltoDark.panel
    val Mist = AsfaltoDark.raised
    val GlassLight = AsfaltoDark.ink
    val GlassBorder = AsfaltoDark.hairline
    val GlassBorderStrong = AsfaltoDark.hairlineStrong
    val TextPrimaryDark = AsfaltoDark.ink
    val TextSecondaryDark = AsfaltoDark.sub
    val TextPrimaryLight = AsfaltoLight.ink
    val TextSecondaryLight = AsfaltoLight.sub
}

data class GlassTokens(
    val surfaceTint: Color,
    val borderColor: Color,
    val backgroundBrush: Brush,
    val accentGradient: Brush,
    val isDark: Boolean,
)

val LocalGlassTokens = staticCompositionLocalOf {
    GlassTokens(
        surfaceTint = AsfaltoDark.panel,
        borderColor = AsfaltoDark.hairline,
        backgroundBrush = Brush.verticalGradient(listOf(AsfaltoDark.ground, AsfaltoDark.ground)),
        accentGradient = Brush.linearGradient(listOf(AsfaltoDark.income, AsfaltoDark.income)),
        isDark = true,
    )
}

private fun darkScheme(palette: AsfaltoColors) = darkColorScheme(
    primary = palette.ink,
    onPrimary = palette.ground,
    secondary = palette.sub,
    onSecondary = palette.ground,
    tertiary = palette.partial,
    onTertiary = palette.ground,
    background = palette.ground,
    onBackground = palette.ink,
    surface = palette.ground,
    onSurface = palette.ink,
    surfaceVariant = palette.raised,
    onSurfaceVariant = palette.sub,
    outline = palette.hairlineStrong,
    outlineVariant = palette.hairline,
    error = palette.expense,
    onError = palette.ground,
)

private fun lightScheme(palette: AsfaltoColors) = lightColorScheme(
    primary = palette.ink,
    onPrimary = Color.White,
    secondary = palette.sub,
    onSecondary = Color.White,
    tertiary = palette.partial,
    onTertiary = Color.White,
    background = palette.ground,
    onBackground = palette.ink,
    surface = palette.ground,
    onSurface = palette.ink,
    surfaceVariant = palette.raised,
    onSurfaceVariant = palette.sub,
    outline = palette.hairlineStrong,
    outlineVariant = palette.hairline,
    error = palette.expense,
    onError = Color.White,
)

private val AsfaltoTypography = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.6).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 23.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.1.sp),
    labelSmall = AsfaltoType.label,
)

@Composable
fun BigCashTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val palette = if (dark) AsfaltoDark else AsfaltoLight
    val compat = GlassTokens(
        surfaceTint = palette.panel,
        borderColor = palette.hairline,
        backgroundBrush = Brush.verticalGradient(listOf(palette.ground, palette.ground)),
        accentGradient = Brush.linearGradient(listOf(palette.income, palette.income)),
        isDark = palette.isDark,
    )

    CompositionLocalProvider(
        LocalAsfalto provides palette,
        LocalGlassTokens provides compat,
    ) {
        MaterialTheme(
            colorScheme = if (dark) darkScheme(palette) else lightScheme(palette),
            typography = AsfaltoTypography,
            content = content,
        )
    }
}

