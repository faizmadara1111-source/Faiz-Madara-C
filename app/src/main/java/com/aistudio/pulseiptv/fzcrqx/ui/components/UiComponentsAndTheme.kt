package com.aistudio.pulseiptv.fzcrqx.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aistudio.pulseiptv.fzcrqx.data.StreamType
import com.aistudio.pulseiptv.fzcrqx.data.ThemeMode
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.ChannelsRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.EpgRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.FavoritesRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.HomeRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.MoviesRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.PlaylistsRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.SeriesRoute
import com.aistudio.pulseiptv.fzcrqx.ui.navigation.SettingsRoute

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF5A00),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF4D1A00),
    background = Color(0xFF0D0F14),
    onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF151922),
    onSurface = Color(0xFFF5F7FA)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFFE65100),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0B2),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF111315),
    surface = Color.White,
    onSurface = Color(0xFF111315)
)

@Composable
fun PulseIptvTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ThemeMode.LIGHT -> LightColors
        else -> DarkColors
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

@Composable
fun FaizDrawerContent(onNavigate: (Any) -> Unit) {
    ModalDrawerSheet(
        modifier = Modifier
            .width(280.dp)
            .fillMaxHeight(),
        drawerContainerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                .padding(20.dp)
        ) {
            Text(
                text = "FAIZ TV DZ",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "LIVE • VOD • M3U • XTREAM",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        NavigationDrawerItem(
            label = { Text("الرئيسية") },
            selected = false,
            onClick = { onNavigate(HomeRoute) }
        )
        NavigationDrawerItem(
            label = { Text("القنوات المباشرة") },
            selected = false,
            onClick = { onNavigate(ChannelsRoute) }
        )
        NavigationDrawerItem(
            label = { Text("الأفلام") },
            selected = false,
            onClick = { onNavigate(MoviesRoute) }
        )
        NavigationDrawerItem(
            label = { Text("المسلسلات") },
            selected = false,
            onClick = { onNavigate(SeriesRoute) }
        )
        NavigationDrawerItem(
            label = { Text("دليل البرامج (EPG)") },
            selected = false,
            onClick = { onNavigate(EpgRoute) }
        )
        NavigationDrawerItem(
            label = { Text("المفضلة") },
            selected = false,
            onClick = { onNavigate(FavoritesRoute) }
        )
        NavigationDrawerItem(
            label = { Text("إدارة القوائم") },
            selected = false,
            onClick = { onNavigate(PlaylistsRoute) }
        )
        NavigationDrawerItem(
            label = { Text("الإعدادات") },
            selected = false,
            onClick = { onNavigate(SettingsRoute) }
        )
    }
}

@Composable
fun AddM3uUrlDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة قائمة M3U عبر رابط") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم القائمة") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("رابط M3U / M3U8") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, url) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("إضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddXtreamDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, host: String, port: String, username: String, password: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var port by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("دخول Xtream Codes") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم القائمة") }, singleLine = true)
                OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("السيرفر (http://...)") }, singleLine = true)
                OutlinedTextField(value = port, onValueChange = { port = it }, label = { Text("المنفذ Port (اختياري)") }, singleLine = true)
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("اسم المستخدم") }, singleLine = true)
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("كلمة المرور") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, host, port, username, password) }) {
                Text("اتصال")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddDirectStreamDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String, group: String, type: StreamType) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var group by remember { mutableStateOf("مباشر") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة رابط بث مباشر") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("اسم القناة أو الفيلم") }, singleLine = true)
                OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("رابط البث (.m3u8 / .mp4)") }, singleLine = true)
                OutlinedTextField(value = group, onValueChange = { group = it }, label = { Text("التصنيف") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, url, group, StreamType.LIVE) }) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun ImportEpgUrlDialog(
    onDismiss: () -> Unit,
    onConfirm: (url: String) -> Unit
) {
    var url by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("استيراد دليل البرامج EPG") },
        text = {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("رابط XMLTV / EPG") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(url) }) {
                Text("استيراد")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
