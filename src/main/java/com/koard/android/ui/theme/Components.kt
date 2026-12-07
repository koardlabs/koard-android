package com.koard.android.ui.theme

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Contactless
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.toShape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import com.koard.android.utils.UiError
import com.koard.android.utils.UiErrorAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive motion specs using spring physics for fluid, tactile transitions.
 */
object MaterialMotion {
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    fun tabTransition(): ContentTransform =
        (fadeIn(spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)) +
            slideInVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { it / 28 }) togetherWith
            fadeOut(tween(130, easing = EmphasizedAccelerate))

    fun stateTransition(): ContentTransform =
        (fadeIn(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMedium)) +
            scaleIn(
                initialScale = 0.90f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )) togetherWith fadeOut(tween(140, easing = EmphasizedAccelerate))
}

/**
 * Renders the active whitelabel brand logo:
 * 1. Custom uploaded logo bitmap (if configured in Settings)
 * 2. Bundled brand drawable resource (auto-tinted white on dark surfaces)
 * 3. Styled wordmark fallback
 */
@Composable
fun BrandLogoMark(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    forceWhite: Boolean = false,
) {
    val brand = WhitelabelTheme.brand
    val isDarkSurface = forceWhite || MaterialTheme.colorScheme.surface.luminance() < 0.35f

    when {
        brand.customLogoBitmap != null -> {
            Image(
                bitmap = brand.customLogoBitmap,
                contentDescription = brand.brandName,
                contentScale = ContentScale.Fit,
                modifier = modifier.height(height),
            )
        }
        brand.logoRes != null -> {
            Image(
                painter = painterResource(brand.logoRes),
                contentDescription = brand.brandName,
                contentScale = ContentScale.Fit,
                colorFilter = if (isDarkSurface) ColorFilter.tint(Color.White) else null,
                modifier = modifier.height(height),
            )
        }
        else -> {
            Text(
                text = brand.brandName,
                style = MaterialTheme.typography.titleLarge,
                color = if (forceWhite) Color.White else MaterialTheme.colorScheme.primary,
                modifier = modifier,
            )
        }
    }
}

/**
 * Lightly animated background for Koard: mainly crisp white (or deep forest in dark mode)
 * with slow, organic green diffusion that breathes subtly through frosted panels.
 */
@Composable
fun KoardDiffusedBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val brand = WhitelabelTheme.brand
    val baseBg = MaterialTheme.colorScheme.background
    val isDark = baseBg.luminance() < 0.35f

    if (!brand.enableAnimatedBackdrop) {
        Box(modifier = modifier.fillMaxSize().background(baseBg), content = content)
        return
    }

    val transition = rememberInfiniteTransition(label = "koard_diffusion")
    val drift1 = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift1",
    )
    val drift2 = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift2",
    )
    val drift3 = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 19000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift3",
    )

    // Keep canvas crisply white in light mode; subtle brand-tinted diffusion peeks through frosted panels
    val primaryTint = MaterialTheme.colorScheme.primary
    val containerTint = MaterialTheme.colorScheme.primaryContainer
    val orbPrimary = if (isDark) primaryTint.copy(alpha = 0.16f) else primaryTint.copy(alpha = 0.06f)
    val orbMint = if (isDark) primaryTint.copy(alpha = 0.10f) else primaryTint.copy(alpha = 0.10f)
    val orbSoft = if (isDark) TapDarkPlumGlow.copy(alpha = 0.14f) else containerTint.copy(alpha = 0.24f)

    Box(modifier = modifier.fillMaxSize().background(baseBg)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val d1 = drift1.value
            val d2 = drift2.value
            val d3 = drift3.value

            // Top-right soft green diffusion
            val c1 = Offset(w * (0.78f + 0.12f * d1), h * (0.14f + 0.08f * d2))
            val r1 = w * 0.72f
            drawCircle(
                brush = Brush.radialGradient(listOf(orbPrimary, Color.Transparent), center = c1, radius = r1),
                radius = r1,
                center = c1,
            )

            // Mid-left mint diffusion behind cards
            val c2 = Offset(w * (0.14f + 0.14f * d2), h * (0.48f - 0.10f * d3))
            val r2 = w * 0.78f
            drawCircle(
                brush = Brush.radialGradient(listOf(orbMint, Color.Transparent), center = c2, radius = r2),
                radius = r2,
                center = c2,
            )

            // Lower-right pale mint wash
            val c3 = Offset(w * (0.76f - 0.16f * d3), h * (0.82f - 0.08f * d1))
            val r3 = w * 0.68f
            drawCircle(
                brush = Brush.radialGradient(listOf(orbSoft, Color.Transparent), center = c3, radius = r3),
                radius = r3,
                center = c3,
            )
        }
        content()
    }
}

/**
 * Clean section label in M3 Expressive / Tap for Everything style.
 * Uses muted neutral ink by default so brand green stays focused on primary CTAs & ready states.
 */
@Composable
fun BrandEyebrow(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = WhitelabelTheme.colors.textMuted,
) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
        color = color,
        modifier = modifier,
    )
}

/**
 * Material 3 Expressive frosted card (`large` 16dp or `extraLarge` 28dp corners).
 * Uses translucent white surface fill so Koard's subtle animated green diffusion reads softly through panels.
 */
