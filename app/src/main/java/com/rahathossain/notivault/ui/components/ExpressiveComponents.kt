package com.rahathossain.notivault.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rahathossain.notivault.ui.theme.LocalNotiVaultAccent

/**
 * Tactile spring press scale (0.96f) with Material ripple and subtle haptic feedback.
 */
fun Modifier.expressiveBounceClickable(
    scaleDown: Float = 0.96f,
    enableHaptic: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) scaleDown else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "expressiveBounceScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = enabled
        ) {
            if (enableHaptic) {
                view.performClockTick()
            }
            onClick()
        }
}

@Composable
fun ExpressiveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    restCorner: Dp = 22.dp,
    pressedCorner: Dp = 12.dp,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit
) {
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "btnScale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed && enabled) pressedCorner else restCorner,
        animationSpec = ExpressiveSpatialDpSpring,
        label = "btnCorner"
    )

    Button(
        onClick = {
            view.performClockTick()
            onClick()
        },
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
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
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "tonalBtnScale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed && enabled) pressedCorner else restCorner,
        animationSpec = ExpressiveSpatialDpSpring,
        label = "tonalBtnCorner"
    )

    FilledTonalButton(
        onClick = {
            view.performClockTick()
            onClick()
        },
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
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
    val view = LocalView.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "outlinedBtnScale"
    )
    val corner by animateDpAsState(
        targetValue = if (isPressed && enabled) pressedCorner else restCorner,
        animationSpec = ExpressiveSpatialDpSpring,
        label = "outlinedBtnCorner"
    )

    OutlinedButton(
        onClick = {
            view.performClockTick()
            onClick()
        },
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        enabled = enabled,
        shape = RoundedCornerShape(corner),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        interactionSource = interactionSource,
        content = content
    )
}

/**
 * Material 3 Expressive FilterChip with smooth spatial-spring corner morphing,
 * surfaceContainerLowest unselected elevation on surfaceContainer canvas, and tactile haptics.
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
    val view = LocalView.current
    val accent = LocalNotiVaultAccent.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "chipScale"
    )
    val cornerRadius by animateDpAsState(
        targetValue = when {
            isPressed -> 10.dp
            selected -> 12.dp
            else -> 20.dp
        },
        animationSpec = ExpressiveSpatialDpSpring,
        label = "chipCorner"
    )

    val containerColor by animateColorAsState(
        targetValue = when {
            selected && isDestructive -> MaterialTheme.colorScheme.errorContainer
            selected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = ExpressiveEffectsColorSpring,
        label = "chipContainer"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected && isDestructive -> MaterialTheme.colorScheme.onErrorContainer
            selected -> MaterialTheme.colorScheme.onPrimaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = ExpressiveEffectsColorSpring,
        label = "chipContent"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            selected && isDestructive -> MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
            selected -> Color.Transparent
            accent.isPureBlack -> MaterialTheme.colorScheme.outlineVariant
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        },
        animationSpec = ExpressiveEffectsColorSpring,
        label = "chipBorder"
    )

    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .heightIn(min = 38.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(0.9.dp, borderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab
            ) {
                view.performSegmentTick()
                onClick()
            }
            .testTag("filter_chip_${label.lowercase()}"),
        shape = shape,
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
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

/**
 * Material 3 Expressive Grouped Card on surfaceContainerLowest.
 * Supports Top/Middle/Bottom/Single grouped radii (24.dp outer, 6.dp inner),
 * spatial-spring press scale (0.97f), corner morphing, and automatic OLED hairline borders.
 */
@Composable
fun ExpressiveCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borderColor: Color? = null,
    groupPosition: CardGroupPosition = CardGroupPosition.SINGLE,
    topCorner: Dp? = null,
    bottomCorner: Dp? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val view = LocalView.current
    val accent = LocalNotiVaultAccent.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val (defaultTop, defaultBottom) = groupedCardCorners(groupPosition)
    val restTop = topCorner ?: defaultTop
    val restBottom = bottomCorner ?: defaultBottom

    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.97f else 1f,
        animationSpec = ExpressiveSpatialFloatSpring,
        label = "cardScale"
    )
    val animatedTop by animateDpAsState(
        targetValue = if (isPressed && onClick != null) (restTop - 6.dp).coerceAtLeast(6.dp) else restTop,
        animationSpec = ExpressiveSpatialDpSpring,
        label = "cardTopCorner"
    )
    val animatedBottom by animateDpAsState(
        targetValue = if (isPressed && onClick != null) (restBottom - 6.dp).coerceAtLeast(6.dp) else restBottom,
        animationSpec = ExpressiveSpatialDpSpring,
        label = "cardBottomCorner"
    )

    val shape = RoundedCornerShape(
        topStart = animatedTop,
        topEnd = animatedTop,
        bottomStart = animatedBottom,
        bottomEnd = animatedBottom
    )

    val resolvedBorder = borderColor ?: if (accent.isPureBlack) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f)
    } else {
        Color.Transparent
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .then(
                if (resolvedBorder != Color.Transparent) {
                    Modifier.border(BorderStroke(0.8.dp, resolvedBorder), shape = shape)
                } else {
                    Modifier
                }
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current
                    ) {
                        view.performClockTick()
                        onClick()
                    }
                } else {
                    Modifier
                }
            ),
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
    val badgeCount: Int = 0
)

