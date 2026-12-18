package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.local.StudioPreferences
import com.example.data.model.ThemeMode
import com.example.data.model.ThemePackageEntity
import java.util.Calendar

data class LiquidGlassStyle(
    val intensity: Float = 0.72f,
    val blurIntensity: Float = 0.55f,
    val frostedOpacity: Float = 0.72f,
    val isDark: Boolean = true,
    val isAmoled: Boolean = false,
    val reducedMotion: Boolean = false
)

val LocalLiquidGlass = compositionLocalOf { LiquidGlassStyle() }

val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun UniversalThemeStudioTheme(
    prefs: StudioPreferences,
    activeTheme: ThemePackageEntity?,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val scheduledDarkNow = if (prefs.scheduledDarkEnabled) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (prefs.scheduleStartHour > prefs.scheduleEndHour) {
            hour >= prefs.scheduleStartHour || hour < prefs.scheduleEndHour
        } else {
            hour in prefs.scheduleStartHour until prefs.scheduleEndHour
        }
    } else {
        false
    }

    val useDarkTheme = when (prefs.themeMode) {
        ThemeMode.SYSTEM -> if (prefs.scheduledDarkEnabled) scheduledDarkNow else systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AMOLED -> true
    }
    val useAmoled = prefs.themeMode == ThemeMode.AMOLED
    val context = LocalContext.current

    val targetScheme: ColorScheme = if (
        prefs.dynamicColorEnabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    ) {
        val dynamic = if (useDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (useAmoled) {
            dynamic.copy(
                background = Color.Black,
                surface = Color(0xFF07080D),
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF080A10),
                surfaceContainer = Color(0xFF0F121A)
            )
        } else {
            dynamic
        }
    } else {
        buildStudioColorScheme(
            theme = activeTheme,
            darkTheme = useDarkTheme,
            amoledBlack = useAmoled
        )
    }

    val duration = if (prefs.reducedMotion) 0 else 280
    val animatedScheme = targetScheme.copy(
        primary = animateColorAsState(targetScheme.primary, tween(duration), label = "primary").value,
        secondary = animateColorAsState(targetScheme.secondary, tween(duration), label = "secondary").value,
        tertiary = animateColorAsState(targetScheme.tertiary, tween(duration), label = "tertiary").value,
        background = animateColorAsState(targetScheme.background, tween(duration), label = "background").value,
        surface = animateColorAsState(targetScheme.surface, tween(duration), label = "surface").value,
        surfaceContainer = animateColorAsState(targetScheme.surfaceContainer, tween(duration), label = "surfaceContainer").value
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDarkTheme
                    isAppearanceLightNavigationBars = !useDarkTheme
                }
            }
        }
    }

    val effectiveBlur = (activeTheme?.glassBlurIntensity ?: 0.55f).coerceIn(0f, 1f)
    val effectiveOpacity = (activeTheme?.glassOpacity ?: prefs.glassIntensity).coerceIn(0.25f, 0.95f)

    val glassStyle = LiquidGlassStyle(
        intensity = prefs.glassIntensity,
        blurIntensity = effectiveBlur,
        frostedOpacity = effectiveOpacity,
        isDark = useDarkTheme,
        isAmoled = useAmoled,
        reducedMotion = prefs.reducedMotion
    )

    CompositionLocalProvider(LocalLiquidGlass provides glassStyle) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = buildStudioTypography(prefs.fontPairing),
            shapes = StudioShapes,
            content = content
        )
    }
}
