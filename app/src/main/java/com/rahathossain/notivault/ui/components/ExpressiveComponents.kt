package com.rahathossain.notivault.ui.components
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rahathossain.notivault.ui.theme.GoogleRainbowColors
import com.rahathossain.notivault.ui.theme.LocalNotiVaultAccent
import kotlin.math.cos
import kotlin.math.sin

val ExpressiveBouncySpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow
)

val ExpressiveDpSpring = spring<Dp>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessMediumLow
)

/**
 * Reusable Expressive Bounce Modifier with tactile haptic feedback and spring scale physics.
 */
fun Modifier.expressiveBounceClickable(
    scaleDown: Float = 0.96f,
    enableHaptic: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) scaleDown else 1f,
        animationSpec = ExpressiveBouncySpring,
        label = "expressiveBounceScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled
        ) {
            if (enableHaptic) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        }
}

/**
 * Subtle animated rainbow/accent prismatic shimmer border for flagship badges, emblem, and stats cards.
 */
fun Modifier.animatedRainbowBorder(
    cornerRadius: Dp = 20.dp,
    strokeWidth: Dp = 1.75.dp,
    colors: List<Color>? = null,
    alpha: Float = 0.9f,
    durationMs: Int = 5200
): Modifier = composed {
    val accent = LocalNotiVaultAccent.current
    val activeColors = colors ?: accent.accentGradient
    val infinite = rememberInfiniteTransition(label = "rainbowShimmer")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rainbowAngle"
    )

    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val radius = maxOf(w, h) * 0.7f
        val start = Offset(cx + cos(phase) * radius, cy + sin(phase) * radius)
        val end = Offset(cx - cos(phase) * radius, cy - sin(phase) * radius)
        val strokePx = strokeWidth.toPx()
        val cr = cornerRadius.toPx()
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = activeColors.map { it.copy(alpha = alpha) },
                start = start,
                end = end
            ),
            cornerRadius = CornerRadius(cr, cr),
            style = Stroke(width = strokePx)
        )
    }
}

/**
 * Expressive primary Button with bouncy 0.93f scale, haptic tick, and morphing corners (24.dp -> 14.dp).
 */
@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restCorner: Dp = 22.dp,
    pressedCorner: Dp = 13.dp,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = ExpressiveBouncySpring,
        label = "btnScale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed && enabled) pressedCorner else restCorner,
        animationSpec = ExpressiveDpSpring,
        label = "btnCorner"
    )

    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        colors = colors,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun ExpressiveTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restCorner: Dp = 20.dp,
    pressedCorner: Dp = 12.dp,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = ExpressiveBouncySpring,
        label = "tonalBtnScale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed && enabled) pressedCorner else restCorner,
        animationSpec = ExpressiveDpSpring,
        label = "tonalBtnCorner"
    )

    FilledTonalButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        colors = colors,
        contentPadding = contentPadding,
        interactionSource = interactionSource,
        content = content
    )
}

@Composable
fun ExpressiveOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restCorner: Dp = 20.dp,
    pressedCorner: Dp = 12.dp,
    content: @Composable RowScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.93f else 1f,
        animationSpec = ExpressiveBouncySpring,
        label = "outlinedBtnScale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed && enabled) pressedCorner else restCorner,
        animationSpec = ExpressiveDpSpring,
        label = "outlinedBtnCorner"
    )

    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        interactionSource = interactionSource,
        content = content
    )
}

/**
 * Expressive Filter Chip with spring press scale, corner radius morph (22.dp <-> 13.dp),
 * haptic click, and rainbow accent highlight when active.
 */
