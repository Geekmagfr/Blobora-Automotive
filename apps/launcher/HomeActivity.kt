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

/** Lightweight starting screen. It does not replace system HOME or access vehicle data. */
class HomeActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val startup = (application as LauncherApplication).startup
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (24 * resources.displayMetrics.density).toInt()
            setPadding(padding, padding, padding, padding)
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

        content.addView(TextView(this).apply { text = "Blobora Launcher"; textSize = 28f })
        content.addView(TextView(this).apply {
            text = "Profil ${startup.profile} · ${startup.status}"
            textSize = 18f
            contentDescription = "Profil ${startup.profile}, état ${startup.status}"
        })
        content.addView(TextView(this).apply { text = startup.detail })
        content.addView(TextView(this).apply {
            text = "Mode local. Aucune connexion au véhicule ou au réseau."
        })
        content.addView(Button(this).apply {
            text = "Diagnostic Android"
            setOnClickListener { startSafely(Intent(this@HomeActivity, DiagnosticActivity::class.java)) }
        })
        content.addView(Button(this).apply {
            text = "Paramètres du Launcher"
            setOnClickListener { startSafely(Intent(this@HomeActivity, SettingsActivity::class.java)) }
        })
        content.addView(Button(this).apply {
            text = "Paramètres Android"
            setOnClickListener { startSafely(Intent(android.provider.Settings.ACTION_SETTINGS)) }
        })
    }

    private fun startSafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Écran indisponible sur cet appareil", Toast.LENGTH_LONG).show()
        }
    }
}
