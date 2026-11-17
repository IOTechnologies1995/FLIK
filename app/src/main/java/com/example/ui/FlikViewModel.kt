package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FlikDatabase
import com.example.data.MediaType
import com.example.data.MemoryFilter
import com.example.data.MemoryItem
import com.example.data.MemoryRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FlikUiState(
    val allMemories: List<MemoryItem> = emptyList(),
    val filteredMemories: List<MemoryItem> = emptyList(),
    val activeFilter: MemoryFilter = MemoryFilter.ALL,
    val selectedMemoryId: String? = null,
    val isGridOpen: Boolean = false,
    val showInfoSheet: Boolean = false,
    val isSlideshowRunning: Boolean = false,
    val isFullscreenHudVisible: Boolean = true,
    val isLoaded: Boolean = false,
) {
    val selectedIndex: Int
        get() {
            if (filteredMemories.isEmpty()) return 0
            val idx = filteredMemories.indexOfFirst { it.id == selectedMemoryId }
            return if (idx >= 0) idx else 0
        }

    val selectedMemory: MemoryItem?
        get() = filteredMemories.getOrNull(selectedIndex)
}

class FlikViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = MemoryRepository(
        context = application,
        memoryDao = FlikDatabase.getInstance(application).memoryDao(),
    )

    private val activeFilter = MutableStateFlow(MemoryFilter.ALL)
    private val selectedMemoryId = MutableStateFlow<String?>(null)
    private val isGridOpen = MutableStateFlow(false)
    private val showInfoSheet = MutableStateFlow(false)
    private val isSlideshowRunning = MutableStateFlow(false)
    private val isFullscreenHudVisible = MutableStateFlow(true)
    private val isLoaded = MutableStateFlow(false)

    private var slideshowJob: Job? = null

    val uiState: StateFlow<FlikUiState> = combine(
        repository.allMemories,
        activeFilter,
        selectedMemoryId,
        isGridOpen,
        showInfoSheet,
        isSlideshowRunning,
        isFullscreenHudVisible,
        isLoaded,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val all = values[0] as List<MemoryItem>
        val filter = values[1] as MemoryFilter
        val selectedId = values[2] as String?
        val gridOpen = values[3] as Boolean
        val infoOpen = values[4] as Boolean
        val slideshow = values[5] as Boolean
        val hudVisible = values[6] as Boolean
        val loaded = values[7] as Boolean

        val filtered = when (filter) {
            MemoryFilter.ALL -> all
            MemoryFilter.PHOTOS -> all.filter { it.mediaType == MediaType.PHOTO }
            MemoryFilter.VIDEOS -> all.filter { it.mediaType == MediaType.VIDEO }
            MemoryFilter.FAVORITES -> all.filter { it.isFavorite }
        }

        val resolvedId = when {
            filtered.isEmpty() -> null
            selectedId != null && filtered.any { it.id == selectedId } -> selectedId
            else -> filtered.first().id
        }

        FlikUiState(
            allMemories = all,
            filteredMemories = filtered,
            activeFilter = filter,
            selectedMemoryId = resolvedId,
            isGridOpen = gridOpen,
            showInfoSheet = infoOpen,
            isSlideshowRunning = slideshow,
            isFullscreenHudVisible = hudVisible,
            isLoaded = loaded,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FlikUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isLoaded.value = true
        }
    }

    fun selectMemoryByIndex(index: Int) {
        val list = uiState.value.filteredMemories
        val target = list.getOrNull(index) ?: return
        selectedMemoryId.value = target.id
    }

    fun selectMemoryById(id: String) {
        selectedMemoryId.value = id
        isGridOpen.value = false
    }

    fun setFilter(filter: MemoryFilter) {
        activeFilter.value = filter
        stopSlideshow()
    }

    fun toggleGridMode(open: Boolean? = null) {
        isGridOpen.update { open ?: !it }
    }

    fun setInfoSheetVisible(visible: Boolean) {
        showInfoSheet.value = visible
    }

    fun toggleFullscreenHud() {
        isFullscreenHudVisible.update { !it }
    }

    fun setFullscreenHudVisible(visible: Boolean) {
        isFullscreenHudVisible.value = visible
    }

    fun toggleFavorite(item: MemoryItem) {
        viewModelScope.launch {
            repository.toggleFavorite(item)
        }
    }

    fun renameMemory(id: String, newTitle: String) {
        viewModelScope.launch {
            repository.renameMemory(id, newTitle)
        }
    }

    fun deleteMemory(item: MemoryItem) {
        viewModelScope.launch {
            val currentList = uiState.value.filteredMemories
            val currentIdx = currentList.indexOfFirst { it.id == item.id }
            val fallbackId = currentList.getOrNull(currentIdx + 1)?.id
                ?: currentList.getOrNull(currentIdx - 1)?.id
            repository.deleteMemory(item)
            selectedMemoryId.value = fallbackId
            showInfoSheet.value = false
        }
    }

    fun importMedia(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val firstImportedId = repository.importMediaUris(uris)
            if (firstImportedId != null) {
                activeFilter.value = MemoryFilter.ALL
                selectedMemoryId.value = firstImportedId
                isGridOpen.value = false
            }
        }
    }

    fun toggleSlideshow() {
        if (isSlideshowRunning.value) {
            stopSlideshow()
        } else {
            startSlideshow()
        }
    }

    private fun startSlideshow() {
        val list = uiState.value.filteredMemories
        if (list.size <= 1) return
        isSlideshowRunning.value = true
        slideshowJob?.cancel()
        slideshowJob = viewModelScope.launch {
            while (isSlideshowRunning.value) {
                delay(4000L)
                val current = uiState.value.filteredMemories
                if (current.size <= 1) {
                    stopSlideshow()
                    break
                }
                val nextIdx = (uiState.value.selectedIndex + 1) % current.size
                selectedMemoryId.value = current[nextIdx].id
            }
        }
    }

    fun stopSlideshow() {
        isSlideshowRunning.value = false
        slideshowJob?.cancel()
        slideshowJob = null
    }

    override fun onCleared() {
        super.onCleared()
        slideshowJob?.cancel()
    }
}