@Composable
fun ExpressiveFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    isDestructive: Boolean = false
) {
    val haptic = LocalHapticFeedback.current
    val accent = LocalNotiVaultAccent.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = ExpressiveBouncySpring,
        label = "chipScale"
    )
    val cornerRadius by animateDpAsState(
        targetValue = when {
            isPressed -> 12.dp
            selected -> 15.dp
            else -> 22.dp
        },
        animationSpec = ExpressiveDpSpring,
        label = "chipCorner"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            selected && isDestructive -> MaterialTheme.colorScheme.errorContainer
            selected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        animationSpec = tween(220),
        label = "chipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected && isDestructive -> MaterialTheme.colorScheme.onErrorContainer
            selected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(220),
        label = "chipContent"
    )

    val borderModifier = if (selected && !isDestructive && accent.isRainbow) {
        Modifier.border(
            width = 1.4.dp,
            brush = Brush.linearGradient(GoogleRainbowColors.map { it.copy(alpha = 0.72f) }),
            shape = RoundedCornerShape(cornerRadius)
        )
    } else {
        Modifier.border(
            width = 1.dp,
            color = when {
                selected && isDestructive -> MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outlineVariant
            },
            shape = RoundedCornerShape(cornerRadius)
        )
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(cornerRadius))
            .then(borderModifier)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Expressive Surface Card with spring 0.97f press scale, morphing corner radius (22.dp -> 15.dp),
 * and haptic feedback.
 */
@Composable
fun ExpressiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalNotiVaultAccent.current.cardBackground,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    useRainbowBorder: Boolean = false,
    restCorner: Dp = 22.dp,
    pressedCorner: Dp = 15.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val accent = LocalNotiVaultAccent.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = ExpressiveBouncySpring,
        label = "cardScale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed) pressedCorner else restCorner,
        animationSpec = ExpressiveDpSpring,
        label = "cardCorner"
    )

    val shape = RoundedCornerShape(corner)
    val borderMod = if (useRainbowBorder && accent.isRainbow) {
        Modifier.border(
            width = 1.25.dp,
            brush = Brush.linearGradient(GoogleRainbowColors.map { it.copy(alpha = 0.55f) }),
            shape = shape
        )
    } else {
        Modifier.border(BorderStroke(1.dp, borderColor), shape = shape)
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(borderMod)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = shape,
        color = containerColor,
        tonalElevation = 0.dp
    ) {
        Box(content = content)
    }
}

data class NavDestinationItem(
    val index: Int,
    val label: String,
    val icon: ImageVector,
    val unselectedIcon: ImageVector = icon,
    val badgeCount: Int = 0,
    val isDestructiveAccent: Boolean = false
)

/**
 * Elevated Crisp-White (or dark surface) Floating Pill Bottom Navigation Bar with smooth animated
 * prismatic rainbow/accent indicator pill, bouncy icon pop, haptic feedback, and red Deleted badge.
 */
