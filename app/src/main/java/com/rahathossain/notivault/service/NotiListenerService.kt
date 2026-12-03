package com.rahathossain.notivault.service

import android.app.Notification
import android.content.pm.PackageManager
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.rahathossain.notivault.data.NotificationDatabase
import com.rahathossain.notivault.data.NotificationRecord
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

    companion object {
        val CHAT_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "com.facebook.orca",
            "com.facebook.mlite",
            "com.imo.android.imoim",
            "com.imo.android.imoimhd",
            "com.imo.android.imoimbeta",
            "org.telegram.messenger",
            "org.telegram.messenger.web",
            "com.instagram.android",
            "com.viber.voip",
            "jp.naver.line.android",
            "com.snapchat.android"
        )

        private val IGNORED_PACKAGES = setOf(
            "com.rahathossain.notivault",
            "com.android.systemui"
        )

        private val DELETED_PHRASES = listOf(
            "this message was deleted",
            "you deleted this message",
            "message was deleted",
            "unsent a message",
            "removed a message",
            "deleted a message",
            "recalled a message",
            "this message was removed",
            "এই মেসেজটি মুছে ফেলা হয়েছে",
            "মেসেজটি মুছে ফেলা হয়েছে",
            "বার্তাটি মুছে ফেলা হয়েছে",
            "একটি বার্তা মুছে ফেলেছেন",
            "একটি বার্তা আনসেন্ড করেছেন"
        )

        private val SUMMARY_NOISE_PHRASES = listOf(
            "checking for new messages",
            "whatsapp web is currently active",
            "backing up messages",
            "finished backup",
            "chat heads active",
            "messenger is displaying over other apps",
            "নতুন মেসেজ চেক করা হচ্ছে"
        )
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg in IGNORED_PACKAGES) return

        val notification = sbn.notification ?: return
        val isChatApp = pkg in CHAT_PACKAGES

        // Skip group summary headers and non-chat ongoing progress notifications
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
        val messagingLines = extractMessagingStyleText(extras)

        val fullText = listOf(messagingLines, bigText, textLines, shortText)
            .firstOrNull { it.isNotBlank() }
            .orEmpty()
            .trim()

        val displayTitle = rawTitle.ifBlank { conversationTitle }.trim()
        if (displayTitle.isBlank() && fullText.isBlank()) return

        val lowerFull = fullText.lowercase()
        val lowerShort = shortText.lowercase()

        // Skip background sync / noise notifications
        if (SUMMARY_NOISE_PHRASES.any { lowerFull.contains(it) || lowerShort.contains(it) }) {
            return
        }

        val now = if (sbn.postTime > 0L) sbn.postTime else System.currentTimeMillis()

        // Detect deleted/unsent message notice from WhatsApp, Messenger, IMO, etc.
        val isDeleteNotice = DELETED_PHRASES.any { phrase ->
            lowerFull.contains(phrase) || lowerShort.contains(phrase)
        }

        if (isDeleteNotice) {
            serviceScope.launch {
                val updated = dao.markLatestMatchingAsDeleted(
                    packageName = pkg,
                    title = displayTitle,
                    deletedAt = now
                )
                if (updated == 0) {
                    // Fallback: mark the latest message from this app if title differed slightly
                    dao.markLatestMatchingAsDeleted(
                        packageName = pkg,
                        title = "",
                        deletedAt = now
                    )
                }
            }
            return
        }

        val appName = resolveAppName(pkg)
        val previewContent = shortText.ifBlank { fullText }.trim()
        val category = notification.category.orEmpty()

        serviceScope.launch {
            val recentDupes = dao.countRecentDuplicate(
                packageName = pkg,
                title = displayTitle,
                fullText = fullText,
                sinceTimestamp = now - 5_000L
            )
            if (recentDupes > 0) return@launch

            dao.insert(
                NotificationRecord(
                    notificationKey = sbn.key.orEmpty(),
                    packageName = pkg,
                    appName = appName,
                    title = displayTitle.ifBlank { appName },
                    content = previewContent,
                    fullText = fullText.ifBlank { previewContent },
                    conversationTitle = conversationTitle,
                    subText = subText,
                    category = category,
                    timestamp = now,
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
        if (pkg !in CHAT_PACKAGES) return

        // When a chat app (e.g. IMO, Messenger, WhatsApp) silently revokes a notification
        // remotely after a sender deletes/unsends a message, preserve and flag it.
        if (reason == REASON_APP_CANCEL || reason == REASON_APP_CANCEL_ALL) {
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
    private fun extractMessagingStyleText(extras: Bundle): String {
        val rawMessages = extras.getParcelableArray(Notification.EXTRA_MESSAGES) ?: return ""
        val extracted = mutableListOf<String>()
        for (item in rawMessages) {
            val bundle = item as? Bundle ?: continue
            val text = bundle.getCharSequence("text")?.toString()?.trim().orEmpty()
            val sender = bundle.getCharSequence("sender")?.toString()?.trim().orEmpty()
            if (text.isNotEmpty()) {
                if (sender.isNotEmpty()) {
                    extracted.add("$sender: $text")
                } else {
                    extracted.add(text)
                }
            }
        }
        return extracted.takeLast(5).joinToString("\n")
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
