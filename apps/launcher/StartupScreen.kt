package org.blobora.automotive.launcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import kotlin.concurrent.thread

/**
 * Native startup screen: logo and current step over the Launcher background, drawn from the first
 * frame while the web engine is prepared. It always goes away: first image, touch, engine stop, 10 s.
 */
class StartupScreen(
    context: Context,
    private val light: Boolean,
    private val trace: StartupTrace,
    private val onFinished: (StartupEnd) -> Unit
) : View(context) {
    private val main = Handler(Looper.getMainLooper())
    private val timeout = Runnable { finish(StartupEnd.TIMEOUT) }
    private val logoPaint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (light) 0xFF17324A.toInt() else 0xFFDCEAF0.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 18f * resources.displayMetrics.scaledDensity
    }
    private val box = RectF()
    private var drawnCallback: (() -> Unit)? = null
    private var logo: StartupLogo.Loaded? = null
    private var logoRequested = false
    private var drawn = false
    private var disposed = false

    /** Named in the journal: tells an unreadable chosen image from a displayed one. */
    val logoSource: String get() = logo?.source ?: "non chargé"

    init {
        contentDescription = "Démarrage de Blobora Launcher"
        isClickable = true
        main.postDelayed(timeout, StartupTrace.MAX_MILLIS)
    }

    /** Runs once, after the first frame, or after one second if the display is off. */
    fun whenDrawn(callback: () -> Unit) {
        drawnCallback = callback
        main.postDelayed({ notifyDrawn() }, 1_000L)
    }

    fun reach(stage: StartupStage) {
        if (trace.reach(stage, SystemClock.elapsedRealtime())) invalidate()
    }

    fun finish(reason: StartupEnd) {
        if (disposed || !trace.finish(reason, SystemClock.elapsedRealtime())) return
        main.removeCallbacks(timeout)
        onFinished(reason)
        // Touched before the first frame was reported: the home screen must still be built.
        notifyDrawn()
        if (reason.fades) animate().alpha(0f).setDuration(FADE_MILLIS).withEndAction { detach() }.start() else detach()
    }

    fun dispose() {
        disposed = true
        drawnCallback = null
        main.removeCallbacksAndMessages(null)
        animate().cancel()
    }

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        super.onSizeChanged(width, height, oldWidth, oldHeight)
        box.set(width * .12f, height * .10f, width * .88f, height * .76f)
        if (logoRequested || width <= 0 || height <= 0) return
        logoRequested = true
        val application = context.applicationContext
        val boxWidth = box.width().toInt()
        val boxHeight = box.height().toInt()
        thread(name = "startup-logo") {
            val loaded = StartupLogo.load(application, light, boxWidth, boxHeight)
            main.post {
                if (!disposed) {
                    logo = loaded
                    invalidate()
                }
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(LauncherTheme.background(light))
        logo?.bitmap?.let { bitmap ->
            val scale = minOf(box.width() / bitmap.width, box.height() / bitmap.height)
            val halfWidth = bitmap.width * scale / 2f
            val halfHeight = bitmap.height * scale / 2f
            canvas.drawBitmap(
                bitmap, null,
                RectF(box.centerX() - halfWidth, box.centerY() - halfHeight, box.centerX() + halfWidth, box.centerY() + halfHeight),
                logoPaint
            )
        }
        canvas.drawText((trace.stage ?: StartupStage.STARTING).label, width / 2f, height * .88f, textPaint)
        if (!drawn) {
            drawn = true
            trace.reach(StartupStage.STARTING, SystemClock.elapsedRealtime())
            main.post { notifyDrawn() }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (trace.finished) return false
        if (event.actionMasked == MotionEvent.ACTION_DOWN) performClick()
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        finish(StartupEnd.TOUCH)
        return true
    }

    private fun notifyDrawn() {
        val callback = drawnCallback ?: return
        drawnCallback = null
        callback()
    }

    private fun detach() {
        (parent as? ViewGroup)?.removeView(this)
        dispose()
    }

    private companion object {
        const val FADE_MILLIS = 250L
    }
}
