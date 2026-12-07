package com.koard.android.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.koard.android.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Corner geometry profiles aligned with the Material 3 Design Kit Shape Scale:
 * - [Expressive]: Default M3 Design Kit scale (4 / 8 / 12 / 16 / 28dp + Full pill buttons/chips)
 * - [Subtle]: Compact 6–12dp corners with 10dp buttons for denser POS partners
 * - [Sharp]: 0–4dp architectural corners for angular whitelabel brands
 */
enum class BrandCornerStyle(val displayName: String) {
    Expressive("M3 Expressive"),
    Subtle("Subtle"),
    Sharp("Sharp");

    fun toShapes(): Shapes = when (this) {
        Expressive -> Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(28.dp),
        )
        Subtle -> Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(6.dp),
            medium = RoundedCornerShape(10.dp),
            large = RoundedCornerShape(12.dp),
            extraLarge = RoundedCornerShape(16.dp),
        )
        Sharp -> Shapes(
            extraSmall = RoundedCornerShape(0.dp),
            small = RoundedCornerShape(0.dp),
            medium = RoundedCornerShape(2.dp),
            large = RoundedCornerShape(4.dp),
            extraLarge = RoundedCornerShape(8.dp),
        )
    }

    val buttonShape: Shape
        get() = when (this) {
            Expressive -> CircleShape
            Subtle -> RoundedCornerShape(10.dp)
            Sharp -> RoundedCornerShape(0.dp)
        }

    val badgeShape: Shape
        get() = when (this) {
            Expressive -> CircleShape
            Subtle -> RoundedCornerShape(6.dp)
            Sharp -> RoundedCornerShape(0.dp)
        }
}

enum class ThemeMode(val displayName: String) {
    Light("Light"),
    Dark("Dark"),
    System("System"),
}

@Immutable
data class BrandColorSwatch(
    val name: String,
    val color: Color,
)

val BrandColorSwatches = listOf(
    BrandColorSwatch("Koard Green", TapGreenPrimary),
    BrandColorSwatch("Cobalt", Color(0xFF1D4ED8)),
    BrandColorSwatch("Indigo", Color(0xFF4F46E5)),
    BrandColorSwatch("Teal", Color(0xFF0D9488)),
    BrandColorSwatch("Violet", Color(0xFF7C3AED)),
    BrandColorSwatch("Crimson", Color(0xFFDC2626)),
    BrandColorSwatch("Amber", Color(0xFFD97706)),
    BrandColorSwatch("Obsidian", Color(0xFF18181B)),
)

/**
 * Semantic & atmospheric color tokens extending Material 3's [ColorScheme]
 * with Tap for Everything stage accents and whitelabel surfaces.
 */
@Immutable
data class BrandExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val devMode: Color,
    val devModeContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val border: Color,
    val borderStrong: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val stageDeep: Color,
    val stageMid: Color,
    val stageGlow: Color,
    val stageAccent: Color,
)

/**
 * Complete whitelabel brand definition.
 * Swap or create a new preset to rebrand colors, logo, typography, and M3 shapes across all screens.
 */
@Immutable
data class BrandConfig(
    val id: String,
    val brandName: String,
    val tagline: String,
    val isCustom: Boolean = false,
    @param:DrawableRes val logoRes: Int? = null,
    val customLogoBitmap: ImageBitmap? = null,
    val enableAnimatedBackdrop: Boolean = false,
    val lightColorScheme: ColorScheme,
    val darkColorScheme: ColorScheme,
    val lightExtendedColors: BrandExtendedColors,
    val darkExtendedColors: BrandExtendedColors,
    val displayFontFamily: FontFamily = SpaceGroteskFamily,
    val bodyFontFamily: FontFamily = WixMadeforFamily,
    val headingWeight: FontWeight = FontWeight.SemiBold,
    val cornerStyle: BrandCornerStyle = BrandCornerStyle.Expressive,
)

object BrandPresets {

