package com.rahathossain.notivault.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoDelete
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rahathossain.notivault.data.AppNotificationSummary
import com.rahathossain.notivault.ui.components.ExpressiveButton
import com.rahathossain.notivault.ui.components.ExpressiveCard
import com.rahathossain.notivault.ui.components.ExpressiveFilterChip
import com.rahathossain.notivault.ui.components.FloatingPillBottomBar
import com.rahathossain.notivault.ui.components.FullScreenImageViewerDialog
import com.rahathossain.notivault.ui.components.NavDestinationItem
import com.rahathossain.notivault.ui.components.ViewerPhotoRequest
import com.rahathossain.notivault.ui.components.animatedRainbowBorder
import com.rahathossain.notivault.ui.screens.AppIconAvatar
import com.rahathossain.notivault.ui.screens.EmptyStateView
import com.rahathossain.notivault.ui.screens.GroupedNotificationList
import com.rahathossain.notivault.ui.screens.NotificationDetailBottomSheet
import com.rahathossain.notivault.ui.screens.SettingsScreen
import com.rahathossain.notivault.ui.screens.formatFullDateTime
import com.rahathossain.notivault.ui.screens.loadAppIcon
import com.rahathossain.notivault.ui.theme.GoogleRainbowColors
import com.rahathossain.notivault.ui.theme.LocalNotiVaultAccent
import com.rahathossain.notivault.util.ImageStorageHelper
import com.rahathossain.notivault.util.NotificationGroup
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotiVaultApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val accent = LocalNotiVaultAccent.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var hasNotificationAccess by remember { mutableStateOf(isNotificationServiceEnabled(context)) }
    var isIgnoringBattery by remember { mutableStateOf(isIgnoringBatteryOptimizations(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationAccess = isNotificationServiceEnabled(context)
                isIgnoringBattery = isIgnoringBatteryOptimizations(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedGroup by remember { mutableStateOf<NotificationGroup?>(null) }
    var selectedAppSummary by remember { mutableStateOf<AppNotificationSummary?>(null) }
    var viewerPhoto by remember { mutableStateOf<ViewerPhotoRequest?>(null) }

    val themeSettings by vm.themeSettings.collectAsState()
    val groupedAll by vm.groupedNotifications.collectAsState()
    val groupedDeleted by vm.groupedDeletedNotifications.collectAsState()
    val appSummaries by vm.appSummaries.collectAsState()
    val totalCount by vm.totalCount.collectAsState()
    val deletedCount by vm.deletedCount.collectAsState()
    val photoCount by vm.photoCount.collectAsState()
    val searchQuery by vm.searchQuery.collectAsState()
    val quickFilter by vm.selectedFilter.collectAsState()

    val iconCache = remember { mutableMapOf<String, ImageBitmap?>() }

    fun copyGroupText(group: NotificationGroup) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val combinedText = group.records.joinToString("\n") { it.fullText }
        cm.setPrimaryClip(ClipData.newPlainText("Notification", combinedText))
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    fun deleteGroupWithUndo(group: NotificationGroup) {
        val records = group.records
        vm.deleteRecordsTemporarily(records)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val label = if (records.size > 1) "${records.size} messages deleted" else "Notification deleted"
            val result = snackbarHostState.showSnackbar(
                message = label,
                actionLabel = "Undo",
                withDismissAction = true,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                vm.restoreRecords(records)
            } else {
                vm.finalizeDeletedImageCleanup(records)
            }
        }
    }

    val navItems = remember(deletedCount) {
        listOf(
            NavDestinationItem(0, "All", Icons.Filled.Notifications, unselectedIcon = Icons.Outlined.Notifications),
            NavDestinationItem(1, "Deleted", Icons.Filled.AutoDelete, unselectedIcon = Icons.Outlined.AutoDelete, badgeCount = deletedCount, isDestructiveAccent = true),
            NavDestinationItem(2, "Apps", Icons.Filled.Apps, unselectedIcon = Icons.Outlined.Apps),
            NavDestinationItem(3, "Settings", Icons.Filled.Settings, unselectedIcon = Icons.Outlined.Settings)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 86.dp)
                )
            },
            topBar = {
                if (selectedAppSummary != null && selectedTab == 2) {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = selectedAppSummary!!.appName,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${selectedAppSummary!!.totalCount} notifications",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { selectedAppSummary = null }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                } else {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Animated Rainbow Shimmer Top Emblem
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer) ,
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = when (selectedTab) {
                                                0 -> "NotiVault"
                                                1 -> "Deleted Messages"
                                                2 -> "Apps"
                                                else -> "Settings"
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                        if (selectedTab == 0) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = if (accent.isRainbow) {
                                                    Modifier.border(
                                                        width = 1.dp,
                                                        brush = Brush.horizontalGradient(GoogleRainbowColors),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                } else {
                                                    Modifier
                                                }
                                            ) {
                                                Text(
                                                    text = "v3",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (selectedTab == 0) {
                                        Text(
                                            text = "$totalCount saved • $deletedCount deleted • $photoCount photos",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                if (!hasNotificationAccess && selectedTab != 3) {
                    PermissionWarningBanner(
                        onEnableClick = { openNotificationAccessSettings(context) }
                    )
                }

                // Fluid AnimatedContent Tab Switching (fade + spring slide & subtle scale)
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        val direction = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(240)) +
                            slideInHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                initialOffsetX = { fullWidth -> direction * (fullWidth / 10) }
                            ) +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(240)))
                            .togetherWith(
                                fadeOut(tween(180)) +
                                    slideOutHorizontally(
                                        animationSpec = tween(200),
                                        targetOffsetX = { fullWidth -> -direction * (fullWidth / 12) }
                                    )
                            )
                    },
                    label = "tabTransition",
                    modifier = Modifier.weight(1f)
                ) { tab ->
                    when (tab) {
                        0 -> AllNotificationsScreen(
                            groups = groupedAll,
                            searchQuery = searchQuery,
                            onSearchChange = { vm.searchQuery.value = it },
                            selectedFilter = quickFilter,
                            onFilterChange = { vm.selectedFilter.value = it },
                            iconCache = iconCache,
                            onGroupClick = { selectedGroup = it },
                            onPhotoClick = { viewerPhoto = it },
                            onSwipeCopy = ::copyGroupText,
                            onSwipeDelete = ::deleteGroupWithUndo
                        )

                        1 -> DeletedMessagesScreen(
                            groups = groupedDeleted,
                            iconCache = iconCache,
                            onGroupClick = { selectedGroup = it },
                            onPhotoClick = { viewerPhoto = it },
                            onSwipeCopy = ::copyGroupText,
                            onSwipeDelete = ::deleteGroupWithUndo
                        )

                        2 -> {
                            val activeApp = selectedAppSummary
                            if (activeApp == null) {
                                AppsDirectoryScreen(
                                    summaries = appSummaries,
                                    iconCache = iconCache,
                                    onAppClick = { selectedAppSummary = it }
                                )
                            } else {
                                val appGroups by vm.observeGroupedByPackage(activeApp.packageName)
                                    .collectAsState(initial = emptyList())
                                GroupedNotificationList(
                                    groups = appGroups,
                                    iconCache = iconCache,
                                    emptyTitle = "No notifications from ${activeApp.appName}",
                                    emptySubtitle = "Incoming notifications will appear here automatically.",
                                    onGroupClick = { selectedGroup = it },
                                    onPhotoClick = { viewerPhoto = it },
                                    onSwipeCopy = ::copyGroupText,
                                    onSwipeDelete = ::deleteGroupWithUndo
                                )
                            }
                        }

                        else -> SettingsScreen(
                            themeSettings = themeSettings,
                            hasNotificationAccess = hasNotificationAccess,
                            isIgnoringBattery = isIgnoringBattery,
                            totalCount = totalCount,
                            deletedCount = deletedCount,
                            photoCount = photoCount,
                            onSelectPalette = { vm.setPalette(it) },
                            onSelectThemeMode = { vm.setThemeMode(it) },
                            onOpenNotificationAccess = { openNotificationAccessSettings(context) },
                            onOpenBatterySettings = { requestIgnoreBatteryOptimizations(context) },
                            onClearAll = { vm.clearAllHistory() },
                            onOpenGitHub = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/rahadhossain99"))
                                context.startActivity(intent)
                            }
                        )
                    }
                }
            }
        }

        // Elevated Floating Pill Bottom Navigation Bar
        FloatingPillBottomBar(
            items = navItems,
            selectedIndex = selectedTab,
            onSelect = { idx ->
                selectedTab = idx
                if (idx != 2) selectedAppSummary = null
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    val groupToShow = selectedGroup
    if (groupToShow != null) {
        NotificationDetailBottomSheet(
            group = groupToShow,
            icon = loadAppIcon(context, groupToShow.packageName, iconCache),
            onDismiss = { selectedGroup = null },
            onCopy = { copyGroupText(groupToShow) },
            onShare = {
                val combinedText = groupToShow.records.joinToString("\n") { it.fullText }
                val shareText = "${groupToShow.appName} — ${groupToShow.title}\n\n$combinedText"
                val firstPhoto = groupToShow.allPhotoPaths.firstOrNull()
                if (firstPhoto != null) {
                    ImageStorageHelper.shareImage(context, firstPhoto, shareText)
                } else {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share notification"))
                }
            },
            onDelete = {
                val toDelete = groupToShow
                selectedGroup = null
                deleteGroupWithUndo(toDelete)
            },
            onPhotoClick = { req -> viewerPhoto = req }
        )
    }

    val photoToView = viewerPhoto
    if (photoToView != null) {
        FullScreenImageViewerDialog(
            request = photoToView,
            onDismiss = { viewerPhoto = null }
        )
    }
}

@Composable
private fun PermissionWarningBanner(onEnableClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .animatedRainbowBorder(cornerRadius = 22.dp, strokeWidth = 1.5.dp, alpha = 0.8f),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Enable Notification Access",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Allow NotiVault to automatically record messages, photos & deleted texts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            ExpressiveButton(
                onClick = onEnableClick,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                restCorner = 16.dp,
                pressedCorner = 10.dp
            ) {
                Text("Allow", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AllNotificationsScreen(
    groups: List<NotificationGroup>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedFilter: QuickFilter,
    onFilterChange: (QuickFilter) -> Unit,
    iconCache: MutableMap<String, ImageBitmap?>,
    onGroupClick: (NotificationGroup) -> Unit,
    onPhotoClick: (ViewerPhotoRequest) -> Unit,
    onSwipeCopy: (NotificationGroup) -> Unit,
    onSwipeDelete: (NotificationGroup) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            placeholder = { Text("Search messages, senders, or apps...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.Transparent
            )
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QuickFilter.entries, key = { it.name }) { filter ->
                ExpressiveFilterChip(
                    selected = selectedFilter == filter,
                    label = filter.label,
                    leadingIcon = when (filter) {
                        QuickFilter.PHOTOS -> Icons.Filled.Photo
                        QuickFilter.DELETED -> Icons.Filled.AutoDelete
                        else -> null
                    },
                    isDestructive = filter == QuickFilter.DELETED,
                    onClick = { onFilterChange(filter) }
                )
            }
        }

        GroupedNotificationList(
            groups = groups,
            iconCache = iconCache,
            emptyTitle = when (selectedFilter) {
                QuickFilter.PHOTOS -> "No notification photos yet"
                QuickFilter.DELETED -> "No deleted messages caught yet"
                else -> "No notifications recorded yet"
            },
            emptySubtitle = when (selectedFilter) {
                QuickFilter.PHOTOS -> "Photos sent via WhatsApp, Messenger, Telegram, or other apps will be saved automatically here."
                QuickFilter.DELETED -> "Deleted or unsent messages from chat apps will stay preserved here."
                else -> "Once Notification Access is enabled, every incoming notification will be saved here automatically."
            },
            onGroupClick = onGroupClick,
            onPhotoClick = onPhotoClick,
            onSwipeCopy = onSwipeCopy,
            onSwipeDelete = onSwipeDelete
        )
    }
}

@Composable
private fun DeletedMessagesScreen(
    groups: List<NotificationGroup>,
    iconCache: MutableMap<String, ImageBitmap?>,
    onGroupClick: (NotificationGroup) -> Unit,
    onPhotoClick: (ViewerPhotoRequest) -> Unit,
    onSwipeCopy: (NotificationGroup) -> Unit,
    onSwipeDelete: (NotificationGroup) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(18.dp)
                ),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
        ) {
            Row(
                modifier = Modifier.padding(13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoDelete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(21.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Deleted or unsent messages from WhatsApp, IMO, Messenger, Telegram & Instagram stay safely preserved right here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        GroupedNotificationList(
            groups = groups,
            iconCache = iconCache,
            emptyTitle = "No deleted messages yet",
            emptySubtitle = "If someone deletes a WhatsApp, IMO, or Messenger message after sending it, you can read the original message here.",
            onGroupClick = onGroupClick,
            onPhotoClick = onPhotoClick,
            onSwipeCopy = onSwipeCopy,
            onSwipeDelete = onSwipeDelete
        )
    }
}

@Composable
private fun AppsDirectoryScreen(
    summaries: List<AppNotificationSummary>,
    iconCache: MutableMap<String, ImageBitmap?>,
    onAppClick: (AppNotificationSummary) -> Unit
) {
    val context = LocalContext.current
    if (summaries.isEmpty()) {
        EmptyStateView(
            title = "No apps recorded yet",
            subtitle = "Apps will appear here automatically as notifications arrive."
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(summaries, key = { it.packageName }) { summary ->
            ExpressiveCard(
                onClick = { onAppClick(summary) },
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppIconAvatar(
                        icon = loadAppIcon(context, summary.packageName, iconCache),
                        appName = summary.appName,
                        packageName = summary.packageName
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = summary.appName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Last active: ${formatFullDateTime(summary.latestTimestamp)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${summary.totalCount}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (summary.deletedCount > 0 || summary.photoCount > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (summary.photoCount > 0) {
                                    Text(
                                        text = "${summary.photoCount} img",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (summary.deletedCount > 0) {
                                    Text(
                                        text = "${summary.deletedCount} del",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun isNotificationServiceEnabled(context: Context): Boolean {
    return NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
}

private fun openNotificationAccessSettings(context: Context) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

private fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

private fun requestIgnoreBatteryOptimizations(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        val fallback = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(fallback)
    }
}
