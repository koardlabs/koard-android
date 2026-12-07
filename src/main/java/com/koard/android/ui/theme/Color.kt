package com.koard.android.ui.theme

import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// Tap for Everything Palette — sourced strictly from landing/src/app/tapforeverything
// (KitScreens.tsx & AgenticCommerceClient.tsx)
// ---------------------------------------------------------------------------

// Core Brand Greens (KitScreens.tsx: GREEN, ON_ACCENT, TINT_GLASS)
val TapGreenPrimary = Color(0xFF16A34A)       // #16a34a — core Koard tap green
val TapGreenDeep = Color(0xFF15803D)          // #15803d — panel CTA & high-contrast green
val TapGreenDarkContainer = Color(0xFF133822) // Deep emerald tonal container on dark
val TapMintAccent = Color(0xFF9FD2AE)         // #9fd2ae — ON_ACCENT mint on dark stage
val TapMintContainer = Color(0xFFDCFCE7)      // #dcfce7 — TINT_GLASS / active pill tint
val TapGreenOnMint = Color(0xFF0A2614)        // High-contrast ink on mint container

// Light Frosted Surfaces & Ink (KitScreens.tsx: INK, MUTED, glass panel)
val TapLightBg = Color(0xFFF4F7F5)            // Clean cool-mint off-white canvas
val TapLightSurface = Color(0xFFFFFFFF)       // Pure white card / frosted glass panel
val TapLightSurfaceLow = Color(0xFFF8FAF8)
val TapLightSurfaceContainer = Color(0xFFECF2EE)
val TapLightSurfaceHigh = Color(0xFFE2EAE4)
val TapLightSurfaceHighest = Color(0xFFD7E2DA)
val TapInk = Color(0xFF1A1C18)                // #1a1c18 — INK
val TapMuted = Color(0xFF5C6158)              // #5c6158 — MUTED
val TapSubtle = Color(0xFF7A7F76)             // #7a7f76 — secondary helper copy
val TapLightBorder = Color(0x1A1A1C18)        // rgba(26, 28, 24, 0.10)
val TapLightBorderStrong = Color(0x2E1A1C18)  // rgba(26, 28, 24, 0.18)

// Dark Atmospheric Stage Palette (KitScreens.tsx: MESH & RIPPLE_COLORS)
val TapDarkDeep = Color(0xFF0A120D)           // #0a120d — u_colorDeep
val TapDarkBg = Color(0xFF0C1410)             // #0c1410 — MESH.dark[0]
val TapDarkSurface = Color(0xFF16261C)        // #16261c — MESH.dark[1]
val TapDarkSurfaceMid = Color(0xFF1A3324)     // #1a3324 — u_colorMid
val TapDarkSurfaceHigh = Color(0xFF223B2C)    // Tonal elevated surface
val TapDarkSurfaceHighest = Color(0xFF2F5A3D) // #2f5a3d — MESH.dark[2]
val TapDarkPlumGlow = Color(0xFF4A3F74)       // #4a3f74 — u_colorGlow
val TapDarkLilacSheen = Color(0xFFD9D0F4)     // #d9d0f4 — u_colorSheen
val TapDarkInk = Color(0xFFFFFFFF)
val TapDarkMuted = Color(0xADFFFFFF)          // rgba(255, 255, 255, 0.68) — ON_MUTED
val TapDarkSubtle = Color(0x80FFFFFF)
val TapDarkBorder = Color(0x1FFFFFFF)
val TapDarkBorderStrong = Color(0x38FFFFFF)

// Semantic Status Colors (KitScreens.tsx: Seal ok/fail & MESH.ink)
val TapErrorLight = Color(0xFFDC2626)         // #dc2626
val TapErrorLightContainer = Color(0xFFFEE2E2)
val TapErrorLightOnContainer = Color(0xFF7F1D1D)
val TapErrorDark = Color(0xFFFCA5A5)
val TapErrorDarkContainer = Color(0xFF4A1818) // #4a1818 — MESH.ink[3]

val TapWarningLight = Color(0xFFB45309)
val TapWarningLightContainer = Color(0xFFFEF3C7)
val TapWarningDark = Color(0xFFFCD34D)
val TapWarningDarkContainer = Color(0xFF3A290B)

val TapDevModeLight = Color(0xFFC2410C)
val TapDevModeLightContainer = Color(0xFFFFEDD5)
val TapDevModeDark = Color(0xFFFB923C)
val TapDevModeDarkContainer = Color(0xFF3D1D08)

val TapInfoLight = Color(0xFF5B21B6)
val TapInfoLightContainer = Color(0xFFEDE9FE)
val TapInfoDark = Color(0xFFC4B5FD)
val TapInfoDarkContainer = Color(0xFF2B1C4A)

// Legacy compatibility aliases for unmigrated screens
val KoardGreen800 = TapGreenPrimary
val KoardRed500 = TapErrorLight
