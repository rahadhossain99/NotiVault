package com.rahathossain.notivault.util

import com.rahathossain.notivault.data.NotificationRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NotificationLogicTest {

    @Before
    fun setup() {
        SessionEpochTracker.reset()
    }

    private fun record(
        id: Long,
        pkg: String = "com.whatsapp",
        title: String = "Rahat",
        text: String = "Hello",
        timestamp: Long,
        sessionEpoch: Int = 0,
        isDeleted: Boolean = false,
        imagePath: String? = null
    ) = NotificationRecord(
        id = id,
        notificationKey = "key_$id",
        packageName = pkg,
        appName = "WhatsApp",
        title = title,
        sender = title,
        content = text,
        fullText = text,
        timestamp = timestamp,
        minuteBucket = NotificationLogic.computeMinuteBucket(timestamp),
        sessionEpoch = sessionEpoch,
        imagePath = imagePath,
        isChatApp = true,
        isDeleted = isDeleted
    )

    @Test
    fun detectsEnglishAndBengaliDeletedNotices() {
        assertTrue(NotificationLogic.isDeletedNotice("This message was deleted"))
        assertTrue(NotificationLogic.isDeletedNotice("Rahat unsent a message"))
        assertTrue(NotificationLogic.isDeletedNotice("User recalled a message"))
        assertTrue(NotificationLogic.isDeletedNotice("এই মেসেজটি মুছে ফেলা হয়েছে"))
        assertTrue(NotificationLogic.isDeletedNotice("বার্তাটি মুছে ফেলা হয়েছে"))
        assertFalse(NotificationLogic.isDeletedNotice("Hey, let's meet at 5pm!"))
    }

    @Test
    fun detectsSummaryNoise() {
        assertTrue(NotificationLogic.isSummaryNoise("Checking for new messages"))
        assertTrue(NotificationLogic.isSummaryNoise("নতুন মেসেজ চেক করা হচ্ছে"))
        assertFalse(NotificationLogic.isSummaryNoise("Are you coming?"))
    }

    @Test
    fun sessionEpochTracksPerPackageIndependently() {
        assertEquals(0, SessionEpochTracker.currentEpoch("com.whatsapp"))
        assertEquals(1, SessionEpochTracker.incrementEpoch("com.whatsapp"))
        assertEquals(2, SessionEpochTracker.incrementEpoch("com.whatsapp"))
        assertEquals(0, SessionEpochTracker.currentEpoch("com.facebook.orca"))
    }

    @Test
    fun groupsSameMinuteSameSessionIntoSingleCardChronologically() {
        val baseMinute = 1_700_000L * 60_000L // exact minute boundary
        // Input list is newest-first (as returned by Room ORDER BY timestamp DESC)
        val input = listOf(
            record(id = 3, text = "Third msg", timestamp = baseMinute + 45_000L, sessionEpoch = 0),
            record(id = 2, text = "Second msg", timestamp = baseMinute + 20_000L, sessionEpoch = 0),
            record(id = 1, text = "First msg", timestamp = baseMinute + 5_000L, sessionEpoch = 0)
        )

        val groups = NotificationLogic.groupConsecutiveNotifications(input)
        assertEquals(1, groups.size)
        assertEquals(3, groups[0].messageCount)
        assertEquals(listOf("First msg", "Second msg", "Third msg"), groups[0].records.map { it.fullText })
    }

    @Test
    fun splitsIntoSeparateCardsAcrossNextMinuteOrPostDismissalEpoch() {
        val minute1 = 1_700_000L * 60_000L
        val minute2 = minute1 + 60_000L

        val input = listOf(
            // Next minute -> Card 1
            record(id = 4, text = "Next minute msg", timestamp = minute2 + 5_000L, sessionEpoch = 1),
            // Same minute1, but after dismissal (epoch 1) -> Card 2
            record(id = 3, text = "After swipe dismiss", timestamp = minute1 + 40_000L, sessionEpoch = 1),
            // Same minute1, epoch 0 -> Card 3 (2 msgs grouped)
            record(id = 2, text = "Msg B", timestamp = minute1 + 15_000L, sessionEpoch = 0),
            record(id = 1, text = "Msg A", timestamp = minute1 + 5_000L, sessionEpoch = 0)
        )

        val groups = NotificationLogic.groupConsecutiveNotifications(input)
        assertEquals(3, groups.size)
        assertEquals(1, groups[0].messageCount)
        assertEquals("Next minute msg", groups[0].records[0].fullText)
        assertEquals(1, groups[1].messageCount)
        assertEquals("After swipe dismiss", groups[1].records[0].fullText)
        assertEquals(2, groups[2].messageCount)
        assertEquals(listOf("Msg A", "Msg B"), groups[2].records.map { it.fullText })
    }

    @Test
    fun propagatesDeletedAndPhotoFlagsInGroup() {
        val baseMinute = 1_700_000L * 60_000L
        val input = listOf(
            record(id = 2, text = "Photo", timestamp = baseMinute + 15_000L, imagePath = "/data/noti_images/1.jpg"),
            record(id = 1, text = "Secret", timestamp = baseMinute + 5_000L, isDeleted = true)
        )

        val groups = NotificationLogic.groupConsecutiveNotifications(input)
        assertEquals(1, groups.size)
        assertTrue(groups[0].hasDeleted)
        assertTrue(groups[0].hasPhoto)
        assertEquals(listOf("/data/noti_images/1.jpg"), groups[0].allPhotoPaths)
    }
}
