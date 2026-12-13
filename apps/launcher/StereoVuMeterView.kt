package org.blobora.automotive.launcher

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.view.accessibility.AccessibilityNodeInfo
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Stereo needle VU meter (LCH-17): two backlit amber dials, left and right, in a 4:1 widget.
 * Levels come from the user-approved playback capture (true L/R, Android 10+) or, failing
 * that, from the Visualizer mono mix. Without a source the needles rest and the widget says so.
 */
internal class StereoVuMeterView(
    context: Context,
    private val onActivationRequested: () -> Unit,
    private val onStopRequested: () -> Unit,
) : View(context) {
    private val main = Handler(Looper.getMainLooper())
    private val mono = VisualizerMonoSource()
    private val needles = arrayOf(NeedleBallistics(), NeedleBallistics())
    private val lamps = arrayOf(PeakLamp(), PeakLamp())
    private var mode = VuSourceMode.INACTIVE
    private var lastTick = 0L
    private var ticking = false
    @Volatile private var attached = false

    private val bezelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(18, 16, 14) }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Color.rgb(74, 60, 44) }
    private val facePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glassPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val coverPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.BUTT }
    private val redArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.BUTT }
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL) }
    private val vuPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD) }
    private val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val needleShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
    private val lampPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val lampGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val statusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }
    private val dialBounds = RectF()
    private val arcBounds = RectF()
    private val clip = Path()

    private val tick = object : Runnable {
        override fun run() {
            if (!ticking) return
            update()
            main.postDelayed(this, FRAME_MS)
        }
    }

    init {
        setBackgroundColor(Color.BLACK)
        isFocusable = true
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        contentDescription = describe()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        attached = true
        refreshTicking()
    }

    override fun onDetachedFromWindow() {
        attached = false
        refreshTicking()
        super.onDetachedFromWindow()
    }

    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        refreshTicking()
    }

    /** Called by the activity after a permission or capture consent changed. */
    fun sourcesChanged() {
        mono.clearFailure()
        refreshTicking()
        update()
    }

    private fun refreshTicking() {
        val shouldTick = attached && windowVisibility == VISIBLE
        if (shouldTick == ticking) return
        ticking = shouldTick
        main.removeCallbacks(tick)
        if (shouldTick) {
            lastTick = SystemClock.uptimeMillis()
            main.post(tick)
        } else {
            mono.stop()
        }
    }

    private fun update() {
        val now = SystemClock.uptimeMillis()
        val dt = (now - lastTick).coerceAtLeast(0L) / 1000.0
        lastTick = now
        val stereo = VuLevelHub.freshStereo(now)
        val levels: Pair<ChannelLevel, ChannelLevel>?
        val nextMode: VuSourceMode
        if (stereo != null) {
            mono.stop()
            levels = stereo.left to stereo.right
            nextMode = VuSourceMode.STEREO
        } else if (VuMeterAccess.audioPermissionGranted(context) && !VuLevelHub.stereoCaptureRunning) {
            // A refused Visualizer is not retried every frame, only after sourcesChanged().
            val level = if (mono.failure == null && mono.start()) mono.poll() else null
            levels = level?.let { it to it }
            nextMode = when {
                level != null -> VuSourceMode.MONO
                mono.failure != null -> VuSourceMode.UNAVAILABLE
                mono.running -> VuSourceMode.MONO
                else -> VuSourceMode.INACTIVE
            }
        } else {
            mono.stop()
            levels = null
            nextMode = if (VuLevelHub.stereoCaptureRunning) VuSourceMode.STEREO else VuSourceMode.INACTIVE
        }
        var moved = false
        for (channel in 0..1) {
            val level = if (channel == 0) levels?.first else levels?.second
            val before = needles[channel].position
            val litBefore = lamps[channel].lit
            needles[channel].step(level?.let { VuScale.deflectionFromDbfs(it.rmsDbfs) } ?: 0.0, dt)
            lamps[channel].update(level?.peakDbfs ?: Double.NaN, dt)
            if (kotlin.math.abs(needles[channel].position - before) > 1e-4 || litBefore != lamps[channel].lit) moved = true
        }
        if (nextMode != mode) {
            mode = nextMode
            contentDescription = describe()
            moved = true
        }
        if (moved) invalidate()
    }

    override fun performClick(): Boolean {
        super.performClick()
        if (mode == VuSourceMode.STEREO) onStopRequested() else onActivationRequested()
        return true
    }

    override fun onInitializeAccessibilityNodeInfo(info: AccessibilityNodeInfo) {
        super.onInitializeAccessibilityNodeInfo(info)
        if (android.os.Build.VERSION.SDK_INT < 21) return
        info.addAction(AccessibilityNodeInfo.AccessibilityAction(
            AccessibilityNodeInfo.ACTION_CLICK,
            if (mode == VuSourceMode.STEREO) "Arrêter la mesure stéréo" else "Activer la mesure du niveau audio"
        ))
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val available = when (MeasureSpec.getMode(widthMeasureSpec)) {
            MeasureSpec.EXACTLY, MeasureSpec.AT_MOST -> MeasureSpec.getSize(widthMeasureSpec)
            else -> resources.displayMetrics.widthPixels
        }
        val width = minOf(available, dp(MAX_WIDTH_DP)).coerceAtLeast(minOf(available, dp(MIN_WIDTH_DP)))
        setMeasuredDimension(width, width / ASPECT_RATIO)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        canvas.drawColor(Color.BLACK)
        val gap = max(2f, h * 0.05f)
        val statusHeight = h * 0.17f
        val dialHeight = h - statusHeight - gap * 1.5f
        val dialWidth = (w - gap * 3f) / 2f
        for (channel in 0..1) {
            val left = gap + channel * (dialWidth + gap)
            dialBounds.set(left, gap, left + dialWidth, gap + dialHeight)
            drawDial(canvas, dialBounds, channel)
        }
        statusPaint.textSize = statusHeight * 0.62f
        statusPaint.color = when (mode) {
            VuSourceMode.STEREO, VuSourceMode.MONO -> AMBER_TEXT
            VuSourceMode.INACTIVE -> Color.rgb(150, 138, 120)
            VuSourceMode.UNAVAILABLE -> Color.rgb(214, 120, 96)
        }
        val line = statusLine()
        val textWidth = statusPaint.measureText(line)
        if (textWidth > w * 0.96f) statusPaint.textSize *= w * 0.96f / textWidth
        canvas.drawText(line, w / 2f, h - statusHeight * 0.3f, statusPaint)
    }

    private fun drawDial(canvas: Canvas, bounds: RectF, channel: Int) {
        val lit = mode == VuSourceMode.STEREO || mode == VuSourceMode.MONO
        val dh = bounds.height()
        val radius = min(dh * 0.12f, bounds.width() * 0.05f)
        // Bezel and backlit face.
        canvas.drawRoundRect(bounds, radius, radius, bezelPaint)
        val inset = max(1.5f, dh * 0.045f)
        val face = RectF(bounds.left + inset, bounds.top + inset, bounds.right - inset, bounds.bottom - inset)
        facePaint.shader = RadialGradient(
            face.centerX(), face.top + face.height() * 0.62f, face.width() * 0.62f,
            if (lit) intArrayOf(Color.rgb(255, 236, 186), Color.rgb(247, 201, 120), Color.rgb(214, 140, 52))
            else intArrayOf(Color.rgb(112, 98, 74), Color.rgb(88, 74, 54), Color.rgb(58, 47, 34)),
            floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(face, radius * 0.7f, radius * 0.7f, facePaint)
        canvas.save()
        clip.reset()
        clip.addRoundRect(face, radius * 0.7f, radius * 0.7f, Path.Direction.CW)
        canvas.clipPath(clip)

        val ink = if (lit) Color.rgb(52, 36, 22) else Color.rgb(36, 28, 20)
        val red = if (lit) Color.rgb(196, 36, 30) else Color.rgb(110, 34, 28)
        val fh = face.height()
        val pivotX = face.centerX()
        val pivotY = face.bottom + fh * 0.45f
        val scaleRadius = fh * 1.15f
        arcBounds.set(pivotX - scaleRadius, pivotY - scaleRadius, pivotX + scaleRadius, pivotY + scaleRadius)

        // Scale arc, red zone from 0 to +3 VU.
        arcPaint.color = ink
        arcPaint.strokeWidth = max(1f, fh * 0.012f)
        val startAngle = angleFor(VuScale.deflection(VuScale.MIN_VU))
        val zeroAngle = angleFor(VuScale.deflection(0.0))
        val endAngle = angleFor(1.0)
        canvas.drawArc(arcBounds, toCanvasDegrees(startAngle), sweepDegrees(startAngle, zeroAngle), false, arcPaint)
        redArcPaint.color = red
        redArcPaint.strokeWidth = fh * 0.05f
        val redBounds = RectF(arcBounds).apply { inset(-fh * 0.025f, -fh * 0.025f) }
        canvas.drawArc(redBounds, toCanvasDegrees(zeroAngle), sweepDegrees(zeroAngle, endAngle), false, redArcPaint)

        // Ticks and numbers.
        labelPaint.textSize = fh * 0.105f
        for (mark in VuScale.MAJOR_MARKS) {
            val angle = angleFor(VuScale.deflection(mark.toDouble()))
            tickPaint.color = if (mark > 0) red else ink
            tickPaint.strokeWidth = max(1f, fh * 0.018f)
            drawRadial(canvas, pivotX, pivotY, angle, scaleRadius, scaleRadius + fh * 0.09f, tickPaint)
            labelPaint.color = if (mark > 0) red else ink
            val text = if (mark > 0) "+$mark" else kotlin.math.abs(mark).toString()
            val labelRadius = scaleRadius + fh * 0.17f
            canvas.drawText(text, pivotX + labelRadius * sin(angle), pivotY - labelRadius * cos(angle) + labelPaint.textSize * 0.35f, labelPaint)
        }
        for (mark in VuScale.MINOR_MARKS) {
            val angle = angleFor(VuScale.deflection(mark))
            tickPaint.color = if (mark > 0) red else ink
            tickPaint.strokeWidth = max(0.8f, fh * 0.01f)
            drawRadial(canvas, pivotX, pivotY, angle, scaleRadius, scaleRadius + fh * 0.05f, tickPaint)
        }
        // Minus / plus signs at both ends, then the big VU and the channel letter.
        labelPaint.color = ink
        labelPaint.textSize = fh * 0.13f
        val signRadius = scaleRadius - fh * 0.1f
        canvas.drawText("−", pivotX + signRadius * sin(startAngle), pivotY - signRadius * cos(startAngle), labelPaint)
        labelPaint.color = red
        canvas.drawText("+", pivotX + signRadius * sin(endAngle), pivotY - signRadius * cos(endAngle), labelPaint)
        vuPaint.color = ink
        vuPaint.textSize = fh * 0.24f
        canvas.drawText("VU", pivotX, face.top + fh * 0.68f, vuPaint)
        labelPaint.color = ink
        labelPaint.textSize = fh * 0.12f
        canvas.drawText(if (channel == 0) "L" else "R", face.left + face.width() * 0.08f, face.top + fh * 0.7f, labelPaint)

        drawPeakLamp(canvas, face, channel, lit)

        // Needle with a soft shadow cast on the dial.
        val needleAngle = angleFor(needles[channel].position)
        val tipRadius = scaleRadius + fh * 0.07f
        needleShadowPaint.color = Color.argb(if (lit) 60 else 30, 40, 20, 0)
        needleShadowPaint.strokeWidth = max(1.2f, fh * 0.028f)
        val shadowOffset = fh * 0.025f
        canvas.drawLine(pivotX + shadowOffset, pivotY, pivotX + shadowOffset + tipRadius * sin(needleAngle), pivotY - tipRadius * cos(needleAngle) + shadowOffset, needleShadowPaint)
        needlePaint.color = Color.rgb(20, 16, 12)
        needlePaint.strokeWidth = max(1f, fh * 0.018f)
        drawRadial(canvas, pivotX, pivotY, needleAngle, 0f, tipRadius, needlePaint)

        // Dark cover hiding the movement, then a light glass reflection.
        coverPaint.shader = LinearGradient(0f, face.bottom - fh * 0.2f, 0f, face.bottom, Color.rgb(40, 32, 24), Color.rgb(16, 12, 9), Shader.TileMode.CLAMP)
        val cover = Path().apply {
            moveTo(face.left, face.bottom)
            lineTo(face.left, face.bottom - fh * 0.08f)
            quadTo(pivotX, face.bottom - fh * 0.3f, face.right, face.bottom - fh * 0.08f)
            lineTo(face.right, face.bottom)
            close()
        }
        canvas.drawPath(cover, coverPaint)
        glassPaint.shader = LinearGradient(0f, face.top, 0f, face.top + fh * 0.45f, Color.argb(if (lit) 70 else 30, 255, 255, 255), Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP)
        canvas.drawRect(face.left, face.top, face.right, face.top + fh * 0.45f, glassPaint)
        canvas.restore()
        rimPaint.strokeWidth = max(1f, inset * 0.5f)
        canvas.drawRoundRect(face, radius * 0.7f, radius * 0.7f, rimPaint)
    }

    private fun drawPeakLamp(canvas: Canvas, face: RectF, channel: Int, lit: Boolean) {
        val fh = face.height()
        val cx = face.centerX() + fh * 1.12f
        val cy = face.top + fh * 0.3f
        val r = fh * 0.045f
        val on = lit && lamps[channel].lit
        if (on) {
            lampGlowPaint.shader = RadialGradient(cx, cy, r * 3.5f, Color.argb(170, 255, 60, 40), Color.argb(0, 255, 60, 40), Shader.TileMode.CLAMP)
            canvas.drawCircle(cx, cy, r * 3.5f, lampGlowPaint)
        }
        lampPaint.color = if (on) Color.rgb(255, 72, 48) else Color.rgb(92, 24, 20)
        canvas.drawCircle(cx, cy, r, lampPaint)
        labelPaint.color = if (lit) Color.rgb(52, 36, 22) else Color.rgb(36, 28, 20)
        labelPaint.textSize = fh * 0.075f
        canvas.drawText("PEAK", cx, cy - r * 1.8f, labelPaint)
    }

    private fun drawRadial(canvas: Canvas, cx: Float, cy: Float, angle: Float, from: Float, to: Float, paint: Paint) {
        val s = sin(angle); val c = cos(angle)
        canvas.drawLine(cx + from * s, cy - from * c, cx + to * s, cy - to * c, paint)
    }

    /** Needle angle in radians from vertical: −SWEEP at rest, +SWEEP at +3 VU. */
    private fun angleFor(deflection: Double): Float =
        (-SWEEP_RADIANS + 2.0 * SWEEP_RADIANS * deflection).toFloat()

    private fun toCanvasDegrees(angleFromVertical: Float): Float = Math.toDegrees(angleFromVertical.toDouble()).toFloat() - 90f

    private fun sweepDegrees(from: Float, to: Float): Float = Math.toDegrees((to - from).toDouble()).toFloat()

    private fun statusLine(): String = when (mode) {
        VuSourceMode.STEREO -> "STÉRÉO · lecture audio · toucher pour arrêter"
        VuSourceMode.MONO -> if (VuMeterAccess.stereoSupported()) "MONO · toucher pour la stéréo" else "MONO · stéréo indisponible avant Android 10"
        VuSourceMode.INACTIVE -> "INACTIF · toucher pour activer"
        VuSourceMode.UNAVAILABLE -> "INDISPONIBLE · ${VuLevelHub.lastError ?: "mesure refusée par le système"}"
    }

    private fun describe(): String = "Vu-mètre stéréo · " + when (mode) {
        VuSourceMode.STEREO -> "stéréo"
        VuSourceMode.MONO -> "mono"
        VuSourceMode.INACTIVE -> "inactif"
        VuSourceMode.UNAVAILABLE -> "indisponible"
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    companion object {
        private const val ASPECT_RATIO = 4
        private const val MAX_WIDTH_DP = 512
        private const val MIN_WIDTH_DP = 160
        private const val FRAME_MS = 33L
        private const val SWEEP_RADIANS = 0.9 // ≈ 52° on each side of vertical
        private val AMBER_TEXT = Color.rgb(247, 190, 100)
    }
}
