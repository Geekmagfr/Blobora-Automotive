package org.blobora.automotive.launcher.headunit

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.blobora.automotive.launcher.LauncherTheme

/** Colours and controls shared by the native vehicle screens, for the light and dark themes. */
internal class VehicleStyle(val context: Context) {
    val light = LauncherTheme.isLight(context)
    val ink = if (light) Color.rgb(16, 36, 58) else Color.WHITE
    val muted = if (light) Color.rgb(70, 92, 112) else Color.rgb(176, 196, 214)
    val accent = if (light) Color.rgb(0, 98, 140) else Color.rgb(93, 211, 255)
    val alert = if (light) Color.rgb(176, 58, 0) else Color.rgb(255, 176, 92)
    private val card = if (light) Color.argb(190, 255, 255, 255) else Color.argb(30, 255, 255, 255)

    fun dp(value: Int) = (value * context.resources.displayMetrics.density).toInt()

    fun card(color: Int = card) = GradientDrawable().apply { cornerRadius = dp(18).toFloat(); setColor(color) }

    fun text(content: CharSequence, size: Float = 16f, color: Int = ink) = TextView(context).apply {
        text = content
        textSize = size
        setTextColor(color)
    }

    /** Large enough for a finger on a 7-inch screen. */
    fun button(label: String, primary: Boolean = false, action: () -> Unit) = Button(context).apply {
        text = label
        isAllCaps = false
        textSize = 16f
        minHeight = dp(56)
        setPadding(dp(18), dp(6), dp(18), dp(6))
        setTextColor(if (!primary) ink else if (light) Color.WHITE else Color.rgb(6, 24, 38))
        background = card(if (primary) accent else card)
        setOnClickListener { action() }
    }

    fun column() = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

    fun row() = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    fun spaced(top: Int = 8) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = dp(top) }

    fun share(left: Int = 0) = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(left) }
}

/** Live readings. Follows the monitor only while it is attached to a window. */
internal class VehiclePanel(context: Context, private val detailed: Boolean) : LinearLayout(context) {
    private val style = VehicleStyle(context)
    private val summary = style.text(VehicleText.NOTHING, if (detailed) 20f else 16f)
    private val rows = style.column()
    private var shown = ""
    private val refresh: () -> Unit = { render() }
    /** Silence is not an event: expired readings are cleared by this periodic check. */
    private val expiry = object : Runnable {
        override fun run() {
            render()
            postDelayed(this, 2_000L)
        }
    }

    init {
        orientation = VERTICAL
        addView(summary)
        addView(rows)
        render()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        HeadUnitMonitor.addListener(refresh)
        post(expiry)
    }

    override fun onDetachedFromWindow() {
        HeadUnitMonitor.removeListener(refresh)
        removeCallbacks(expiry)
        super.onDetachedFromWindow()
    }

    private fun render() {
        val readings = HeadUnitMonitor.snapshot()
        val visible = readings.values.filter { detailed || !it.signal.isSwitch }
        val vanFields = if (detailed) HeadUnitMonitor.vanJsonFields() else emptyList()
        val state = VehicleText.summary(readings) + visible.joinToString { it.signal.key + VehicleText.value(it) + it.source } + vanFields.joinToString { it.key + it.value }
        if (state == shown) return
        shown = state
        summary.text = VehicleText.summary(readings)
        summary.setTextColor(if (VehicleSignal.openings.any { readings[it]?.isOn == true }) style.alert else style.ink)
        rows.removeAllViews()
        if (!detailed) {
            if (visible.isNotEmpty()) rows.addView(style.text(visible.joinToString("   ·   ") { "${it.signal.label} ${VehicleText.value(it)}" }, 14f, style.muted))
            return
        }
        visible.forEach { reading ->
            rows.addView(style.row().apply {
                background = style.card()
                setPadding(style.dp(16), style.dp(10), style.dp(16), style.dp(10))
                contentDescription = "${reading.signal.label} : ${VehicleText.value(reading)}"
                addView(style.column().apply {
                    addView(style.text(reading.signal.label))
                    addView(style.text(reading.source.label, 12f, style.muted))
                }, style.share())
                addView(style.text(VehicleText.value(reading), 20f, if (reading.signal.isSwitch && reading.isOn) style.alert else style.ink))
            }, style.spaced())
        }
        if (vanFields.isNotEmpty()) {
            rows.addView(style.text("Données VanLiveConnect", 16f, style.accent), style.spaced(16))
            vanFields.forEach { field ->
                rows.addView(style.row().apply {
                    background = style.card()
                    setPadding(style.dp(16), style.dp(10), style.dp(16), style.dp(10))
                    contentDescription = "${field.key} : ${field.value}"
                    addView(style.column().apply {
                        addView(style.text(field.key))
                        addView(style.text("VanLiveConnect JSON", 12f, style.muted))
                    }, style.share())
                    addView(style.text(field.value, 16f), LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
                }, style.spaced())
            }
        }
    }
}
