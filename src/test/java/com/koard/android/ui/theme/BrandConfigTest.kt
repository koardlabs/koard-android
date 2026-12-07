package com.koard.android.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BrandConfigTest {

    @Test
    fun `safeLogoFile accepts valid preset IDs and rejects path traversal`() {
        val baseDir = File("/tmp/koard-test-files")

        val valid = WhitelabelThemeController.safeLogoFile(baseDir, "custom_a1b2c3d4")
        assertNotNull(valid)
        assertEquals("custom_logo_custom_a1b2c3d4.png", valid?.name)
        assertEquals(baseDir, valid?.parentFile)

        assertNull(WhitelabelThemeController.safeLogoFile(baseDir, "../secret"))
        assertNull(WhitelabelThemeController.safeLogoFile(baseDir, "foo/bar"))
        assertNull(WhitelabelThemeController.safeLogoFile(baseDir, "foo\\bar"))
        assertNull(WhitelabelThemeController.safeLogoFile(baseDir, ""))
        assertNull(WhitelabelThemeController.safeLogoFile(baseDir, "   "))
    }

    @Test
    fun `serializeCustomPresets and parseCustomPresetsJson round-trip custom presets`() {
        val original = buildCustomBrandConfig(
            id = "custom_1234abcd",
            brandName = "Acme Coffee",
            tagline = "Fast Tap",
            primaryColor = Color(0xFF4F46E5),
            cornerStyle = BrandCornerStyle.Subtle,
            enableAnimatedBackdrop = false,
            isCustom = true,
        )

        val json = WhitelabelThemeController.serializeCustomPresets(listOf(original))
        val parsed = WhitelabelThemeController.parseCustomPresetsJson(json)

        assertEquals(1, parsed.size)
        val restored = parsed.first()
        assertEquals(original.id, restored.id)
        assertEquals(original.brandName, restored.brandName)
        assertEquals(original.tagline, restored.tagline)
        assertEquals(original.lightColorScheme.primary, restored.lightColorScheme.primary)
        assertEquals(original.cornerStyle, restored.cornerStyle)
        assertEquals(original.enableAnimatedBackdrop, restored.enableAnimatedBackdrop)
        assertTrue(restored.isCustom)
    }

    @Test
    fun `parseCustomPresetsJson returns empty list on blank or malformed JSON`() {
        assertTrue(WhitelabelThemeController.parseCustomPresetsJson(null).isEmpty())
        assertTrue(WhitelabelThemeController.parseCustomPresetsJson("").isEmpty())
        assertTrue(WhitelabelThemeController.parseCustomPresetsJson("{not-an-array}").isEmpty())
    }
}
