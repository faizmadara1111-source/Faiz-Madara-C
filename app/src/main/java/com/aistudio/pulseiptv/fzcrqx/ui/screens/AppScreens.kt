package com.aistudio.pulseiptv.fzcrqx.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.pulseiptv.fzcrqx.data.ChannelItem
import com.aistudio.pulseiptv.fzcrqx.data.ThemeMode
import com.aistudio.pulseiptv.fzcrqx.data.UserPreferences
import com.aistudio.pulseiptv.fzcrqx.ui.IptvUiState
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(900)
        onFinished()
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "FAIZ TV DZ",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "LIVE • DZ",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
fun HomeScreen(
    uiState: IptvUiState,
    onOpenDrawer: () -> Unit,
    onOpenSearchChannels: () -> Unit,
    onOpenPlaylists: () -> Unit,
    onSeeMoreLive: () -> Unit,
    onSeeMoreMovies: () -> Unit,
    onSeeMoreSeries: () -> Unit,
    onPlayChannel: (ChannelItem) -> Unit,
    onAddUrlClick: () -> Unit,
    onXtreamLoginClick: () -> Unit,
    onImportFileClick: () -> Unit,
    onLoadDemoClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Filled.Menu, contentDescription = "القائمة")
                }
                Text(
                    text = "FAIZ TV DZ",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onOpenSearchChannels) {
                    Icon(Icons.Filled.Search, contentDescription = "بحث")
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "إدارة القوائم والبث (${uiState.channels.size} قناة)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = onAddUrlClick,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("رابط M3U")
                        }
                        OutlinedButton(
                            onClick = onXtreamLoginClick,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Xtream")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onImportFileClick, modifier = Modifier.weight(1f)) {
                            Text("ملف M3U")
                        }
                        OutlinedButton(onClick = onLoadDemoClick, modifier = Modifier.weight(1f)) {
                            Text("قائمة تجريبية")
                        }
                    }
                    OutlinedButton(onClick = onOpenPlaylists, modifier = Modifier.fillMaxWidth()) {
                        Text("إدارة القوائم المحفوظة")
                    }
                }
            }
        }

        item {
            SectionHeader(title = "القنوات المباشرة", onSeeMore = onSeeMoreLive)
        }
        items(uiState.filteredChannels.take(5), key = { it.id }) { channel ->
            ChannelCard(
                channel = channel,
                onPlay = { onPlayChannel(channel) },
                onToggleFav = {}
            )
        }

        item {
            SectionHeader(title = "أفلام ومسلسلات", onSeeMore = onSeeMoreMovies)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(onClick = onSeeMoreSeries, modifier = Modifier.fillMaxWidth()) {
                Text("عرض قسم المسلسلات (${uiState.seriesItems.size})")
            }
        }
    }
}

@Composable
fun ChannelsScreen(
    uiState: IptvUiState,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleViewMode: () -> Unit,
    onPlayChannel: (ChannelItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddUrlClick: () -> Unit,
    onImportFileClick: () -> Unit,
    onLoadDemoClick: () -> Unit
) {
    val categories = remember(uiState.channels) {
        listOf("الكل") + uiState.channels.map { it.groupTitle }.distinct()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                label = { Text("ابحث عن قناة...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = uiState.selectedCategory == cat,
                        onClick = { onSelectCategory(cat) },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (uiState.filteredChannels.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("لا توجد قنوات حالياً")
                    Button(onClick = onLoadDemoClick) { Text("تحميل قنوات تجريبية") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onAddUrlClick) { Text("إضافة رابط") }
                        OutlinedButton(onClick = onImportFileClick) { Text("استيراد ملف") }
                    }
                }
            }
        } else {
            items(uiState.filteredChannels, key = { it.id }) { channel ->
                ChannelCard(
                    channel = channel,
                    onPlay = { onPlayChannel(channel) },
                    onToggleFav = { onToggleFavorite(channel.id) }
                )
            }
        }
    }
}

@Composable
fun VodCatalogScreen(
    items: List<ChannelItem>,
    isSeries: Boolean,
    onPlayItem: (ChannelItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddDirectClick: () -> Unit,
    onLoadDemoClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onAddDirectClick, modifier = Modifier.weight(1f)) {
                    Text(if (isSeries) "إضافة حلقة/مسلسل" else "إضافة فيلم")
                }
                OutlinedButton(onClick = onLoadDemoClick, modifier = Modifier.weight(1f)) {
                    Text("قائمة تجريبية")
                }
            }
        }

        if (items.isEmpty()) {
            item {
                Text(
                    text = if (isSeries) "لا توجد مسلسلات مضافة بعد" else "لا توجد أفلام مضافة بعد",
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            items(items, key = { it.id }) { item ->
                ChannelCard(
                    channel = item,
                    onPlay = { onPlayItem(item) },
                    onToggleFav = { onToggleFavorite(item.id) }
                )
            }
        }
    }
}

@Composable
fun EpgScreen(
    uiState: IptvUiState,
    onImportEpgClick: () -> Unit,
    onPlayChannel: (ChannelItem) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(onClick = onImportEpgClick, modifier = Modifier.fillMaxWidth()) {
                Text("استيراد ملف / رابط EPG")
            }
        }
        items(uiState.channels, key = { it.id }) { ch ->
            ChannelCard(
                channel = ch,
                onPlay = { onPlayChannel(ch) },
                onToggleFav = { onToggleFavorite(ch.id) }
            )
        }
    }
}

