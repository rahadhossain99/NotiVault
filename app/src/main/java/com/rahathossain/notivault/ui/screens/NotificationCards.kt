package com.rahathossain.notivault.ui.screens

import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.rahathossain.notivault.data.NotificationRecord
import com.rahathossain.notivault.ui.components.ExpressiveCard
import com.rahathossain.notivault.ui.components.SwipeableActionCard
import com.rahathossain.notivault.ui.components.ViewerPhotoRequest
import com.rahathossain.notivault.ui.components.expressiveBounceClickable
import com.rahathossain.notivault.ui.theme.LocalNotiVaultAccent
import com.rahathossain.notivault.util.ImageStorageHelper
import com.rahathossain.notivault.util.NotificationGroup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun GroupedNotificationList(
    groups: List<NotificationGroup>,
    iconCache: MutableMap<String, ImageBitmap?>,
    emptyTitle: String,
    emptySubtitle: String,
    onGroupClick: (NotificationGroup) -> Unit,
    onPhotoClick: (ViewerPhotoRequest) -> Unit,
    onSwipeCopy: (NotificationGroup) -> Unit,
    onSwipeDelete: (NotificationGroup) -> Unit,
    bottomSpacer: Dp = 104.dp
) {
    val context = LocalContext.current

    if (groups.isEmpty()) {
        EmptyStateView(title = emptyTitle, subtitle = emptySubtitle)
        return
    }

    val byDate = remember(groups) {
        groups.groupBy { formatDateHeader(it.latestTimestamp) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 6.dp,
            bottom = bottomSpacer
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        byDate.forEach { (dateLabel, dateGroups) ->
            item(key = "header_$dateLabel") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 2.dp, start = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = 14.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(LocalNotiVaultAccent.current.accentGradient)
                            )
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            items(dateGroups, key = { it.groupKey }) { group ->
                SwipeableActionCard(
                    modifier = Modifier.animateItem(
                        fadeInSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        placementSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ),
                    onSwipeCopy = { onSwipeCopy(group) },
                    onSwipeDelete = { onSwipeDelete(group) }
                ) {
                    GroupedNotificationCard(
                        group = group,
                        icon = loadAppIcon(context, group.packageName, iconCache),
                        onClick = { onGroupClick(group) },
                        onPhotoClick = onPhotoClick
                    )
                }
            }
        }
    }
}

@Composable
fun GroupedNotificationCard(
    group: NotificationGroup,
    icon: ImageBitmap?,
    onClick: () -> Unit,
    onPhotoClick: (ViewerPhotoRequest) -> Unit
) {
    val accent = LocalNotiVaultAccent.current
    val isFlaggedDeleted = group.hasDeleted
    val appColor = accent.appLabelColor(group.packageName, MaterialTheme.colorScheme.primary)
    val isMultiMessage = group.messageCount > 1

    ExpressiveCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        containerColor = if (isFlaggedDeleted) accent.deletedCardBackground else accent.cardBackground,
        borderColor = if (isFlaggedDeleted) {
            MaterialTheme.colorScheme.error.copy(alpha = 0.40f)
        } else {
            MaterialTheme.colorScheme.outlineVariant
        },
        useRainbowBorder = !isFlaggedDeleted && (isMultiMessage || group.hasPhoto)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            AppIconAvatar(
                icon = icon,
                appName = group.appName,
                packageName = group.packageName,
                ringColors = accent.appRingColors(group.packageName)
            )
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Header row: App Name + X msgs pill + Time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = group.appName,
                        style = MaterialTheme.typography.labelMedium,
                        color = appColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    if (isMultiMessage) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${group.messageCount} msgs",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.5.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = formatTimeOnly(group.latestTimestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Title / Sender
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (isMultiMessage) {
                    // Tidy individual mini chat bubbles inside one card
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        val visibleRecords = group.records.takeLast(5)
                        if (group.records.size > 5) {
                            Text(
                                text = "+${group.records.size - 5} earlier messages in this minute",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                            )
                        }
                        visibleRecords.forEach { rec ->
                            MiniChatBubble(
                                record = rec,
                                showSenderName = rec.sender.isNotBlank() &&
                                    !rec.sender.equals(group.title, ignoreCase = true),
                                onPhotoClick = { path ->
                                    onPhotoClick(
                                        ViewerPhotoRequest(
                                            imagePath = path,
                                            title = group.title,
                                            subtitle = "${group.appName} • ${formatFullDateTime(rec.timestamp)}"
                                        )
                                    )
                                }
                            )
                        }
                    }
                } else {
                    val single = group.primaryRecord
                    Text(
                        text = single.fullText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )

                    val photoPath = single.imagePath
                    if (!photoPath.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        NotificationPhotoThumbnail(
                            imagePath = photoPath,
                            height = 156.dp,
                            onClick = {
                                onPhotoClick(
                                    ViewerPhotoRequest(
                                        imagePath = photoPath,
                                        title = group.title,
                                        subtitle = "${group.appName} • ${formatFullDateTime(single.timestamp)}"
                                    )
                                )
                            }
                        )
                    }
                }

                // Deleted / Revoked highlight badge
                if (isFlaggedDeleted) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val anySenderDeleted = group.records.any { it.isDeleted }
                    val deletedAtText = group.latestDeletedAt?.let { " • ${formatTimeOnly(it)}" }.orEmpty()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoDelete,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = (if (anySenderDeleted) "Deleted by sender • Saved" else "Removed by app • Saved") + deletedAtText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniChatBubble(
    record: NotificationRecord,
    showSenderName: Boolean,
    onPhotoClick: (String) -> Unit
) {
    val accent = LocalNotiVaultAccent.current
    val isDeleted = record.isDeleted || record.wasRevokedByApp
    val bubbleColor = if (isDeleted) {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
    } else {
        accent.bubbleBackground
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 6.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
        color = bubbleColor
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)) {
            if (showSenderName) {
                Text(
                    text = record.sender,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = record.fullText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
            val photoPath = record.imagePath
            if (!photoPath.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                NotificationPhotoThumbnail(
                    imagePath = photoPath,
                    height = 128.dp,
                    onClick = { onPhotoClick(photoPath) }
                )
            }
        }
    }
}