@Composable
fun BrandCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
    borderColor: Color = WhitelabelTheme.colors.border,
    shape: Shape = MaterialTheme.shapes.large,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Material 3 Expressive pill / rounded status badge with optional leading icon.
 */
@Composable
fun StatusBadge(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    borderColor: Color = Color.Transparent,
) {
    Surface(
        modifier = modifier,
        shape = WhitelabelTheme.brand.cornerStyle.badgeShape,
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
            )
        }
    }
}

typealias BannerSeverity = com.koard.android.utils.BannerSeverity

/**
 * Persistent M3 Expressive diagnostic banner for failed device/SDK checks
 * (e.g., Developer Mode enabled, Visa Kernel verification failure, enrollment failure).
 */
@Composable
fun PersistentStatusBanner(
    title: String,
    message: String,
    severity: BannerSeverity = BannerSeverity.Error,
    icon: ImageVector = if (severity == BannerSeverity.Error) Icons.Default.ErrorOutline else Icons.Default.WarningAmber,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = WhitelabelTheme.colors
    val containerColor = when (severity) {
        BannerSeverity.Error -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.92f)
        BannerSeverity.Warning -> colors.warningContainer.copy(alpha = 0.92f)
    }
    val accentColor = when (severity) {
        BannerSeverity.Error -> MaterialTheme.colorScheme.error
        BannerSeverity.Warning -> colors.warning
    }
    val onContainerColor = when (severity) {
        BannerSeverity.Error -> MaterialTheme.colorScheme.onErrorContainer
        BannerSeverity.Warning -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TonalIconContainer(
                icon = icon,
                contentDescription = null,
                size = 36.dp,
                containerColor = accentColor.copy(alpha = 0.16f),
                contentColor = accentColor,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = onContainerColor,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = onContainerColor.copy(alpha = 0.86f),
                )
                if (actionLabel != null && onActionClick != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = onActionClick,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp),
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = accentColor,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Renders a structured [UiError] inside [PersistentStatusBanner] with automatic wiring
 * for contextual actions (Developer Options, Play Store Visa Kernel, App Info, or Retry).
 */
@Composable
fun ErrorBannerCard(
    error: UiError,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    val resolvedAction: (() -> Unit)? = when (error.action) {
        UiErrorAction.NONE -> null
        UiErrorAction.OPEN_DEVELOPER_OPTIONS -> {
            {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
        UiErrorAction.INSTALL_VISA_KERNEL -> {
            { uriHandler.openUri("https://play.google.com/store/apps/details?id=com.visa.kic.app.kernel") }
        }
        UiErrorAction.OPEN_APP_INFO -> {
            {
                runCatching {
                    context.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", context.packageName, null),
                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        }
        UiErrorAction.RETRY -> onRetry
    }

    PersistentStatusBanner(
        title = error.title,
        message = error.message,
        severity = error.severity,
        icon = error.icon,
        actionLabel = if (resolvedAction != null) error.actionLabel else null,
        onActionClick = resolvedAction,
        modifier = modifier,
    )
}

/**
 * Section eyebrow with an optional crisp leading icon (neutral by default).
 */
@Composable
fun SectionHeaderRow(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = WhitelabelTheme.colors.textMuted,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp),
        )
        BrandEyebrow(text = title, color = tint)
    }
}

/**
 * Circular tonal icon container from the M3 Design Kit (Avatars / Leading icons).
 * Defaults to neutral tonal surface so green stays reserved for primary actions & positive status.
 */
@Composable
fun TonalIconContainer(
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = containerColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(size * 0.48f),
            )
        }
    }
}

/**
 * Material 3 Design Kit button heights:
 * - [Small]: 40dp (standard M3 button for secondary, settings, and utility actions)
 * - [Medium]: 48dp (prominent primary CTA: Sale, Sign in, Enroll)
 * - [Large]: 56dp (hero / full-bleed terminal action)
 */
enum class BrandButtonSize(val height: Dp, val horizontalPadding: Dp) {
    Small(40.dp, 16.dp),
    Medium(48.dp, 20.dp),
    Large(56.dp, 24.dp),
}