    val Koard = BrandConfig(
        id = "koard",
        brandName = "Koard",
        tagline = "Tap for Everything",
        logoRes = R.drawable.koard_logo_green,
        enableAnimatedBackdrop = true,
        lightColorScheme = lightColorScheme(
            primary = TapGreenPrimary,
            onPrimary = Color.White,
            primaryContainer = TapMintContainer,
            onPrimaryContainer = TapGreenOnMint,
            secondary = TapGreenDeep,
            onSecondary = Color.White,
            secondaryContainer = TapLightSurfaceHigh,
            onSecondaryContainer = TapInk,
            tertiary = TapDarkPlumGlow,
            onTertiary = Color.White,
            background = Color(0xFFFFFFFF),
            onBackground = TapInk,
            surface = TapLightSurface,
            onSurface = TapInk,
            surfaceVariant = Color(0xFFF1F4F2),
            onSurfaceVariant = TapMuted,
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color(0xFFF8FAF9),
            surfaceContainer = Color(0xFFF1F4F2),
            surfaceContainerHigh = Color(0xFFE7ECE9),
            surfaceContainerHighest = Color(0xFFDDE3DF),
            outline = TapLightBorderStrong,
            outlineVariant = TapLightBorder,
            error = TapErrorLight,
            onError = Color.White,
            errorContainer = TapErrorLightContainer,
            onErrorContainer = TapErrorLightOnContainer,
        ),
        darkColorScheme = darkColorScheme(
            primary = TapMintAccent,
            onPrimary = TapGreenOnMint,
            primaryContainer = TapGreenDarkContainer,
            onPrimaryContainer = TapMintContainer,
            secondary = TapGreenPrimary,
            onSecondary = Color.White,
            secondaryContainer = TapDarkSurfaceHigh,
            onSecondaryContainer = TapDarkInk,
            tertiary = TapDarkLilacSheen,
            onTertiary = TapDarkDeep,
            background = TapDarkBg,
            onBackground = TapDarkInk,
            surface = TapDarkSurface,
            onSurface = TapDarkInk,
            surfaceVariant = TapDarkSurfaceHigh,
            onSurfaceVariant = TapDarkMuted,
            surfaceContainerLowest = TapDarkDeep,
            surfaceContainerLow = TapDarkBg,
            surfaceContainer = TapDarkSurface,
            surfaceContainerHigh = TapDarkSurfaceHigh,
            surfaceContainerHighest = TapDarkSurfaceHighest,
            outline = TapDarkBorderStrong,
            outlineVariant = TapDarkBorder,
            error = TapErrorDark,
            onError = Color(0xFF2D0A0A),
            errorContainer = TapErrorDarkContainer,
            onErrorContainer = Color(0xFFFECACA),
        ),
        lightExtendedColors = BrandExtendedColors(
            success = TapGreenDeep,
            onSuccess = Color.White,
            successContainer = TapMintContainer,
            warning = TapWarningLight,
            onWarning = Color.White,
            warningContainer = TapWarningLightContainer,
            devMode = TapDevModeLight,
            devModeContainer = TapDevModeLightContainer,
            info = TapInfoLight,
            infoContainer = TapInfoLightContainer,
            border = TapLightBorder,
            borderStrong = TapLightBorderStrong,
            textMuted = TapMuted,
            textSubtle = TapSubtle,
            stageDeep = TapDarkDeep,
            stageMid = TapDarkSurfaceMid,
            stageGlow = TapDarkPlumGlow,
            stageAccent = TapMintAccent,
        ),
        darkExtendedColors = BrandExtendedColors(
            success = TapMintAccent,
            onSuccess = TapGreenOnMint,
            successContainer = TapGreenDarkContainer,
            warning = TapWarningDark,
            onWarning = Color(0xFF261700),
            warningContainer = TapWarningDarkContainer,
            devMode = TapDevModeDark,
            devModeContainer = TapDevModeDarkContainer,
            info = TapInfoDark,
            infoContainer = TapInfoDarkContainer,
            border = TapDarkBorder,
            borderStrong = TapDarkBorderStrong,
            textMuted = TapDarkMuted,
            textSubtle = TapDarkSubtle,
            stageDeep = TapDarkDeep,
            stageMid = TapDarkSurfaceMid,
            stageGlow = TapDarkPlumGlow,
            stageAccent = TapMintAccent,
        ),
        displayFontFamily = SpaceGroteskFamily,
        bodyFontFamily = WixMadeforFamily,
        headingWeight = FontWeight.SemiBold,
        cornerStyle = BrandCornerStyle.Expressive,
    )

