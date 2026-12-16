package org.blobora.automotive.launcher.headunit

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.blobora.automotive.launcher.LauncherTheme

/** « Véhicule »: live readings and where they come from. */
class VehicleActivity : Activity() {
    private lateinit var style: VehicleStyle
    private var status: TextView? = null
    private var menu: LinearLayout? = null
    private var vanFields: TextView? = null
    private var showVanFields = false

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
        content.addView(style.text("Portes et ordinateur de bord", 20f), style.spaced(24))
        menu = style.column().also { content.addView(it) }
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
        content.addView(style.text("Passerelle VAN", 20f), style.spaced(24))
        content.addView(style.text("Champs décodés reçus depuis VanLiveConnect. Le Launcher ne lit pas encore l’USB et n’émet aucune trame sur le bus.", 14f, style.muted), style.spaced(4))
        content.addView(style.button("Afficher les données VAN") {
            showVanFields = !showVanFields
            renderVanFields()
        }, style.spaced())
        vanFields = style.text("Aucune donnée VAN reçue.", 14f, style.muted).also { content.addView(it, style.spaced()) }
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
        showMenu()
        renderVanFields()
    }

    private fun renderVanFields() {
        val target = vanFields ?: return
        val fields = HeadUnitMonitor.vanJsonFields()
        target.text = when {
            fields.isEmpty() -> "Aucune donnée VAN reçue."
            !showVanFields -> "${fields.size} champs récents reçus · appuyez pour afficher"
            else -> fields.take(80).joinToString("\n") { field ->
                val value = if (field.key == "vin" && field.value.length >= 8) "${field.value.take(3)}…${field.value.takeLast(4)}" else field.value
                "${field.iden?.let { "0x%03X".format(it) } ?: "VAN"} · ${field.key} : $value"
            } + if (fields.size > 80) "\n… ${fields.size - 80} autres champs" else ""
        }
    }

    /** One entry per learning, with what it already gave. */
    private fun showMenu() {
        val profile = HeadUnitMonitor.profile(this)
        val doors = profile.switches.size
        val values = profile.values.values.count { it.state == ValueState.FOUND }
        val known = VehicleSignal.openings.any { HeadUnitMonitor.reading(it) != null }
        val application = VehicleAppProfile.load(this)?.fields?.size ?: 0
        val state = "$doors/$values/$known/$application"
        val target = menu ?: return
        if (target.tag == state) return
        target.tag = state
        target.removeAllViews()
        if (!known && doors == 0) target.addView(style.text("Portes pas encore reconnues : ouvrez une porte. Si rien ne s’affiche, lancez l’apprentissage.", 16f, style.alert), style.spaced())
        target.addView(entry("Apprendre ma voiture", "Portes, coffre, capot, marche arrière et feux",
            if (doors > 0) "Appris · $doors" else "3 min", DoorLearningActivity::class.java), style.spaced())
        target.addView(entry("Ordinateur de bord sans application", "Recopiez le tableau de bord, le Launcher retrouve les valeurs",
            if (values > 0) "Trouvées · $values" else "2 min", TripComputerActivity::class.java), style.spaced())
        target.addView(entry("Ordinateur de bord de l’application véhicule", "Montrez une fois où lire, le Launcher relit ensuite seul",
            if (application > 0) "Appris · $application" else "2 min", VehicleAppActivity::class.java), style.spaced())
    }

    private fun entry(title: String, detail: String, state: String, screen: Class<out Activity>) = style.row().apply {
        background = style.card()
        minimumHeight = style.dp(72)
        setPadding(style.dp(18), style.dp(12), style.dp(18), style.dp(12))
        isFocusable = true
        contentDescription = "$title. $detail. $state"
        setOnClickListener { startActivity(Intent(this@VehicleActivity, screen)) }
        addView(style.column().apply {
            addView(style.text(title, 18f))
            addView(style.text(detail, 14f, style.muted))
        }, style.share())
        addView(style.text("$state   ›", 16f, style.accent))
    }
}
