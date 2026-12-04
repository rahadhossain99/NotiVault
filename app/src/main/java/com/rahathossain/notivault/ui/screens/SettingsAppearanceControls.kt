package com.rahathossain.notivault.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rahathossain.notivault.data.AppPalette
import com.rahathossain.notivault.data.ThemeMode
import com.rahathossain.notivault.ui.components.ExpressiveEffectsColorSpring
import com.rahathossain.notivault.ui.components.ExpressiveEffectsFloatSpring
import com.rahathossain.notivault.ui.components.ExpressiveSpatialDpSpring
import com.rahathossain.notivault.ui.components.ExpressiveSpatialFloatSpring
import com.rahathossain.notivault.ui.components.ExpressiveSpatialSnappyFloatSpring
import com.rahathossain.notivault.ui.components.performSegmentTick
import com.rahathossain.notivault.ui.theme.GoogleRainbowColors

/**
 * Horizontal balanced row of 6 Google Pixel-style 3-tone circular Material You swatches.
 */
@Composable
fun PixelPaletteSwatchRow(
    selectedPalette: AppPalette,
    onSelectPalette: (AppPalette) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        AppPalette.entries.forEach { palette ->
            PixelMaterialYouSwatchItem(
                palette = palette,
                selected = palette == selectedPalette,
                onClick = { onSelectPalette(palette) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PixelMaterialYouSwatchItem(
    palette: AppPalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "swatchPressScale"
    )
    val ringAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = ExpressiveEffectsFloatSpring,
        label = "swatchRingAlpha"
    )
    val ringScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.82f,
        animationSpec = ExpressiveSpatialSnappyFloatSpring,
        label = "swatchRingScale"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveEffectsColorSpring,
        label = "swatchLabelColor"
    )

    // Resolve live dynamic wallpaper colors for Material You on Android 12+
    val (topColor, bottomLeftColor, bottomRightColor) = remember(palette) {
        if (palette == AppPalette.DYNAMIC_MATERIAL_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dynamic = dynamicLightColorScheme(context)
            Triple(dynamic.primary, dynamic.primaryContainer, dynamic.secondary)
        } else {
            Triple(
                Color(palette.swatchTopHex),
                Color(palette.swatchBottomLeftHex),
                Color(palette.swatchBottomRightHex)
            )
        }
    }

    val ringColor = MaterialTheme.colorScheme.primary
    val subtleRimColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.RadioButton
            ) {
                view.performSegmentTick()
                onClick()
            }
            .semantics { this.selected = selected }
            .padding(vertical = 4.dp)
            .testTag("palette_swatch_${palette.shortLabel.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                },
            contentAlignment = Alignment.Center
        ) {
            // Animated outer 2.2dp primary selection ring
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = ringAlpha
                        scaleX = ringScale
                        scaleY = ringScale
                    }
            ) {
                val strokePx = 2.2.dp.toPx()
                drawCircle(
                    color = ringColor,
                    radius = (size.minDimension - strokePx) / 2f,
                    style = Stroke(width = strokePx)
                )
            }

            // 38dp Pixel-style 3-tone (or conic Prism) circular swatch
            Canvas(modifier = Modifier.size(37.dp)) {
                val diameter = size.minDimension
                val arcSize = Size(diameter, diameter)
                if (palette == AppPalette.GOOGLE_RAINBOW) {
                    drawCircle(
                        brush = Brush.sweepGradient(GoogleRainbowColors),
                        radius = diameter / 2f
                    )
                } else {
                    // Top half: primary tone
                    drawArc(
                        color = topColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset.Zero,
                        size = arcSize
                    )
                    // Bottom-left quadrant: light container tone
                    drawArc(
                        color = bottomLeftColor,
                        startAngle = 90f,
                        sweepAngle = 90f,
                        useCenter = true,
                        topLeft = Offset.Zero,
                        size = arcSize
                    )
                    // Bottom-right quadrant: deep accent tone
                    drawArc(
                        color = bottomRightColor,
                        startAngle = 0f,
                        sweepAngle = 90f,
                        useCenter = true,
                        topLeft = Offset.Zero,
                        size = arcSize
                    )
                }
                // Subtle hairline definition so light swatches remain crisp on white cards
                drawCircle(
                    color = subtleRimColor,
                    radius = (diameter - 0.8.dp.toPx()) / 2f,
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }

            // Crisp centered primary circular checkmark badge when active
            androidx.compose.animation.AnimatedVisibility(
                visible = selected,
                enter = scaleIn(animationSpec = ExpressiveSpatialSnappyFloatSpring) + fadeIn(ExpressiveEffectsFloatSpring),
                exit = scaleOut(animationSpec = ExpressiveEffectsFloatSpring) + fadeOut(ExpressiveEffectsFloatSpring)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "${palette.displayName} selected",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = palette.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Material 3 Expressive Connected Segmented Button Group (System | Light | Dark).
 * Unselected buttons use surfaceContainer with 20dp outer ends & 7dp inner corners.
 * Active button morphs smoothly into a full 20dp pill filled with primary and onPrimary content.
 */
@Composable
fun ConnectedThemeModeSelector(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val modes = remember {
        listOf(
            Triple(ThemeMode.SYSTEM, "System", Icons.Filled.Contrast),
            Triple(ThemeMode.LIGHT, "Light", Icons.Filled.LightMode),
            Triple(ThemeMode.DARK, "Dark", Icons.Filled.DarkMode)
        )
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        modes.forEachIndexed { index, (mode, label, icon) ->
            ConnectedThemeSegmentButton(
                label = label,
                icon = icon,
                selected = selectedMode == mode,
                isFirst = index == 0,
                isLast = index == modes.lastIndex,
                onClick = { onSelectMode(mode) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("theme_mode_${mode.id}")
            )
        }
    }
}

@Composable
private fun ConnectedThemeSegmentButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val startTarget = when {
        selected -> 20.dp
        isFirst -> 20.dp
        else -> 7.dp
    }
    val endTarget = when {
        selected -> 20.dp
        isLast -> 20.dp
        else -> 7.dp
    }

    val startCorner by animateDpAsState(
        targetValue = if (isPressed) (startTarget - 4.dp).coerceAtLeast(6.dp) else startTarget,
        animationSpec = ExpressiveSpatialDpSpring,
        label = "segmentStartCorner"
    )
    val endCorner by animateDpAsState(
        targetValue = if (isPressed) (endTarget - 4.dp).coerceAtLeast(6.dp) else endTarget,
        animationSpec = ExpressiveSpatialDpSpring,
        label = "segmentEndCorner"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "segmentScale"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = ExpressiveEffectsColorSpring,
        label = "segmentBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveEffectsColorSpring,
        label = "segmentFg"
    )

    val shape = RoundedCornerShape(
        topStart = startCorner,
        bottomStart = startCorner,
        topEnd = endCorner,
        bottomEnd = endCorner
    )

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.RadioButton
            ) {
                if (!selected) {
                    view.performSegmentTick()
                }
                onClick()
            }
            .semantics { this.selected = selected },
        shape = shape,
        color = bgColor
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
