package com.rahathossain.notivault.util

import com.rahathossain.notivault.data.NotificationRecord
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

data class NotificationGroup(
    val groupKey: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val conversationTitle: String,
    val minuteBucket: Long,
    val sessionEpoch: Int,
    val latestTimestamp: Long,
    val records: List<NotificationRecord>,
    val hasDeleted: Boolean,
    val hasPhoto: Boolean
) {
    val messageCount: Int get() = records.size
    val primaryRecord: NotificationRecord get() = records.last()
    val latestDeletedAt: Long? get() = records.mapNotNull { it.deletedAt }.maxOrNull()
    val allPhotoPaths: List<String> get() = records.mapNotNull { it.imagePath }.filter { it.isNotBlank() }
}

object SessionEpochTracker {
    private val epochs = ConcurrentHashMap<String, AtomicInteger>()

    fun currentEpoch(packageName: String): Int {
        return epochs.computeIfAbsent(packageName) { AtomicInteger(0) }.get()
    }

    fun incrementEpoch(packageName: String): Int {
        return epochs.computeIfAbsent(packageName) { AtomicInteger(0) }.incrementAndGet()
    }

    fun reset() {
        epochs.clear()
    }
}

object NotificationLogic {

    val CHAT_PACKAGES: Set<String> = setOf(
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

    val IGNORED_PACKAGES: Set<String> = setOf(
        "com.rahathossain.notivault",
        "com.android.systemui"
    )

    private val DELETED_PHRASES: List<String> = listOf(
        "this message was deleted",
        "you deleted this message",
        "message was deleted",
        "unsent a message",
        "removed a message",
        "deleted a message",
        "recalled a message",
        "this message was removed",
        "this message was unsent",
        "message deleted",
        "এই মেসেজটি মুছে ফেলা হয়েছে",
        "মেসেজটি মুছে ফেলা হয়েছে",
        "বার্তাটি মুছে ফেলা হয়েছে",
        "এই বার্তাটি মুছে ফেলা হয়েছে",
        "একটি বার্তা মুছে ফেলেছেন",
        "একটি বার্তা আনসেন্ড করেছেন",
        "একটি মেসেজ মুছে ফেলেছেন",
        "মেসেজ আনসেন্ড করা হয়েছে"
    )

    private val SUMMARY_NOISE_PHRASES: List<String> = listOf(
        "checking for new messages",
        "whatsapp web is currently active",
        "backing up messages",
        "finished backup",
        "chat heads active",
        "messenger is displaying over other apps",
        "নতুন মেসেজ চেক করা হচ্ছে",
        "নতুন বার্তা চেক করা হচ্ছে"
    )

    fun isDeletedNotice(vararg texts: String): Boolean {
        return texts.any { raw ->
            val lower = raw.trim().lowercase()
            lower.isNotEmpty() && DELETED_PHRASES.any { phrase -> lower.contains(phrase) }
        }
    }

    fun isSummaryNoise(vararg texts: String): Boolean {
        return texts.any { raw ->
            val lower = raw.trim().lowercase()
            lower.isNotEmpty() && SUMMARY_NOISE_PHRASES.any { phrase -> lower.contains(phrase) }
        }
    }

    fun computeMinuteBucket(timestampMs: Long): Long = timestampMs / 60_000L

    /**
     * Groups consecutive NotificationRecords (ordered newest-first) that share the same
     * (packageName, title, minuteBucket = timestamp / 60_000L, sessionEpoch).
     *
     * Messages from the same sender within the same minute and same notification session appear
     * inside one clean Expressive card (ordered chronologically top-to-bottom like chat bubbles).
     * Messages in the next minute OR after dismissal (incremented sessionEpoch) automatically
     * start a separate card.
     */
    fun groupConsecutiveNotifications(records: List<NotificationRecord>): List<NotificationGroup> {
        if (records.isEmpty()) return emptyList()

        val result = mutableListOf<NotificationGroup>()
        var currentRun = mutableListOf<NotificationRecord>()
        var currentKey: GroupIdentity? = null

        fun flushRun() {
            if (currentRun.isEmpty()) return
            // Input is newest-first; sort bubbles chronologically inside the card
            val chronological = currentRun.sortedWith(compareBy<NotificationRecord> { it.timestamp }.thenBy { it.id })
            val newest = currentRun.first()
            val minuteBucket = computeMinuteBucket(newest.timestamp)
            val idKey = "${newest.packageName}|${newest.title}|$minuteBucket|${newest.sessionEpoch}|${newest.id}"
            result.add(
                NotificationGroup(
                    groupKey = idKey,
                    packageName = newest.packageName,
                    appName = newest.appName,
                    title = newest.title,
                    conversationTitle = newest.conversationTitle,
                    minuteBucket = minuteBucket,
                    sessionEpoch = newest.sessionEpoch,
                    latestTimestamp = chronological.last().timestamp,
                    records = chronological,
                    hasDeleted = chronological.any { it.isDeleted || it.wasRevokedByApp },
                    hasPhoto = chronological.any { !it.imagePath.isNullOrBlank() }
                )
            )
            currentRun = mutableListOf()
        }

        for (record in records) {
            val key = GroupIdentity(
                packageName = record.packageName,
                title = record.title.trim(),
                minuteBucket = computeMinuteBucket(record.timestamp),
                sessionEpoch = record.sessionEpoch
            )
            if (currentKey == null || currentKey == key) {
                currentRun.add(record)
                currentKey = key
            } else {
                flushRun()
                currentRun.add(record)
                currentKey = key
            }
        }
        flushRun()
        return result
    }

    private data class GroupIdentity(
        val packageName: String,
        val title: String,
        val minuteBucket: Long,
        val sessionEpoch: Int
    )
}
