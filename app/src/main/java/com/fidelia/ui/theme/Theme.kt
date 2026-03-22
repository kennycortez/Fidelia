package com.fidelia.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ── Spacing tokens (8dp grid) ────────────────────────────────────
data class FideliaSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp
)

val LocalSpacing = staticCompositionLocalOf { FideliaSpacing() }

// ── Color schemes ────────────────────────────────────────────────
private val LightColors = lightColorScheme(
    primary            = Brand500,
    onPrimary          = Color.White,
    primaryContainer   = Brand50,
    onPrimaryContainer = Brand600,
    secondary          = Emerald500,
    onSecondary        = Color.White,
    secondaryContainer = Emerald100,
    onSecondaryContainer = Emerald600,
    tertiary           = Amber500,
    onTertiary         = Color.White,
    tertiaryContainer  = Amber100,
    background         = BackgroundLight,
    onBackground       = Gray900,
    surface            = SurfaceLight,
    onSurface          = Gray900,
    surfaceVariant     = SurfaceVariantLight,
    onSurfaceVariant   = Gray500,
    outline            = OutlineLight,
    error              = Red500,
    onError            = Color.White,
    errorContainer     = Red100,
    onErrorContainer   = Red500
)

private val DarkColors = darkColorScheme(
    primary            = Brand400,
    onPrimary          = Color.White,
    primaryContainer   = Brand600,
    onPrimaryContainer = Brand100,
    secondary          = Emerald500,
    onSecondary        = Color.White,
    secondaryContainer = Emerald600,
    onSecondaryContainer = Emerald100,
    tertiary           = Amber500,
    onTertiary         = Gray900,
    tertiaryContainer  = Color(0xFF78350F),
    background         = BackgroundDark,
    onBackground       = Color.White,
    surface            = SurfaceDark,
    onSurface          = Color.White,
    surfaceVariant     = SurfaceVariantDark,
    onSurfaceVariant   = Gray400,
    outline            = Color(0xFF374151),
    error              = Red500,
    onError            = Color.White
)

@Composable
fun FideliaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    CompositionLocalProvider(LocalSpacing provides FideliaSpacing()) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography  = Typography,
            content     = content
        )
    }
}

// Convenience accessor
val MaterialTheme.spacing: FideliaSpacing
    @Composable get() = LocalSpacing.current
