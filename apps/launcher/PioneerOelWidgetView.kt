package org.blobora.automotive.launcher

import android.app.AlertDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.Editable
import android.text.TextWatcher
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ListView
import java.util.concurrent.Executors

/** Offline OEL widget. The current clip loops until the user advances or selects another. */
internal class PioneerOelWidgetView(context: Context) : View(context) {
    private val main = Handler(Looper.getMainLooper())
    private val paint = Paint().apply { isFilterBitmap = false; isDither = false }
    private val buttonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(9, 29, 39) }
    private val buttonBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(73, 201, 223); style = Paint.Style.STROKE; strokeWidth = dp(1).toFloat()
    }
    private val buttonTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textSize = dp(12).toFloat(); textAlign = Paint.Align.CENTER
    }
    private val buttonBounds = RectF()
    private val assetNames = context.assets.list("oel-clips")
        .orEmpty().filter { it.endsWith(".lkd") }.sorted()
    private var worker = newWorker()
    private var clipPosition = -1
    private var playlist = assetNames
    private var playlistCategory = CATEGORY_ALL
    @Volatile private var generation = 0
    private var frames: List<Bitmap> = emptyList()
    private var framePosition = 0
    @Volatile private var attached = false
    private var hovering = false
    private var touchPickerVisible = false
    private var lastTapAt = 0L
    private var downX = 0f
    private var downY = 0f
    private var lastTapX = 0f
    private var lastTapY = 0f
    private val singleTap = Runnable { performClick() }
    private val pickerAccessibilityAction = AccessibilityNodeInfo.AccessibilityAction(
        PICKER_ACCESSIBILITY_ACTION_ID, "Choisir une animation"
    )
    private val advanceFrame = object : Runnable {
        override fun run() {
            if (!attached || frames.isEmpty()) return
            framePosition = (framePosition + 1) % frames.size
            invalidate()
            main.postDelayed(this, frameDelay())
        }
    }

    init {
        setBackgroundColor(Color.BLACK)
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        contentDescription = "Animation Pioneer OEL"
        isFocusable = true
        isClickable = true
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        accessibilityDelegate = object : AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                info.addAction(pickerAccessibilityAction)
            }

            override fun performAccessibilityAction(host: View, action: Int, arguments: android.os.Bundle?): Boolean {
                if (action == PICKER_ACCESSIBILITY_ACTION_ID) {
                    showCategoryPicker()
                    return true
                }
                return super.performAccessibilityAction(host, action, arguments)
            }
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        attached = true
        if (worker.isShutdown) worker = newWorker()
        if (frames.isEmpty()) {
            clipPosition = assetNames.indexOf(playlist.firstOrNull())
            loadClip(playlist.firstOrNull())
        } else scheduleFrame()
    }

    override fun onDetachedFromWindow() {
        attached = false
        generation++
        main.removeCallbacks(advanceFrame)
        main.removeCallbacks(singleTap)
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
        setMeasuredDimension(width, width / ASPECT_RATIO)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLACK)
        val frame = frames.getOrNull(framePosition)
        if (frame != null) {
            val scale = minOf(width.toFloat() / frame.width, height.toFloat() / frame.height)
            val drawWidth = frame.width * scale
            val drawHeight = frame.height * scale
            val left = (width - drawWidth) / 2f
            val top = (height - drawHeight) / 2f
            canvas.drawBitmap(frame, null, RectF(left, top, left + drawWidth, top + drawHeight), paint)
        }
        if (hovering || touchPickerVisible) drawPickerButton(canvas)
    }

    override fun onHoverEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_HOVER_ENTER, MotionEvent.ACTION_HOVER_MOVE -> hovering = true
            MotionEvent.ACTION_HOVER_EXIT -> hovering = false
            else -> return super.onHoverEvent(event)
        }
        invalidate()
        return true
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x; downY = event.y
                return true
            }
            MotionEvent.ACTION_UP -> {
                val bounds = pickerBounds()
                if ((hovering || touchPickerVisible) && bounds.contains(event.x, event.y)) {
                    main.removeCallbacks(singleTap)
                    lastTapAt = 0L
                    touchPickerVisible = false
                    invalidate()
                    showCategoryPicker()
                    return true
                }
                val now = SystemClock.uptimeMillis()
                val slop = ViewConfiguration.get(context).scaledTouchSlop
                val stationaryTap = kotlin.math.abs(event.x - downX) <= slop && kotlin.math.abs(event.y - downY) <= slop
                val nearPreviousTap = kotlin.math.abs(event.x - lastTapX) <= slop && kotlin.math.abs(event.y - lastTapY) <= slop
                if (stationaryTap && lastTapAt > 0L && now - lastTapAt <= DOUBLE_TAP_MS && nearPreviousTap) {
                    main.removeCallbacks(singleTap)
                    lastTapAt = 0L
                    touchPickerVisible = true
                    invalidate()
                    return true
                }
                main.removeCallbacks(singleTap)
                touchPickerVisible = false
                if (stationaryTap) {
                    lastTapAt = now; lastTapX = event.x; lastTapY = event.y
                    main.postDelayed(singleTap, DOUBLE_TAP_MS)
                } else lastTapAt = 0L
                invalidate()
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                main.removeCallbacks(singleTap)
                lastTapAt = 0L
                return true
            }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        advanceClip()
        return true
    }

    private fun pickerBounds(): RectF {
        val buttonWidth = dp(PICKER_WIDTH_DP).toFloat()
        val buttonHeight = dp(PICKER_HEIGHT_DP).toFloat()
        val margin = dp(PICKER_MARGIN_DP).toFloat()
        buttonBounds.set(width - margin - buttonWidth, margin, width - margin, margin + buttonHeight)
        return buttonBounds
    }

    private fun drawPickerButton(canvas: Canvas) {
        val bounds = pickerBounds()
        val radius = bounds.height() / 2f
        canvas.drawRoundRect(bounds, radius, radius, buttonPaint)
        canvas.drawRoundRect(bounds, radius, radius, buttonBorderPaint)
        canvas.drawText("▦  Choisir", bounds.centerX(), bounds.centerY() + dp(4).toFloat(), buttonTextPaint)
    }

    private fun advanceClip() {
        if (!attached || playlist.isEmpty()) return
        val current = playlist.indexOf(assetNames.getOrNull(clipPosition) ?: "")
        val next = (current + 1) % playlist.size
        clipPosition = assetNames.indexOf(playlist[next])
        loadClip(playlist[next])
    }

    private fun selectClip(category: String, assetName: String) {
        val categoryClips = assetNames.filter { category == CATEGORY_ALL || categoryOf(it) == category }
        if (categoryClips.isEmpty()) return
        playlistCategory = category
        playlist = categoryClips
        clipPosition = assetNames.indexOf(assetName)
        loadClip(assetName)
    }

    private fun loadClip(assetName: String?) {
        if (!attached || assetName == null) return
        main.removeCallbacks(advanceFrame)
        clipPosition = assetNames.indexOf(assetName)
        val requestGeneration = ++generation
        val selected = assetName
        worker.execute {
            val decoded = try {
                context.assets.open("oel-clips/$selected").use(OelLkdDecoder::decode)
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
                    if (attached && requestGeneration == generation && bitmaps.isEmpty()) advanceClip()
                    return@post
                }
                recycle(frames)
                frames = bitmaps
                framePosition = 0
                contentDescription = "Animation Pioneer OEL"
                invalidate()
                scheduleFrame()
            }
        }
    }

    private fun scheduleFrame() {
        main.removeCallbacks(advanceFrame)
        main.postDelayed(advanceFrame, frameDelay())
    }

    private fun frameDelay(): Long = if (frames.size <= 1) STILL_FRAME_MS else FRAME_DELAY_MS

    private fun showCategoryPicker() {
        if (assetNames.isEmpty()) return
        val categories = listOf(
            AnimationCategory(CATEGORY_ALL, "Toutes", assetNames),
            AnimationCategory(CATEGORY_MOVIES, "Films", assetNames.filter { categoryOf(it) == CATEGORY_MOVIES }),
            AnimationCategory(CATEGORY_BACKGROUNDS, "Arrière-plans", assetNames.filter { categoryOf(it) == CATEGORY_BACKGROUNDS }),
            AnimationCategory(CATEGORY_STILLS, "Images fixes", assetNames.filter { categoryOf(it) == CATEGORY_STILLS }),
            AnimationCategory(CATEGORY_METERS, "Vu-mètres", assetNames.filter { categoryOf(it) == CATEGORY_METERS }),
            AnimationCategory(CATEGORY_COLOR, "En couleur", assetNames.filter { categoryOf(it) == CATEGORY_COLOR }),
        ).filter { it.clips.isNotEmpty() }
        val labels = categories.map { "${it.title} · ${it.clips.size}" }.toTypedArray()
        AlertDialog.Builder(context)
            .setTitle("Choisir une catégorie")
            .setItems(labels) { _, index -> showClipPicker(categories[index]) }
            .setNegativeButton("Fermer", null)
            .show()
    }

    private fun showClipPicker(category: AnimationCategory) {
        val search = EditText(context).apply {
            hint = "Rechercher une animation…"
            setSingleLine(true)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        val list = ListView(context)
        val adapter = ArrayAdapter(context, android.R.layout.simple_list_item_1, category.clips.map(::displayName).toMutableList())
        list.adapter = adapter
        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(4), dp(16), dp(4))
            addView(search, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
            addView(list, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(320)))
        }
        val dialog = AlertDialog.Builder(context)
            .setTitle("${category.title} · ${category.clips.size}")
            .setView(content)
            .setNegativeButton("Fermer", null)
            .create()
        list.setOnItemClickListener { _, _, position, _ ->
            val name = category.clips.firstOrNull { displayName(it) == adapter.getItem(position) } ?: return@setOnItemClickListener
            selectClip(category.id, name)
            dialog.dismiss()
        }
        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { adapter.filter.filter(s) }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        dialog.show()
    }

    private fun categoryOf(name: String): String = when {
        name.startsWith("movie", ignoreCase = true) -> CATEGORY_MOVIES
        name.startsWith("meter_level", ignoreCase = true) || name.startsWith("alt_meter_li", ignoreCase = true) -> CATEGORY_METERS
        name.startsWith("color_", ignoreCase = true) -> CATEGORY_COLOR
        name.startsWith("still_", ignoreCase = true) || name.startsWith("alt_still_", ignoreCase = true) -> CATEGORY_STILLS
        else -> CATEGORY_BACKGROUNDS
    }

    private fun displayName(name: String): String = name.removeSuffix(".lkd")
        .removePrefix("alt_").replace('_', ' ').replaceFirstChar { it.uppercase() }

    private data class AnimationCategory(val id: String, val title: String, val clips: List<String>)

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
        private const val DOUBLE_TAP_MS = 280L
        private const val PICKER_WIDTH_DP = 104
        private const val PICKER_HEIGHT_DP = 32
        private const val PICKER_MARGIN_DP = 4
        private const val PICKER_ACCESSIBILITY_ACTION_ID = 0x7f0f0017
        private const val CATEGORY_ALL = "all"
        private const val CATEGORY_MOVIES = "movies"
        private const val CATEGORY_BACKGROUNDS = "backgrounds"
        private const val CATEGORY_STILLS = "stills"
        private const val CATEGORY_METERS = "meters"
        private const val CATEGORY_COLOR = "color"
    }
}
