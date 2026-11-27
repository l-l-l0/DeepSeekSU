package me.weishu.kernelsu.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import com.materialkolor.dynamiccolor.ColorSpec
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.ColorSchemeMode
import io.github.suqi8.coui.kmp.theme.ThemeColorSpec
import io.github.suqi8.coui.kmp.theme.ThemeController
import io.github.suqi8.coui.kmp.theme.ThemePaletteStyle
import me.weishu.kernelsu.ui.webui.MonetColorsProvider
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec as MiuixThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController as MiuixThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle as MiuixThemePaletteStyle

/**
 * KernelSU theme backed by COUI (ColorOS 17 / COUI 17 design system).
 *
 * COUI keeps the Miuix API surface, so the controller mapping mirrors [MiuixKernelSUTheme].
 *
 * [MiuixTheme] is kept as an outer wrapper while screens are migrated to COUI: every screen that
 * does not have a COUI implementation yet still renders through its Miuix variant, and those
 * components read `MiuixTheme`'s composition locals. The wrapper can be dropped once the migration
 * finishes.
 */
@Composable
fun CouiKernelSUTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = appSettings.colorMode.isDark || (appSettings.colorMode.isSystem && systemDarkTheme)
    val colorStyle = appSettings.paletteStyle
    val colorSpec = appSettings.colorSpec

    val resolvedKeyColor: Color? = when {
        appSettings.keyColor != 0 -> Color(appSettings.keyColor)
        appSettings.colorMode.isMonet ->
            if (darkTheme) dynamicDarkColorScheme(context).primary
            else dynamicLightColorScheme(context).primary

        else -> null
    }

    val colorSchemeMode = when (appSettings.colorMode) {
        ColorMode.SYSTEM -> ColorSchemeMode.System
        ColorMode.LIGHT -> ColorSchemeMode.Light
        ColorMode.DARK -> ColorSchemeMode.Dark
        ColorMode.MONET_SYSTEM -> ColorSchemeMode.MonetSystem
        ColorMode.MONET_LIGHT -> ColorSchemeMode.MonetLight
        ColorMode.MONET_DARK, ColorMode.DARK_AMOLED -> ColorSchemeMode.MonetDark
    }

    val miuixColorSchemeMode = when (appSettings.colorMode) {
        ColorMode.SYSTEM -> top.yukonga.miuix.kmp.theme.ColorSchemeMode.System
        ColorMode.LIGHT -> top.yukonga.miuix.kmp.theme.ColorSchemeMode.Light
        ColorMode.DARK -> top.yukonga.miuix.kmp.theme.ColorSchemeMode.Dark
        ColorMode.MONET_SYSTEM -> top.yukonga.miuix.kmp.theme.ColorSchemeMode.MonetSystem
        ColorMode.MONET_LIGHT -> top.yukonga.miuix.kmp.theme.ColorSchemeMode.MonetLight
        ColorMode.MONET_DARK, ColorMode.DARK_AMOLED -> top.yukonga.miuix.kmp.theme.ColorSchemeMode.MonetDark
    }

    val usesSpec2025 = colorSpec.effectiveFor(colorStyle) == ColorSpec.SpecVersion.SPEC_2025

    val couiPaletteStyle = try {
        ThemePaletteStyle.valueOf(colorStyle.name)
    } catch (_: Exception) {
        ThemePaletteStyle.TonalSpot
    }

    val couiController = ThemeController(
        colorSchemeMode = colorSchemeMode,
        keyColor = resolvedKeyColor,
        isDark = darkTheme,
        paletteStyle = couiPaletteStyle,
        colorSpec = if (usesSpec2025) ThemeColorSpec.Spec2025 else ThemeColorSpec.Spec2021,
    )

    // Transitional: keeps not-yet-migrated Miuix screens working inside COUI mode.
    val miuixPaletteStyle = try {
        MiuixThemePaletteStyle.valueOf(colorStyle.name)
    } catch (_: Exception) {
        MiuixThemePaletteStyle.TonalSpot
    }

    val miuixController = MiuixThemeController(
        colorSchemeMode = miuixColorSchemeMode,
        keyColor = resolvedKeyColor,
        isDark = darkTheme,
        paletteStyle = miuixPaletteStyle,
        colorSpec = if (usesSpec2025) MiuixThemeColorSpec.Spec2025 else MiuixThemeColorSpec.Spec2021,
    )

    MiuixTheme(controller = miuixController) {
        COUITheme(
            controller = couiController,
            content = {
                LaunchedEffect(darkTheme) {
                    val window = (context as? Activity)?.window ?: return@LaunchedEffect
                    WindowInsetsControllerCompat(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }
                MonetColorsProvider.UpdateCss()
                CompositionLocalProvider(
                    top.yukonga.miuix.kmp.theme.LocalContentColor provides MiuixTheme.colorScheme.onBackground,
                ) {
                    content()
                }
            }
        )
    }
}
