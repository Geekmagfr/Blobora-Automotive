package org.blobora.automotive.launcher.headunit

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.widget.CheckBox
import android.widget.ScrollView
import android.widget.TextView
import org.blobora.automotive.launcher.LauncherTheme

/** « Véhicule »: live readings and where they come from. */
class VehicleActivity : Activity() {
    private lateinit var style: VehicleStyle
    private var status: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        style = VehicleStyle(this)
        val content = style.column().apply { setPadding(style.dp(24), style.dp(20), style.dp(24), style.dp(24)) }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(LauncherTheme.background(style.light))
            addView(content)
        }
        setContentView(scroll)
        if (Build.VERSION.SDK_INT >= 35) scroll.setOnApplyWindowInsetsListener { view, insets ->
            val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
        content.addView(style.row().apply {
            addView(style.text("Mon véhicule", 28f), style.share())
            addView(style.button("Retour au Launcher") { finish() })
        })
        content.addView(VehiclePanel(this, detailed = true), style.spaced(16))
        content.addView(style.text("Source des données", 20f), style.spaced(24))
        content.addView(style.text("Le Launcher lit ce que le boîtier CAN et l’autoradio ont déjà décodé. Il n’envoie rien au véhicule.", 14f, style.muted), style.spaced(4))
        content.addView(CheckBox(this).apply {
            text = "Lire les données de l’autoradio"
            textSize = 16f
            setTextColor(style.ink)
            minHeight = style.dp(56)
            isChecked = HeadUnitMonitor.enabled(this@VehicleActivity)
            setOnCheckedChangeListener { _, checked ->
                HeadUnitMonitor.setEnabled(this@VehicleActivity, checked)
                showStatus()
            }
        })
        status = style.text("", 14f, style.muted).also { content.addView(it) }
    }

    private val refresh: () -> Unit = { showStatus() }

    override fun onStart() {
        super.onStart()
        HeadUnitMonitor.addListener(refresh)
        showStatus()
    }

    override fun onStop() {
        HeadUnitMonitor.removeListener(refresh)
        super.onStop()
    }

    private fun showStatus() {
        status?.text = HeadUnitMonitor.description()
    }
}
