package com.atom.cuidat.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = RedPrimary,
    onPrimary = Color.White,
    primaryContainer = RedSoftContainerLight,
    onPrimaryContainer = RedSoftOnContainerLight,
    secondary = RedDark,
    onSecondary = Color.White,
    secondaryContainer = RedSoftContainerLight,
    onSecondaryContainer = RedSoftOnContainerLight,
    tertiary = RedPrimary,
    onTertiary = Color.White,
    background = WhiteBackground,
    onBackground = TextPrimaryLight,
    surface = WhiteSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLow = SurfaceElevatedLight,
    outline = DividerLight,
    error = RedDark,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = RedPrimary,
    onPrimary = Color.White,
    primaryContainer = RedSoftContainerDark,
    onPrimaryContainer = RedSoftOnContainerDark,
    secondary = RedDark,
    onSecondary = Color.White,
    secondaryContainer = RedSoftContainerDark,
    onSecondaryContainer = RedSoftOnContainerDark,
    tertiary = RedPrimary,
    onTertiary = Color.White,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLow = DarkSurfaceElevated,
    outline = DividerDark,
    error = Color(0xFFCF6679),
    onError = Color.Black
)

@Composable
fun CuidaTTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