    val SlatePartner = buildCustomBrandConfig(
        id = "slate",
        brandName = "Northbank",
        tagline = "Tap to Pay",
        primaryColor = Color(0xFF1D4ED8),
        cornerStyle = BrandCornerStyle.Expressive,
        enableAnimatedBackdrop = true,
        isCustom = false,
    )

    val builtIn: List<BrandConfig> = listOf(Koard, SlatePartner)
}

/**
 * Constructs a complete light + dark [BrandConfig] derived harmoniously from a single primary color.
 */
fun buildCustomBrandConfig(
    id: String,
    brandName: String,
    tagline: String,
    primaryColor: Color,
    cornerStyle: BrandCornerStyle = BrandCornerStyle.Expressive,
    enableAnimatedBackdrop: Boolean = true,
    customLogoBitmap: ImageBitmap? = null,
    isCustom: Boolean = true,
): BrandConfig {
    val onLightPrimary = if (primaryColor.luminance() > 0.45f) Color(0xFF111111) else Color.White
    val lightSecondary = lerp(primaryColor, Color.Black, 0.16f)
    val onLightSecondary = if (lightSecondary.luminance() > 0.45f) Color(0xFF111111) else Color.White
    val lightContainer = lerp(primaryColor, Color.White, 0.84f)
    val onLightContainer = lerp(primaryColor, Color.Black, 0.55f)
    val lightSecondaryContainer = lerp(primaryColor, Color.White, 0.88f)
    val onLightSecondaryContainer = lerp(primaryColor, Color.Black, 0.52f)

    val darkPrimary = lerp(primaryColor, Color.White, 0.38f)
    val onDarkPrimary = if (darkPrimary.luminance() > 0.45f) Color(0xFF0E1110) else Color.White
    val darkSecondary = lerp(primaryColor, Color.White, 0.22f)
    val onDarkSecondary = if (darkSecondary.luminance() > 0.45f) Color(0xFF0E1110) else Color.White
    val darkContainer = lerp(primaryColor, Color.Black, 0.65f)
    val onDarkContainer = lerp(primaryColor, Color.White, 0.78f)
    val darkSecondaryContainer = lerp(primaryColor, Color.Black, 0.70f)
    val onDarkSecondaryContainer = lerp(primaryColor, Color.White, 0.82f)

    val stageMid = lerp(primaryColor, Color(0xFF0C0E12), 0.72f)
    val stageDeep = lerp(primaryColor, Color(0xFF07080A), 0.88f)
    val stageGlow = lerp(primaryColor, Color(0xFF4A3F74), 0.45f)

    val darkBg = lerp(primaryColor, Color(0xFF0D0F12), 0.94f)
    val darkSurface = lerp(primaryColor, Color(0xFF15181D), 0.92f)
    val darkSurfaceHigh = lerp(primaryColor, Color(0xFF1F232A), 0.90f)
    val darkSurfaceHighest = lerp(primaryColor, Color(0xFF292E37), 0.88f)

    return BrandConfig(
        id = id,
        brandName = brandName.trim().ifBlank { "Custom Brand" },
        tagline = tagline.trim().ifBlank { "Tap to Pay" },
        isCustom = isCustom,
        logoRes = null,
        customLogoBitmap = customLogoBitmap,
        enableAnimatedBackdrop = enableAnimatedBackdrop,
        lightColorScheme = BrandPresets.Koard.lightColorScheme.copy(
            primary = primaryColor,
            onPrimary = onLightPrimary,
            primaryContainer = lightContainer,
            onPrimaryContainer = onLightContainer,
            secondary = lightSecondary,
            onSecondary = onLightSecondary,
            secondaryContainer = lightSecondaryContainer,
            onSecondaryContainer = onLightSecondaryContainer,
            surfaceVariant = Color(0xFFF3F4F6),
            surfaceContainerLow = Color(0xFFF8F9FA),
            surfaceContainer = Color(0xFFF2F3F5),
            surfaceContainerHigh = Color(0xFFE9EBEE),
            surfaceContainerHighest = Color(0xFFDFE2E7),
        ),
        darkColorScheme = BrandPresets.Koard.darkColorScheme.copy(
            primary = darkPrimary,
            onPrimary = onDarkPrimary,
            primaryContainer = darkContainer,
            onPrimaryContainer = onDarkContainer,
            secondary = darkSecondary,
            onSecondary = onDarkSecondary,
            secondaryContainer = darkSecondaryContainer,
            onSecondaryContainer = onDarkSecondaryContainer,
            background = darkBg,
            surface = darkSurface,
            surfaceVariant = darkSurfaceHigh,
            surfaceContainerLowest = stageDeep,
            surfaceContainerLow = darkBg,
            surfaceContainer = darkSurface,
            surfaceContainerHigh = darkSurfaceHigh,
            surfaceContainerHighest = darkSurfaceHighest,
        ),
        lightExtendedColors = BrandPresets.Koard.lightExtendedColors.copy(
            stageDeep = stageDeep,
            stageMid = stageMid,
            stageGlow = stageGlow,
            stageAccent = darkPrimary,
        ),
        darkExtendedColors = BrandPresets.Koard.darkExtendedColors.copy(
            stageDeep = stageDeep,
            stageMid = stageMid,
            stageGlow = stageGlow,
            stageAccent = darkPrimary,
        ),
        displayFontFamily = SpaceGroteskFamily,
        bodyFontFamily = WixMadeforFamily,
        headingWeight = FontWeight.SemiBold,
        cornerStyle = cornerStyle,
    )
}

