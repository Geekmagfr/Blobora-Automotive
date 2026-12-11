package org.blobora.automotive.launcher

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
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
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startup = (application as LauncherApplication).startup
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
            webView.setBackgroundColor(android.graphics.Color.rgb(10, 22, 18))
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
        } catch (_: Exception) {
            showNativeFallback(startup, "Interface indisponible")
        } catch (_: LinkageError) {
            showNativeFallback(startup, "Interface indisponible")
        }
    }

    private fun showNativeFallback(startup: LauncherStartup, message: String) {
        setContentView(createNativeFallback(startup, message))
    }

    private fun createNativeFallback(startup: LauncherStartup, message: String): View {
        val padding = (24 * resources.displayMetrics.density).toInt()
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
            setBackgroundColor(android.graphics.Color.rgb(10, 22, 18))
        }
        content.addView(TextView(this).apply {
            text = "Blobora Launcher"
            textSize = 28f
            setTextColor(android.graphics.Color.WHITE)
        })
        content.addView(TextView(this).apply {
            text = "$message · Profil ${startup.profile} · ${startup.status}"
            textSize = 16f
            setTextColor(android.graphics.Color.rgb(167, 185, 174))
        })
        content.addView(TextView(this).apply {
            text = "Véhicule · Indisponible · Aucune source connectée"
            textSize = 14f
        })
        content.addView(Button(this).apply {
            text = "Diagnostic Android"
            setOnClickListener { startSafely(Intent(this@HomeActivity, DiagnosticActivity::class.java)) }
        })
        content.addView(Button(this).apply {
            text = "Paramètres du Launcher"
            setOnClickListener { startSafely(Intent(this@HomeActivity, SettingsActivity::class.java)) }
        })
        content.addView(Button(this).apply {
            text = "Paramètres Android"
            setOnClickListener { startSafely(Intent(android.provider.Settings.ACTION_SETTINGS)) }
        })
        return content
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
