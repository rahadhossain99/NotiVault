package com.rahathossain.notivault.service

import android.app.Notification
import android.app.Person
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.graphics.drawable.toBitmap
import com.rahathossain.notivault.data.NotificationDatabase
import com.rahathossain.notivault.data.NotificationRecord
import com.rahathossain.notivault.util.ImageStorageHelper
import com.rahathossain.notivault.util.NotificationLogic
import com.rahathossain.notivault.util.SessionEpochTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class NotiListenerService : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val dao by lazy {
        NotificationDatabase.getInstance(applicationContext).notificationDao()
    }

    private data class ParsedMessagingItem(
        val sender: String,
        val text: String,
        val timestamp: Long,
        val imageBytes: ByteArray?
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg in NotificationLogic.IGNORED_PACKAGES) return

        val notification = sbn.notification ?: return
        val isChatApp = pkg in NotificationLogic.CHAT_PACKAGES

        val isGroupSummary = (notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0
        if (isGroupSummary) return
        if (sbn.isOngoing && !isChatApp) return

        val extras = notification.extras ?: return
        val rawTitle = extractCharSequence(extras, Notification.EXTRA_TITLE)
            .ifBlank { extractCharSequence(extras, Notification.EXTRA_TITLE_BIG) }
        val conversationTitle = extractCharSequence(extras, Notification.EXTRA_CONVERSATION_TITLE)
        val subText = extractCharSequence(extras, Notification.EXTRA_SUB_TEXT)
        val shortText = extractCharSequence(extras, Notification.EXTRA_TEXT)
        val bigText = extractCharSequence(extras, Notification.EXTRA_BIG_TEXT)
        val textLines = extractTextLines(extras)

        val now = if (sbn.postTime > 0L) sbn.postTime else System.currentTimeMillis()
        val displayTitle = rawTitle.ifBlank { conversationTitle }.trim()
        val appName = resolveAppName(pkg)
        val category = notification.category.orEmpty()
        val notiKey = sbn.key.orEmpty()
        val currentEpoch = SessionEpochTracker.currentEpoch(pkg)

        // Capture top-level notification picture immediately (EXTRA_PICTURE_ICON API 31+ or EXTRA_PICTURE)
        val topLevelBitmap = extractNotificationPictureBitmap(extras)

        // 1) Smart Individual Message Extraction for MessagingStyle notifications (EXTRA_MESSAGES)
        val messagingItems = extractIndividualMessagingItems(extras, now)
        if (messagingItems.isNotEmpty()) {
            serviceScope.launch {
                var topBitmapUsed = false
                for ((index, msg) in messagingItems.withIndex()) {
                    val itemTitle = conversationTitle.ifBlank {
                        msg.sender.ifBlank { displayTitle.ifBlank { appName } }
                    }
                    val itemSender = msg.sender.ifBlank { displayTitle }
                    val itemText = msg.text.trim()

                    if (NotificationLogic.isSummaryNoise(itemText, shortText)) continue

                    if (NotificationLogic.isDeletedNotice(itemText)) {
                        markDeletedSafely(pkg, itemTitle, itemSender, msg.timestamp)
                        continue
                    }

                    val hasImageBytes = msg.imageBytes != null && msg.imageBytes.isNotEmpty()
                    val attachTopBitmap = !hasImageBytes && topLevelBitmap != null && !topBitmapUsed && index == messagingItems.lastIndex

                    val effectiveText = when {
                        itemText.isNotBlank() -> itemText
                        hasImageBytes || attachTopBitmap -> "Photo"
                        else -> continue
                    }

                    // Deduplicate each individual message against recent Room records so stacked chat
                    // notifications NEVER repeat earlier messages in the conversation.
                    val exactDupes = dao.countExactMessageDuplicate(
                        packageName = pkg,
                        title = itemTitle,
                        sender = itemSender,
                        fullText = effectiveText,
                        exactTimestamp = msg.timestamp
                    )
                    if (exactDupes > 0) continue

                    val recentDupes = dao.countRecentDuplicate(
                        packageName = pkg,
                        title = itemTitle,
                        sender = itemSender,
                        fullText = effectiveText,
                        sinceTimestamp = msg.timestamp - 30 * 60_000L
                    )
                    if (recentDupes > 0 && !hasImageBytes && !attachTopBitmap) continue

                    val savedImagePath = when {
                        hasImageBytes -> ImageStorageHelper.saveBytesAsJpegToVault(applicationContext, msg.imageBytes!!)
                        attachTopBitmap -> {
                            topBitmapUsed = true
                            ImageStorageHelper.saveBitmapToVault(applicationContext, topLevelBitmap!!)
                        }
                        else -> null
                    }

                    dao.insert(
                        NotificationRecord(
                            notificationKey = notiKey,
                            packageName = pkg,
                            appName = appName,
                            title = itemTitle,
                            sender = itemSender,
                            content = effectiveText,
                            fullText = effectiveText,
                            conversationTitle = conversationTitle,
                            subText = subText,
                            category = category,
                            timestamp = msg.timestamp,
                            minuteBucket = NotificationLogic.computeMinuteBucket(msg.timestamp),
                            sessionEpoch = currentEpoch,
                            imagePath = savedImagePath,
                            isChatApp = isChatApp,
                            isDeleted = false,
                            wasRevokedByApp = false,
                            deletedAt = null
                        )
                    )
                }
            }
            return
        }

        // 2) Standard / BigText / BigPicture notifications
        val fullText = listOf(bigText, textLines, shortText)
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
            .trim()

        if (displayTitle.isBlank() && fullText.isBlank() && topLevelBitmap == null) return

        if (NotificationLogic.isSummaryNoise(fullText, shortText)) return

        if (NotificationLogic.isDeletedNotice(fullText, shortText)) {
            serviceScope.launch {
                markDeletedSafely(pkg, displayTitle, displayTitle, now)
            }
            return
        }

        val effectiveFullText = fullText.ifBlank { if (topLevelBitmap != null) "Photo" else "" }
        val previewContent = shortText.ifBlank { effectiveFullText }.trim()
        val finalTitle = displayTitle.ifBlank { appName }

        serviceScope.launch {
            val recentDupes = dao.countRecentDuplicate(
                packageName = pkg,
                title = finalTitle,
                sender = finalTitle,
                fullText = effectiveFullText,
                sinceTimestamp = now - 8_000L
            )
            if (recentDupes > 0 && topLevelBitmap == null) return@launch

            val savedImagePath = topLevelBitmap?.let { bmp ->
                ImageStorageHelper.saveBitmapToVault(applicationContext, bmp)
            }

            dao.insert(
                NotificationRecord(
                    notificationKey = notiKey,
                    packageName = pkg,
                    appName = appName,
                    title = finalTitle,
                    sender = finalTitle,
                    content = previewContent,
                    fullText = effectiveFullText,
                    conversationTitle = conversationTitle,
                    subText = subText,
                    category = category,
                    timestamp = now,
                    minuteBucket = NotificationLogic.computeMinuteBucket(now),
                    sessionEpoch = currentEpoch,
                    imagePath = savedImagePath,
                    isChatApp = isChatApp,
                    isDeleted = false,
                    wasRevokedByApp = false,
                    deletedAt = null
                )
            )
        }
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification?,
        rankingMap: RankingMap?,
        reason: Int
    ) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg in NotificationLogic.IGNORED_PACKAGES) return

        // Always increment sessionEpoch for this package whenever a notification is dismissed or
        // cleared from the status bar so the next message starts a brand-new separate card.
        SessionEpochTracker.incrementEpoch(pkg)

        // When a chat app remotely revokes a notification after a sender deletes/unsends a message,
        // preserve the saved record and flag it as revoked by app.
        if (pkg in NotificationLogic.CHAT_PACKAGES &&
            (reason == REASON_APP_CANCEL || reason == REASON_APP_CANCEL_ALL)
        ) {
            val key = sbn.key ?: return
            val now = System.currentTimeMillis()
            serviceScope.launch {
                dao.markKeyAsRevoked(notificationKey = key, revokedAt = now)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private suspend fun markDeletedSafely(
        pkg: String,
        title: String,
        sender: String,
        deletedAt: Long
    ) {
        var updated = dao.markLatestMatchingAsDeleted(
            packageName = pkg,
            title = title,
            deletedAt = deletedAt
        )
        if (updated == 0 && sender.isNotBlank() && sender != title) {
            updated = dao.markLatestMatchingAsDeleted(
                packageName = pkg,
                title = sender,
                deletedAt = deletedAt
            )
        }
        if (updated == 0) {
            dao.markLatestMatchingAsDeleted(
                packageName = pkg,
                title = "",
                deletedAt = deletedAt
            )
        }
    }

    private fun extractCharSequence(extras: Bundle, key: String): String {
        return extras.getCharSequence(key)?.toString()?.trim().orEmpty()
    }

    private fun extractTextLines(extras: Bundle): String {
        val lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES) ?: return ""
        return lines.mapNotNull { it?.toString()?.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }

    @Suppress("DEPRECATION")
    private fun extractIndividualMessagingItems(
        extras: Bundle,
        fallbackTime: Long
    ): List<ParsedMessagingItem> {
        val rawMessages = extras.getParcelableArray(Notification.EXTRA_MESSAGES) ?: return emptyList()
        if (rawMessages.isEmpty()) return emptyList()

        val result = mutableListOf<ParsedMessagingItem>()
        for (item in rawMessages) {
            val bundle = item as? Bundle ?: continue
            val text = bundle.getCharSequence("text")?.toString()?.trim().orEmpty()
            val sender = extractSenderFromMessageBundle(bundle)
            val rawTime = bundle.getLong("time", 0L)
            val timestamp = if (rawTime > 0L) rawTime else fallbackTime

            val mimeType = bundle.getString("type")?.trim()?.lowercase().orEmpty()
            val mediaUri = extractUriFromBundle(bundle, "uri")
            var imageBytes: ByteArray? = null
            if (mediaUri != null && (mimeType.startsWith("image/") || mimeType.isEmpty())) {
                val resolvedMime = mimeType.ifEmpty {
                    runCatching { contentResolver.getType(mediaUri)?.lowercase() }.getOrNull().orEmpty()
                }
                if (resolvedMime.startsWith("image/") || mimeType.startsWith("image/")) {
                    // Read stream immediately while temporary URI permission is granted
                    imageBytes = ImageStorageHelper.readBytesFromUri(applicationContext, mediaUri)
                }
            }

            if (text.isNotEmpty() || imageBytes != null) {
                result.add(
                    ParsedMessagingItem(
                        sender = sender,
                        text = text,
                        timestamp = timestamp,
                        imageBytes = imageBytes
                    )
                )
            }
        }
        return result
    }

    @Suppress("DEPRECATION")
    private fun extractSenderFromMessageBundle(bundle: Bundle): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val person: Person? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                bundle.getParcelable("sender_person", Person::class.java)
            } else {
                bundle.getParcelable("sender_person") as? Person
            }
            val personName = person?.name?.toString()?.trim().orEmpty()
            if (personName.isNotEmpty()) return personName
        }
        return bundle.getCharSequence("sender")?.toString()?.trim().orEmpty()
    }

    @Suppress("DEPRECATION")
    private fun extractUriFromBundle(bundle: Bundle, key: String): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                bundle.getParcelable(key, Uri::class.java)
            } else {
                bundle.getParcelable(key) as? Uri
            }
        } catch (_: Throwable) {
            null
        }
    }

    @Suppress("DEPRECATION")
    private fun extractNotificationPictureBitmap(extras: Bundle): Bitmap? {
        // 1. Android 12+ (API 31+) Notification.EXTRA_PICTURE_ICON
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val icon: Icon? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    extras.getParcelable(Notification.EXTRA_PICTURE_ICON, Icon::class.java)
                } else {
                    extras.getParcelable(Notification.EXTRA_PICTURE_ICON) as? Icon
                }
                if (icon != null) {
                    val drawable = icon.loadDrawable(applicationContext)
                    if (drawable != null) {
                        return drawable.toBitmap()
                    }
                }
            } catch (_: Throwable) {
                // Fall through to EXTRA_PICTURE
            }
        }

        // 2. Standard Notification.EXTRA_PICTURE (Bitmap)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelable(Notification.EXTRA_PICTURE, Bitmap::class.java)
            } else {
                extras.getParcelable(Notification.EXTRA_PICTURE) as? Bitmap
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun resolveAppName(packageName: String): String {
        return try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            packageManager.getApplicationLabel(appInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
        }
    }
}
