package com.aistudio.pulseiptv.fzcrqx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.aistudio.pulseiptv.fzcrqx.ui.IptvViewModel
import com.aistudio.pulseiptv.fzcrqx.ui.screens.ChannelsScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.EpgScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.FavoritesScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.HomeScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.MoviesScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.PlayerScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.PlaylistsScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.SeriesScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.SettingsScreen

private data class MainNavTab(
    val id: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val viewModel = remember { IptvViewModel(application) }
                FaizTvRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun FaizTvRoot(viewModel: IptvViewModel) {
    var currentTab by remember { mutableStateOf("home") }
    var activeChannelId by remember { mutableStateOf<String?>(null) }

    val openChannel: (String) -> Unit = { channelId ->
        viewModel.loadPlayerChannel(channelId)
        activeChannelId = channelId
    }

    val tabs = listOf(
        MainNavTab("home", "الرئيسية", Icons.Default.Home),
        MainNavTab("channels", "القنوات", Icons.Default.PlayArrow),
        MainNavTab("movies", "أفلام", Icons.Default.Star),
        MainNavTab("playlists", "القوائم", Icons.Default.List),
        MainNavTab("settings", "الإعدادات", Icons.Default.Settings)
    )

    Scaffold(
        bottomBar = {
            if (activeChannelId == null) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab.id,
                            onClick = { currentTab = tab.id },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            val playingId = activeChannelId
            if (playingId != null) {
                PlayerScreen(
                    channelId = playingId,
                    viewModel = viewModel,
                    onBack = { activeChannelId = null }
                )
            } else {
                when (currentTab) {
                    "home" -> HomeScreen(
                        viewModel = viewModel,
                        onOpenChannel = openChannel,
                        onOpenPlaylists = { currentTab = "playlists" }
                    )
                    "channels" -> ChannelsScreen(
                        viewModel = viewModel,
                        onOpenChannel = openChannel
                    )
                    "movies" -> MoviesScreen(
                        viewModel = viewModel,
                        onOpenChannel = openChannel
                    )
                    "series" -> SeriesScreen(
                        viewModel = viewModel,
                        onOpenChannel = openChannel
                    )
                    "epg" -> EpgScreen(
                        viewModel = viewModel,
                        onOpenChannel = openChannel
                    )
                    "favorites" -> FavoritesScreen(
                        viewModel = viewModel,
                        onOpenChannel = openChannel
                    )
                    "playlists" -> PlaylistsScreen(viewModel = viewModel)
                    "settings" -> SettingsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
