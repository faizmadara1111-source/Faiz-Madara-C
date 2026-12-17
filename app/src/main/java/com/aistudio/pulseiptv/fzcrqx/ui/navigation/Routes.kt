package com.aistudio.pulseiptv.fzcrqx.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ChannelsRoute

@Serializable
object MoviesRoute

@Serializable
object SeriesRoute

@Serializable
object EpgRoute

@Serializable
object FavoritesRoute

@Serializable
object PlaylistsRoute

@Serializable
object SettingsRoute

@Serializable
data class PlayerRoute(val channelId: String)
