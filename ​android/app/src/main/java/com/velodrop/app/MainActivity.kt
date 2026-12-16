package com.velodrop.app

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var projectionManager: MediaProjectionManager
    private lateinit var webView: WebView

    private val screenCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            webView.post {
                webView.evaluateJavascript("window.onAndroidScreenGranted && window.onAndroidScreenGranted();", null)
            }
        }
    }

    inner class VeloDropBridge {
        @JavascriptInterface
        fun startScreenCapture() {
            runOnUiThread {
                screenCaptureLauncher.launch(projectionManager.createScreenCaptureIntent())
            }
        }

        @JavascriptInterface
        fun performTap(x: Float, y: Float) {
            VeloDropAccessibilityService.instance?.tapAt(x, y)
        }

        @JavascriptInterface
        fun performSwipe(x1: Float, y1: Float, x2: Float, y2: Float) {
            VeloDropAccessibilityService.instance?.swipe(x1, y1, x2, y2)
        }

        @JavascriptInterface
        fun openApp(command: String): Boolean {
            val lower = command.lowercase()
            if (lower.startsWith("search ") || "google" in lower) {
                val q = command.replace(Regex("^(open|search|google)\\s+", RegexOption.IGNORE_CASE), "")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(q)))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return true
            }
            val pkg = when {
                "youtube" in lower -> "com.google.android.youtube"
                "roblox" in lower -> "com.roblox.client"
                "chrome" in lower -> "com.android.chrome"
                "settings" in lower -> {
                    startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    return true
                }
                else -> return false
            }
            val intent = packageManager.getLaunchIntentForPackage(pkg) ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            webChromeClient = object : WebChromeClient() {
                override fun onPermissionRequest(request: PermissionRequest) {
                    runOnUiThread { request.grant(request.resources) }
                }
            }
            addJavascriptInterface(VeloDropBridge(), "VeloDropAndroid")
            loadUrl("file:///android_asset/velodrop.html")
        }
        setContentView(webView)
    }
}

