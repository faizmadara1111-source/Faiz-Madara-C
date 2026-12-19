package com.aistudio.pulseiptv.fzcrqx

import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.aistudio.pulseiptv.fzcrqx.ui.IptvViewModel
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.ChannelsRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.EpgRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.FavoritesRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.HomeRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.MoviesRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.PlayerRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.PlaylistsRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.SeriesRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.SettingsRoute
import com.aistudio.pulseiptv.fzcrqx.ui.screens.ChannelsScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.EpgScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.FavoritesScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.HomeScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.MoviesScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.PlayerScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.PlaylistsScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.SeriesScreen
import com.aistudio.pulseiptv.fzcrqx.ui.screens.SettingsScreen
import kotlinx.coroutines.delay

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val viewModel: IptvViewModel = viewModel()
                var showIntro by remember { mutableStateOf(true) }

                if (showIntro) {
                    IntroVideoScreen(
                        packageName = packageName,
                        onFinished = { showIntro = false }
                    )
                } else {
                    FaizTvMainApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun IntroVideoScreen(
    packageName: String,
    onFinished: () -> Unit
) {
    var finishedOnce by remember { mutableStateOf(false) }
    val finishSafe = {
        if (!finishedOnce) {
            finishedOnce = true
            onFinished()
        }
    }

    // أمان إضافي في حال تعذّر تشغيل الفيديو على جهاز معين
    LaunchedEffect(Unit) {
        delay(10_000L)
        finishSafe()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                VideoView(ctx).apply {
                    val resId = ctx.resources.getIdentifier("intro_video", "raw", packageName)
                    if (resId != 0) {
                        val uri = Uri.parse("android.resource://$packageName/$resId")
                        setVideoURI(uri)
                        setOnCompletionListener { finishSafe() }
                        setOnErrorListener { _, _, _ ->
                            finishSafe()
                            true
                        }
                        start()
                    } else {
                        finishSafe()
                    }
                }
            }
        )

        TextButton(
            onClick = finishSafe,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 36.dp, end = 16.dp)
        ) {
            Text("تخطي", color = Color.White)
        }
    }
}

@Composable
private fun FaizTvMainApp(viewModel: IptvViewModel) {
    val navController = rememberNavController()
    val homeRoute = HomeRoute::class.qualifiedName ?: "home"
    val channelsRoute = ChannelsRoute::class.qualifiedName ?: "channels"
    val moviesRoute = MoviesRoute::class.qualifiedName ?: "movies"
    val seriesRoute = SeriesRoute::class.qualifiedName ?: "series"
    val epgRoute = EpgRoute::class.qualifiedName ?: "epg"
    val favoritesRoute = FavoritesRoute::class.qualifiedName ?: "favorites"
    val playlistsRoute = PlaylistsRoute::class.qualifiedName ?: "playlists"
    val settingsRoute = SettingsRoute::class.qualifiedName ?: "settings"
    val playerRoutePattern = "player/{channelId}"

    val navItems = listOf(
        BottomNavItem(homeRoute, "الرئيسية", Icons.Default.Home),
        BottomNavItem(channelsRoute, "القنوات", Icons.Default.LiveTv),
        BottomNavItem(moviesRoute, "أفلام", Icons.Default.Movie),
        BottomNavItem(playlistsRoute, "القوائم", Icons.Default.PlaylistPlay),
        BottomNavItem(settingsRoute, "الإعدادات", Icons.Default.Settings)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute != playerRoutePattern) {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(homeRoute) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = homeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(homeRoute) {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenChannel = { channelId ->
                        viewModel.loadPlayerChannel(channelId)
                        navController.navigate("player/$channelId")
                    },
                    onOpenPlaylists = { navController.navigate(playlistsRoute) }
                )
            }
            composable(channelsRoute) {
                ChannelsScreen(
                    viewModel = viewModel,
                    onOpenChannel = { channelId ->
                        viewModel.loadPlayerChannel(channelId)
                        navController.navigate("player/$channelId")
                    }
                )
            }
            composable(moviesRoute) {
                MoviesScreen(
                    viewModel = viewModel,
                    onOpenChannel = { channelId ->
                        viewModel.loadPlayerChannel(channelId)
                        navController.navigate("player/$channelId")
                    }
                )
            }
            composable(seriesRoute) {
                SeriesScreen(
                    viewModel = viewModel,
                    onOpenChannel = { channelId ->
                        viewModel.loadPlayerChannel(channelId)
                        navController.navigate("player/$channelId")
                    }
                )
            }
            composable(epgRoute) {
                EpgScreen(
                    viewModel = viewModel,
                    onOpenChannel = { channelId ->
                        viewModel.loadPlayerChannel(channelId)
                        navController.navigate("player/$channelId")
                    }
                )
            }
            composable(favoritesRoute) {
                FavoritesScreen(
                    viewModel = viewModel,
                    onOpenChannel = { channelId ->
                        viewModel.loadPlayerChannel(channelId)
                        navController.navigate("player/$channelId")
                    }
                )
            }
            composable(playlistsRoute) {
                PlaylistsScreen(viewModel = viewModel)
            }
            composable(settingsRoute) {
                SettingsScreen(viewModel = viewModel)
            }
            composable(
                route = playerRoutePattern,
                arguments = listOf(navArgument("channelId") { type = NavType.StringType })
            ) { backStackEntry ->
                val channelId = backStackStackEntry.arguments?.getString("channelId").orEmpty()
                PlayerScreen(
                    channelId = channelId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
