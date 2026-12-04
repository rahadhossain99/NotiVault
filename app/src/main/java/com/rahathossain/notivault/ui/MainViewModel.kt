package com.rahathossain.notivault.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rahathossain.notivault.data.AppNotificationSummary
import com.rahathossain.notivault.data.AppPalette
import com.rahathossain.notivault.data.NotificationDatabase
import com.rahathossain.notivault.data.NotificationRecord
import com.rahathossain.notivault.data.ThemeMode
import com.rahathossain.notivault.data.ThemePreferencesRepository
import com.rahathossain.notivault.data.ThemeSettings
import com.rahathossain.notivault.util.ImageStorageHelper
import com.rahathossain.notivault.util.NotificationGroup
import com.rahathossain.notivault.util.NotificationLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class QuickFilter(val label: String) {
    ALL("All"),
    PHOTOS("Photos"),
    WHATSAPP("WhatsApp"),
    MESSENGER("Messenger"),
    IMO("IMO"),
    DELETED("Deleted")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val dao = NotificationDatabase.getInstance(appContext).notificationDao()
    private val themeRepo = ThemePreferencesRepository.getInstance(appContext)

    val themeSettings: StateFlow<ThemeSettings> = themeRepo.settings
    val searchQuery = MutableStateFlow("")
    val selectedFilter = MutableStateFlow(QuickFilter.ALL)

    val allNotifications: StateFlow<List<NotificationRecord>> = combine(
        dao.observeAll(),
        searchQuery,
        selectedFilter
    ) { list, query, filter ->
        val filteredByChip = when (filter) {
            QuickFilter.ALL -> list
            QuickFilter.PHOTOS -> list.filter { !it.imagePath.isNullOrBlank() }
            QuickFilter.WHATSAPP -> list.filter {
                it.packageName == "com.whatsapp" || it.packageName == "com.whatsapp.w4b"
            }
            QuickFilter.MESSENGER -> list.filter {
                it.packageName == "com.facebook.orca" || it.packageName == "com.facebook.mlite"
            }
            QuickFilter.IMO -> list.filter {
                it.packageName.startsWith("com.imo.android")
            }
            QuickFilter.DELETED -> list.filter { it.isDeleted || it.wasRevokedByApp }
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            filteredByChip
        } else {
            filteredByChip.filter {
                it.title.lowercase().contains(q) ||
                    it.sender.lowercase().contains(q) ||
                    it.fullText.lowercase().contains(q) ||
                    it.appName.lowercase().contains(q) ||
                    it.conversationTitle.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val groupedNotifications: StateFlow<List<NotificationGroup>> = allNotifications
        .map { NotificationLogic.groupConsecutiveNotifications(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val deletedNotifications: StateFlow<List<NotificationRecord>> = dao.observeDeleted()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val groupedDeletedNotifications: StateFlow<List<NotificationGroup>> = deletedNotifications
        .map { NotificationLogic.groupConsecutiveNotifications(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val appSummaries: StateFlow<List<AppNotificationSummary>> = dao.observeAppSummaries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val totalCount: StateFlow<Int> = dao.observeTotalCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val deletedCount: StateFlow<Int> = dao.observeDeletedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val photoCount: StateFlow<Int> = dao.observePhotoCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun observeGroupedByPackage(packageName: String): Flow<List<NotificationGroup>> {
        return dao.observeByPackage(packageName).map { NotificationLogic.groupConsecutiveNotifications(it) }
    }

    fun setPalette(palette: AppPalette) {
        themeRepo.setPalette(palette)
    }

    fun setThemeMode(mode: ThemeMode) {
        themeRepo.setThemeMode(mode)
    }

    fun setPureBlack(enabled: Boolean) {
        themeRepo.setPureBlack(enabled)
    }

    /**
     * Soft-deletes from DB immediately (without wiping image files yet) so Undo can cleanly restore
     * both records and their photo attachments. Call finalizeDeletedImageCleanup() once Snackbar expires.
     */
    fun deleteRecordsTemporarily(records: List<NotificationRecord>) {
        if (records.isEmpty()) return
        val ids = records.map { it.id }
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteByIds(ids)
        }
    }

    fun restoreRecords(records: List<NotificationRecord>) {
        if (records.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertAll(records)
        }
    }

    fun finalizeDeletedImageCleanup(records: List<NotificationRecord>) {
        val paths = records.mapNotNull { it.imagePath }.filter { it.isNotBlank() }
        if (paths.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            ImageStorageHelper.deleteImageFiles(paths)
        }
    }

    fun deleteRecordPermanently(record: NotificationRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            val path = dao.getImagePathById(record.id) ?: record.imagePath
            dao.deleteById(record.id)
            ImageStorageHelper.deleteImageFile(path)
        }
    }

    fun deleteAppHistory(packageName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val paths = dao.getImagePathsByPackage(packageName)
            dao.deleteByPackage(packageName)
            ImageStorageHelper.deleteImageFiles(paths)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            val paths = dao.getAllImagePaths()
            dao.clearAll()
            ImageStorageHelper.deleteImageFiles(paths)
            ImageStorageHelper.clearAllVaultImages(appContext)
        }
    }
}