@Composable
fun NotificationPhotoThumbnail(
    imagePath: String,
    height: Dp = 152.dp,
    onClick: () -> Unit
) {
    var thumb by remember(imagePath) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(imagePath) {
        thumb = withContext(Dispatchers.IO) {
            ImageStorageHelper.decodeSampledBitmap(imagePath, maxSizePx = 720)?.asImageBitmap()
        }
    }

    val bmp = thumb
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .expressiveBounceClickable(scaleDown = 0.96f, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Captured notification photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color.Black.copy(alpha = 0.58f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Photo,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Tap to zoom",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Filled.Photo,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
fun AppIconAvatar(
    icon: ImageBitmap?,
    appName: String,
    packageName: String = "",
    ringColors: List<Color> = LocalNotiVaultAccent.current.appRingColors(packageName),
    size: Dp = 44.dp
) {
    val accent = LocalNotiVaultAccent.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(ringColors.map { it.copy(alpha = if (accent.isDark) 0.72f else 0.58f) }),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(2.5.dp),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = appName,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(11.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(11.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = appName.firstOrNull()?.uppercase() ?: "N",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun EmptyStateView(title: String, subtitle: String) {
    val accent = LocalNotiVaultAccent.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(
                        width = 1.6.dp,
                        brush = Brush.linearGradient(accent.accentGradient.map { it.copy(alpha = 0.65f) }),
                        shape = RoundedCornerShape(26.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

fun loadAppIcon(
    context: Context,
    packageName: String,
    cache: MutableMap<String, ImageBitmap?>
): ImageBitmap? {
    return cache.getOrPut(packageName) {
        try {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawable.toBitmap(width = 96, height = 96).asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}

fun formatTimeOnly(timestamp: Long): String {
    return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

fun formatFullDateTime(timestamp: Long): String {
    return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

fun formatDateHeader(timestamp: Long): String {
    val cal = Calendar.getInstance()
    val todayYear = cal.get(Calendar.YEAR)
    val todayDay = cal.get(Calendar.DAY_OF_YEAR)

    val target = Calendar.getInstance().apply { timeInMillis = timestamp }
    val targetYear = target.get(Calendar.YEAR)
    val targetDay = target.get(Calendar.DAY_OF_YEAR)

    return when {
        todayYear == targetYear && todayDay == targetDay -> "Today"
        todayYear == targetYear && todayDay - 1 == targetDay -> "Yesterday"
        else -> SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}
