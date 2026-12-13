package org.blobora.automotive.launcher

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.view.View
import android.view.WindowInsets
import android.view.Gravity
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.blobora.automotive.diagnostic.DiagnosticActivity
import java.util.Locale

/** Local, offline host for the shared Launcher/Cloud UI. No JavaScript bridge or network access. */
class HomeActivity : Activity() {
    private var renderedShortcutOrder: List<String> = emptyList()
    private var renderedTheme = ""
    private var renderedHomeSettings = ""
    private var renderedAppsSignature = ""
    private val themeHandler = Handler(Looper.getMainLooper())
    private val themeTransition = Runnable { recreate() }
    private val vuMeters = mutableListOf<StereoVuMeterView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startup = (application as LauncherApplication).startup
        renderedShortcutOrder = LauncherShortcuts.ordered(this)
        renderedTheme = themeSignature()
        renderedHomeSettings = homeSettingsSignature()
        val apps = launcherApps()
        renderedAppsSignature = appsSignature(apps)
        // Android 9's legacy WebView exposes no usable DOM text tree to accessibility services.
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            showNativeFallback(startup, "Compatibilité Android 9")
            return
        }
        try {
            val webView = WebView(this)
            val loadingView = createNativeFallback(startup, "Chargement de l’interface")
            val webContent = FrameLayout(this).apply {
                addView(webView, FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ))
                addView(loadingView, FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ))
            }
            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(android.graphics.Color.BLACK)
                addView(createOelWidgetGrid(), LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(144)
                ))
                addView(webContent, LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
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
            webView.setBackgroundColor(if (LauncherTheme.isLight(this)) android.graphics.Color.rgb(220, 234, 240) else android.graphics.Color.rgb(16, 36, 58))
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
                root.setOnApplyWindowInsetsListener { view, insets ->
                    val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                    view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
                    insets
                }
                root.requestApplyInsets()
            }

            val template = assets.open("launcher-ui/index.html").bufferedReader().use { it.readText() }
            val rows = LauncherHomePreferences.appRows(this)
            val html = reorderShortcutMarkup(template)
                .replace("data-layout=\"showcase\"", "data-layout=\"${LauncherHomePreferences.layout(this)}\"")
                .replace("{{layout-class}}", when (LauncherHomePreferences.layout(this)) {
                    "apps" -> "layout-apps"
                    "compact" -> "compact"
                    else -> ""
                })
                .replace("style=\"--app-rows:3\"", "style=\"--app-rows:$rows\"")
                .replace("{{app_rows}}", rows.toString())
                .replace("<!-- launcher-home-apps:inject -->", renderAppTiles(apps.take(8)))
                .replace("<!-- launcher-library-apps:inject -->", renderAppTiles(apps))
                .replace("{{theme}}", if (LauncherTheme.isLight(this)) "theme-light" else "")
                .replace("{{profile}}", escapeHtml(startup.profile))
                .replace("{{status}}", escapeHtml(startup.status))
                .replace("{{detail}}", escapeHtml(startup.detail))
                .replace("{{gear_advice_status}}", gearAdviceStatus())
                .replace("{{gear_advice_detail}}", gearAdviceDetail())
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
        val apps = launcherApps()
        val appsChanged = renderedAppsSignature.isNotEmpty() && renderedAppsSignature != appsSignature(apps)
        if (shortcutsChanged || renderedTheme != themeSignature() ||
            renderedHomeSettings != homeSettingsSignature() || appsChanged) {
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
        vuMeters.clear()
        super.onDestroy()
    }

    private fun themeSignature(): String = "${LauncherTheme.mode(this)}:${LauncherTheme.trigger(this)}:${LauncherTheme.isLight(this)}"

    private fun homeSettingsSignature(): String = "${LauncherHomePreferences.layout(this)}:${LauncherHomePreferences.appRows(this)}:${LauncherGearAdvicePreferences.enabled(this)}"

    private fun gearAdviceStatus(): String =
        if (LauncherGearAdvicePreferences.enabled(this)) "Conseil indisponible" else "Conseil désactivé"

    private fun gearAdviceDetail(): String = if (LauncherGearAdvicePreferences.enabled(this)) {
        "Aucune source véhicule qualifiée n’est connectée. Aucun rapport n’est estimé."
    } else {
        "Option consultative désactivée. Aucun signal véhicule n’est lu ni écrit."
    }

    private fun appsSignature(apps: List<ResolveInfo>): String = apps.joinToString("|") {
        "${it.activityInfo?.packageName}:${it.activityInfo?.name}:${it.loadLabel(packageManager)}"
    }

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
        val compact = LauncherHomePreferences.layout(this) == LauncherHomePreferences.COMPACT
        val padding = dp(if (compact) 14 else 24)
        val light = LauncherTheme.isLight(this)
        val foreground = if (light) android.graphics.Color.rgb(23, 37, 29) else android.graphics.Color.WHITE
        val secondary = if (light) android.graphics.Color.rgb(82, 102, 90) else android.graphics.Color.rgb(167, 185, 174)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
            setBackgroundColor(if (light) android.graphics.Color.rgb(242, 245, 242) else android.graphics.Color.rgb(10, 22, 18))
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }
        content.addView(createOelWidgetGrid(), LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            dp(144)
        ))
        content.addView(TextView(this).apply {
            text = "Blobora Launcher"
            textSize = 28f
            setTextColor(foreground)
        })
        content.addView(TextView(this).apply {
            text = "$message · Profil ${startup.profile} · ${startup.status}"
            textSize = if (compact) 14f else 16f
            setTextColor(secondary)
        })
        if (LauncherHomePreferences.layout(this) == LauncherHomePreferences.APPS) addNativeAppLibrary(content, foreground, secondary)
        content.addView(TextView(this).apply {
            text = "Véhicule · Indisponible · Aucune source connectée"
            textSize = if (compact) 12f else 14f
            setTextColor(foreground)
        })
        content.addView(TextView(this).apply {
            text = "Conseil de rapport · ${gearAdviceStatus()}\n${gearAdviceDetail()}"
            textSize = if (compact) 12f else 14f
            setTextColor(secondary)
            setPadding(0, dp(12), 0, dp(8))
        })
        LauncherShortcuts.ordered(this).forEach { id ->
            content.addView(Button(this).apply {
                text = shortcutLabel(id)
                setTextColor(foreground)
                setOnClickListener { openShortcut(id) }
            })
        }
        if (LauncherHomePreferences.layout(this) != LauncherHomePreferences.APPS) addNativeAppLibrary(content, foreground, secondary)
        return scroll
    }

    /** Widget row: Pioneer OEL animation (LCH-16) and stereo VU meter (LCH-17), side by side. */
    private fun createOelWidgetGrid(): View = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        contentDescription = "Grille de widgets"
        setBackgroundColor(android.graphics.Color.BLACK)
        val vuMeter = StereoVuMeterView(this@HomeActivity, { requestVuActivation() }, { stopStereoCapture() })
        vuMeters += vuMeter
        listOf<View>(PioneerOelWidgetView(this@HomeActivity), vuMeter).forEach { widget ->
            val slot = FrameLayout(this@HomeActivity).apply {
                addView(widget, FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.CENTER
                ))
            }
            addView(slot, LinearLayout.LayoutParams(0, dp(144), 1f))
        }
    }

    /** Tap on an idle meter: microphone-class permission first, then the Android 10+ capture consent. */
    private fun requestVuActivation() {
        if (!VuMeterAccess.audioPermissionGranted(this)) {
            requestPermissions(arrayOf(VuMeterAccess.RECORD_AUDIO), REQUEST_VU_AUDIO)
            return
        }
        if (!VuMeterAccess.stereoSupported()) {
            Toast.makeText(this, "Mesure mono : la stéréo demande Android 10 ou plus récent", Toast.LENGTH_LONG).show()
            notifyVuMeters()
            return
        }
        val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as android.media.projection.MediaProjectionManager
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(manager.createScreenCaptureIntent(), REQUEST_VU_CAPTURE)
        } catch (_: Exception) {
            Toast.makeText(this, "Capture stéréo indisponible sur cet appareil : mesure mono", Toast.LENGTH_LONG).show()
            notifyVuMeters()
        }
    }

    private fun stopStereoCapture() {
        VuCaptureService.stop(this)
        Toast.makeText(this, "Mesure stéréo arrêtée", Toast.LENGTH_SHORT).show()
        notifyVuMeters()
    }

    private fun notifyVuMeters() = vuMeters.forEach { it.sourcesChanged() }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != REQUEST_VU_AUDIO) return
        if (grantResults.firstOrNull() == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestVuActivation()
        } else {
            Toast.makeText(this, "Autorisation audio refusée : le vu-mètre reste inactif", Toast.LENGTH_LONG).show()
            notifyVuMeters()
        }
    }

    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_VU_CAPTURE) return
        if (resultCode == RESULT_OK && data != null) {
            VuCaptureService.start(this, resultCode, data)
        } else {
            Toast.makeText(this, "Capture stéréo refusée : mesure mono", Toast.LENGTH_LONG).show()
        }
        notifyVuMeters()
    }

    private fun addNativeAppLibrary(content: LinearLayout, foreground: Int, secondary: Int) {
        content.addView(TextView(this).apply {
            text = "Applications · ${LauncherHomePreferences.appRows(this@HomeActivity)} lignes"
            textSize = 20f
            setTextColor(foreground)
            setPadding(0, dp(18), 0, dp(6))
        })
        val apps = launcherApps()
        if (apps.isEmpty()) {
            content.addView(TextView(this).apply {
                text = "Aucune application lançable n’a été détectée."
                setTextColor(secondary)
            })
            return
        }
        val rows = LauncherHomePreferences.appRows(this)
        val columns = ((apps.size + rows - 1) / rows).coerceAtLeast(1)
        val grid = GridLayout(this).apply {
            columnCount = columns
            rowCount = rows
            useDefaultMargins = true
        }
        apps.forEachIndexed { index, app ->
            val packageName = app.activityInfo?.packageName ?: return@forEachIndexed
            val label = app.loadLabel(packageManager).toString()
            val row = index % rows
            val column = index / rows
            grid.addView(Button(this).apply {
                text = label
                contentDescription = "Ouvrir $label"
                isAllCaps = false
                minHeight = dp(56)
                setTextColor(foreground)
                setOnClickListener { launchPackage(packageName) }
            }, GridLayout.LayoutParams(GridLayout.spec(row), GridLayout.spec(column, 1f)).apply {
                width = 0
                height = ViewGroup.LayoutParams.WRAP_CONTENT
            })
        }
        content.addView(grid, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ))
    }

    private fun launcherApps(): List<ResolveInfo> {
        return try {
            val launchIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            packageManager.queryIntentActivities(launchIntent, 0)
                .filter { it.activityInfo?.packageName != packageName }
                .distinctBy { it.activityInfo?.packageName }
                .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
        } catch (_: RuntimeException) {
            emptyList()
        }
    }

    private fun renderAppTiles(apps: List<ResolveInfo>): String {
        if (apps.isEmpty()) return "<p class=\"app-grid__empty\">Aucune application lançable n’a été détectée.</p>"
        return apps.joinToString("\n") { app ->
            val packageName = app.activityInfo?.packageName ?: return@joinToString ""
            val label = app.loadLabel(packageManager).toString()
            val initial = label.trim().firstOrNull()?.toString()?.uppercase(Locale.getDefault()) ?: "•"
            "<a class=\"app-tile\" aria-label=\"${escapeHtml(label)}\" href=\"blobora://open/app/${escapeHtml(packageName)}\"><span class=\"app-tile__icon\" aria-hidden=\"true\">${escapeHtml(initial)}</span><span class=\"app-tile__name\">${escapeHtml(label)}</span></a>"
        }
    }

    private fun launchPackage(packageName: String?) {
        if (packageName.isNullOrBlank() || launcherApps().none { it.activityInfo?.packageName == packageName }) return
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            Toast.makeText(this, "Application indisponible", Toast.LENGTH_LONG).show()
            return
        }
        startSafely(intent)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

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
        if (uri.scheme == "file" && uri.path == "/android_asset/launcher-ui/" &&
            uri.fragment in setOf("apps", "home", "vehicle")) {
            return false
        }
        if (uri.scheme != "blobora" || uri.host != "open") return true
        when (uri.path) {
            "/diagnostic" -> startSafely(Intent(this, DiagnosticActivity::class.java))
            "/launcher-settings" -> startSafely(Intent(this, SettingsActivity::class.java))
            "/android-settings" -> startSafely(Intent(android.provider.Settings.ACTION_SETTINGS))
            "/app/${uri.pathSegments.getOrNull(1)}" -> launchPackage(uri.pathSegments.getOrNull(1))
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

    companion object {
        private const val REQUEST_VU_AUDIO = 0x1717
        private const val REQUEST_VU_CAPTURE = 0x1718
    }
}