/**
 * Material 3 Expressive Filled Button with spring press-shape morphing.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BrandPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: BrandButtonSize = BrandButtonSize.Medium,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    content: @Composable RowScope.() -> Unit,
) {
    val pressedShape = when (WhitelabelTheme.brand.cornerStyle) {
        BrandCornerStyle.Expressive -> RoundedCornerShape(12.dp)
        BrandCornerStyle.Subtle -> RoundedCornerShape(6.dp)
        BrandCornerStyle.Sharp -> RoundedCornerShape(0.dp)
    }
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(size.height),
        shapes = ButtonDefaults.shapes(
            shape = WhitelabelTheme.brand.cornerStyle.buttonShape,
            pressedShape = pressedShape,
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = size.horizontalPadding, vertical = 8.dp),
        content = content,
    )
}

/**
 * Material 3 Expressive Filled Tonal Button with spring press-shape morphing.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BrandTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: BrandButtonSize = BrandButtonSize.Medium,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    content: @Composable RowScope.() -> Unit,
) {
    val pressedShape = when (WhitelabelTheme.brand.cornerStyle) {
        BrandCornerStyle.Expressive -> RoundedCornerShape(12.dp)
        BrandCornerStyle.Subtle -> RoundedCornerShape(6.dp)
        BrandCornerStyle.Sharp -> RoundedCornerShape(0.dp)
    }
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(size.height),
        shapes = ButtonDefaults.shapes(
            shape = WhitelabelTheme.brand.cornerStyle.buttonShape,
            pressedShape = pressedShape,
        ),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        contentPadding = PaddingValues(horizontal = size.horizontalPadding, vertical = 8.dp),
        content = content,
    )
}

/**
 * Material 3 Expressive Outlined Button with spring press-shape morphing.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BrandOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: BrandButtonSize = BrandButtonSize.Small,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = WhitelabelTheme.colors.borderStrong,
    content: @Composable RowScope.() -> Unit,
) {
    val pressedShape = when (WhitelabelTheme.brand.cornerStyle) {
        BrandCornerStyle.Expressive -> RoundedCornerShape(12.dp)
        BrandCornerStyle.Subtle -> RoundedCornerShape(6.dp)
        BrandCornerStyle.Sharp -> RoundedCornerShape(0.dp)
    }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(size.height),
        shapes = ButtonDefaults.shapes(
            shape = WhitelabelTheme.brand.cornerStyle.buttonShape,
            pressedShape = pressedShape,
        ),
        border = BorderStroke(1.dp, if (enabled) borderColor else borderColor.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
        contentPadding = PaddingValues(horizontal = size.horizontalPadding, vertical = 8.dp),
        content = content,
    )
}

/**
 * Material 3 Expressive Connected Toggle Button Group replacing legacy segmented button rows.
 * Dynamically morphs corner shapes on press and selection with spring physics.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> BrandConnectedButtonGroup(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        options.forEachIndexed { index, (value, label) ->
            val isChecked = selected == value
            val shapes = when {
                options.size == 1 -> ToggleButtonDefaults.shapes()
                index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            ToggleButton(
                checked = isChecked,
                onCheckedChange = { if (it) onSelect(value) },
                shapes = shapes,
                colors = ToggleButtonDefaults.tonalToggleButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .semantics { role = Role.RadioButton },
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Material 3 Expressive morphing polygon LoadingIndicator.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BrandLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    LoadingIndicator(
        modifier = modifier,
        color = color,
    )
}

/**
 * Material 3 Expressive ContainedLoadingIndicator for prominent loading states.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BrandContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    indicatorColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    ContainedLoadingIndicator(
        modifier = modifier,
        containerColor = containerColor,
        indicatorColor = indicatorColor,
    )
}

/**
 * Tap for Everything dark atmospheric backdrop (KitScreens.tsx: RIPPLE_COLORS / MESH)
 * with smooth slow ambient drift for the live Tap / Processing stage.
 *
 * The stage tint is animated rather than swapped so the moment the transaction is captured
 * reads as the room warming to green instead of a hard cut, and the glow blooms outward once
 * on a terminal outcome.
 */
@Composable
fun TapStageBackdrop(
    modifier: Modifier = Modifier,
    isSuccess: Boolean = false,
    isError: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = WhitelabelTheme.colors
    val isTerminal = isSuccess || isError

    val topColorState = animateColorAsState(
        targetValue = when {
            isSuccess -> TapGreenDarkContainer
            isError -> TapErrorDarkContainer
            else -> colors.stageMid
        },
        animationSpec = tween(durationMillis = 620, easing = MaterialMotion.EmphasizedDecelerate),
        label = "stage_top",
    )
    val glowColorState = animateColorAsState(
        targetValue = when {
            isSuccess -> TapGreenPrimary.copy(alpha = 0.36f)
            isError -> TapErrorLight.copy(alpha = 0.28f)
            else -> colors.stageGlow.copy(alpha = 0.42f)
        },
        animationSpec = tween(durationMillis = 620, easing = MaterialMotion.EmphasizedDecelerate),
        label = "stage_glow",
    )
    val bottomColor = colors.stageDeep

    // One-shot bloom: the primary glow swells and settles as the outcome lands.
    val bloom = remember { Animatable(0f) }
    LaunchedEffect(isTerminal) {
        if (isTerminal) {
            bloom.snapTo(0f)
            bloom.animateTo(1f, tween(durationMillis = 760, easing = MaterialMotion.EmphasizedDecelerate))
        } else {
            bloom.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
        }
    }

    val transition = rememberInfiniteTransition(label = "tap_stage")
    val driftState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "stage_drift",
    )

    // All animated values are read strictly inside Canvas (draw phase) so the backdrop
    // never triggers recomposition of TransactionProcessingSheet during NFC card reads.
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(Brush.verticalGradient(listOf(topColorState.value, bottomColor)))
            val drift = driftState.value
            val glowColor = glowColorState.value
            val bloomScale = 1f + 0.18f * sin(bloom.value * PI.toFloat())
            val primaryRadius = size.width * 0.85f * bloomScale
            val c1 = Offset(size.width * (0.82f + 0.08f * drift), size.height * (0.18f + 0.06f * drift))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(glowColor, Color.Transparent),
                    center = c1,
                    radius = primaryRadius,
                ),
                radius = primaryRadius,
                center = c1,
            )
            val c2 = Offset(size.width * (0.18f - 0.06f * drift), size.height * (0.76f - 0.06f * drift))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.stageAccent.copy(alpha = 0.18f), Color.Transparent),
                    center = c2,
                    radius = size.width * 0.72f,
                ),
                radius = size.width * 0.72f,
                center = c2,
            )
        }
        content()
    }
}