@Composable
fun FavoritesScreen(
    uiState: IptvUiState,
    onPlayChannel: (ChannelItem) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val favs = uiState.favoriteChannels
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (favs.isEmpty()) {
            item {
                Text("قائمة المفضلة فارغة حالياً", modifier = Modifier.padding(16.dp))
            }
        } else {
            items(favs, key = { it.id }) { ch ->
                ChannelCard(
                    channel = ch,
                    onPlay = { onPlayChannel(ch) },
                    onToggleFav = { onToggleFavorite(ch.id) }
                )
            }
        }
    }
}

@Composable
fun PlaylistsScreen(
    uiState: IptvUiState,
    onAddUrlClick: () -> Unit,
    onXtreamLoginClick: () -> Unit,
    onImportFileClick: () -> Unit,
    onAddDirectStreamClick: () -> Unit,
    onLoadDemoClick: () -> Unit,
    onActivatePlaylist: (String) -> Unit,
    onRefreshPlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onAddUrlClick, modifier = Modifier.weight(1f)) { Text("رابط M3U") }
                Button(onClick = onXtreamLoginClick, modifier = Modifier.weight(1f)) { Text("Xtream") }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onImportFileClick, modifier = Modifier.weight(1f)) { Text("ملف") }
                OutlinedButton(onClick = onAddDirectStreamClick, modifier = Modifier.weight(1f)) { Text("بث مباشر") }
                OutlinedButton(onClick = onLoadDemoClick, modifier = Modifier.weight(1f)) { Text("تجريبي") }
            }
        }

        items(uiState.playlists, key = { it.id }) { pl ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pl.name, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${pl.sourceType} • ${pl.channelCount} قناة ${if (pl.isActive) "• نشطة" else ""}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row {
                        IconButton(onClick = { onRefreshPlaylist(pl.id) }) {
                            Icon(Icons.Filled.Refresh, contentDescription = "تحديث")
                        }
                        if (!pl.isActive) {
                            OutlinedButton(onClick = { onActivatePlaylist(pl.id) }) {
                                Text("تفعيل")
                            }
                        }
                        OutlinedButton(onClick = { onDeletePlaylist(pl.id) }) {
                            Text("حذف")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    hasActivePlaylist: Boolean,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onAspectRatioChange: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onSubtitlesChange: (Boolean) -> Unit,
    onAutoReconnectChange: (Boolean) -> Unit,
    onOpenPlaylists: () -> Unit,
    onExportPlaylist: () -> Unit,
    onImportPlaylistFile: () -> Unit,
    onClearHistory: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingSwitchRow("إبقاء الشاشة مضاءة", preferences.keepScreenOn, onKeepScreenOnChange)
            SettingSwitchRow("تفعيل الترجمة", preferences.subtitlesEnabled, onSubtitlesChange)
            SettingSwitchRow("إعادة الاتصال التلقائي", preferences.autoReconnect, onAutoReconnectChange)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val next = if (preferences.defaultAspectRatio == "FIT") "FILL" else "FIT"
                        onAspectRatioChange(next)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("الأبعاد: ${preferences.defaultAspectRatio}")
                }
                OutlinedButton(
                    onClick = {
                        val nextTheme = if (preferences.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                        onThemeModeChange(nextTheme)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("المظهر: ${preferences.themeMode.name}")
                }
            }
        }
        item {
            OutlinedButton(onClick = onOpenPlaylists, modifier = Modifier.fillMaxWidth()) {
                Text("إدارة القوائم")
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onExportPlaylist,
                    enabled = hasActivePlaylist,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("تصدير M3U")
                }
                OutlinedButton(onClick = onImportPlaylistFile, modifier = Modifier.weight(1f)) {
                    Text("استيراد ملف")
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = onClearHistory, modifier = Modifier.fillMaxWidth()) {
                Text("مسح سجل المشاهدة")
            }
        }
    }
}

@Composable
fun PlayerScreen(
    channel: ChannelItem?,
    allChannels: List<ChannelItem>,
    initialAspectRatio: String,
    keepScreenOn: Boolean,
    subtitlesEnabled: Boolean,
    onSelectChannel: (ChannelItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var streamInput by remember(channel?.streamUrl) { mutableStateOf(channel?.streamUrl ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
            }
            Text(
                text = channel?.name ?: "مشغل البث",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (channel != null) {
                IconButton(onClick = { onToggleFavorite(channel.id) }) {
                    Icon(
                        imageVector = if (channel.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "مفضلة"
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(48.dp))
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("رابط البث النشط", fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = streamInput,
                    onValueChange = { streamInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (streamInput.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(streamInput.trim()))
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Text("تشغيل البث")
                }
                Text(
                    text = "الأبعاد: $initialAspectRatio • الشاشة مضاءة: ${if (keepScreenOn) "نعم" else "لا"} • الترجمة: ${if (subtitlesEnabled) "مفعلة" else "معطلة"}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (allChannels.isNotEmpty()) {
            Text("قنوات أخرى", fontWeight = FontWeight.Bold)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allChannels, key = { it.id }) { ch ->
                    ChannelCard(
                        channel = ch,
                        onPlay = { onSelectChannel(ch) },
                        onToggleFav = { onToggleFavorite(ch.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, onSeeMore: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedButton(onClick = onSeeMore) {
            Text("عرض الكل")
        }
    }
}

@Composable
private fun ChannelCard(
    channel: ChannelItem,
    onPlay: () -> Unit,
    onToggleFav: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = onPlay,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(channel.name, fontWeight = FontWeight.Bold)
                Text(
                    text = channel.epgProgram ?: channel.groupTitle,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onToggleFav) {
                Icon(
                    imageVector = if (channel.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "مفضلة"
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
