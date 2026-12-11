package org.blobora.automotive.launcher

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.blobora.automotive.diagnostic.DiagnosticActivity

/** Local Launcher preferences and navigation; this activity never replaces Android HOME. */
class SettingsActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val p = (24 * resources.displayMetrics.density).toInt()
            setPadding(p, p, p, p)
        }
        scroll.addView(content)
        setContentView(scroll)
        if (Build.VERSION.SDK_INT >= 35) {
            scroll.setOnApplyWindowInsetsListener { view, insets ->
                val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
                insets
            }
            scroll.requestApplyInsets()
        }
        renderShortcuts(content)
    }

    private fun renderShortcuts(content: LinearLayout) {
        content.removeAllViews()
        content.addView(TextView(this).apply { text = "Blobora Launcher"; textSize = 28f })
        content.addView(TextView(this).apply { text = "Paramètres · Raccourcis"; textSize = 20f })
        content.addView(TextView(this).apply {
            text = "Choisissez l’ordre des destinations affichées sur l’accueil."
        })
        LauncherShortcuts.ordered(this).forEachIndexed { index, id ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                minimumHeight = (56 * resources.displayMetrics.density).toInt()
            }
            row.addView(TextView(this).apply {
                text = shortcutLabel(id)
                textSize = 15f
                contentDescription = "${index + 1}. ${shortcutLabel(id)}"
                isClickable = true
                setOnClickListener { openShortcut(id) }
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(Button(this).apply {
                text = "↑"
                contentDescription = "Monter ${shortcutLabel(id)}"
                isEnabled = index > 0
                setOnClickListener {
                    LauncherShortcuts.move(this@SettingsActivity, id, -1)
                    renderShortcuts(content)
                }
            })
            row.addView(Button(this).apply {
                text = "↓"
                contentDescription = "Descendre ${shortcutLabel(id)}"
                isEnabled = index < LauncherShortcuts.ids.lastIndex
                setOnClickListener {
                    LauncherShortcuts.move(this@SettingsActivity, id, 1)
                    renderShortcuts(content)
                }
            })
            content.addView(row)
        }
        content.addView(Button(this).apply {
            text = "Diagnostic Android"
            setOnClickListener { startActivity(Intent(this@SettingsActivity, DiagnosticActivity::class.java)) }
        })
        content.addView(Button(this).apply {
            text = "Retour au Launcher"
            setOnClickListener { finish() }
        })
    }

    private fun shortcutLabel(id: String): String = when (id) {
        LauncherShortcuts.DIAGNOSTIC -> "Diagnostic Android"
        LauncherShortcuts.LAUNCHER_SETTINGS -> "Paramètres du Launcher"
        else -> "Paramètres Android"
    }

    private fun openShortcut(id: String) {
        when (id) {
            LauncherShortcuts.DIAGNOSTIC -> startSafely(Intent(this, DiagnosticActivity::class.java))
            LauncherShortcuts.LAUNCHER_SETTINGS -> finish()
            LauncherShortcuts.ANDROID_SETTINGS -> startSafely(Intent(android.provider.Settings.ACTION_SETTINGS))
        }
    }

    private fun startSafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Écran indisponible sur cet appareil", Toast.LENGTH_LONG).show()
        }
    }
}