enum class StageSealState {
    Preparing,
    ReadyForTap,
    CardDetected,
    PinEntry,
    Processing,
    Success,
    Error,
}

/**
 * Continuous motion parameters for one reader stage.
 *
 * Every field is a rate or an amplitude rather than a duration, so moving between stages
 * interpolates these values while the underlying clocks keep running. Keying an
 * `infiniteRepeatable` on the stage instead would restart its animation on every reader
 * callback, which is what made the Preparing → Ready → Detected → Captured run stutter.
 */
private data class StageMotion(
    /** Sweep-arc and seal-shape rotation rate. */
    val spinDegPerSecond: Float,
    /** Halo ripple rate. */
    val ringCyclesPerSecond: Float,
    /** Halo ripple opacity multiplier; 0 parks the ripples for terminal stages. */
    val ringIntensity: Float,
    /** 0 = ripples travel outward (invite the tap), 1 = inward (data being drawn in). */
    val ringInward: Float,
    /** Comet sweep opacity. */
    val sweepAlpha: Float,
    /** Halo breathing amplitude and rate. */
    val breatheAmplitude: Float,
    val breatheCyclesPerSecond: Float,
    /** Filled inner glow opacity. */
    val coreAlpha: Float,
    /** Outline shell opacity. */
    val shellAlpha: Float,
    /** How far the ripple travels past the shell; 1 = normal, >1 = a bigger pulse. */
    val ringReach: Float = 1f,
)

private fun stageMotionFor(state: StageSealState): StageMotion = when (state) {
    // Warming up: the loading indicator already morphs on its own, so the halo behind it
    // stays almost still — no sweep, no ripples competing with it.
    StageSealState.Preparing -> StageMotion(
        spinDegPerSecond = 10f, ringCyclesPerSecond = 0.35f, ringIntensity = 0f, ringInward = 0f,
        sweepAlpha = 0f, breatheAmplitude = 0.020f, breatheCyclesPerSecond = 0.35f,
        coreAlpha = 0.14f, shellAlpha = 0.26f,
    )
    // Inviting the tap: large, slow, unhurried pulses breathing outward — confident, not busy.
    StageSealState.ReadyForTap -> StageMotion(
        spinDegPerSecond = 42f, ringCyclesPerSecond = 0.26f, ringIntensity = 1.00f, ringInward = 0f,
        sweepAlpha = 0.52f, breatheAmplitude = 0.060f, breatheCyclesPerSecond = 0.26f,
        coreAlpha = 0.22f, shellAlpha = 0.42f, ringReach = 1.6f,
    )
    // Contact: no continuous ripple at all — just a single simple pulse on arrival, the same
    // move Captured uses, so the moment reads as "acknowledged" rather than "still working."
    StageSealState.CardDetected -> StageMotion(
        spinDegPerSecond = 0f, ringCyclesPerSecond = 0f, ringIntensity = 0f, ringInward = 1f,
        sweepAlpha = 0f, breatheAmplitude = 0.022f, breatheCyclesPerSecond = 0.70f,
        coreAlpha = 0.26f, shellAlpha = 0.42f,
    )
    StageSealState.PinEntry -> StageMotion(
        spinDegPerSecond = 24f, ringCyclesPerSecond = 0.48f, ringIntensity = 0.50f, ringInward = 0.20f,
        sweepAlpha = 0.34f, breatheAmplitude = 0.032f, breatheCyclesPerSecond = 0.54f,
        coreAlpha = 0.22f, shellAlpha = 0.40f,
    )
    // Authorizing: ripples reverse inward while the loading indicator works.
    StageSealState.Processing -> StageMotion(
        spinDegPerSecond = 46f, ringCyclesPerSecond = 0.82f, ringIntensity = 0.58f, ringInward = 1f,
        sweepAlpha = 0.40f, breatheAmplitude = 0.024f, breatheCyclesPerSecond = 0.82f,
        coreAlpha = 0.24f, shellAlpha = 0.38f,
    )
    // Captured: ripples stop, one burst fires, and the scallop keeps a clearly visible,
    // unhurried spin — a proud little flourish, not a frantic one.
    StageSealState.Success -> StageMotion(
        spinDegPerSecond = 30f, ringCyclesPerSecond = 0.30f, ringIntensity = 0f, ringInward = 0f,
        sweepAlpha = 0f, breatheAmplitude = 0.018f, breatheCyclesPerSecond = 0.30f,
        coreAlpha = 0.30f, shellAlpha = 0.50f,
    )
    StageSealState.Error -> StageMotion(
        spinDegPerSecond = 0f, ringCyclesPerSecond = 0.30f, ringIntensity = 0f, ringInward = 0f,
        sweepAlpha = 0f, breatheAmplitude = 0.014f, breatheCyclesPerSecond = 0.34f,
        coreAlpha = 0.26f, shellAlpha = 0.46f,
    )
}

/**
 * Stage parameters cross-fade on Material 3's own "effects" motion token — the M3 Expressive
 * spring tuned for non-spatial properties (opacity, color, numeric blends) rather than a
 * hand-rolled tween.
 */
