package com.aistudio.pulseiptv.fzcrqx

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            webViewClient = WebViewClient()
            loadDataWithBaseURL(
                null,
                """
                <!DOCTYPE html>
                <html lang="ar" dir="rtl">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <style>
                        body {
                            margin: 0;
                            background: #0d0f14;
                            color: #ffffff;
                            font-family: sans-serif;
                            display: flex;
                            flex-direction: column;
                            justify-content: center;
                            align-items: center;
                            height: 100vh;
                            text-align: center;
                        }
                        .badge {
                            background: #ff4500;
                            color: #fff;
                            padding: 6px 14px;
                            border-radius: 999px;
                            font-size: 13px;
                            margin-bottom: 14px;
                        }
                        h1 {
                            margin: 0 0 8px 0;
                            font-size: 28px;
                            color: #ff6a00;
                        }
                        p {
                            margin: 0;
                            color: #b8c0cc;
                            font-size: 15px;
                        }
                    </style>
                </head>
                <body>
                    <div class="badge">LIVE • DZ</div>
                    <h1>FAIZ TV DZ</h1>
                    <p>التطبيق يعمل بنجاح — جاهز لإضافة القنوات أو الروابط</p>
                </body>
                </html>
                """.trimIndent(),
                "text/html",
                "UTF-8",
                null
            )
        }

        setContentView(webView)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}
