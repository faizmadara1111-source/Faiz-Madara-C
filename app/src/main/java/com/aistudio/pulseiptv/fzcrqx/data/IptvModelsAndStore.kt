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
                if (ch.id == channelId) ch.copy(isFavorite = !ch.isFavorite) else ch
            }
        }
    }

    fun clearHistory() {
        // Placeholder hook for watch history clearing
    }
}

class IptvDatabase private constructor() {
    private val dao = IptvDao()
    fun iptvDao(): IptvDao = dao

    companion object {
        @Volatile
        private var instance: IptvDatabase? = null

        fun getInstance(context: Context): IptvDatabase {
            return instance ?: synchronized(this) {
                instance ?: IptvDatabase().also { instance = it }
            }
        }
    }
}

class UserPreferencesRepository(context: Context) {
    private val prefsFlow = MutableStateFlow(UserPreferences())
    val preferences: Flow<UserPreferences> = prefsFlow.asStateFlow()

    fun update(transform: (UserPreferences) -> UserPreferences) {
        prefsFlow.update(transform)
    }
}

class IptvRepository(private val dao: IptvDao) {
    val channels: Flow<List<ChannelItem>> = dao.observeChannels()
    val playlists: Flow<List<PlaylistSource>> = dao.observePlaylists()

    fun loadDemoStreams(): Pair<PlaylistSource, List<ChannelItem>> {
        val sampleChannels = listOf(
            ChannelItem(
                id = "dz_1",
                name = "الجزائرية الدولية AL24",
                streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
                groupTitle = "أخبار",
                type = StreamType.LIVE,
                epgProgram = "نشرة الأخبار المباشرة"
            ),
            ChannelItem(
                id = "sport_1",
                name = "Sports Live HD",
                streamUrl = "https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8",
                groupTitle = "رياضة",
                type = StreamType.LIVE,
                epgProgram = "تغطية رياضية مباشرة"
            ),
            ChannelItem(
                id = "mov_1",
                name = "Big Buck Bunny (VOD)",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                groupTitle = "أفلام",
                type = StreamType.MOVIE
            ),
            ChannelItem(
                id = "ser_1",
                name = "Sintel Episode 01",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                groupTitle = "مسلسلات",
                type = StreamType.SERIES
            )
        )
        val playlist = PlaylistSource(
            id = "demo_playlist",
            name = "قائمة تجريبية FAIZ TV DZ",
            sourceType = "DEMO",
            channelCount = sampleChannels.size,
            isActive = true
        )
        dao.setPlaylistData(playlist, sampleChannels)
        return playlist to sampleChannels
    }

    fun addUrlPlaylist(name: String, url: String): Result<Pair<PlaylistSource, List<ChannelItem>>> {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("INVALID_URL"))
        }
        val playlistName = name.trim().ifEmpty { "قائمة M3U" }
        val channel = ChannelItem(
            id = "url_${System.currentTimeMillis()}",
            name = playlistName,
            streamUrl = trimmed,
            groupTitle = "قوائم مضافة",
            type = StreamType.LIVE
        )
        val playlist = PlaylistSource(
            id = "pl_${System.currentTimeMillis()}",
            name = playlistName,
            sourceType = "M3U_URL",
            urlOrHost = trimmed,
            channelCount = 1,
            isActive = true
        )
        dao.setPlaylistData(playlist, listOf(channel))
        return Result.success(playlist to listOf(channel))
    }

    fun addDirectStream(name: String, url: String, group: String, type: StreamType): Result<ChannelItem> {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            return Result.failure(IllegalArgumentException("INVALID_URL"))
        }
        val item = ChannelItem(
            id = "dir_${System.currentTimeMillis()}",
            name = name.trim().ifEmpty { "بث مباشر" },
            streamUrl = trimmed,
            groupTitle = group.trim().ifEmpty { "مباشر" },
            type = type
        )
        val currentPlaylist = PlaylistSource(
            id = "direct_pl",
            name = "روابط مباشرة",
            sourceType = "DIRECT",
            channelCount = 1,
            isActive = true
        )
        dao.setPlaylistData(currentPlaylist, listOf(item))
        return Result.success(item)
    }

    fun toggleFavorite(channelId: String) = dao.toggleFavorite(channelId)
    fun activatePlaylist(playlistId: String) = dao.activatePlaylist(playlistId)
    fun deletePlaylist(playlistId: String) = dao.deletePlaylist(playlistId)
    fun clearHistory() = dao.clearHistory()
}