/**
 * Runtime controller + persistence for built-in and user-created whitelabel brand presets.
 */
object WhitelabelThemeController {
    private const val PREFS_NAME = "whitelabel_brand_prefs"
    private const val KEY_ACTIVE_BRAND_ID = "active_brand_id"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_CUSTOM_PRESETS = "custom_presets_json"

    private val _presets = MutableStateFlow(BrandPresets.builtIn)
    val presets: StateFlow<List<BrandConfig>> = _presets.asStateFlow()

    private val _brand = MutableStateFlow(BrandPresets.Koard)
    val brand: StateFlow<BrandConfig> = _brand.asStateFlow()

    private val _themeMode = MutableStateFlow(ThemeMode.Light)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedTheme = prefs.getString(KEY_THEME_MODE, null)
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.Light

        val customPresets = loadCustomPresets(context, prefs.getString(KEY_CUSTOM_PRESETS, null))
        val allPresets = BrandPresets.builtIn + customPresets
        val activeId = prefs.getString(KEY_ACTIVE_BRAND_ID, BrandPresets.Koard.id)
        val activeBrand = allPresets.firstOrNull { it.id == activeId } ?: BrandPresets.Koard

        _themeMode.value = savedTheme
        _presets.value = allPresets
        _brand.value = activeBrand
    }

    fun selectPreset(context: Context, config: BrandConfig) {
        _brand.value = config
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_ACTIVE_BRAND_ID, config.id)
            .apply()
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        _themeMode.value = mode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME_MODE, mode.name)
            .apply()
    }

    fun decodeLogoPreview(context: Context, uri: Uri): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > 1024 || (bounds.outHeight / sampleSize) > 1024) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scaled = scaleBitmapToMaxWidth(raw, maxWidth = 512)
            if (scaled !== raw) raw.recycle()
            scaled
        }.getOrNull()
    }

    fun createCustomPreset(
        context: Context,
        brandName: String,
        tagline: String,
        primaryColor: Color,
        cornerStyle: BrandCornerStyle,
        enableAnimatedBackdrop: Boolean,
        logoBitmap: Bitmap?,
    ): BrandConfig {
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        var savedLogoFileName: String? = null

        if (logoBitmap != null) {
            val fileName = "custom_logo_$id.png"
            val dest = File(context.filesDir, fileName)
            runCatching {
                FileOutputStream(dest).use { out ->
                    logoBitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
                }
                savedLogoFileName = fileName
            }
        }

        val newPreset = buildCustomBrandConfig(
            id = id,
            brandName = brandName,
            tagline = tagline,
            primaryColor = primaryColor,
            cornerStyle = cornerStyle,
            enableAnimatedBackdrop = enableAnimatedBackdrop,
            customLogoBitmap = logoBitmap?.asImageBitmap(),
            isCustom = true,
        )

        val updatedList = _presets.value + newPreset
        _presets.value = updatedList
        _brand.value = newPreset

        persistCustomPresets(context, updatedList.filter { it.isCustom }, savedLogoFileName, id)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_ACTIVE_BRAND_ID, id)
            .apply()

        return newPreset
    }

    fun deleteCustomPreset(context: Context, presetId: String) {
        val target = _presets.value.firstOrNull { it.id == presetId && it.isCustom } ?: return
        safeLogoFile(context, target.id)?.delete()

        val updatedList = _presets.value.filterNot { it.id == presetId }
        _presets.value = updatedList

        if (_brand.value.id == presetId) {
            _brand.value = BrandPresets.Koard
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putString(KEY_ACTIVE_BRAND_ID, BrandPresets.Koard.id)
                .apply()
        }

        persistCustomPresets(context, updatedList.filter { it.isCustom }, null, null)
    }

    private fun loadCustomPresets(context: Context, rawJson: String?): List<BrandConfig> {
        if (rawJson.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(rawJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.getString("id")
                    val name = obj.getString("brandName")
                    val tagline = obj.optString("tagline", "Tap to Pay")
                    val primaryArgb = obj.getInt("primaryArgb")
                    val corner = runCatching {
                        BrandCornerStyle.valueOf(obj.optString("cornerStyle", BrandCornerStyle.Expressive.name))
                    }.getOrDefault(BrandCornerStyle.Expressive)
                    val animatedBg = obj.optBoolean("enableAnimatedBackdrop", true)
                    val logoFile = safeLogoFile(context, id)
                    val logoBmp = if (logoFile != null && logoFile.exists()) {
                        runCatching { BitmapFactory.decodeFile(logoFile.absolutePath)?.asImageBitmap() }.getOrNull()
                    } else null

                    add(
                        buildCustomBrandConfig(
                            id = id,
                            brandName = name,
                            tagline = tagline,
                            primaryColor = Color(primaryArgb),
                            cornerStyle = corner,
                            enableAnimatedBackdrop = animatedBg,
                            customLogoBitmap = logoBmp,
                            isCustom = true,
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persistCustomPresets(
        context: Context,
        customPresets: List<BrandConfig>,
        @Suppress("UNUSED_PARAMETER") newLogoFileName: String?,
        @Suppress("UNUSED_PARAMETER") newId: String?,
    ) {
        val array = JSONArray()
        customPresets.forEach { preset ->
            array.put(
                JSONObject().apply {
                    put("id", preset.id)
                    put("brandName", preset.brandName)
                    put("tagline", preset.tagline)
                    put("primaryArgb", preset.lightColorScheme.primary.toArgb())
                    put("cornerStyle", preset.cornerStyle.name)
                    put("enableAnimatedBackdrop", preset.enableAnimatedBackdrop)
                }
            )
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CUSTOM_PRESETS, array.toString())
            .apply()
    }

    private fun safeLogoFile(context: Context, presetId: String): File? {
        val sanitized = presetId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }
        if (sanitized.isBlank() || sanitized != presetId) return null
        return File(context.filesDir, "custom_logo_$sanitized.png")
    }

    private fun scaleBitmapToMaxWidth(src: Bitmap, maxWidth: Int): Bitmap {
        if (src.width <= maxWidth) return src
        val ratio = maxWidth.toFloat() / src.width.toFloat()
        val targetHeight = (src.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, maxWidth, targetHeight, true)
    }
}
