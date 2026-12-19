package com.aistudio.pulseiptv.fzcrqx.ui

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.aistudio.pulseiptv.fzcrqx.data.ChannelItem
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

data class IptvUiState(
    val channels: List<ChannelItem> = emptyList(),
    val playlists: List<PlaylistSource> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val searchQuery: String = "",
    val selectedCategory: String = "الكل",
    val isGridView: Boolean = true,
    val selectedChannelId: String? = null
) {
    val activePlaylist: PlaylistSource?
        get() = playlists.firstOrNull { it.isActive }

    val allActiveChannels: List<ChannelItem>
        get() = channels

    val movieItems: List<ChannelItem>
        get() = channels.filter { it.type == StreamType.MOVIE }

    val seriesItems: List<ChannelItem>
        get() = channels.filter { it.type == StreamType.SERIES }

    val filteredChannels: List<ChannelItem>
        get() = channels.filter { ch ->
            val matchesCat = selectedCategory == "الكل" || ch.groupTitle == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                ch.name.contains(searchQuery, ignoreCase = true) ||
                ch.groupTitle.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }

    val favoriteChannels: List<ChannelItem>
        get() = channels.filter { it.isFavorite }
}

sealed interface UiEvent {
    data class ImportSuccess(val channelCount: Int, val playlistName: String) : UiEvent
    data class EpgImportSuccess(val programCount: Int) : UiEvent
    data class ImportError(val errorCodeOrMessage: String) : UiEvent
    data object HistoryCleared : UiEvent
    data object ExportSuccess : UiEvent
}

class IptvViewModel(
    private val repository: IptvRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow("الكل")
    private val isGridViewFlow = MutableStateFlow(true)
    private val selectedChannelIdFlow = MutableStateFlow<String?>(null)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<IptvUiState> = combine(
        repository.channels,
        repository.playlists,
        preferencesRepository.preferences,
        searchQueryFlow,
        selectedCategoryFlow,
        isGridViewFlow,
        selectedChannelIdFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val channels = values[0] as List<ChannelItem>
        @Suppress("UNCHECKED_CAST")
        val playlists = values[1] as List<PlaylistSource>
        val prefs = values[2] as UserPreferences
        val query = values[3] as String
        val category = values[4] as String
        val isGrid = values[5] as Boolean
        val selectedId = values[6] as String?

        IptvUiState(
            channels = channels,
            playlists = playlists,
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
            val cleanHost = host.removeSuffix("/")
            val portPart = if (port.isNotBlank()) ":$port" else ""
            val m3uUrl = "$cleanHost$portPart/get.php?username=${username.trim()}&password=${password.trim()}&type=m3u_plus&output=ts"
            addPlaylistFromUrl(name.ifEmpty { "Xtream $username" }, m3uUrl)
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
                _events.tryEmit("تمت الإضافة: ${channel.name}")
            }
            .onFailure {
                _events.tryEmit("الرابط غير صالح")
            }
    }
}

