package com.rahathossain.notivault.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoDelete
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoDelete
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rahathossain.notivault.data.AppNotificationSummary
import com.rahathossain.notivault.ui.components.ExpressiveButton
import com.rahathossain.notivault.ui.components.ExpressiveCard
import com.rahathossain.notivault.ui.components.ExpressiveEffectsFloatSpring
import com.rahathossain.notivault.ui.components.ExpressiveFilterChip
import com.rahathossain.notivault.ui.components.ExpressiveSectionHeader
import com.rahathossain.notivault.ui.components.FloatingPillBottomBar
import com.rahathossain.notivault.ui.components.FullScreenImageViewerDialog
import com.rahathossain.notivault.ui.components.NavDestinationItem
import com.rahathossain.notivault.ui.components.TonalCircleIconBadge
import com.rahathossain.notivault.ui.components.ViewerPhotoRequest
import com.rahathossain.notivault.ui.components.cardGroupPositionOf
import com.rahathossain.notivault.ui.screens.AppIconAvatar
import com.rahathossain.notivault.ui.screens.EmptyStateView
import com.rahathossain.notivault.ui.screens.GroupedNotificationList
import com.rahathossain.notivault.ui.screens.NotificationDetailBottomSheet
import com.rahathossain.notivault.ui.screens.SettingsScreen
import com.rahathossain.notivault.ui.screens.formatFullDateTime
import com.rahathossain.notivault.ui.screens.loadAppIcon
import com.rahathossain.notivault.ui.theme.LocalNotiVaultAccent
import com.rahathossain.notivault.util.ImageStorageHelper
import com.rahathossain.notivault.util.NotificationGroup
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotiVaultApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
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

    // Ensure system Back pops out of App Detail back to the Apps directory cleanly
    BackHandler(enabled = selectedTab == 2 && selectedAppSummary != null) {
        selectedAppSummary = null
    }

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
            NavDestinationItem(1, "Deleted", Icons.Filled.AutoDelete, unselectedIcon = Icons.Outlined.AutoDelete, badgeCount = deletedCount),
            NavDestinationItem(2, "Apps", Icons.Filled.Apps, unselectedIcon = Icons.Outlined.Apps),
            NavDestinationItem(3, "Settings", Icons.Filled.Settings, unselectedIcon = Icons.Outlined.Settings)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                val slideSpec = spring<IntOffset>(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
                (fadeIn(ExpressiveEffectsFloatSpring) +
                    slideInHorizontally(slideSpec) { fullWidth -> direction * (fullWidth / 14) })
                    .togetherWith(
                        fadeOut(ExpressiveEffectsFloatSpring) +
                            slideOutHorizontally(slideSpec) { fullWidth -> -direction * (fullWidth / 16) }
                    )
            },
            label = "tabTransition",
            modifier = Modifier.fillMaxSize()
        ) { tab ->
            when (tab) {
                0 -> AllNotificationsScreen(
                    groups = groupedAll,
                    totalCount = totalCount,
                    deletedCount = deletedCount,
                    photoCount = photoCount,
                    hasNotificationAccess = hasNotificationAccess,
                    onEnableAccessClick = { openNotificationAccessSettings(context) },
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
                    hasNotificationAccess = hasNotificationAccess,
                    onEnableAccessClick = { openNotificationAccessSettings(context) },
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
                            hasNotificationAccess = hasNotificationAccess,
                            onEnableAccessClick = { openNotificationAccessSettings(context) },
                            iconCache = iconCache,
                            onAppClick = { selectedAppSummary = it }
                        )
                    } else {
                        val appGroups by vm.observeGroupedByPackage(activeApp.packageName)
                            .collectAsState(initial = emptyList())
                        AppDetailNotificationsScreen(
                            summary = activeApp,
                            groups = appGroups,
                            iconCache = iconCache,
                            onBack = { selectedAppSummary = null },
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
                    onTogglePureBlack = { vm.setPureBlack(it) },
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

        // Snackbar positioned cleanly above the floating pill navigation bar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 86.dp)
        )

        // Authentic Material 3 Expressive Floating Pill Bottom Navigation Bar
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
private fun PermissionWarningBanner(
    onEnableClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = LocalNotiVaultAccent.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TonalCircleIconBadge(
                icon = Icons.Filled.Warning,
                containerColor = accent.warningContainer,
                contentColor = accent.onWarningContainer,
                size = 40.dp,
                iconSize = 20.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Enable Notification Access",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Allow NotiVault to save messages, photos & deleted texts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            ExpressiveButton(
                onClick = onEnableClick,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                restCorner = 20.dp,
                pressedCorner = 12.dp,
                modifier = Modifier.testTag("enable_access_banner_button")
            ) {
                Text("Allow", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AllNotificationsScreen(
    groups: List<NotificationGroup>,
    totalCount: Int,
    deletedCount: Int,
    photoCount: Int,
    hasNotificationAccess: Boolean,
    onEnableAccessClick: () -> Unit,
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
    val accent = LocalNotiVaultAccent.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "NotiVault",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            text = "$totalCount saved • $photoCount img",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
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
            emptyIcon = when (selectedFilter) {
                QuickFilter.PHOTOS -> Icons.Outlined.PhotoLibrary
                QuickFilter.DELETED -> Icons.Outlined.AutoDelete
                else -> Icons.Outlined.Notifications
            },
            onGroupClick = onGroupClick,
            onPhotoClick = onPhotoClick,
            onSwipeCopy = onSwipeCopy,
            onSwipeDelete = onSwipeDelete,
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
            topHeaderContent = {
                if (!hasNotificationAccess) {
                    item(key = "permission_banner") {
                        PermissionWarningBanner(
                            onEnableClick = onEnableAccessClick,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }

                // Material 3 Expressive Pill SearchBar
                item(key = "search_bar") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("search_notifications_input"),
                        placeholder = {
                            Text(
                                text = "Search messages, senders, or apps...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchChange("") },
                                    modifier = Modifier.testTag("clear_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = if (accent.isPureBlack) 0.72f else 0.45f
                            ),
                            cursorColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                // Horizontal Quick Filter Chips
                item(key = "filter_chips") {
                    LazyRow(
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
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
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeletedMessagesScreen(
    groups: List<NotificationGroup>,
    hasNotificationAccess: Boolean,
    onEnableAccessClick: () -> Unit,
    iconCache: MutableMap<String, ImageBitmap?>,
    onGroupClick: (NotificationGroup) -> Unit,
    onPhotoClick: (ViewerPhotoRequest) -> Unit,
    onSwipeCopy: (NotificationGroup) -> Unit,
    onSwipeDelete: (NotificationGroup) -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Deleted Messages",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        GroupedNotificationList(
            groups = groups,
            iconCache = iconCache,
            emptyTitle = "No deleted messages yet",
            emptySubtitle = "If someone deletes a WhatsApp, IMO, or Messenger message after sending it, you can read the original message here.",
            emptyIcon = Icons.Outlined.AutoDelete,
            onGroupClick = onGroupClick,
            onPhotoClick = onPhotoClick,
            onSwipeCopy = onSwipeCopy,
            onSwipeDelete = onSwipeDelete,
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
            topHeaderContent = {
                if (!hasNotificationAccess) {
                    item(key = "deleted_permission_banner") {
                        PermissionWarningBanner(
                            onEnableClick = onEnableAccessClick,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }
                item(key = "deleted_info_banner") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(
                            width = 0.8.dp,
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TonalCircleIconBadge(
                                icon = Icons.Filled.AutoDelete,
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                size = 40.dp,
                                iconSize = 20.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Deleted or unsent messages from WhatsApp, IMO, Messenger, Telegram & Instagram stay safely preserved right here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppsDirectoryScreen(
    summaries: List<AppNotificationSummary>,
    hasNotificationAccess: Boolean,
    onEnableAccessClick: () -> Unit,
    iconCache: MutableMap<String, ImageBitmap?>,
    onAppClick: (AppNotificationSummary) -> Unit
) {
    val context = LocalContext.current
    val accent = LocalNotiVaultAccent.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            LargeTopAppBar(
                title = {
                    Text(
                        text = "Apps",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding()),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 116.dp + navBarBottom
            ),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (!hasNotificationAccess) {
                item(key = "apps_permission_banner") {
                    PermissionWarningBanner(
                        onEnableClick = onEnableAccessClick,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                }
            }

            if (summaries.isEmpty()) {
                item(key = "apps_empty") {
                    EmptyStateView(
                        title = "No apps recorded yet",
                        subtitle = "Apps will appear here automatically as notifications arrive.",
                        icon = Icons.Outlined.Apps,
                        modifier = Modifier.fillParentMaxHeight(0.74f)
                    )
                }
            } else {
                item(key = "apps_section_header") {
                    ExpressiveSectionHeader(title = "Monitored Apps (${summaries.size})")
                }

                itemsIndexed(
                    items = summaries,
                    key = { _, item -> item.packageName }
                ) { index, summary ->
                    val position = cardGroupPositionOf(index, summaries.size)
                    ExpressiveCard(
                        onClick = { onAppClick(summary) },
                        groupPosition = position,
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem()
                            .testTag("app_summary_${summary.packageName}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 72.dp)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppIconAvatar(
                                icon = loadAppIcon(context, summary.packageName, iconCache),
                                appName = summary.appName,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = summary.appName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Last active • ${formatFullDateTime(summary.latestTimestamp)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${summary.totalCount}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                if (summary.deletedCount > 0 || summary.photoCount > 0) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (summary.photoCount > 0) {
                                            Text(
                                                text = "${summary.photoCount} img",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent.photosAccent,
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "View notifications from ${summary.appName}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDetailNotificationsScreen(
    summary: AppNotificationSummary,
    groups: List<NotificationGroup>,
    iconCache: MutableMap<String, ImageBitmap?>,
    onBack: () -> Unit,
    onGroupClick: (NotificationGroup) -> Unit,
    onPhotoClick: (ViewerPhotoRequest) -> Unit,
    onSwipeCopy: (NotificationGroup) -> Unit,
    onSwipeDelete: (NotificationGroup) -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = summary.appName,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${summary.totalCount} notifications",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("app_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Apps"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        GroupedNotificationList(
            groups = groups,
            iconCache = iconCache,
            emptyTitle = "No notifications from ${summary.appName}",
            emptySubtitle = "Incoming notifications will appear here automatically.",
            onGroupClick = onGroupClick,
            onPhotoClick = onPhotoClick,
            onSwipeCopy = onSwipeCopy,
            onSwipeDelete = onSwipeDelete,
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding())
        )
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
