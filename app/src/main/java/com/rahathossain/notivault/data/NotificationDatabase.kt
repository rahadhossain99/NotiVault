package com.rahathossain.notivault.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "notifications",
    indices = [
        Index(value = ["timestamp"]),
        Index(value = ["packageName"]),
        Index(value = ["isDeleted"]),
        Index(value = ["notificationKey"])
    ]
)
data class NotificationRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val notificationKey: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val content: String,
    val fullText: String,
    val conversationTitle: String = "",
    val subText: String = "",
    val category: String = "",
    val timestamp: Long,
    val isChatApp: Boolean = false,
    val isDeleted: Boolean = false,
    val wasRevokedByApp: Boolean = false,
    val deletedAt: Long? = null
)

data class AppNotificationSummary(
    val packageName: String,
    val appName: String,
    val totalCount: Int,
    val deletedCount: Int,
    val latestTimestamp: Long
)

@Dao
interface NotificationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: NotificationRecord): Long

    @Query("SELECT * FROM notifications ORDER BY timestamp DESC LIMIT 1000")
    fun observeAll(): Flow<List<NotificationRecord>>

    @Query("SELECT * FROM notifications WHERE isDeleted = 1 OR wasRevokedByApp = 1 ORDER BY COALESCE(deletedAt, timestamp) DESC LIMIT 500")
    fun observeDeleted(): Flow<List<NotificationRecord>>

    @Query("SELECT * FROM notifications WHERE packageName = :packageName ORDER BY timestamp DESC LIMIT 500")
    fun observeByPackage(packageName: String): Flow<List<NotificationRecord>>

    @Query(
        """
        SELECT packageName,
               appName,
               COUNT(*) AS totalCount,
               SUM(CASE WHEN isDeleted = 1 OR wasRevokedByApp = 1 THEN 1 ELSE 0 END) AS deletedCount,
               MAX(timestamp) AS latestTimestamp
        FROM notifications
        GROUP BY packageName
        ORDER BY latestTimestamp DESC
        """
    )
    fun observeAppSummaries(): Flow<List<AppNotificationSummary>>

    @Query("SELECT COUNT(*) FROM notifications")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications WHERE isDeleted = 1 OR wasRevokedByApp = 1")
    fun observeDeletedCount(): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM notifications
        WHERE packageName = :packageName
          AND title = :title
          AND fullText = :fullText
          AND timestamp >= :sinceTimestamp
        """
    )
    suspend fun countRecentDuplicate(
        packageName: String,
        title: String,
        fullText: String,
        sinceTimestamp: Long
    ): Int

    @Query(
        """
        UPDATE notifications
        SET isDeleted = 1, deletedAt = :deletedAt
        WHERE id = (
            SELECT id FROM notifications
            WHERE packageName = :packageName
              AND (:title = '' OR title = :title OR conversationTitle = :title)
              AND isDeleted = 0
            ORDER BY timestamp DESC
            LIMIT 1
        )
        """
    )
    suspend fun markLatestMatchingAsDeleted(
        packageName: String,
        title: String,
        deletedAt: Long
    ): Int

    @Query(
        """
        UPDATE notifications
        SET wasRevokedByApp = 1, deletedAt = COALESCE(deletedAt, :revokedAt)
        WHERE notificationKey = :notificationKey
          AND isChatApp = 1
          AND wasRevokedByApp = 0
        """
    )
    suspend fun markKeyAsRevoked(notificationKey: String, revokedAt: Long): Int

    @Query("DELETE FROM notifications WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM notifications WHERE packageName = :packageName")
    suspend fun deleteByPackage(packageName: String)

    @Query("DELETE FROM notifications")
    suspend fun clearAll()
}

@Database(
    entities = [NotificationRecord::class],
    version = 1,
    exportSchema = false
)
abstract class NotificationDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: NotificationDatabase? = null

        fun getInstance(context: Context): NotificationDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NotificationDatabase::class.java,
                    "notivault_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
