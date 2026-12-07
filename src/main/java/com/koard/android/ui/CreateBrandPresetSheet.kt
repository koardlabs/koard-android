package com.koard.android.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.koard.android.ui.theme.BrandButtonSize
import com.koard.android.ui.theme.BrandColorSwatches
import com.koard.android.ui.theme.BrandConfig
import com.koard.android.ui.theme.BrandConnectedButtonGroup
import com.koard.android.ui.theme.BrandCornerStyle
import com.koard.android.ui.theme.BrandLogoMark
import com.koard.android.ui.theme.BrandOutlinedButton
import com.koard.android.ui.theme.BrandPrimaryButton
import com.koard.android.ui.theme.BrandTonalButton
import com.koard.android.ui.theme.ErrorBannerCard
import com.koard.android.ui.theme.KoardDiffusedBackdrop
import com.koard.android.ui.theme.StatusBadge
import com.koard.android.ui.theme.TapGreenPrimary
import com.koard.android.ui.theme.ThemeMode
import com.koard.android.ui.theme.WhitelabelTheme
import com.koard.android.ui.theme.WhitelabelThemeController
import com.koard.android.ui.theme.buildCustomBrandConfig
import com.koard.android.utils.presentErrorMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBrandPresetSheet(
    themeMode: ThemeMode,
    onDismiss: () -> Unit,
    onCreated: (BrandConfig) -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val coroutineScope = rememberCoroutineScope()
    val colors = WhitelabelTheme.colors

    var brandName by remember { mutableStateOf("") }
    var tagline by remember { mutableStateOf("Tap to Pay") }
    var primaryColor by remember { mutableStateOf(TapGreenPrimary) }
    var hexInput by remember { mutableStateOf("#16A34A") }
    var cornerStyle by remember { mutableStateOf(BrandCornerStyle.Expressive) }
    var enableAnimatedBackdrop by remember { mutableStateOf(true) }
    var logoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var logoError by remember { mutableStateOf<String?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val logoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val decoded = WhitelabelThemeController.decodeLogoPreview(context, uri)
                if (decoded != null) {
                    logoBitmap = decoded
                    logoError = null
                } else {
                    logoError = "Could not decode selected image. Choose a valid PNG or JPG."
                }
            }
        }
    }

    val isDarkPreview = when (themeMode) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        ThemeMode.System -> isSystemInDarkTheme()
    }

    val draftBrand = remember(
        brandName,
        tagline,
        primaryColor,
        cornerStyle,
        enableAnimatedBackdrop,
        logoBitmap,
    ) {
        buildCustomBrandConfig(
            id = "draft_preview",
            brandName = brandName.ifBlank { "Your Brand" },
            tagline = tagline.ifBlank { "Tap to Pay" },
            primaryColor = primaryColor,
            cornerStyle = cornerStyle,
            enableAnimatedBackdrop = enableAnimatedBackdrop,
            customLogoBitmap = logoBitmap?.asImageBitmap(),
            isCustom = true,
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Create Brand Preset",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Configure your whitelabel identity, palette, logo, and shape scale.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                )
            }

            // Live Preview Card
            WhitelabelTheme(brand = draftBrand, darkTheme = isDarkPreview) {
                val previewColors = WhitelabelTheme.colors
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, previewColors.border),
                ) {
                    KoardDiffusedBackdrop(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                BrandLogoMark(height = 22.dp)
                                StatusBadge(
                                    text = "Ready",
                                    containerColor = previewColors.successContainer,
                                    contentColor = previewColors.success,
                                    leadingIcon = Icons.Default.CheckCircle,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = draftBrand.tagline,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = previewColors.textMuted,
                                    )
                                    Text(
                                        text = "$24.00",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                BrandPrimaryButton(
                                    onClick = {},
                                    size = BrandButtonSize.Small,
                                ) {
                                    Text("Tap to Pay", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Brand Identity
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Brand Identity", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                OutlinedTextField(
                    value = brandName,
                    onValueChange = { if (it.length <= 32) brandName = it },
                    label = { Text("Brand Name *") },
                    placeholder = { Text("e.g. Acme Coffee") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = tagline,
                    onValueChange = { if (it.length <= 40) tagline = it },
                    label = { Text("Tagline") },
                    placeholder = { Text("Tap to Pay") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            HorizontalDivider(color = colors.border)

            // Color Palette Swatches + Custom Hex
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Primary Color Palette", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BrandColorSwatches.forEach { swatch ->
                        val isSelected = swatch.color.toArgb() == primaryColor.toArgb()
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(swatch.color)
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier.border(1.dp, colors.borderStrong, CircleShape)
                                    }
                                )
                                .clickable {
                                    primaryColor = swatch.color
                                    hexInput = String.format("#%06X", 0xFFFFFF and swatch.color.toArgb())
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = swatch.name,
                                    tint = if (swatch.color.luminance() > 0.45f) Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }

                val parsedHex = remember(hexInput) { parsePresetHexColorOrNull(hexInput) }
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { input ->
                        val cleaned = input.uppercase().filter { it == '#' || it in '0'..'9' || it in 'A'..'F' }
                        if (cleaned.length <= 7) {
                            hexInput = cleaned
                            parsePresetHexColorOrNull(cleaned)?.let { primaryColor = it }
                        }
                    },
                    label = { Text("Custom Hex Color") },
                    placeholder = { Text("#16A34A") },
                    isError = hexInput.isNotEmpty() && parsedHex == null,
                    supportingText = if (hexInput.isNotEmpty() && parsedHex == null) {
                        { Text("Enter a 6-digit hex color like #16A34A") }
                    } else null,
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(parsedHex ?: primaryColor)
                                .border(1.dp, colors.borderStrong, CircleShape)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            HorizontalDivider(color = colors.border)

            // Custom Logo Upload
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Custom Logo (Optional)", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.border),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val previewBmp = logoBitmap
                        if (previewBmp != null) {
                            Image(
                                bitmap = previewBmp.asImageBitmap(),
                                contentDescription = "Uploaded logo preview",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .heightIn(max = 28.dp)
                                    .widthIn(max = 120.dp),
                            )
                        } else {
                            Text(
                                text = "Uses brand wordmark",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (previewBmp != null) {
                                BrandOutlinedButton(
                                    onClick = {
                                        logoBitmap = null
                                        logoError = null
                                    },
                                    size = BrandButtonSize.Small,
                                    contentColor = MaterialTheme.colorScheme.error,
                                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Remove logo",
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            BrandTonalButton(
                                onClick = { logoPickerLauncher.launch("image/*") },
                                size = BrandButtonSize.Small,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Upload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (previewBmp != null) "Replace" else "Upload",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
                logoError?.let { err ->
                    ErrorBannerCard(
                        error = presentErrorMessage(err, fallbackTitle = "Logo Upload Failed"),
                    )
                }
            }

            HorizontalDivider(color = colors.border)

            // Shape Scale
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Shape Scale", style = MaterialTheme.typography.labelMedium, color = colors.textMuted)
                BrandConnectedButtonGroup(
                    options = BrandCornerStyle.entries.map { it to it.name },
                    selected = cornerStyle,
                    onSelect = { cornerStyle = it },
                )
            }

            // Animated Backdrop Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Animated Background Diffusion",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Subtle brand-tinted diffusion behind frosted panels",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = enableAnimatedBackdrop,
                    onCheckedChange = { enableAnimatedBackdrop = it },
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Footer Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BrandOutlinedButton(
                    onClick = onDismiss,
                    size = BrandButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge)
                }
                BrandPrimaryButton(
                    onClick = {
                        if (isSaving) return@BrandPrimaryButton
                        isSaving = true
                        coroutineScope.launch {
                            val created = WhitelabelThemeController.createCustomPreset(
                                context = context,
                                brandName = brandName,
                                tagline = tagline,
                                primaryColor = primaryColor,
                                cornerStyle = cornerStyle,
                                enableAnimatedBackdrop = enableAnimatedBackdrop,
                                logoBitmap = logoBitmap,
                            )
                            isSaving = false
                            onCreated(created)
                        }
                    },
                    enabled = brandName.isNotBlank() && !isSaving,
                    size = BrandButtonSize.Medium,
                    modifier = Modifier.weight(1.3f),
                ) {
                    Text(
                        text = if (isSaving) "Saving..." else "Save & Apply",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

private fun parsePresetHexColorOrNull(raw: String): Color? {
    val hex = raw.trim().removePrefix("#")
    if (hex.length != 6) return null
    val rgb = hex.toLongOrNull(16) ?: return null
    return Color((0xFF000000L or rgb).toInt())
}
