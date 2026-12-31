package com.myweek.planner.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.myweek.planner.data.model.AppLanguage
import com.myweek.planner.data.model.AppThemeMode

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F2937),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5E7EB),
    onPrimaryContainer = Color(0xFF111827),
    secondary = Color(0xFF4B5563),
    onSecondary = Color.White,
    background = Color(0xFFF9FAFB),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFE5E7EB),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE5E7EB),
    onPrimary = Color(0xFF111827),
    primaryContainer = Color(0xFF374151),
    onPrimaryContainer = Color(0xFFF9FAFB),
    secondary = Color(0xFF9CA3AF),
    onSecondary = Color(0xFF111827),
    background = Color(0xFF121212),
    onBackground = Color(0xFFF3F4F6),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFF3F4F6),
    surfaceVariant = Color(0xFF262629),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF2F2F33),
    error = Color(0xFFF87171),
    onError = Color(0xFF111827)
)

/** True Pure Black AMOLED (#000000) */
private val AmoledColors = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF1F1F1F),
    onPrimaryContainer = Color(0xFFFFFFFF),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFF5F5F5),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFF5F5F5),
    surfaceVariant = Color(0xFF121212),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF242424),
    error = Color(0xFFF87171),
    onError = Color(0xFF000000)
)

object TaskPalette {
    val keys = listOf("blue", "green", "amber", "rose", "purple", "teal")

    fun colorFor(key: String?, isDark: Boolean): Color? {
        if (key == null) return null
        return when (key) {
            "blue" -> if (isDark) Color(0xFF1E3A5F) else Color(0xFFDBEAFE)
            "green" -> if (isDark) Color(0xFF1A3C2B) else Color(0xFFDCFCE7)
            "amber" -> if (isDark) Color(0xFF453013) else Color(0xFFFEF3C7)
            "rose" -> if (isDark) Color(0xFF4A1D2B) else Color(0xFFFFE4E6)
            "purple" -> if (isDark) Color(0xFF33204F) else Color(0xFFEDE9FE)
            "teal" -> if (isDark) Color(0xFF133B3A) else Color(0xFFCCFBF1)
            else -> null
        }
    }

    fun swatchFor(key: String): Color = when (key) {
        "blue" -> Color(0xFF60A5FA)
        "green" -> Color(0xFF4ADE80)
        "amber" -> Color(0xFFFBBF24)
        "rose" -> Color(0xFFFB7185)
        "purple" -> Color(0xFFA78BFA)
        "teal" -> Color(0xFF2DD4BF)
        else -> Color.Gray
    }

    fun highlightColor(isDark: Boolean): Color =
        if (isDark) Color(0xFF4B3D0B) else Color(0xFFFEF08A)
}

@Composable
fun MyWeekTheme(
    themeMode: AppThemeMode,
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val colors = when (themeMode) {
        AppThemeMode.LIGHT -> LightColors
        AppThemeMode.DARK -> DarkColors
        AppThemeMode.AMOLED -> AmoledColors
        AppThemeMode.SYSTEM -> if (systemDark) DarkColors else LightColors
    }
    val layoutDirection = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colors,
            content = content
        )
    }
}
