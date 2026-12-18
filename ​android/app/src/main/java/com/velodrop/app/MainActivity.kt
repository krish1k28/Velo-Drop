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
            startFloatingBubble()
            webView.post {
                webView.evaluateJavascript("window.onAndroidScreenGranted && window.onAndroidScreenGranted();", null)
            }
        }
    }

    private fun startFloatingBubble() {
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, VeloDropBubbleService::class.java))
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
        fun startBubble() {
            runOnUiThread {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                } else {
                    startFloatingBubble()
                }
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
        fun goHome() {
            val svc = VeloDropAccessibilityService.instance
            if (svc != null) {
                svc.pressHome()
            } else {
                val home = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(home)
            }
        }

        @JavascriptInterface
        fun goBack() {
            VeloDropAccessibilityService.instance?.pressBack()
        }

        @JavascriptInterface
        fun openRecents() {
            VeloDropAccessibilityService.instance?.openRecents()
        }

        @JavascriptInterface
        fun closeApp() {
            goHome()
        }

        @JavascriptInterface
        fun openApp(command: String): Boolean {
            val lower = command.lowercase()
            if ("close" in lower && ("app" in lower || "this" in lower)) {
                closeApp()
                return true
            }
            if (lower.startsWith("search ") || "google" in lower) {
                val q = command.replace(Regex("^(open|search|google)\\s+", RegexOption.IGNORE_CASE), "")
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(q)))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return true
            }
            val knownPackages = mapOf(
                "youtube" to "com.google.android.youtube",
                "roblox" to "com.roblox.client",
                "chrome" to "com.android.chrome",
                "whatsapp" to "com.whatsapp",
                "instagram" to "com.instagram.android",
                "spotify" to "com.spotify.music",
                "gmail" to "com.google.android.gm",
                "maps" to "com.google.android.apps.maps",
                "camera" to "com.android.camera",
                "play store" to "com.android.vending"
            )
            if ("settings" in lower) {
                startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return true
            }
            for ((name, pkg) in knownPackages) {
                if (name in lower) {
                    val launch = packageManager.getLaunchIntentForPackage(pkg)
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(launch)
                        return true
                    }
                }
            }
            return false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }

        if (!Settings.canDrawOverlays(this)) {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            )
        } else {
            startFloatingBubble()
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
