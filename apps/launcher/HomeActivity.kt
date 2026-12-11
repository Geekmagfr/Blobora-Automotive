package org.blobora.automotive.launcher

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.view.View
import android.view.WindowInsets
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.blobora.automotive.diagnostic.DiagnosticActivity

/** Local, offline host for the shared Launcher/Cloud UI. No JavaScript bridge or network access. */
class HomeActivity : Activity() {
    private var renderedShortcutOrder: List<String> = emptyList()
    private var renderedTheme = ""
    private val themeHandler = Handler(Looper.getMainLooper())
    private val themeTransition = Runnable { recreate() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startup = (application as LauncherApplication).startup
        renderedShortcutOrder = LauncherShortcuts.ordered(this)
        renderedTheme = themeSignature()
        // Android 9's legacy WebView exposes no usable DOM text tree to accessibility services.
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            showNativeFallback(startup, "Compatibilité Android 9")
            return
        }
        try {
            val webView = WebView(this)
            val loadingView = createNativeFallback(startup, "Chargement de l’interface")
            val root = FrameLayout(this).apply {
                addView(webView, FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ))
                addView(loadingView, FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ))
            }
            setContentView(root)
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
            webView.setBackgroundColor(if (LauncherTheme.isLight(this)) android.graphics.Color.rgb(242, 245, 242) else android.graphics.Color.rgb(10, 22, 18))
            webView.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            webView.webViewClient = object : WebViewClient() {
                @Suppress("DEPRECATION")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String): Boolean = handleUiAction(url)

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean =
                    handleUiAction(request.url.toString())

                override fun onPageFinished(view: WebView?, url: String?) {
                    if (view == null) return
                    view.postVisualStateCallback(1L, object : WebView.VisualStateCallback() {
                        override fun onComplete(requestId: Long) {
                            loadingView.visibility = View.GONE
                            view.isFocusable = true
                            view.isFocusableInTouchMode = true
                            view.requestFocus()
                            if (Build.VERSION.SDK_INT >= 35) view.requestApplyInsets()
                        }
                    })
                }
            }
            if (Build.VERSION.SDK_INT >= 35) {
                webView.setOnApplyWindowInsetsListener { view, insets ->
                    val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                    view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
                    insets
                }
            }

            val template = assets.open("launcher-ui/index.html").bufferedReader().use { it.readText() }
            val html = reorderShortcutMarkup(template)
                .replace("{{theme}}", if (LauncherTheme.isLight(this)) "light" else "dark")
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
        } catch (_: Exception) {
            showNativeFallback(startup, "Interface indisponible")
        } catch (_: LinkageError) {
            showNativeFallback(startup, "Interface indisponible")
        }
    }

    override fun onResume() {
        super.onResume()
        if (LauncherTheme.mode(this) == LauncherTheme.AUTOMATIC && LauncherTheme.trigger(this) == LauncherTheme.BY_SUN) {
            LauncherTheme.rememberLastLocation(this)
        }
        val shortcutsChanged = renderedShortcutOrder.isNotEmpty() && renderedShortcutOrder != LauncherShortcuts.ordered(this)
        if (shortcutsChanged || renderedTheme != themeSignature()) {
            recreate()
        } else {
            scheduleThemeTransition()
        }
    }

    override fun onPause() {
        themeHandler.removeCallbacks(themeTransition)
        super.onPause()
    }

    override fun onDestroy() {
        themeHandler.removeCallbacks(themeTransition)
        super.onDestroy()
    }

    private fun themeSignature(): String = "${LauncherTheme.mode(this)}:${LauncherTheme.trigger(this)}:${LauncherTheme.isLight(this)}"

    private fun scheduleThemeTransition() {
        themeHandler.removeCallbacks(themeTransition)
        if (LauncherTheme.mode(this) != LauncherTheme.AUTOMATIC) return
        val delay = (LauncherTheme.nextTransitionMillis(this) - System.currentTimeMillis() + 1_000L).coerceAtLeast(1_000L)
        themeHandler.postDelayed(themeTransition, delay)
    }

    private fun showNativeFallback(startup: LauncherStartup, message: String) {
        setContentView(createNativeFallback(startup, message))
    }

    private fun createNativeFallback(startup: LauncherStartup, message: String): View {
        val padding = (24 * resources.displayMetrics.density).toInt()
        val light = LauncherTheme.isLight(this)
        val foreground = if (light) android.graphics.Color.rgb(23, 37, 29) else android.graphics.Color.WHITE
        val secondary = if (light) android.graphics.Color.rgb(82, 102, 90) else android.graphics.Color.rgb(167, 185, 174)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
            setBackgroundColor(if (light) android.graphics.Color.rgb(242, 245, 242) else android.graphics.Color.rgb(10, 22, 18))
        }
        content.addView(TextView(this).apply {
            text = "Blobora Launcher"
            textSize = 28f
            setTextColor(foreground)
        })
        content.addView(TextView(this).apply {
            text = "$message · Profil ${startup.profile} · ${startup.status}"
            textSize = 16f
            setTextColor(secondary)
        })
        content.addView(TextView(this).apply {
            text = "Véhicule · Indisponible · Aucune source connectée"
            textSize = 14f
            setTextColor(foreground)
        })
        LauncherShortcuts.ordered(this).forEach { id ->
            content.addView(Button(this).apply {
                text = shortcutLabel(id)
                setTextColor(foreground)
                setOnClickListener { openShortcut(id) }
            })
        }
        return content
    }

    private fun shortcutLabel(id: String): String = when (id) {
        LauncherShortcuts.DIAGNOSTIC -> "Diagnostic Android"
        LauncherShortcuts.LAUNCHER_SETTINGS -> "Paramètres du Launcher"
        else -> "Paramètres Android"
    }

    private fun openShortcut(id: String) {
        when (id) {
            LauncherShortcuts.DIAGNOSTIC -> startSafely(Intent(this, DiagnosticActivity::class.java))
            LauncherShortcuts.LAUNCHER_SETTINGS -> startSafely(Intent(this, SettingsActivity::class.java))
            LauncherShortcuts.ANDROID_SETTINGS -> startSafely(Intent(android.provider.Settings.ACTION_SETTINGS))
        }
    }

    private fun reorderShortcutMarkup(template: String): String {
        val sectionPattern = Regex("(?s)(<!-- launcher-shortcuts:start -->)(.*?)(<!-- launcher-shortcuts:end -->)")
        val anchorPattern = Regex("(?s)<a\\b[^>]*data-shortcut=\"([^\"]+)\"[^>]*>.*?</a>")
        return sectionPattern.replace(template) { section ->
            val anchors = anchorPattern.findAll(section.groupValues[2])
                .associate { it.groupValues[1] to it.value }
            val ordered = LauncherShortcuts.ordered(this)
                .mapNotNull { anchors[it] }
                .joinToString("\n")
            "${section.groupValues[1]}\n$ordered\n${section.groupValues[3]}"
        }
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
