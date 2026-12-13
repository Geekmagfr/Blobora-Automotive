package org.blobora.automotive.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.view.View
import java.util.concurrent.Executors

/** Animation-only, offline OEL widget. It decodes at most one clip at a time. */
internal class PioneerOelWidgetView(context: Context) : View(context) {
    private val main = Handler(Looper.getMainLooper())
    private val paint = Paint().apply { isFilterBitmap = false; isDither = false }
    private val assetNames = context.assets.list("oel-clips")
        .orEmpty().filter { it.endsWith(".lkd") }.sorted()
    private var worker = newWorker()
    private var clipPosition = -1
    @Volatile private var generation = 0
    private var frames: List<Bitmap> = emptyList()
    private var framePosition = 0
    @Volatile private var attached = false
    private val advance = object : Runnable {
        override fun run() {
            if (!attached || frames.isEmpty()) return
            framePosition++
            if (framePosition >= frames.size) {
                framePosition = 0
                loadNextClip()
            } else {
                invalidate()
                main.postDelayed(this, frameDelay())
            }
        }
    }

    init {
        setBackgroundColor(Color.BLACK)
        // Keep frame rasterization on the CPU. The widget is small and pixel art;
        // avoiding GPU bitmap uploads also keeps older head units predictable.
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        contentDescription = "Animation Pioneer OEL"
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        attached = true
        if (worker.isShutdown) worker = newWorker()
        if (frames.isEmpty()) loadNextClip() else scheduleFrame()
    }

    override fun onDetachedFromWindow() {
        attached = false
        generation++
        main.removeCallbacks(advance)
        recycle(frames)
        frames = emptyList()
        worker.shutdownNow()
        super.onDetachedFromWindow()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val available = when (MeasureSpec.getMode(widthMeasureSpec)) {
            MeasureSpec.EXACTLY, MeasureSpec.AT_MOST -> MeasureSpec.getSize(widthMeasureSpec)
            else -> resources.displayMetrics.widthPixels
        }
        val width = minOf(available, dp(MAX_WIDTH_DP)).coerceAtLeast(minOf(available, dp(MIN_WIDTH_DP)))
        val height = width / ASPECT_RATIO
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLACK)
        val frame = frames.getOrNull(framePosition) ?: return
        val scale = minOf(width.toFloat() / frame.width, height.toFloat() / frame.height)
        val drawWidth = frame.width * scale
        val drawHeight = frame.height * scale
        val left = (width - drawWidth) / 2f
        val top = (height - drawHeight) / 2f
        canvas.drawBitmap(frame, null, RectF(left, top, left + drawWidth, top + drawHeight), paint)
    }

    private fun loadNextClip() {
        if (!attached || assetNames.isEmpty()) return
        main.removeCallbacks(advance)
        clipPosition = (clipPosition + 1) % assetNames.size
        val assetName = assetNames[clipPosition]
        val requestGeneration = generation
        worker.execute {
            val decoded = try {
                context.assets.open("oel-clips/$assetName").use(OelLkdDecoder::decode)
            } catch (_: Exception) {
                null
            }
            val clip = decoded
            val bitmaps = if (clip == null) emptyList() else clip.frames.map { pixels ->
                Bitmap.createBitmap(clip.width, clip.frameHeight, Bitmap.Config.ARGB_8888).apply {
                    setPixels(pixels, 0, clip.width, 0, 0, clip.width, clip.frameHeight)
                }
            }
            main.post {
                if (!attached || requestGeneration != generation || bitmaps.isEmpty()) {
                    recycle(bitmaps)
                    if (attached && requestGeneration == generation) loadNextClip()
                    return@post
                }
                recycle(frames)
                frames = bitmaps
                framePosition = 0
                invalidate()
                scheduleFrame()
            }
        }
    }

    private fun scheduleFrame() {
        main.removeCallbacks(advance)
        main.postDelayed(advance, frameDelay())
    }

    private fun frameDelay(): Long = if (frames.size <= 1) STILL_FRAME_MS else FRAME_DELAY_MS

    private fun recycle(bitmaps: List<Bitmap>) {
        bitmaps.forEach { if (!it.isRecycled) it.recycle() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    private fun newWorker() = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "blobora-oel-decoder").apply { isDaemon = true }
    }

    companion object {
        private const val ASPECT_RATIO = 4
        private const val MAX_WIDTH_DP = 512
        private const val MIN_WIDTH_DP = 160
        private const val FRAME_DELAY_MS = 60L
        private const val STILL_FRAME_MS = 3_000L
    }
}