@Composable
fun FloatingPillBottomBar(
    items: List<NavDestinationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalNotiVaultAccent.current
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = accent.pillShadowColor,
                    spotColor = accent.pillShadowColor
                )
                .border(
                    width = 1.dp,
                    brush = if (accent.isRainbow) {
                        Brush.horizontalGradient(
                            GoogleRainbowColors.map { it.copy(alpha = if (accent.isDark) 0.42f else 0.30f) }
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.outlineVariant,
                                MaterialTheme.colorScheme.outlineVariant
                            )
                        )
                    },
                    shape = RoundedCornerShape(32.dp)
                ),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = selectedIndex == item.index
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.90f else 1f,
                        animationSpec = ExpressiveBouncySpring,
                        label = "navItemPress"
                    )
                    val iconPopScale by animateFloatAsState(
                        targetValue = if (selected) 1.14f else 1f,
                        animationSpec = ExpressiveBouncySpring,
                        label = "navIconPop"
                    )
                    val pillCorner by animateDpAsState(
                        targetValue = if (isPressed) 16.dp else 24.dp,
                        animationSpec = ExpressiveDpSpring,
                        label = "navPillCorner"
                    )

                    val activeTint by animateColorAsState(
                        targetValue = when {
                            selected && item.isDestructiveAccent -> MaterialTheme.colorScheme.onErrorContainer
                            selected -> MaterialTheme.colorScheme.onSecondaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(220),
                        label = "navTint"
                    )

                    val indicatorBg by animateColorAsState(
                        targetValue = when {
                            selected && item.isDestructiveAccent -> MaterialTheme.colorScheme.errorContainer
                            selected -> MaterialTheme.colorScheme.secondaryContainer
                            else -> Color.Transparent
                        },
                        animationSpec = tween(250),
                        label = "navIndicatorBg"
                    )

                    val pillBorderMod = if (selected && accent.isRainbow && !item.isDestructiveAccent) {
                        Modifier.border(
                            width = 1.25.dp,
                            brush = Brush.linearGradient(GoogleRainbowColors.map { it.copy(alpha = 0.70f) }),
                            shape = RoundedCornerShape(pillCorner)
                        )
                    } else if (selected && item.isDestructiveAccent) {
                        Modifier.border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(pillCorner)
                        )
                    } else {
                        Modifier
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(RoundedCornerShape(pillCorner))
                            .background(indicatorBg, RoundedCornerShape(pillCorner))
                            .then(pillBorderMod)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(item.index)
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            BadgedBox(
                                badge = {
                                    if (item.badgeCount > 0) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = Color.White,
                                            modifier = Modifier.offset(x = 4.dp, y = (-2).dp)
                                        ) {
                                            Text(
                                                text = if (item.badgeCount > 99) "99+" else "${item.badgeCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) item.icon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = activeTint,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .scale(iconPopScale)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = activeTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Swipe-to-Action wrapper on notification cards:
 * - Swipe Right (StartToEnd): Copy message with spring snap-back
 * - Swipe Left (EndToStart): Delete card with Undo Snackbar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableActionCard(
    onSwipeCopy: () -> Unit,
    onSwipeDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val latestProgress = remember { floatArrayOf(0f) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.Settled) return@rememberSwipeToDismissBoxState true
            if (latestProgress[0] < 0.44f || latestProgress[0] >= 1.0f) return@rememberSwipeToDismissBoxState false
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSwipeCopy()
                    false // Spring snap-back after copying!
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSwipeDelete()
                    false // Let Room Flow smoothly animate removal via animateItem()
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        },
        positionalThreshold = { totalDistance -> totalDistance * 0.54f }
    )
    
val dragProgress = dismissState.progress
    val dragDirection = dismissState.dismissDirection
    if (dragDirection != SwipeToDismissBoxValue.Settled && dragProgress > 0f && dragProgress < 1f) {
        latestProgress[0] = dragProgress
        } else if (dragDirection == SwipeToDismissBoxValue.Settled) {
        latestProgress[0] = 0f
    }
    val isArmed = dragDirection != SwipeToDismissBoxValue.Settled && latestProgress[0] >= 0.44f
    LaunchedEffect(isArmed) {
        if (isArmed) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            val direction = dismissState.dismissDirection
            val bgColor by animateColorAsState(
                targetValue = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                    SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                },
                animationSpec = tween(180),
                label = "swipeBg"
            )
            val iconScale by animateFloatAsState(
                targetValue = if (isArmed) 1.18f else 0.88f,
                animationSpec = ExpressiveBouncySpring,
                label = "swipeIconScale"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
                    .background(bgColor)
                    .padding(horizontal = 22.dp),
                contentAlignment = when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                    SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                    SwipeToDismissBoxValue.Settled -> Alignment.Center
                }
            ) {
                when (direction) {
                    SwipeToDismissBoxValue.StartToEnd -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.scale(iconScale)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = if (isArmed) "Release to copy" else "Swipe to copy",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.scale(iconScale)
                        ) {
                            Text(
                                text = if (isArmed) "Release to delete" else "Swipe to delete",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Delete",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    SwipeToDismissBoxValue.Settled -> Unit
                }
            }
        },
        content = { content() }
    )
}
