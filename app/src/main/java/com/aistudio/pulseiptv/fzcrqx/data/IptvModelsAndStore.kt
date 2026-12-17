package com.aistudio.pulseiptv.fzcrqx.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class StreamType {
    LIVE, MOVIE, SERIES
}

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

data class ChannelItem(
    val id: String,
    val name: String,
    val streamUrl: String,
    val groupTitle: String = "عام",
    val logoUrl: String? = null,
    val type: StreamType = StreamType.LIVE,
    val isFavorite: Boolean = false,
    val epgProgram: String? = null
)

data class PlaylistSource(
    val id: String,
    val name: String,
    val sourceType: String,
    val urlOrHost: String? = null,
    val channelCount: Int = 0,
    val isActive: Boolean = true
)

data class UserPreferences(
    val keepScreenOn: Boolean = true,
    val defaultAspectRatio: String = "FIT",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val subtitlesEnabled: Boolean = false,
    val autoReconnect: Boolean = true
)

class IptvDao {
    private val channelsFlow = MutableStateFlow<List<ChannelItem>>(emptyList())
    private val playlistsFlow = MutableStateFlow<List<PlaylistSource>>(emptyList())

    fun observeChannels(): Flow<List<ChannelItem>> = channelsFlow.asStateFlow()
    fun observePlaylists(): Flow<List<PlaylistSource>> = playlistsFlow.asStateFlow()

    fun setPlaylistData(playlist: PlaylistSource, channels: List<ChannelItem>) {
        playlistsFlow.update { current ->
            val deactivated = current.map { it.copy(isActive = false) }
            listOf(playlist.copy(isActive = true, channelCount = channels.size)) + deactivated
        }
        channelsFlow.value = channels
    }

    fun activatePlaylist(playlistId: String) {
        playlistsFlow.update { current ->
            current.map { it.copy(isActive = it.id == playlistId) }
        }
    }

    fun deletePlaylist(playlistId: String) {
        playlistsFlow.update { current ->
            val remaining = current.filterNot { it.id == playlistId }
            if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
                remaining.mapIndexed { idx, item -> item.copy(isActive = idx == 0) }
            } else {
                remaining
            }
        }
        if (playlistsFlow.value.isEmpty()) {
            channelsFlow.value = emptyList()
        }
    }

    fun toggleFavorite(channelId: String) {
        channelsFlow.update { list ->
            list.map { ch ->
                if (ch.id == channelId) ch.copy(isFavorite = !ch.