@Composable
private fun stageParamSpec(): FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultEffectsSpec()

/**
 * Stages whose bodies render identically share one [AnimatedContent] key.
 *
 * Preparing and Processing are both the loading indicator, so keying them separately would
 * crossfade it with itself and restart its morph in the middle of the flow.
 */
private val StageSealState.sealBodyKey: StageSealState
    get() = if (this == StageSealState.Processing) StageSealState.Preparing else this

/**
 * Per-transition body motion, playful-pass: every entrance now names a bounce character —
 * [SpringCharacter] — the same vocabulary as the superdesign exploration (snappy /
 * playful-medium / extra-bouncy / super-overshoot / shake). The two calmest characters are
 * literally Material 3's own `motionScheme` spatial tokens (`slowSpatialSpec` /
 * `defaultSpatialSpec`), passed in from the composable caller; the celebratory/attention
 * states intentionally go lower-damping than any M3 token offers, for emphasis.
 */
private fun AnimatedContentTransitionScope<StageSealState>.sealBodyTransition(
    calmSpatialSpec: FiniteAnimationSpec<Float>,
    mediumSpatialSpec: FiniteAnimationSpec<Float>,
    snappySpatialSpec: FiniteAnimationSpec<Float>,
): ContentTransform {
    val from = initialState
    val to = targetState
    val transform = when {
        // super-overshoot: the biggest, bounciest entrance in the whole flow.
        to == StageSealState.Success ->
            (
                fadeIn(tween(220, easing = MaterialMotion.EmphasizedDecelerate)) +
                    scaleIn(
                        animationSpec = spring(dampingRatio = 0.32f, stiffness = Spring.StiffnessMediumLow),
                        initialScale = 0.50f,
                    )
                ) togetherWith (
                fadeOut(tween(140, easing = MaterialMotion.EmphasizedAccelerate)) +
                    scaleOut(animationSpec = tween(180, easing = MaterialMotion.EmphasizedAccelerate), targetScale = 1.18f)
                )

        // shake: a punchy pop, then the shake Animatable (below) takes over.
        to == StageSealState.Error ->
            (
                fadeIn(tween(120)) +
                    scaleIn(
                        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
                        initialScale = 1.30f,
                    )
                ) togetherWith (fadeOut(tween(100)) + scaleOut(animationSpec = tween(130), targetScale = 0.86f))

        // snappy: a quick, cheerful bounce on arrival — M3's own fast spatial spring, with a
        // bigger starting jump than a calm landing would use.
        to == StageSealState.CardDetected ->
            (
                fadeIn(tween(140, easing = MaterialMotion.EmphasizedDecelerate)) +
                    scaleIn(animationSpec = snappySpatialSpec, initialScale = 0.78f)
                ) togetherWith (fadeOut(tween(110)) + scaleOut(animationSpec = tween(130), targetScale = 1.06f))

        // playful-low: Material 3's own slow spatial spring — still has real spring energy,
        // just the least bouncy character in the set, as the read hands off to the network.
        to == StageSealState.Preparing ->
            (
                fadeIn(tween(240, easing = MaterialMotion.EmphasizedDecelerate)) +
                    scaleIn(animationSpec = calmSpatialSpec, initialScale = 0.84f)
                ) togetherWith (
                fadeOut(tween(180, easing = MaterialMotion.EmphasizedAccelerate)) +
                    scaleOut(animationSpec = tween(200, easing = MaterialMotion.EmphasizedAccelerate), targetScale = 1.08f)
                )

        // playful-medium: leaving the indicator for the tap target, overlapping so one
        // dissolves into the other, on M3's default spatial spring.
        from == StageSealState.Preparing && to == StageSealState.ReadyForTap ->
            (
                fadeIn(tween(280, delayMillis = 60, easing = MaterialMotion.EmphasizedDecelerate)) +
                    scaleIn(animationSpec = mediumSpatialSpec, initialScale = 0.76f)
                ) togetherWith (
                fadeOut(tween(200, easing = MaterialMotion.EmphasizedAccelerate)) +
                    scaleOut(animationSpec = tween(220, easing = MaterialMotion.EmphasizedAccelerate), targetScale = 0.90f)
                )

        // extra-bouncy: the widest, most confident invitation — a retry back to ReadyForTap
        // (not the first Preparing hand-off above) gets the same exaggerated energy.
        to == StageSealState.ReadyForTap ->
            (
                fadeIn(tween(220, easing = MaterialMotion.EmphasizedDecelerate)) +
                    scaleIn(
                        animationSpec = spring(dampingRatio = 0.40f, stiffness = Spring.StiffnessMediumLow),
                        initialScale = 0.68f,
                    )
                ) togetherWith (fadeOut(tween(160)) + scaleOut(animationSpec = tween(180), targetScale = 1.10f))

        // playful-medium: M3's default spatial spring for the PIN prompt.
        to == StageSealState.PinEntry ->
            (
                fadeIn(tween(200, easing = MaterialMotion.EmphasizedDecelerate)) +
                    scaleIn(animationSpec = mediumSpatialSpec, initialScale = 0.80f)
                ) togetherWith (fadeOut(tween(150)) + scaleOut(animationSpec = tween(170), targetScale = 1.04f))

        else -> MaterialMotion.stateTransition()
    }
    // Both branches render at the same footprint; disabling the clip keeps overshoot visible.
    return transform using SizeTransform(clip = false)
}

