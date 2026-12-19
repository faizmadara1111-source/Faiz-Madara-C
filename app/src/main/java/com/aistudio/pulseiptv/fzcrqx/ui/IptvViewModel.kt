package com.aistudio.pulseiptv.fzcrqx.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.pulseiptv.fzcrqx.data.ChannelItem
import com.aistudio.pulseiptv.fzcrqx.data.IptvDatabase
import com.aistudio.pulseiptv.fzcrqx.data.IptvRepository
import com.aistudio.pulseiptv.fzcrqx.data.PlaylistSource
import com.aistudio.pulseiptv.fzcrqx.data.StreamType
import com.aistudio.pulseiptv.fzcrqx.data.ThemeMode
import com.aistudio.pulseiptv.fzcrqx.data.UserPreferences
import com.aistudio.pulseiptv.fzcrqx.data.UserPreferencesRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiEvent {
    data class ImportSuccess(val count: Int, val playlistName: String) : UiEvent
    data class ImportError(val message: String) : UiEvent
    data class Message(val text: String) : UiEvent
}

data class IptvUiState(
    val channels: List<ChannelItem> = emptyList(),
    val playlists: List<PlaylistSource> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val searchQuery: String = "",
    val selectedCategory: String = "الكل",
    val isGridView: Boolean = false,
    val selectedChannelId: String? = null
)

class IptvViewModel(application: Application) : AndroidViewModel(application) {

    private val database = IptvDatabase.getInstance(application)
    private val repository = IptvRepository(database.iptvDao())
    private val prefsRepository = UserPreferencesRepository(application)

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow("الكل")
    private val isGridViewFlow = MutableStateFlow(false)
    private val selectedChannelIdFlow = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val playlists: StateFlow<List<PlaylistSource>> = repository.playlists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val preferences: StateFlow<UserPreferences> = prefsRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    val uiState: StateFlow<IptvUiState> = combine(
        repository.channels,
        repository.playlists,
        prefsRepository.preferences,
        searchQueryFlow,
        selectedCategoryFlow,
        isGridViewFlow,
        selectedChannelIdFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val channels = values[0] as List<ChannelItem>
        @Suppress("UNCHECKED_CAST")
        val playlistsList = values[1] as List<PlaylistSource>
        val prefs = values[2] as UserPreferences
        val query = values[3] as String
        val category = values[4] as String
        val isGrid = values[5] as Boolean
        val selectedId = values[6] as String?

        val filtered = channels.filter { ch ->
            val matchesCategory = category == "الكل" ||
                ch.groupTitle.equals(category, ignoreCase = true) ||
                (category == "المفضلة" && ch.isFavorite)
            val matchesQuery = query.isBlank() ||
                ch.name.contains(query, ignoreCase = true) ||
                ch.groupTitle.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        IptvUiState(
            channels = filtered,
            playlists = playlistsList,
            preferences = prefs,
            searchQuery = query,
            selectedCategory = category,
            isGridView = isGrid,
            selectedChannelId = selectedId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = IptvUiState()
    )

    val currentPlayerChannel: StateFlow<ChannelItem?> = combine(
        repository.channels,
        selectedChannelIdFlow
    ) { channels, selectedId ->
        channels.firstOrNull { it.id == selectedId } ?: channels.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectCategory(category: String) {
        selectedCategoryFlow.value = category
    }

    fun toggleViewMode() {
        isGridViewFlow.value = !isGridViewFlow.value
    }

    fun loadPlayerChannel(channelId: String) {
        selectedChannelIdFlow.value = channelId
    }

    fun toggleFavorite(channelId: String) {
        repository.toggleFavorite(channelId)
    }

    fun loadPublicTestStreams() {
        viewModelScope.launch {
            val (playlist, list) = repository.loadDemoStreams()
            _events.emit(UiEvent.ImportSuccess(list.size, playlist.name))
        }
    }

    fun addPlaylistFromUrl(name: String, url: String) {
        viewModelScope.launch {
            repository.addUrlPlaylist(name, url)
                .onSuccess { (pl, list) ->
                    _events.emit(UiEvent.ImportSuccess(list.size, pl.name))
                }
                .onFailure { err ->
                    _events.emit(UiEvent.ImportError(err.message ?: "INVALID_URL"))
                }
        }
    }

    fun addXtreamPlaylist(
        name: String,
        host: String,
        port: String,
        username: String,
        password: String
    ) {
        viewModelScope.launch {
            if (host.isBlank() || username.isBlank() || password.isBlank()) {
                _events.emit(UiEvent.ImportError("XTREAM_AUTH_FAILED"))
                return@launch
            }
            val cleanHost = host.trim().removeSuffix("/")
            val portPart = if (port.isNotBlank()) ":${port.trim()}" else ""
            val m3uUrl = "$cleanHost$portPart/get.php?username=${username.trim()}&password=${password.trim()}&type=m3u_plus"
            addPlaylistFromUrl(name.ifEmpty { "Xtream:$username" }, m3uUrl)
        }
    }

    fun addDirectStream(
        name: String,
        url: String,
        group: String = "Direct",
        type: StreamType = StreamType.LIVE
    ) {
        viewModelScope.launch {
            repository.addDirectStream(name, url, group, type)
                .onSuccess { channel ->
                    _events.tryEmit(UiEvent.Message("Added: ${channel.name}"))
                }
                .onFailure {
                    _events.tryEmit(UiEvent.ImportError("INVALID_URL"))
                }
        }
    }

    fun activatePlaylist(playlistId: String) {
        repository.activatePlaylist(playlistId)
    }

    fun deletePlaylist(playlistId: String) {
        repository.deletePlaylist(playlistId)
    }

    fun clearHistory() {
        repository.clearHistory()
    }

    fun setKeepScreenOn(enabled: Boolean) {
        prefsRepository.update { it.copy(keepScreenOn = enabled) }
    }

    fun setAspectRatio(ratio: String) {
        prefsRepository.update { it.copy(defaultAspectRatio = ratio) }
    }

    fun setThemeMode(mode: ThemeMode) {
        prefsRepository.update { it.copy(themeMode = mode) }
    }

    fun setSubtitlesEnabled(enabled: Boolean) {
        prefsRepository.update { it.copy(subtitlesEnabled = enabled) }
    }

    fun setAutoReconnect(enabled: Boolean) {
        prefsRepository.update { it.copy(autoReconnect = enabled) }
    }
}
