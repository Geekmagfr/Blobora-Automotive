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
import org.blobora.automotive.diagnostic.DiagnosticActivity

/** LCH-01: settings entry only, not a HOME replacement or the final launcher. */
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
        content.addView(TextView(this).apply { text = "Blobora Launcher"; textSize = 28f })
        content.addView(TextView(this).apply { text = "Paramètres · Matériel et logiciel"; textSize = 20f })
        content.addView(TextView(this).apply {
            text = "Diagnostic local hors ligne. Aucune connexion au véhicule. Prototype de qualification."
        })
        content.addView(Button(this).apply {
            text = "Diagnostic Android"
            setOnClickListener { startActivity(Intent(this@SettingsActivity, DiagnosticActivity::class.java)) }
        })
    }
}