/**
 * Unified Material 3 Expressive stage indicator for all Tap states, driven by one continuous
 * animation clock so the reader's Preparing → ReadyForTap → CardDetected → Processing →
 * Captured progression plays as a single uninterrupted motion.
 *
 * - [StageSealState.Preparing] / [StageSealState.Processing]: official M3 Expressive
 *   [ContainedLoadingIndicator], tinted with the live stage color so the hand-off into the tap
 *   target is a color morph rather than a swap.
 * - [StageSealState.ReadyForTap]: official [MaterialShapes] with large, slow outward ripples
 *   inviting the tap.
 * - [StageSealState.CardDetected]: no continuous ripple — a single simple pulse on arrival,
 *   the same move terminal states use, so contact reads as "acknowledged" rather than "still
 *   working."
 * - [StageSealState.PinEntry] / [StageSealState.Processing]: official [MaterialShapes] with a
 *   rotating comet sweep and halo ripples that reverse inward while authorizing.
 * - Terminal states fire the same one-shot pulse (plus a short shake on error) and then rest,
 *   instead of looping. Every ripple — continuous or one-shot — draws the same [RippleRingCount]
 *   rings, so no stage looks busier than another just by showing more of them.
 * - [StageSealState.Success] keeps a clearly visible, unhurried spin on the scallop while it
 *   holds — not just the one-shot entrance.
 * - Playful pass: every body entrance ([sealBodyTransition]) names a bounce character, the
 *   calmer ones built on Material 3's own `motionScheme` spatial tokens
 *   (`slowSpatialSpec`/`defaultSpatialSpec`/`fastSpatialSpec`); the celebratory states
 *   deliberately go bouncier than any M3 token for emphasis. The shape itself also carries a
 *   squash-and-stretch wobble as it lands (an underdamped spring overshooting past its target),
 *   not just an overall scale change.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnimatedStageSeal(
    state: StageSealState,
    modifier: Modifier = Modifier,
    size: Dp = 116.dp,
) {
    val targetSealColor = when (state) {
        StageSealState.Preparing -> MaterialTheme.colorScheme.secondary
        StageSealState.ReadyForTap -> TapGreenPrimary // Semantic ready state
        StageSealState.CardDetected -> MaterialTheme.colorScheme.primary
        StageSealState.PinEntry -> MaterialTheme.colorScheme.tertiary
        StageSealState.Processing -> MaterialTheme.colorScheme.primary
        StageSealState.Success -> TapGreenPrimary // Semantic success state
        StageSealState.Error -> TapErrorLight
    }
    val sealColor by animateColorAsState(
        targetValue = targetSealColor,
        animationSpec = tween(durationMillis = 460, easing = MaterialMotion.EmphasizedDecelerate),
        label = "seal_color",
    )

    val isTerminal = state == StageSealState.Success || state == StageSealState.Error

    // Material 3's own spatial motion tokens — the calmer body transitions below are built on
    // these rather than hand-rolled springs; only the celebratory states intentionally go
    // past them (see sealBodyTransition).
    val calmSpatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val mediumSpatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val snappySpatialSpec = MaterialTheme.motionScheme.fastSpatialSpec<Float>()

    // --- Stage parameters: held as State<Float> so reads occur in draw phase (zero recompositions) ---
    val motion = stageMotionFor(state)
    val spinSpeed = animateFloatAsState(motion.spinDegPerSecond, stageParamSpec(), label = "spin_speed")
    val ringSpeed = animateFloatAsState(motion.ringCyclesPerSecond, stageParamSpec(), label = "ring_speed")
    val breatheSpeed = animateFloatAsState(motion.breatheCyclesPerSecond, stageParamSpec(), label = "breathe_speed")
    val ringIntensityState = animateFloatAsState(motion.ringIntensity, stageParamSpec(), label = "ring_intensity")
    val ringInwardState = animateFloatAsState(motion.ringInward, stageParamSpec(), label = "ring_inward")
    val sweepAlphaState = animateFloatAsState(motion.sweepAlpha, stageParamSpec(), label = "sweep_alpha")
    val breatheAmplitudeState = animateFloatAsState(motion.breatheAmplitude, stageParamSpec(), label = "breathe_amp")
    val coreAlphaState = animateFloatAsState(motion.coreAlpha, stageParamSpec(), label = "core_alpha")
    val shellAlphaState = animateFloatAsState(motion.shellAlpha, stageParamSpec(), label = "shell_alpha")
    val ringReachState = animateFloatAsState(motion.ringReach, stageParamSpec(), label = "ring_reach")
    val squarenessState = animateFloatAsState(
        targetValue = if (state == StageSealState.CardDetected) 1f else 0f,
        animationSpec = stageParamSpec(),
        label = "halo_squareness",
    )

    // --- Shared continuous clock: phases accumulate, so a rate change never jumps ---
    val spinAngle = remember { mutableFloatStateOf(0f) }
    val ringPhase = remember { mutableFloatStateOf(0f) }
    val breathePhase = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var previousFrame = 0L
        while (true) {
            withInfiniteAnimationFrameMillis { frameMillis ->
                // Clamp the delta so a dropped frame or a backgrounded screen cannot lurch the phase.
                val deltaSeconds = if (previousFrame == 0L) {
                    0f
                } else {
                    (frameMillis - previousFrame).coerceIn(0L, 64L) / 1000f
                }
                previousFrame = frameMillis
                spinAngle.value = (spinAngle.value + deltaSeconds * spinSpeed.value) % 360f
                ringPhase.value = (ringPhase.value + deltaSeconds * ringSpeed.value) % 1f
                breathePhase.value = (breathePhase.value + deltaSeconds * breatheSpeed.value) % 1f
            }
        }
    }

    // --- One-shot accents ---
    // Every stage change gives the halo a gentle settle; terminal stages add a ring burst.
    val haloSettle = remember { Animatable(1f) }
    val burst = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }

    val firesPulse = isTerminal || state == StageSealState.CardDetected

    LaunchedEffect(state) {
        launch {
            haloSettle.snapTo(if (isTerminal) 0.90f else 0.96f)
            haloSettle.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.64f, stiffness = Spring.StiffnessMediumLow),
            )
        }
        launch {
            if (firesPulse) {
                burst.snapTo(0f)
                val pulseDurationMs = if (isTerminal) 880 else 420
                burst.animateTo(1f, tween(durationMillis = pulseDurationMs, easing = MaterialMotion.EmphasizedDecelerate))
            } else {
                burst.snapTo(0f)
            }
        }
        launch {
            if (state == StageSealState.Error) {
                shake.snapTo(0f)
                shake.animateTo(
                    targetValue = 0f,
                    animationSpec = keyframes {
                        durationMillis = 440
                        1f at 60
                        -0.78f at 135
                        0.52f at 215
                        -0.28f at 300
                        0f at 440
                    },
                )
            } else {
                shake.snapTo(0f)
            }
        }
    }

    // Felt feedback: never vibrate on CardDetected (when the card must stay still for NFC APDU read);
    // vibrate only on ReadyForTap, Processing (card read finished), Success, and Error.
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(state) {
        when (state) {
            StageSealState.ReadyForTap -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
            StageSealState.Processing -> haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            StageSealState.Success -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            StageSealState.Error -> haptics.performHapticFeedback(HapticFeedbackType.Reject)
            else -> Unit
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationX = shake.value * 7.dp.toPx() },
        contentAlignment = Alignment.Center,
    ) {
        // Ambient halo, travelling ripples, comet sweep and terminal burst.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerRadius = this.size.minDimension / 2f
            val ringIntensity = ringIntensityState.value
            val ringInward = ringInwardState.value
            val sweepAlpha = sweepAlphaState.value
            val breatheAmplitude = breatheAmplitudeState.value
            val coreAlpha = coreAlphaState.value
            val shellAlpha = shellAlphaState.value
            val ringReach = ringReachState.value
            val squareness = squarenessState.value
            val breathe = (1f + breatheAmplitude * sin(TwoPi * breathePhase.value)) * haloSettle.value

            // Morphs smoothly between a circle (0f) and a matching rounded square (1f) for CardDetected.
            fun drawStageContour(
                radius: Float,
                color: Color,
                style: DrawStyle = Fill,
            ) {
                val corner = lerp(radius, radius * 0.34f, squareness)
                drawRoundRect(
                    color = color,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    cornerRadius = CornerRadius(corner, corner),
                    style = style,
                )
            }

            // Ripples: staggered rings on a sine envelope, so they fade in and out of
            // existence instead of popping at the phase wrap. ringReach lets a state (ReadyForTap)
            // ask for a bigger pulse without a separate mechanism.
            if (ringIntensity > 0.01f) {
                repeat(RippleRingCount) { index ->
                    val phase = (ringPhase.value + index / RippleRingCount.toFloat()) % 1f
                    val outward = (0.58f + 0.46f * phase) * ringReach
                    val inward = (1.06f - 0.48f * phase) * ringReach
                    val envelope = sin(phase * PI.toFloat())
                    drawStageContour(
                        radius = outerRadius * lerp(outward, inward, ringInward),
                        color = sealColor.copy(alpha = envelope * 0.44f * ringIntensity),
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
            }

            // Comet sweep around the shell: the "reader is live" tell.
            if (sweepAlpha > 0.01f) {
                val sweepRadius = (outerRadius - 2.dp.toPx()) * breathe.coerceAtMost(1.02f)
                rotate(degrees = spinAngle.value, pivot = center) {
                    drawArc(
                        color = sealColor.copy(alpha = sweepAlpha),
                        startAngle = -96f,
                        sweepAngle = 62f,
                        useCenter = false,
                        topLeft = Offset(center.x - sweepRadius, center.y - sweepRadius),
                        size = Size(sweepRadius * 2f, sweepRadius * 2f),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = sealColor.copy(alpha = sweepAlpha * 0.4f),
                        startAngle = -150f,
                        sweepAngle = 44f,
                        useCenter = false,
                        topLeft = Offset(center.x - sweepRadius, center.y - sweepRadius),
                        size = Size(sweepRadius * 2f, sweepRadius * 2f),
                        style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
            }

            // Static shell + inner glow (morphs to rounded-square contour on CardDetected).
            drawStageContour(
                radius = (outerRadius - 2.dp.toPx()) * breathe.coerceAtMost(1.02f),
                color = sealColor.copy(alpha = shellAlpha),
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawStageContour(
                radius = outerRadius * 0.80f * breathe,
                color = sealColor.copy(alpha = coreAlpha),
            )

            // One-shot pulse (Captured, Error, and CardDetected): expanding rounded-square frames on
            // CardDetected and circular rings on terminal states.
            if (burst.value > 0f && burst.value < 1f) {
                repeat(RippleRingCount) { index ->
                    val progress = ((burst.value - index * 0.16f) / (1f - index * 0.16f)).coerceIn(0f, 1f)
                    if (progress > 0f) {
                        drawStageContour(
                            radius = outerRadius * lerp(0.56f, 1.48f, progress),
                            color = sealColor.copy(alpha = (1f - progress) * 0.5f),
                            style = Stroke(width = lerp(5.dp.toPx(), 1.dp.toPx(), progress)),
                        )
                    }
                }
                drawStageContour(
                    radius = outerRadius * 0.88f,
                    color = sealColor.copy(alpha = (1f - burst.value) * 0.18f),
                )
            }
        }

        // LoadingIndicator for Preparing/Processing; Cookie12Sided scalloped seal ONLY for Success (captured);
        // clean non-scalloped M3 Expressive shapes for ReadyForTap, CardDetected, PinEntry, and Error.
        AnimatedContent(
            targetState = state.sealBodyKey,
            transitionSpec = { sealBodyTransition(calmSpatialSpec, mediumSpatialSpec, snappySpatialSpec) },
            label = "stage_seal_body",
        ) { currentState ->
            if (currentState == StageSealState.Preparing || currentState == StageSealState.Processing) {
                // Tinted with the live stage color so Preparing → ReadyForTap morphs instead of cutting.
                ContainedLoadingIndicator(
                    modifier = Modifier.size(size * 0.64f),
                    containerColor = sealColor.copy(alpha = 0.20f),
                    indicatorColor = sealColor,
                    polygons = LoadingIndicatorDefaults.IndeterminateIndicatorPolygons,
                )
            } else {
                val sealShape = when (currentState) {
                    StageSealState.Success -> MaterialShapes.Cookie12Sided.toShape() // Scallop reserved for captured/success
                    StageSealState.ReadyForTap -> CircleShape
                    StageSealState.CardDetected -> RoundedCornerShape(14.dp)
                    StageSealState.PinEntry -> MaterialShapes.Pentagon.toShape()
                    StageSealState.Error -> MaterialShapes.Square.toShape()
                    StageSealState.Preparing, StageSealState.Processing -> CircleShape
                }
                val shouldRotate = currentState == StageSealState.Success
                val centerIcon = when (currentState) {
                    StageSealState.ReadyForTap -> Icons.Default.Contactless
                    StageSealState.CardDetected -> Icons.Default.CreditCard
                    StageSealState.PinEntry -> Icons.Default.Pin
                    StageSealState.Success -> Icons.Default.Check
                    else -> Icons.Default.Close
                }

                // The glyph stamps in just after the seal lands rather than arriving welded to it.
                val isCapture = currentState == StageSealState.Success
                val iconStamp = remember { Animatable(if (isCapture) 0.34f else 0.82f) }
                LaunchedEffect(Unit) {
                    if (isCapture) delay(120)
                    iconStamp.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = if (isCapture) 0.42f else 0.70f,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                }

                // Squash & stretch: the silhouette itself carries a little of the bounce as it
                // lands, not just its overall scale. One underdamped spring naturally overshoots
                // past zero and wobbles — exactly a squash↔stretch↔settle, for free. Amplitude
                // varies by how playful the moment is; Error skips it (the shake already covers
                // "something's off" on its own).
                val squashAmount = when (currentState) {
                    StageSealState.Success -> 0.16f
                    StageSealState.ReadyForTap -> 0.14f
                    StageSealState.CardDetected -> 0.12f
                    StageSealState.Error -> 0f
                    else -> 0.06f
                }
                val squash = remember { Animatable(1f) }
                LaunchedEffect(Unit) {
                    squash.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.28f, stiffness = Spring.StiffnessMedium),
                    )
                }

                Box(
                    modifier = Modifier.size(size * 0.64f),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = if (shouldRotate) spinAngle.value else 0f
                                scaleX = 1f + squash.value * squashAmount
                                scaleY = 1f - squash.value * squashAmount
                            }
                            .background(color = sealColor, shape = sealShape)
                    )
                    Icon(
                        imageVector = centerIcon,
                        contentDescription = currentState.name,
                        tint = if (sealColor.luminance() > 0.5f) Color(0xFF111111) else Color.White,
                        modifier = Modifier
                            .size(size * 0.32f)
                            .graphicsLayer {
                                scaleX = iconStamp.value
                                scaleY = iconStamp.value
                                alpha = iconStamp.value.coerceIn(0f, 1f)
                            },
                    )
                }
            }
        }
    }
}

private const val RippleRingCount = 2
private const val TwoPi = (2.0 * PI).toFloat()

/**
 * Convenience wrapper for terminal result seals.
 */
@Composable
fun ScallopedResultSeal(
    isSuccess: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    AnimatedStageSeal(
        state = if (isSuccess) StageSealState.Success else StageSealState.Error,
        modifier = modifier,
        size = size,
    )
}