/**
 * Authentic Material 3 Expressive Floating Pill Bottom Navigation Bar:
 * - Full-pill container (32dp radius, 64dp height, 16dp horizontal margin) floating above gesture bar
 * - surfaceContainerLowest fill with soft 6dp ambient shadow + hairline 0.8dp outlineVariant border
 * - Strict 58dp × 30dp primaryContainer indicator pill strictly behind the active filled icon
 * - Crisp error badge anchored to the top-right of the Deleted icon
 */
@Composable
fun FloatingPillBottomBar(
    items: List<NavDestinationItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalNotiVaultAccent.current
    val view = LocalView.current

    val navBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
        alpha = if (accent.isPureBlack) 0.75f else 0.35f
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = if (accent.isDark) 4.dp else 7.dp,
            border = BorderStroke(0.8.dp, navBorderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = selectedIndex == item.index
                    val interactionSource = remember { MutableInteractionSource() }
                    val isPressed by interactionSource.collectIsPressedAsState()

                    val pressScale by animateFloatAsState(
                        targetValue = if (isPressed) 0.94f else 1f,
                        animationSpec = ExpressiveSpatialFloatSpring,
                        label = "navItemPress"
                    )
                    val indicatorScaleX by animateFloatAsState(
                        targetValue = if (selected) 1f else 0.45f,
                        animationSpec = ExpressiveSpatialSnappyFloatSpring,
                        label = "navPillScaleX"
                    )
                    val indicatorAlpha by animateFloatAsState(
                        targetValue = if (selected) 1f else 0f,
                        animationSpec = ExpressiveEffectsFloatSpring,
                        label = "navPillAlpha"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = ExpressiveEffectsColorSpring,
                        label = "navIconTint"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = ExpressiveEffectsColorSpring,
                        label = "navLabelColor"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .clip(RoundedCornerShape(26.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                role = Role.Tab
                            ) {
                                if (!selected) {
                                    view.performSegmentTick()
                                }
                                onSelect(item.index)
                            }
                            .testTag("nav_tab_${item.label.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier.size(width = 58.dp, height = 30.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                // Strictly icon-behind 58dp × 30dp Material 3 indicator pill
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .graphicsLayer {
                                            scaleX = indicatorScaleX
                                            alpha = indicatorAlpha
                                        }
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                )
                                BadgedBox(
                                    badge = {
                                        if (item.badgeCount > 0) {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = MaterialTheme.colorScheme.onError,
                                                modifier = Modifier.offset(x = 5.dp, y = (-3).dp)
                                            ) {
                                                Text(
                                                    text = if (item.badgeCount > 99) "99+" else "${item.badgeCount}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.icon else item.unselectedIcon,
                                        contentDescription = item.label,
                                        tint = iconTint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = labelColor,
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
 * Swipe-to-Action wrapper on notification cards matching each card's grouped shape:
 * - Swipe Right (StartToEnd): Copy message with spring snap-back
 * - Swipe Left (EndToStart): Delete card with Undo Snackbar
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableActionCard(
    onSwipeCopy: () -> Unit,
    onSwipeDelete: () -> Unit,
    modifier: Modifier = Modifier,
    groupPosition: CardGroupPosition = CardGroupPosition.SINGLE,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    val latestProgress = remember { floatArrayOf(0f) }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.Settled) return@rememberSwipeToDismissBoxState true
            if (latestProgress[0] < 0.44f || latestProgress[0] >= 1.0f) return@rememberSwipeToDismissBoxState false
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    view.performConfirmTick()
                    onSwipeCopy()
                    false
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    view.performDestructiveTick()
                    onSwipeDelete()
                    false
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
            view.performSegmentTick()
        }
    }

    val cardShape = groupedCardShape(groupPosition)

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
                animationSpec = ExpressiveEffectsColorSpring,
                label = "swipeBg"
            )
            val iconScale by animateFloatAsState(
                targetValue = if (isArmed) 1.14f else 0.90f,
                animationSpec = ExpressiveSpatialFloatSpring,
                label = "swipeIconScale"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(cardShape)
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.scale(iconScale)
                        ) {
                            TonalCircleIconBadge(
                                icon = Icons.Filled.ContentCopy,
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                size = 36.dp,
                                iconSize = 18.dp,
                                contentDescription = "Copy"
                            )
                            Text(
                                text = if (isArmed) "Release to copy" else "Swipe to copy",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    SwipeToDismissBoxValue.EndToStart -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.scale(iconScale)
                        ) {
                            Text(
                                text = if (isArmed) "Release to delete" else "Swipe to delete",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            TonalCircleIconBadge(
                                icon = Icons.Filled.Delete,
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                                size = 36.dp,
                                iconSize = 18.dp,
                                contentDescription = "Delete"
                            )
                        }
                    }

                    SwipeToDismissBoxValue.Settled -> Unit
                }
            }
        },
        content = { content() }
    )
}
