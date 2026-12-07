package com.koard.android.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

val LocalBrandConfig = staticCompositionLocalOf { BrandPresets.Koard }
val LocalBrandExtendedColors = staticCompositionLocalOf { BrandPresets.Koard.lightExtendedColors }

object WhitelabelTheme {
    val brand: BrandConfig
        @Composable
        @ReadOnlyComposable
        get() = LocalBrandConfig.current

    val colors: BrandExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBrandExtendedColors.current
}

/**
 * Core whitelabel Material 3 theme.
 * Supplies [MaterialTheme.colorScheme], [MaterialTheme.typography], [MaterialTheme.shapes],
 * plus [WhitelabelTheme.brand] and [WhitelabelTheme.colors].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WhitelabelTheme(
    brand: BrandConfig = BrandPresets.Koard,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) brand.darkColorScheme else brand.lightColorScheme
    val extendedColors = if (darkTheme) brand.darkExtendedColors else brand.lightExtendedColors
    val typography = remember(brand.displayFontFamily, brand.bodyFontFamily, brand.headingWeight) {
        buildBrandTypography(
            displayFontFamily = brand.displayFontFamily,
            bodyFontFamily = brand.bodyFontFamily,
            headingWeight = brand.headingWeight,
        )
    }
    val shapes = remember(brand.cornerStyle) { brand.cornerStyle.toShapes() }

    CompositionLocalProvider(
        LocalBrandConfig provides brand,
        LocalBrandExtendedColors provides extendedColors,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            motionScheme = MotionScheme.expressive(),
            content = content,
        )
    }
}

/**
 * App-level entry theme wired to [WhitelabelThemeController] so brand presets,
 * corner styles, and light/dark mode can be switched dynamically (or fixed in previews).
 */
@Composable
fun KoardAndroidSDKTheme(
    darkTheme: Boolean? = null,
    brand: BrandConfig? = null,
    content: @Composable () -> Unit,
) {
    val activeBrand by WhitelabelThemeController.brand.collectAsState()
    val themeMode by WhitelabelThemeController.themeMode.collectAsState()
    val systemDark = isSystemInDarkTheme()

    val resolvedDark = darkTheme ?: when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> systemDark
    }

    WhitelabelTheme(
        brand = brand ?: activeBrand,
        darkTheme = resolvedDark,
        content = content,
    )
}
