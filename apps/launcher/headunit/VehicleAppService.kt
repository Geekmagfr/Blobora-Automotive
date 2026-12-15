package org.blobora.automotive.launcher.headunit

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.accessibilityservice.GestureDescription
import android.annotation.TargetApi
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.FrameLayout
import org.blobora.automotive.launcher.HomeActivity
import org.blobora.automotive.launcher.LauncherJournal
import org.blobora.automotive.launcher.LauncherTheme
import kotlin.math.abs

/**
 * Reads the pages of the one vehicle application that the user chose, and the door window of TopWay
 * units. Windows of any other application are never read, and no text is written to the journal.
 */
class VehicleAppService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val windows by lazy { getSystemService(Context.WINDOW_SERVICE) as WindowManager }
    private var cover: View? = null
    private var capture: Capture? = null
    private var replay: Replay? = null
    private var lastRead = 0L

    private val schedule = object : Runnable {
        override fun run() {
            handler.postDelayed(this, 60_000L)
            val due = lastRead == 0L || HeadUnitMonitor.now() - lastRead >= READ_PERIOD_MILLIS
            if (due && VehicleAppProfile.automatic(this@VehicleAppService) && HomeActivity.visible) readNow()
        }
    }

    override fun onServiceConnected() {
        instance = this
        watch(null)
        handler.postDelayed(schedule, 20_000L)
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        instance = null
        handler.removeCallbacksAndMessages(null)
        removeOverlay()
        super.onDestroy()
    }

    /** Android only delivers the events of these packages. */
    private fun watch(application: String?) {
        val info = serviceInfo ?: return
        info.packageNames = listOfNotNull(DOOR_PACKAGE, application).toTypedArray()
        info.flags = info.flags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or AccessibilityServiceInfo.FLAG_INCLUDE_NOT_IMPORTANT_VIEWS
        serviceInfo = info
    }

    /* ---- TopWay door window ---- */

    private val doorViews = mapOf(
        "door_fl" to VehicleSignal.DOOR_FRONT_LEFT, "door_fr" to VehicleSignal.DOOR_FRONT_RIGHT,
        "door_bl" to VehicleSignal.DOOR_REAR_LEFT, "door_br" to VehicleSignal.DOOR_REAR_RIGHT
    )
    private val doorCheck = Runnable { readDoors() }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() != DOOR_PACKAGE) return
        handler.removeCallbacks(doorCheck)
        handler.postDelayed(doorCheck, 150L)
    }

    /** The window only exists while a door is open; its disappearance means that all are closed. */
    private fun readDoors() {
        val root = if (Build.VERSION.SDK_INT >= 21) windowsRoots().firstOrNull { it.packageName?.toString() == DOOR_PACKAGE }
        else rootInActiveWindow?.takeIf { it.packageName?.toString() == DOOR_PACKAGE }
        val open = HashSet<VehicleSignal>()
        var recognised = false
        if (root != null) walk(root) { node ->
            doorViews[node.viewIdResourceName?.substringAfterLast('/')]?.let {
                recognised = true
                if (node.isVisibleToUser) open += it
            }
        }
        if (root != null && !recognised) return
        HeadUnitMonitor.publish(doorViews.values.associateWith { if (it in open) 1.0 else 0.0 }, HeadUnitSource.DOOR_WINDOW)
        if (open.isNotEmpty()) handler.postDelayed(doorCheck, 5_000L)
    }

    @TargetApi(21)
    private fun windowsRoots(): List<AccessibilityNodeInfo> = getWindows().mapNotNull { it.root }

    /* ---- Reading one page ---- */

    /** Null unless the chosen application is in front. */
    private fun page(application: String): List<ScreenText>? {
        val root = rootInActiveWindow?.takeIf { it.packageName?.toString() == application } ?: return null
        val texts = ArrayList<ScreenText>()
        walk(root) { node ->
            val text = (node.text ?: node.contentDescription)?.toString()?.trim()
            if (!text.isNullOrEmpty() && text.length <= 80 && node.isVisibleToUser && !node.isPassword && texts.size < 300) {
                val box = Rect().also(node::getBoundsInScreen)
                texts += ScreenText(text, node.viewIdResourceName.orEmpty(), box.left, box.top, box.right, box.bottom)
            }
        }
        return texts
    }

    private fun walk(node: AccessibilityNodeInfo, depth: Int = 0, visit: (AccessibilityNodeInfo) -> Unit) {
        visit(node)
        if (depth < 40) for (i in 0 until node.childCount) node.getChild(i)?.let { walk(it, depth + 1, visit) }
    }

    private fun open(application: String): Boolean {
        val intent = packageManager.getLaunchIntentForPackage(application) ?: return false
        return try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
            true
        } catch (_: RuntimeException) {
            false
        }
    }

    private fun backTo(screen: Class<*>) =
        startActivity(Intent(this, screen).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))

    /* ---- Capture: the user shows the way once ---- */

    class Captured(val packageName: String, val label: String, val steps: List<AppStep>, val pages: List<List<ScreenValue>>)

    private class Capture(val packageName: String, val label: String) {
        val steps = ArrayList<AppStep>()
        val pages = ArrayList<List<ScreenValue>>()
        var free = false
    }

    @TargetApi(24)
    fun startCapture(application: String, label: String): Boolean {
        if (capture != null || replay != null || !open(application)) return false
        val current = Capture(application, label)
        capture = current
        val style = VehicleStyle(this)
        val message = style.text("Allez à la page de l’ordinateur de bord, puis touchez « Capturer ».", 15f, android.graphics.Color.WHITE)
        val touches = View(this)
        val bar = style.column().apply {
            setBackgroundColor(android.graphics.Color.rgb(16, 36, 58))
            setPadding(style.dp(12), style.dp(8), style.dp(12), style.dp(8))
            isClickable = true
            addView(message)
            addView(style.row().apply {
                addView(style.button("Capturer", true) {
                    val values = page(application)?.let(ScreenReader::values)
                    message.text = when {
                        values == null -> "L’application n’est pas au premier plan."
                        values.isEmpty() -> "Aucune valeur lisible sur cette page : elle est peut-être dessinée comme une image."
                        else -> {
                            current.steps += AppStep(read = true)
                            current.pages += values
                            "${values.size} valeur(s) lue(s). Ouvrez une autre page ou touchez « Terminer »."
                        }
                    }
                }, style.share())
                addView(style.button("Terminer") { finishCapture() }, style.share(8))
                addView(style.button("Main libre") {
                    current.free = !current.free
                    touches.visibility = if (current.free) View.GONE else View.VISIBLE
                    // The window must shrink to the bar, or it would still hold the touches.
                    cover?.let { windows.updateViewLayout(it, parameters(if (current.free) WindowManager.LayoutParams.WRAP_CONTENT else WindowManager.LayoutParams.MATCH_PARENT)) }
                    message.text = if (current.free) "Main libre : vos gestes ne sont plus notés. Touchez de nouveau « Main libre » pour reprendre." else "Vos gestes sont notés."
                }, style.share(8))
            }, style.spaced(4))
        }
        touches.setOnTouchListener(Recorder(current))
        show(FrameLayout(this).apply {
            addView(touches, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            addView(bar, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM))
        }, WindowManager.LayoutParams.MATCH_PARENT)
        return true
    }

    private fun finishCapture() {
        val done = capture ?: return
        capture = null
        removeOverlay()
        lastCapture = if (done.pages.isEmpty()) null else Captured(done.packageName, done.label, done.steps.dropLastWhile { !it.read }, done.pages)
        backTo(VehicleAppActivity::class.java)
    }

    /** Notes each gesture, then plays it in the application below. */
    @TargetApi(24)
    private inner class Recorder(private val current: Capture) : View.OnTouchListener {
        private var x = 0f
        private var y = 0f

        override fun onTouch(view: View, event: MotionEvent): Boolean {
            if (event.actionMasked == MotionEvent.ACTION_DOWN) { x = event.rawX; y = event.rawY }
            if (event.actionMasked != MotionEvent.ACTION_UP) return true
            val (width, height) = screen()
            val far = abs(event.rawX - x) + abs(event.rawY - y) > 24 * resources.displayMetrics.density
            val step = AppStep(false, x / width.toDouble(), y / height.toDouble(),
                (if (far) event.rawX else x) / width.toDouble(), (if (far) event.rawY else y) / height.toDouble(),
                if (far) (event.eventTime - event.downTime).coerceIn(150L, 1_000L) else 80L)
            if (current.steps.size >= MAX_STEPS) return true
            current.steps += step
            letThrough(true)
            handler.postDelayed({ play(step) { letThrough(false) } }, 80L)
            return true
        }

        private fun letThrough(on: Boolean) {
            val view = cover ?: return
            windows.updateViewLayout(view, parameters(WindowManager.LayoutParams.MATCH_PARENT, touchable = !on))
        }
    }

    @Suppress("DEPRECATION")
    private fun screen(): Pair<Int, Int> {
        val metrics = android.util.DisplayMetrics().also(windows.defaultDisplay::getRealMetrics)
        return metrics.widthPixels to metrics.heightPixels
    }

    @TargetApi(24)
    private fun play(step: AppStep, then: () -> Unit) {
        val (width, height) = screen()
        val path = Path().apply {
            moveTo((step.x1 * width).toFloat(), (step.y1 * height).toFloat())
            if (step.x1 != step.x2 || step.y1 != step.y2) lineTo((step.x2 * width).toFloat(), (step.y2 * height).toFloat())
        }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, step.millis)).build()
        val sent = dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(description: GestureDescription?) = then()
            override fun onCancelled(description: GestureDescription?) = then()
        }, handler)
        if (!sent) then()
    }

    /* ---- Reading again what was taught ---- */

    private class Replay(val profile: VehicleAppProfile) {
        var page = 0
        val values = LinkedHashMap<VehicleSignal, Double>()
    }

    /** Never over another application, never in reverse gear. */
    fun readNow(): Boolean {
        if (Build.VERSION.SDK_INT < 24 || capture != null || replay != null) return false
        if (HeadUnitMonitor.reading(VehicleSignal.REVERSE)?.isOn == true) return false
        val profile = VehicleAppProfile.load(this) ?: return false
        if (profile.fields.isEmpty() || !open(profile.packageName)) return false
        lastRead = HeadUnitMonitor.now()
        val current = Replay(profile)
        replay = current
        val style = VehicleStyle(this)
        show(FrameLayout(this).apply {
            setBackgroundColor(LauncherTheme.background(style.light))
            addView(style.text("Lecture de l’ordinateur de bord…\nTouchez l’écran pour arrêter.", 20f).apply { gravity = Gravity.CENTER },
                FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
            setOnTouchListener { _, event -> if (event.actionMasked == MotionEvent.ACTION_DOWN) endReplay("arrêtée par l’utilisateur"); true }
        }, WindowManager.LayoutParams.MATCH_PARENT)
        handler.postDelayed({ if (replay === current) endReplay("trop longue") }, REPLAY_LIMIT_MILLIS)
        handler.postDelayed({ next(current, 0, 0) }, 2_000L)
        return true
    }

    private fun next(current: Replay, index: Int, attempt: Int) {
        if (replay !== current) return
        val step = current.profile.steps.getOrNull(index) ?: return endReplay(null)
        val texts = page(current.profile.packageName)
        if (texts == null) {
            // Still opening, or another window (reversing camera, call) came in front.
            if (attempt >= 4) return endReplay("application absente de l’écran")
            handler.postDelayed({ next(current, index, attempt + 1) }, 700L)
            return
        }
        if (step.read) {
            val values = ScreenReader.values(texts)
            val wanted = current.profile.fields.filter { it.page == current.page }
            val found = wanted.mapNotNull { field -> ScreenReader.find(field, values)?.let { field.signal to it } }
            if (found.size < wanted.size && attempt < 3) {
                handler.postDelayed({ next(current, index, attempt + 1) }, 700L)
                return
            }
            current.values += found
            current.page++
            next(current, index + 1, 0)
        } else {
            letGestureThrough(true)
            handler.postDelayed({
                if (replay === current) play(step) {
                    letGestureThrough(false)
                    handler.postDelayed({ next(current, index + 1, 0) }, 1_200L)
                }
            }, 80L)
        }
    }

    private fun letGestureThrough(on: Boolean) {
        cover?.let { windows.updateViewLayout(it, parameters(WindowManager.LayoutParams.MATCH_PARENT, touchable = !on)) }
    }

    private fun endReplay(problem: String?) {
        val done = replay ?: return
        replay = null
        if (done.values.isNotEmpty()) HeadUnitMonitor.publish(done.values, HeadUnitSource.VEHICLE_APP)
        LauncherJournal.append(this, "véhicule", "lecture de l’application véhicule : " + (problem ?: "${done.values.size} valeur(s) sur ${done.profile.fields.size}"))
        // Something else came in front (call, reversing camera, another application): leave it there.
        val front = rootInActiveWindow?.packageName?.toString()
        if (front != null && front != done.profile.packageName && front != packageName) {
            removeOverlay()
            return
        }
        backTo(HomeActivity::class.java)
        handler.postDelayed({ if (replay == null && capture == null) removeOverlay() }, 600L)
    }

    /* ---- Cover ---- */

    @TargetApi(22)
    private fun parameters(height: Int, touchable: Boolean = true) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT, height, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            (if (touchable) 0 else WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.BOTTOM }

    private fun show(view: View, height: Int) {
        removeOverlay()
        windows.addView(view, parameters(height))
        cover = view
    }

    private fun removeOverlay() {
        cover?.let { try { windows.removeView(it) } catch (_: IllegalArgumentException) { } }
        cover = null
    }

    companion object {
        private const val DOOR_PACKAGE = "com.tw.service"
        private const val READ_PERIOD_MILLIS = 15 * 60_000L
        private const val REPLAY_LIMIT_MILLIS = 30_000L
        private const val MAX_STEPS = 40

        var instance: VehicleAppService? = null
            private set
        internal var lastCapture: Captured? = null

        fun enabled(context: Context): Boolean {
            val wanted = ComponentName(context, VehicleAppService::class.java)
            return Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
                ?.split(':')?.any { ComponentName.unflattenFromString(it) == wanted } == true
        }
    }
}
