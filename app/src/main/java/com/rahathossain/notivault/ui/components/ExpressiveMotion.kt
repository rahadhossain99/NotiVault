package com.rahathossain.notivault.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive Spatial Springs (bouncy physics for shape morphs, press scale, indicator pills).
 */
val ExpressiveSpatialFloatSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow
)

val ExpressiveSpatialDpSpring = spring<Dp>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow
)

val ExpressiveSpatialSnappyFloatSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow
)

val ExpressiveSpatialSizeSpring = spring<IntSize>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow
)

/**
 * Material 3 Expressive Effects Springs (no-bounce physics for color fades, opacity, alpha).
 */
val ExpressiveEffectsFloatSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

val ExpressiveEffectsColorSpring = spring<Color>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow
)

/**
 * Grouped card geometry positions following Android 15/16 Material 3 Expressive grouped lists:
 * Outer corners = 24.dp, inner adjacent corners = 6.dp, gap = 3.dp.
 */
enum class CardGroupPosition {
    SINGLE,
    TOP,
    MIDDLE,
    BOTTOM
}

fun cardGroupPositionOf(index: Int, count: Int): CardGroupPosition {
    return when {
        count <= 1 -> CardGroupPosition.SINGLE
        index == 0 -> CardGroupPosition.TOP
        index == count - 1 -> CardGroupPosition.BOTTOM
        else -> CardGroupPosition.MIDDLE
    }
}

fun groupedCardCorners(position: CardGroupPosition): Pair<Dp, Dp> {
    return when (position) {
        CardGroupPosition.SINGLE -> 24.dp to 24.dp
        CardGroupPosition.TOP -> 24.dp to 6.dp
        CardGroupPosition.MIDDLE -> 6.dp to 6.dp
        CardGroupPosition.BOTTOM -> 6.dp to 24.dp
    }
}

fun groupedCardShape(position: CardGroupPosition): RoundedCornerShape {
    val (top, bottom) = groupedCardCorners(position)
    return RoundedCornerShape(
        topStart = top,
        topEnd = top,
        bottomStart = bottom,
        bottomEnd = bottom
    )
}

/**
 * API-aware subtle Android haptic feedback helpers (SEGMENT_TICK / CLOCK_TICK on API 34+,
 * graceful fallback on older Android versions).
 */
fun View.performSegmentTick() {
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        HapticFeedbackConstants.SEGMENT_TICK
    } else {
        HapticFeedbackConstants.CLOCK_TICK
    }
    performHapticFeedback(constant)
}

fun View.performClockTick() {
    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
}

fun View.performConfirmTick() {
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        HapticFeedbackConstants.CONFIRM
    } else {
        HapticFeedbackConstants.CLOCK_TICK
    }
    performHapticFeedback(constant)
}

fun View.performDestructiveTick() {
    performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
}

/**
 * Standard M3 Expressive section label (13sp SemiBold, primary tint, 12dp start inset inside 16dp margin).
 */
@Composable
fun ExpressiveSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 12.dp, bottom = 8.dp, top = 2.dp)
    )
}

/**
 * Uniform 38dp–40dp circular tonal container for leading icons across the entire app.
 */
@Composable
fun TonalCircleIconBadge(
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    contentDescription: String? = null
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}
