package org.blobora.automotive.launcher

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import org.blobora.automotive.diagnostic.DiagnosticActivity

/** Local, offline host for the shared Launcher/Cloud UI. No JavaScript bridge or network access. */
class HomeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startup = (application as LauncherApplication).startup
        val webView = WebView(this)
        webView.settings.apply {
            javaScriptEnabled = false
            domStorageEnabled = false
            allowFileAccess = true
            allowContentAccess = false
            blockNetworkLoads = true
            if (Build.VERSION.SDK_INT >= 16) {
                allowFileAccessFromFileURLs = false
                allowUniversalAccessFromFileURLs = false
            }
        }
        webView.setBackgroundColor(android.graphics.Color.rgb(10, 22, 18))
        webView.webViewClient = object : WebViewClient() {
            @Suppress("DEPRECATION")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String): Boolean = handleUiAction(url)

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean =
                handleUiAction(request.url.toString())
        }
        if (Build.VERSION.SDK_INT >= 35) {
            webView.setOnApplyWindowInsetsListener { view, insets ->
                val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
                insets
            }
            webView.requestApplyInsets()
        }
        setContentView(webView)
        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
        webView.requestFocus()

        val template = assets.open("launcher-ui/index.html").bufferedReader().use { it.readText() }
        val html = template
            .replace("{{profile}}", escapeHtml(startup.profile))
            .replace("{{status}}", escapeHtml(startup.status))
            .replace("{{detail}}", escapeHtml(startup.detail))
            .replace("{{home_url}}", "#contenu")
            .replace("{{home_label}}", "Blobora Automotive, accueil Launcher")
            .replace("{{mode_label}}", "LAUNCHER")
            .replace("{{diagnostic_url}}", "blobora://open/diagnostic")
            .replace("{{launcher_settings_url}}", "blobora://open/launcher-settings")
            .replace("{{android_settings_url}}", "blobora://open/android-settings")
        webView.loadDataWithBaseURL(
            "file:///android_asset/launcher-ui/",
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun handleUiAction(url: String): Boolean {
        val uri = Uri.parse(url)
        if (uri.scheme == "file" && uri.path == "/android_asset/launcher-ui/" && uri.fragment == "contenu") {
            return false
        }
        if (uri.scheme != "blobora" || uri.host != "open") return true
        when (uri.path) {
            "/diagnostic" -> startSafely(Intent(this, DiagnosticActivity::class.java))
            "/launcher-settings" -> startSafely(Intent(this, SettingsActivity::class.java))
            "/android-settings" -> startSafely(Intent(android.provider.Settings.ACTION_SETTINGS))
        }
        return true
    }

    private fun escapeHtml(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun startSafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Écran indisponible sur cet appareil", Toast.LENGTH_LONG).show()
        }
    }
}
