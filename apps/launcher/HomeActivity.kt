package org.blobora.automotive.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.drawable.ColorDrawable
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.ViewGroup
import android.view.accessibility.AccessibilityEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.Gravity
import android.view.MotionEvent
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.HorizontalScrollView
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.window.OnBackInvokedDispatcher
import org.blobora.automotive.diagnostic.DiagnosticActivity
import org.blobora.automotive.launcher.headunit.HeadUnitMonitor
import org.blobora.automotive.launcher.headunit.VehicleActivity
import org.blobora.automotive.launcher.headunit.VehiclePanel
import org.blobora.automotive.launcher.headunit.VehicleReading
import org.blobora.automotive.launcher.headunit.VehicleSignal
import org.blobora.automotive.launcher.headunit.VehicleText
import com.andrerinas.openheadunit.main.MainActivity as OpenHeadunitMainActivity
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Local, offline host for the shared Launcher/Cloud UI. No JavaScript bridge or network access.
 * Declared as an Android home screen: it must always leave a usable screen behind.
 */
class HomeActivity : Activity() {
    private var renderedShortcutOrder: List<String> = emptyList()
    private var renderedTheme = ""
    private var renderedHomeSettings = ""
    private var renderedAppsSignature = ""
    private var renderedDashboardSignature = ""
    private var dashboardHtmlTemplate: String? = null
    private var dashboardWebView: WebView? = null
    private var renderedClockSignature = ""
    private var renderedVehicleSignature = ""
    private var lastVehicleRender = 0L
    private val vehicleChanged: () -> Unit = { scheduleVehicleRefresh() }
    private val vehicleTransition = object : Runnable {
        override fun run() {
            refreshVehicle()
            // Also notices readings that expired without any new event.
            themeHandler.postDelayed(this, VEHICLE_CHECK_MILLIS)
        }
    }
    private var pageReady = false
    private var panelOpen = false
    private var isInForeground = false
    private var webEngineLost = false
    private var openDialog: Dialog? = null
    private lateinit var contentHost: FrameLayout
    private var startupScreen: StartupScreen? = null
    private var homeBuilt = false
    private val homePreparation: (LauncherStartup) -> Unit = { prepareHome(it) }
    private val themeHandler = Handler(Looper.getMainLooper())
    private val themeTransition = Runnable { recreate() }
    private val clockTransition = Runnable {
        refreshDashboardClock()
        scheduleClockTransition()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 16 no longer calls onBackPressed() for applications targeting API 36.
        if (Build.VERSION.SDK_INT >= 33) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT) { returnToDashboard() }
        }
        renderedShortcutOrder = LauncherShortcuts.ordered(this)
        renderedTheme = themeSignature()
        renderedHomeSettings = homeSettingsSignature()
        renderedDashboardSignature = dashboardSignature()
        val light = LauncherTheme.isLight(this)
        window.setBackgroundDrawable(ColorDrawable(LauncherTheme.background(light)))
        rememberStartWindow(light)
        contentHost = FrameLayout(this)
        val root = FrameLayout(this).apply {
            setBackgroundColor(LauncherTheme.background(light))
            addView(contentHost, matchParent())
        }
        val launcher = application as LauncherApplication
        val trace = launcher.startupTrace()
        val screen = if (trace.finished) null else StartupScreen(this, light, trace, ::onStartupFinished)
        startupScreen = screen
        if (screen != null) {
            // Screen readers announce the startup screen, not the content being prepared behind it.
            contentHost.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
            root.addView(screen, matchParent())
        }
        setContentView(root)
        applyImmersiveMode()
        // The web engine blocks the main thread while it starts: let the first frame out before.
        if (screen != null) screen.whenDrawn { launcher.whenReady(homePreparation) } else launcher.whenReady(homePreparation)
    }

    private fun matchParent() = FrameLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
    )

    /** Android 12+ draws the next start window itself: give it the theme chosen in the Launcher. */
    private fun rememberStartWindow(light: Boolean) {
        if (Build.VERSION.SDK_INT < 31) return
        val name = if (light) "BloboraHomeLight" else "BloboraHome"
        val theme = resources.getIdentifier(name, "style", packageName)
        if (theme != 0) splashScreen.setSplashScreenTheme(theme)
    }

    private fun onStartupFinished(reason: StartupEnd) {
        contentHost.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
        val trace = (application as LauncherApplication).startupTrace()
        LauncherJournal.append(this, LauncherJournal.STARTUP, "${trace.summary()} · logo ${startupScreen?.logoSource}")
        startupScreen = null
        if (reason != StartupEnd.ENGINE_GONE) {
            dashboardWebView?.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
        }
    }

    private fun prepareHome(startup: LauncherStartup) {
        val screen = startupScreen
        if (screen == null) {
            buildHome(startup)
            return
        }
        screen.reach(StartupStage.ENGINE)
        // Two more frames, so that the step is visible before the engine takes the main thread.
        // Posted on the host: the startup screen may be touched away in the meantime.
        contentHost.postDelayed({ buildHome(startup) }, 32L)
    }

    private fun buildHome(startup: LauncherStartup) {
        if (homeBuilt || isFinishing || isDestroyed) return
        homeBuilt = true
        renderHome(startup)
        if (isInForeground) {
            scheduleThemeTransition()
            scheduleClockTransition()
        }
    }

    private fun finishStartupWithNativeHome() {
        contentHost.post { startupScreen?.finish(StartupEnd.NATIVE) }
    }

    private fun renderHome(startup: LauncherStartup) {
        val apps = launcherApps()
        renderedAppsSignature = appsSignature(apps)
        // Android 9's legacy WebView exposes no usable DOM text tree to accessibility services.
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            showNativeFallback(startup, "Compatibilité Android 9")
            finishStartupWithNativeHome()
            return
        }
        try {
            val webView = WebView(this)
            startupScreen?.reach(StartupStage.PAGE)
            val loadingView = createNativeFallback(startup, "Chargement de l’interface")
            contentHost.removeAllViews()
            contentHost.addView(webView, matchParent())
            // Usable native home screen if the page never comes after the startup screen has gone.
            contentHost.addView(loadingView, matchParent())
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
            webView.setBackgroundColor(LauncherTheme.background(LauncherTheme.isLight(this)))
            webView.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            webView.webViewClient = object : WebViewClient() {
                @Suppress("DEPRECATION")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String): Boolean = handleUiAction(url)

                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean =
                    handleUiAction(request.url.toString())

                override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                    // A page loaded from memory reports its address without the "#apps" anchor. The only
                    // in-page link opens the library, and closing it goes through handleUiAction.
                    if (pageReady) panelOpen = true
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    // Called for a full load only, never for an in-page link.
                    pageReady = false
                    panelOpen = false
                }

                override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                    if (view != null) handleWebEngineGone(view, startup)
                    return true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    if (view == null) return
                    startupScreen?.reach(StartupStage.LOADED)
                    view.postVisualStateCallback(1L, object : WebView.VisualStateCallback() {
                        override fun onComplete(requestId: Long) {
                            loadingView.visibility = View.GONE
                            startupScreen?.finish(StartupEnd.FIRST_IMAGE)
                            pageReady = true
                            view.isFocusable = true
                            view.isFocusableInTouchMode = true
                            view.requestFocus()
                            view.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED)
                            if (Build.VERSION.SDK_INT >= 35) view.requestApplyInsets()
                        }
                    })
                }
            }
            var downX = 0f
            var downY = 0f
            webView.setOnTouchListener { _, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> { downX = event.x; downY = event.y; false }
                    MotionEvent.ACTION_UP -> {
                        val deltaX = event.x - downX
                        val deltaY = event.y - downY
                        if (kotlin.math.abs(deltaX) > dp(80) && kotlin.math.abs(deltaY) < dp(48)) {
                            val state = LauncherDashboardPreferences.state(this)
                            LauncherDashboardPreferences.setActivePage(this, state.activePage + if (deltaX < 0) 1 else -1)
                            recreate()
                            true
                        } else false
                    }
                    else -> false
                }
            }
            val template = assets.open("launcher-ui/index.html").bufferedReader().use { it.readText() }
            val rows = LauncherHomePreferences.appRows(this)
            val dashboard = LauncherDashboardPreferences.state(this)
            val page = dashboard.pages[dashboard.activePage]
            val html = reorderShortcutMarkup(template)
                .replace("{{app_rows}}", rows.toString())
                .replace(Regex("(?s)<!-- launcher-library-apps:start -->.*?<!-- launcher-library-apps:end -->")) {
                    "<!-- launcher-library-apps:start -->${renderAppTiles(apps)}<!-- launcher-library-apps:end -->"
                }
                .replace("data-zone-layout=\"left-large\"", "data-zone-layout=\"${page.layout}\"")
                .replace("aria-label=\"Bureau 1\"", "aria-label=\"Bureau ${dashboard.activePage + 1}\"")
                .replace(Regex("(?s)<!-- launcher-dashboard-widgets:start -->.*?<!-- launcher-dashboard-widgets:end -->"), "<!-- launcher-dashboard-widgets:start -->$WIDGETS_MARK<!-- launcher-dashboard-widgets:end -->")
                .replace(Regex("(?s)<!-- launcher-dashboard-pages:start -->.*?<!-- launcher-dashboard-pages:end -->"), "<!-- launcher-dashboard-pages:start -->${renderDashboardPages(dashboard)}<!-- launcher-dashboard-pages:end -->")
                .replace(Regex("(?s)<!-- launcher-shortcut-tiles:start -->.*?<!-- launcher-shortcut-tiles:end -->"), "<!-- launcher-shortcut-tiles:start -->${renderShortcutTiles()}<!-- launcher-shortcut-tiles:end -->")
                .replace("{{connectivity}}", "Local")
                .replace("{{battery}}", "Android")
                .replace("{{profile_label}}", escapeHtml(startup.profile))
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
            dashboardHtmlTemplate = html
            dashboardWebView = webView
            renderDashboardHtml(webView)
        } catch (_: Exception) {
            showNativeFallback(startup, "Interface indisponible")
            finishStartupWithNativeHome()
        } catch (_: LinkageError) {
            showNativeFallback(startup, "Interface indisponible")
            finishStartupWithNativeHome()
        }
    }

    /** Home key while the Launcher is already the home screen: back to the plain dashboard. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        returnToDashboard()
    }

    @Deprecated("Still used below API 33; newer versions use the callback registered in onCreate.")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // A home screen has nothing behind it: Back closes a panel, never the Launcher.
        returnToDashboard()
    }

    private fun returnToDashboard() {
        openDialog?.dismiss()
        openDialog = null
        if (!panelOpen) return
        panelOpen = false
        dashboardWebView?.let(::renderDashboardHtml)
    }

    private fun handleWebEngineGone(webView: WebView, startup: LauncherStartup) {
        if (webView !== dashboardWebView) {
            (webView.parent as? ViewGroup)?.removeView(webView)
            webView.destroy()
            return
        }
        dashboardWebView = null
        panelOpen = false
        startupScreen?.finish(StartupEnd.ENGINE_GONE)
        // Keep a native, usable home screen while the engine is replaced.
        showNativeFallback(startup, "Redémarrage de l’interface")
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.destroy()
        if (isInForeground) recoverWebEngine(startup) else webEngineLost = true
    }

    private fun recoverWebEngine(startup: LauncherStartup) {
        webEngineLost = false
        if (WebEngineRecovery.home.tryRestart(SystemClock.elapsedRealtime())) recreate()
        else showNativeFallback(startup, "Interface web arrêtée", allowRetry = true)
    }

    override fun onResume() {
        super.onResume()
        isInForeground = true
        visible = true
        HeadUnitMonitor.addListener(vehicleChanged)
        themeHandler.postDelayed(vehicleTransition, VEHICLE_CHECK_MILLIS)
        applyImmersiveMode()
        if (webEngineLost) {
            recoverWebEngine((application as LauncherApplication).startup ?: LauncherStartup.unavailable())
            return
        }
        if (!homeBuilt) return
        if (LauncherTheme.mode(this) == LauncherTheme.AUTOMATIC && LauncherTheme.trigger(this) == LauncherTheme.BY_SUN) {
            LauncherTheme.rememberLastLocation(this)
        }
        val shortcutsChanged = renderedShortcutOrder.isNotEmpty() && renderedShortcutOrder != LauncherShortcuts.ordered(this)
        val apps = launcherApps()
        val appsChanged = renderedAppsSignature.isNotEmpty() && renderedAppsSignature != appsSignature(apps)
        if (shortcutsChanged || renderedTheme != themeSignature() ||
            renderedHomeSettings != homeSettingsSignature() || appsChanged ||
            (renderedDashboardSignature.isNotEmpty() && renderedDashboardSignature != dashboardSignature())) {
            recreate()
        } else {
            refreshDashboardClock()
            scheduleThemeTransition()
            scheduleClockTransition()
        }
    }

    override fun onPause() {
        isInForeground = false
        visible = false
        HeadUnitMonitor.removeListener(vehicleChanged)
        themeHandler.removeCallbacks(vehicleTransition)
        themeHandler.removeCallbacks(themeTransition)
        themeHandler.removeCallbacks(clockTransition)
        super.onPause()
    }

    override fun onDestroy() {
        themeHandler.removeCallbacks(themeTransition)
        themeHandler.removeCallbacks(clockTransition)
        openDialog?.dismiss()
        openDialog = null
        (application as LauncherApplication).cancel(homePreparation)
        startupScreen?.dispose()
        startupScreen = null
        dashboardWebView = null
        dashboardHtmlTemplate = null
        super.onDestroy()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) applyImmersiveMode()
    }

    @Suppress("DEPRECATION")
    private fun applyImmersiveMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let { controller ->
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsets.Type.systemBars())
            }
        } else {
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                )
        }
    }

    private fun themeSignature(): String = "${LauncherTheme.mode(this)}:${LauncherTheme.trigger(this)}:${LauncherTheme.isLight(this)}"

    private fun homeSettingsSignature(): String = "${LauncherHomePreferences.appRows(this)}:${LauncherGearAdvicePreferences.enabled(this)}"

    private fun dashboardSignature(): String =
        "${LauncherDashboardPreferences.state(this)}:${OpenHeadunitPreferences.enabled(this)}"

    private fun clockSignature(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

    private fun refreshDashboardClock() {
        // Refreshing the clock reloads the page, which would close the open panel under the finger.
        if (panelOpen || renderedClockSignature == clockSignature()) return
        dashboardWebView?.let(::renderDashboardHtml)
    }

    /** The page has no script: showing a value means loading it again, hence a bounded pace. */
    private fun scheduleVehicleRefresh() {
        themeHandler.removeCallbacks(vehicleTransition)
        val wait = lastVehicleRender + VEHICLE_PACE_MILLIS - SystemClock.elapsedRealtime()
        themeHandler.postDelayed(vehicleTransition, wait.coerceIn(0L, VEHICLE_PACE_MILLIS))
    }

    private fun refreshVehicle() {
        if (panelOpen || !pageReady || renderedVehicleSignature == vehicleSignature()) return
        dashboardWebView?.let(::renderDashboardHtml)
    }

    private fun vehicleSignature(): String = VehicleText.summary(HeadUnitMonitor.snapshot()) + currentWidgets()

    private fun currentWidgets(): String =
        LauncherDashboardPreferences.state(this).let { renderDashboardWidgets(it.pages[it.activePage]) }

    private fun renderDashboardHtml(webView: WebView) {
        val template = dashboardHtmlTemplate ?: return
        val widgets = currentWidgets()
        val vehicle = VehicleText.summary(HeadUnitMonitor.snapshot())
        renderedVehicleSignature = vehicle + widgets
        lastVehicleRender = SystemClock.elapsedRealtime()
        val now = Date()
        val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        val date = SimpleDateFormat("EEEE · d MMM", Locale.getDefault()).format(now)
            .replaceFirstChar { it.uppercase(Locale.getDefault()) }
        val html = template.replace("{{system_time}}", time).replace("{{date_label}}", date)
            .replace("{{vehicle_summary}}", escapeHtml(vehicle)).replace(WIDGETS_MARK, widgets)
        webView.loadDataWithBaseURL("file:///android_asset/launcher-ui/", html, "text/html", "UTF-8", null)
        renderedClockSignature = clockSignature()
    }

    private fun scheduleClockTransition() {
        themeHandler.removeCallbacks(clockTransition)
        val delay = (60_000L - System.currentTimeMillis() % 60_000L + 250L).coerceAtLeast(1_000L)
        themeHandler.postDelayed(clockTransition, delay)
    }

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

    private fun showNativeFallback(startup: LauncherStartup, message: String, allowRetry: Boolean = false) {
        contentHost.removeAllViews()
        contentHost.addView(createNativeFallback(startup, message, allowRetry), matchParent())
        applyImmersiveMode()
    }

    private fun createNativeFallback(startup: LauncherStartup, message: String, allowRetry: Boolean = false): View {
        val compact = LauncherHomePreferences.layout(this) == LauncherHomePreferences.COMPACT
        val padding = dp(if (compact) 14 else 24)
        val light = LauncherTheme.isLight(this)
        val foreground = if (light) android.graphics.Color.rgb(23, 37, 29) else android.graphics.Color.WHITE
        val secondary = if (light) android.graphics.Color.rgb(82, 102, 90) else android.graphics.Color.rgb(167, 185, 174)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(padding, padding, padding, padding)
            setBackgroundColor(LauncherTheme.background(light))
        }
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }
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
        if (allowRetry) content.addView(Button(this).apply {
            text = "Relancer l’interface"
            minHeight = dp(56)
            setTextColor(foreground)
            setOnClickListener {
                WebEngineRecovery.home.reset()
                recreate()
            }
        })
        if (LauncherHomePreferences.layout(this) == LauncherHomePreferences.APPS) addNativeAppLibrary(content, foreground, secondary)
        content.addView(VehiclePanel(this, detailed = false).apply {
            setOnClickListener { startSafely(Intent(this@HomeActivity, VehicleActivity::class.java)) }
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
        content.addView(Button(this).apply {
            text = "Mon véhicule"
            minHeight = dp(56)
            setTextColor(foreground)
            setOnClickListener { startSafely(Intent(this@HomeActivity, VehicleActivity::class.java)) }
        })
        if (OpenHeadunitPreferences.enabled(this)) content.addView(Button(this).apply {
            text = "Android Auto · Open Headunit"
            minHeight = dp(56)
            setTextColor(foreground)
            setOnClickListener { openHeadunitScreen() }
        })
        return scroll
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

    private fun renderDashboardWidgets(page: LauncherDashboardPreferences.Page): String {
        return LauncherDashboardPreferences.zonesFor(page.layout).joinToString("\n") { zone ->
            val widget = page.widgets.firstOrNull { it.zone == zone }
            if (widget == null) {
                "<a class=\"dashboard-zone\" data-zone=\"$zone\" href=\"blobora://open/dashboard/widget/add?zone=$zone\" aria-label=\"Zone vide, ajouter un widget\">+</a>"
            } else {
                renderDashboardWidget(widget.type, zone)
            }
        }
    }

    private fun renderDashboardWidget(type: String, zone: String): String {
        if (type == LauncherDashboardPreferences.ANDROID_AUTO) {
            if (!OpenHeadunitPreferences.enabled(this)) return ""
            return "<a class=\"vehicle-widget\" data-zone=\"$zone\" href=\"blobora://open/headunit\" aria-label=\"Ouvrir Android Auto avec Open Headunit\"><span class=\"vehicle-identity\">↗</span><strong>Android Auto</strong><small>Open Headunit · toucher pour ouvrir</small></a>"
        }
        val label = when (type) {
            "speed" -> "Vitesse"
            "rpm" -> "Compte-tours"
            "fuel" -> "Carburant"
            "temperature" -> "Température extérieure"
            "vehicle" -> "Marque / Modèle"
            "odometer" -> "Kilométrage total"
            "trip" -> "Kilométrage trajet"
            "brand" -> "Logo de marque"
            else -> return ""
        }
        val reading = vehicleReading(type)
        val value = when (type) {
            "speed" -> "<span class=\"gauge\"><span class=\"gauge-reading\">${VehicleText.number(reading)}</span><span class=\"gauge-unit\">km/h</span></span>"
            "rpm" -> "<span class=\"gauge\"><span class=\"gauge-reading\">${VehicleText.number(reading)}</span><span class=\"gauge-unit\">tr/min</span></span>"
            "vehicle" -> "<span class=\"vehicle-identity\">Inconnu</span>"
            "brand" -> "<span class=\"vehicle-identity\">◆</span>"
            "fuel" -> "<span class=\"metric-value\">${VehicleText.number(reading)} ${reading?.signal?.unit ?: "%"}</span>"
            "temperature" -> "<span class=\"metric-value\">${VehicleText.number(reading)} °C</span>"
            else -> "<span class=\"metric-value\">${VehicleText.number(reading)} km</span>"
        }
        val detail = if (reading != null) {
            "<small>${escapeHtml(reading.source.label)}</small>"
        } else if (type in setOf("speed", "rpm", "fuel", "temperature", "odometer", "trip")) {
            "<small>Indisponible · aucune source connectée</small>"
        } else "<small>Valeur non configurée</small>"
        return "<a class=\"vehicle-widget\" data-zone=\"$zone\" href=\"blobora://open/dashboard/widget/move?type=$type\" aria-label=\"$label, déplacer ou retirer\">$value<strong>$label</strong>$detail</a>"
    }

    /** The trip distance has no source yet: it stays unknown. */
    private fun vehicleReading(type: String): VehicleReading? = when (type) {
        "speed" -> HeadUnitMonitor.reading(VehicleSignal.SPEED)
        "rpm" -> HeadUnitMonitor.reading(VehicleSignal.RPM)
        "fuel" -> HeadUnitMonitor.reading(VehicleSignal.FUEL_PERCENT) ?: HeadUnitMonitor.reading(VehicleSignal.FUEL_LITRES)
        "temperature" -> HeadUnitMonitor.reading(VehicleSignal.OUTSIDE)
        "odometer" -> HeadUnitMonitor.reading(VehicleSignal.ODOMETER)
        "trip" -> HeadUnitMonitor.reading(VehicleSignal.TRIP_DISTANCE_1)
        else -> null
    }

    private fun renderDashboardPages(state: LauncherDashboardPreferences.State): String {
        val dots = state.pages.indices.joinToString("") { index ->
            "<a class=\"page-button\" href=\"blobora://open/dashboard/page?index=$index\" aria-label=\"Bureau ${index + 1}\"${if (index == state.activePage) " aria-current=\"page\"" else ""}>${index + 1}</a>"
        }
        val remove = if (state.pages.size <= 1 || state.pages[state.activePage].widgets.isNotEmpty()) {
            "<span class=\"page-button\" aria-disabled=\"true\" aria-label=\"Supprimer le bureau vide courant\">−</span>"
        } else "<a class=\"page-button\" href=\"blobora://open/dashboard/page/remove\" aria-label=\"Supprimer le bureau vide courant\">−</a>"
        return "$dots<a class=\"page-button\" href=\"blobora://open/dashboard/page/add\" aria-label=\"Ajouter un bureau\">+</a><a class=\"page-button\" href=\"blobora://open/dashboard/layout\" aria-label=\"Choisir le format de grille\">▦</a>$remove"
    }

    private fun renderShortcutTiles(): String = LauncherShortcuts.ordered(this).joinToString("") { id ->
        val (icon, label, url) = when (id) {
            LauncherShortcuts.DIAGNOSTIC -> Triple("▣", "Info autoradio", "blobora://open/diagnostic")
            LauncherShortcuts.LAUNCHER_SETTINGS -> Triple("⚙", "Réglages", "blobora://open/launcher-settings")
            else -> Triple("☼", "Android", "blobora://open/android-settings")
        }
        "<a class=\"dock-action\" href=\"$url\" aria-label=\"$label\">$icon</a>"
    }

    private fun showDashboardLayoutPicker() {
        val labels = arrayOf(
            "Grand widget à gauche + quatre petits",
            "Un widget plein écran",
            "Deux grands widgets côte à côte",
            "Deux zones empilées à gauche + quatre à droite",
            "Quatre rectangles",
            "Huit zones égales"
        )
        openDialog = AlertDialog.Builder(this)
            .setTitle("Format de la grille")
            .setItems(labels) { _, which ->
                LauncherDashboardPreferences.setLayout(this, LauncherDashboardPreferences.layouts[which])
                recreate()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun showWidgetPicker(zone: String?) {
        data class Item(
            val type: String?,
            val category: String,
            val label: String,
            val icon: String,
            val enabled: Boolean = true,
            val disabledReason: String? = null
        )
        val headunitEnabled = OpenHeadunitPreferences.enabled(this)
        val items = buildList {
            addAll(listOf(
            Item("speed", "vehicle", "Vitesse", "◔"), Item("rpm", "vehicle", "Compte-tours", "⟳"),
            Item("fuel", "vehicle", "Carburant", "⛽"), Item("temperature", "vehicle", "Température extérieure", "°C"),
            Item("odometer", "vehicle", "Kilométrage total", "Σ"), Item("trip", "vehicle", "Kilométrage trajet", "↦"),
            Item("vehicle", "identity", "Marque / Modèle", "🚗"), Item("brand", "identity", "Logo de marque", "◆"),
            Item(null, "audio", "Pioneer OEL", "▦", false, "À intégrer dans le tableau de bord"),
            Item(null, "audio", "Vu-mètre stéréo", "◠", false, "À intégrer dans le tableau de bord")
            ))
            if (headunitEnabled) add(Item(LauncherDashboardPreferences.ANDROID_AUTO, "android", "Android Auto · Open Headunit", "↗"))
        }
        val categories = listOf("all" to "Tous", "vehicle" to "Données véhicule", "identity" to "Identité", "audio" to "Audio", "android" to "Android")
        val prefs = getSharedPreferences("launcher-dashboard", MODE_PRIVATE)
        var selectedCategory = prefs.getString("picker-category", "all") ?: "all"
        val dialog = Dialog(this)
        openDialog = dialog
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(12), dp(18), dp(14))
            setBackgroundColor(android.graphics.Color.rgb(10, 19, 30))
        }
        val titleRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        titleRow.addView(TextView(this).apply { text = "Choisir un widget"; textSize = 21f; setTextColor(android.graphics.Color.WHITE) }, LinearLayout.LayoutParams(0, dp(52), 1f))
        titleRow.addView(Button(this).apply { text = "×"; contentDescription = "Fermer"; setOnClickListener { dialog.dismiss() } })
        panel.addView(titleRow)
        panel.addView(TextView(this).apply {
            text = "Sélection locale · données véhicule absentes affichées comme inconnues"
            textSize = 13f; setTextColor(android.graphics.Color.LTGRAY); setPadding(0, 0, 0, dp(8))
        })
        val categoryScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val categoryRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        categoryScroll.addView(categoryRow)
        panel.addView(categoryScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56)))
        val optionScroll = ScrollView(this)
        panel.addView(optionScroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val widthPx = (resources.displayMetrics.widthPixels * .96f).toInt()
        val columns = (widthPx / dp(170)).coerceAtLeast(2)
        val optionGrid = GridLayout(this).apply { columnCount = columns; useDefaultMargins = true }
        optionScroll.addView(optionGrid)
        fun renderOptions() {
            categoryRow.removeAllViews()
            optionGrid.removeAllViews()
            val visibleCategories = categories.filter { (category, _) ->
                category == "all" || category == "android" || items.any { it.category == category }
            }
            visibleCategories.forEach { (category, label) ->
                val count = when (category) {
                    "all" -> items.size
                    else -> items.count { it.category == category }
                }
                categoryRow.addView(Button(this).apply {
                    text = if (category == "android") label else "$label ($count)"
                    minHeight = dp(48)
                    isSelected = category == selectedCategory
                    contentDescription = "$label, $count widgets${if (isSelected) ", sélectionné" else ""}"
                    setOnClickListener {
                        selectedCategory = category
                        prefs.edit().putString("picker-category", category).apply()
                        renderOptions()
                    }
                }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)).apply { marginEnd = dp(6) })
            }
            if (selectedCategory == "android") {
                optionGrid.addView(TextView(this).apply {
                    text = if (headunitEnabled) "Disponible sur l’appareil uniquement\nLe widget lance l’écran Open Headunit intégré au Launcher."
                        else "Disponible sur l’appareil uniquement\nActivez Open Headunit dans Paramètres pour ajouter le widget Android Auto."
                    textSize = 16f; setTextColor(android.graphics.Color.WHITE); setPadding(dp(16), dp(18), dp(16), dp(18))
                    contentDescription = text.toString()
                }, GridLayout.LayoutParams().apply { columnSpec = GridLayout.spec(0, columns); width = widthPx })
            }
            val filtered = items.filter { selectedCategory == "all" || it.category == selectedCategory }
            filtered.forEachIndexed { index, item ->
                val button = Button(this).apply {
                    text = "${item.icon}\n${item.label}${item.disabledReason?.let { "\n$it" } ?: ""}"
                    textSize = 14f; isAllCaps = false; minHeight = dp(76); isEnabled = item.enabled
                    contentDescription = "${item.label}${item.disabledReason?.let { ", indisponible : $it" } ?: ""}"
                    setOnClickListener {
                        val type = item.type ?: return@setOnClickListener
                        LauncherDashboardPreferences.addWidget(this@HomeActivity, type, zone ?: "")
                        dialog.dismiss()
                        recreate()
                    }
                }
                optionGrid.addView(button, GridLayout.LayoutParams(
                    GridLayout.spec(index / columns), GridLayout.spec(index % columns, 1f)
                ).apply { width = (widthPx / columns) - dp(12); height = dp(100); setMargins(dp(4), dp(4), dp(4), dp(4)) })
            }
        }
        dialog.setContentView(panel)
        dialog.setOnShowListener {
            dialog.window?.setLayout(widthPx, (resources.displayMetrics.heightPixels * .96f).toInt())
            renderOptions()
        }
        dialog.show()
        dialog.window?.setLayout(widthPx, (resources.displayMetrics.heightPixels * .96f).toInt())
        renderOptions()
    }

    private fun showWidgetMovePicker(type: String) {
        val state = LauncherDashboardPreferences.state(this)
        val page = state.pages[state.activePage]
        val zones = LauncherDashboardPreferences.zonesFor(page.layout)
        val labels = zones.map { zone ->
            val occupied = page.widgets.firstOrNull { it.zone == zone }
            if (occupied == null) "Déplacer vers $zone" else "$zone · ${occupied.type}"
        } + "Retirer du bureau"
        openDialog = AlertDialog.Builder(this)
            .setTitle("Déplacer le widget")
            .setItems(labels.toTypedArray()) { _, which ->
                if (which == zones.size) LauncherDashboardPreferences.removeWidget(this, type)
                else LauncherDashboardPreferences.moveWidget(this, type, zones[which])
                recreate()
            }
            .setNegativeButton("Annuler", null)
            .show()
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
        LauncherShortcuts.DIAGNOSTIC -> "Info autoradio"
        LauncherShortcuts.LAUNCHER_SETTINGS -> "Paramètres du Launcher"
        else -> "Paramètres Android"
    }

    private fun openShortcut(id: String) {
        when (id) {
            LauncherShortcuts.DIAGNOSTIC -> startSafely(DiagnosticActivity.intent(this, LauncherTheme.isLight(this)))
            LauncherShortcuts.LAUNCHER_SETTINGS -> startSafely(Intent(this, SettingsActivity::class.java))
            LauncherShortcuts.ANDROID_SETTINGS -> openAndroidSettings()
        }
    }

    private fun openHeadunitScreen() {
        if (!OpenHeadunitPreferences.enabled(this)) {
            Toast.makeText(this, "Activez Open Headunit dans les paramètres du Launcher", Toast.LENGTH_LONG).show()
            return
        }
        startSafely(Intent(this, OpenHeadunitMainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    /** Other applications get their own task: they must not pile up on the home task. */
    private fun openAndroidSettings() =
        startSafely(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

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
            "/home" -> {
                panelOpen = false
                dashboardWebView?.let(::renderDashboardHtml)
            }
            "/diagnostic" -> startSafely(DiagnosticActivity.intent(this, LauncherTheme.isLight(this)))
            "/vehicle" -> startSafely(Intent(this, VehicleActivity::class.java))
            "/launcher-settings" -> startSafely(Intent(this, SettingsActivity::class.java))
            "/headunit" -> openHeadunitScreen()
            "/android-settings" -> openAndroidSettings()
            "/app/${uri.pathSegments.getOrNull(1)}" -> launchPackage(uri.pathSegments.getOrNull(1))
            "/dashboard/page" -> {
                uri.getQueryParameter("index")?.toIntOrNull()?.let { LauncherDashboardPreferences.setActivePage(this, it) }
                recreate()
            }
            "/dashboard/page/add" -> { LauncherDashboardPreferences.addPage(this); recreate() }
            "/dashboard/page/remove" -> { LauncherDashboardPreferences.removeActivePage(this); recreate() }
            "/dashboard/layout" -> showDashboardLayoutPicker()
            "/dashboard/widget/add" -> showWidgetPicker(uri.getQueryParameter("zone"))
            "/dashboard/widget/move" -> uri.getQueryParameter("type")?.let { showWidgetMovePicker(it) }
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
        /** The home screen is in front: the vehicle application may be read without hiding anything else. */
        @Volatile var visible = false
            private set
        private const val WIDGETS_MARK = "{{dashboard_widgets}}"
        private const val VEHICLE_PACE_MILLIS = 3_000L
        private const val VEHICLE_CHECK_MILLIS = 5_000L
    }
}
