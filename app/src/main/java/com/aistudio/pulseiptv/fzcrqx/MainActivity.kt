package com.aistudio.pulseiptv.fzcrqx

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val FaizBg = Color(0xFF0D0F14)
private val FaizSurface = Color(0xFF151821)
private val FaizOrange = Color(0xFFFF4500)
private val FaizOrangeLight = Color(0xFFFF6A00)
private val FaizText = Color(0xFFFFFFFF)
private val FaizMuted = Color(0xFFB8C0CC)

private val FaizDarkColorScheme = darkColorScheme(
    primary = FaizOrange,
    onPrimary = Color.White,
    secondary = FaizOrangeLight,
    onSecondary = Color.White,
    background = FaizBg,
    onBackground = FaizText,
    surface = FaizSurface,
    onSurface = FaizText,
    surfaceVariant = Color(0xFF1F2430),
    onSurfaceVariant = FaizMuted
)

private data class MainNavTab(
    val id: String,
    val label: String,
    val badge: String
)

private data class PlaylistItem(
    val name: String,
    val url: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = FaizDarkColorScheme) {
                var showSplash by remember { mutableStateOf(true) }
                if (showSplash) {
                    FaizSplashScreen(onFinished = { showSplash = false })
                } else {
                    FaizTvRoot()
                }
            }
        }
    }
}

@Composable
private fun FaizSplashScreen(onFinished: () -> Unit) {
    val context = LocalContext.current
    val logoResId = remember {
        context.resources.getIdentifier("logo_faiz", "drawable", context.packageName)
    }

    LaunchedEffect(Unit) {
        delay(1600L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FaizBg)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                color = FaizOrange.copy(alpha = 0.18f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = "LIVE • DZ",
                    color = FaizOrangeLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            if (logoResId != 0) {
                Image(
                    painter = painterResource(id = logoResId),
                    contentDescription = "FAIZ TV DZ",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(200.dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(FaizSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "TV",
                        color = FaizOrange,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "FAIZ TV DZ",
                color = FaizOrangeLight,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "مشغل IPTV احترافي",
                color = FaizMuted,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            LinearProgressIndicator(
                color = FaizOrange,
                trackColor = FaizSurface,
                modifier = Modifier
                    .width(220.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }
    }
}

@Composable
private fun FaizTvRoot() {
    var currentTab by remember { mutableStateOf("home") }
    var activeUrl by remember { mutableStateOf<String?>(null) }
    val playlists = remember { mutableStateListOf<PlaylistItem>() }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val tabs = listOf(
        MainNavTab("home", "الرئيسية", "●"),
        MainNavTab("channels", "القنوات", "▶"),
        MainNavTab("playlists", "القوائم", "≡"),
        MainNavTab("favorites", "المفضلة", "★"),
        MainNavTab("settings", "الإعدادات", "⚙")
    )

    val goToTab: (String) -> Unit = { tabId ->
        activeUrl = null
        currentTab = tabId
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = activeUrl == null,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = FaizSurface,
                drawerContentColor = FaizText
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "FAIZ TV DZ",
                        color = FaizOrangeLight,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(text = "Premium IPTV Player", color = FaizMuted, fontSize = 12.sp)
                }
                HorizontalDivider(color = Color(0xFF262B38))
                DrawerRow("● الرئيسية") { goToTab("home") }
                DrawerRow("▶ القنوات") { goToTab("channels") }
                DrawerRow("≡ القوائم") { goToTab("playlists") }
                DrawerRow("★ المفضلة") { goToTab("favorites") }
                DrawerRow("⚙ الإعدادات") { goToTab("settings") }
            }
        }
    ) {
        Scaffold(
            containerColor = FaizBg,
            bottomBar = {
                if (activeUrl == null) {
                    NavigationBar(containerColor = FaizSurface) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab.id,
                                onClick = { currentTab = tab.id },
                                icon = { Text(tab.badge, fontSize = 16.sp) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = FaizOrangeLight,
                                    selectedTextColor = FaizOrangeLight,
                                    indicatorColor = FaizOrange.copy(alpha = 0.18f),
                                    unselectedIconColor = FaizMuted,
                                    unselectedTextColor = FaizMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FaizBg)
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                val urlToOpen = activeUrl
                if (urlToOpen != null) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Button(
                            onClick = { activeUrl = null },
                            colors = ButtonDefaults.buttonColors(containerColor = FaizOrange)
                        ) {
                            Text("رجوع")
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SimpleWebView(url = urlToOpen)
                    }
                } else {
                    when (currentTab) {
                        "home" -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("مرحباً بك في FAIZ TV DZ", color = FaizOrangeLight, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("عدد القوائم المضافة: ${playlists.size}", color = FaizMuted)
                            Button(
                                onClick = { currentTab = "playlists" },
                                colors = ButtonDefaults.buttonColors(containerColor = FaizOrange)
                            ) {
                                Text("إضافة قائمة M3U / Xtream")
                            }
                        }
                        "playlists" -> {
                            var name by remember { mutableStateOf("") }
                            var url by remember { mutableStateOf("") }
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("القوائم", color = FaizOrangeLight, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("اسم القائمة") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = url,
                                    onValueChange = { url = it },
                                    label = { Text("رابط http/https") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        val cleanUrl = url.trim().replaceFirst("Http://", "http://")
                                        if (cleanUrl.isNotEmpty()) {
                                            playlists.add(PlaylistItem(name.ifBlank { "قائمة ${playlists.size + 1}" }, cleanUrl))
                                            name = ""
                                            url = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = FaizOrange)
                                ) {
                                    Text("إضافة")
                                }
                                playlists.forEach { item ->
                                    Surface(
                                        color = FaizSurface,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { activeUrl = item.url }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(item.name, color = FaizText, fontWeight = FontWeight.Bold)
                                            Text(item.url, color = FaizMuted, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = tabs.firstOrNull { it.id == currentTab }?.label ?: "القنوات",
                                color = FaizOrangeLight,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text("أضف قائمة من تبويب القوائم لبدء العرض.", color = FaizMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerRow(title: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(title, color = FaizText, fontSize = 15.sp)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SimpleWebView(url: String) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                webViewClient = WebViewClient()
                loadUrl(url)
            }
        },
        update = { it.loadUrl(url) }
    )
}
