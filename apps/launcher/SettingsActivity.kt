package org.blobora.automotive.launcher

import android.app.Activity
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.blobora.automotive.diagnostic.DiagnosticActivity
import org.blobora.automotive.launcher.headunit.VehicleActivity

/** Local Launcher preferences and navigation; it shows the Android home choice but never changes it. */
class SettingsActivity : Activity() {
    companion object {
        const val EXTRA_SHOW_CUSTOMIZATION = "org.blobora.automotive.launcher.SHOW_CUSTOMIZATION"
    }

    private var settingsContent: LinearLayout? = null
    private var homeStatus: TextView? = null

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
        settingsContent = content
        renderShortcuts(content)
        if (intent.getBooleanExtra(EXTRA_SHOW_CUSTOMIZATION, false)) {
            content.findViewWithTag<View>("launcher-customization-section")?.let { target ->
                scroll.post { scroll.smoothScrollTo(0, target.top) }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The choice is made in an Android screen: read it again when coming back.
        refreshHomeStatus()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            LauncherTheme.rememberLastLocation(this)
        }
        settingsContent?.let { renderShortcuts(it) }
    }

    private fun renderShortcuts(content: LinearLayout) {
        content.removeAllViews()
        content.addView(TextView(this).apply { text = "Blobora Launcher"; textSize = 28f })
        content.addView(TextView(this).apply { text = "Paramètres · Raccourcis"; textSize = 20f })
        content.addView(TextView(this).apply {
            text = "Choisissez l’apparence de l’accueil, la grille du bureau et l’ordre des destinations."
        })
        renderThemeSettings(content)
        renderHomeRoleSettings(content)
        renderStartupSettings(content)
        renderHomeSettings(content)
        renderGearAdviceSettings(content)
        renderOpenHeadunitSettings(content)
        content.addView(TextView(this).apply {
            text = "Véhicule"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(4))
        })
        content.addView(Button(this).apply {
            text = "Portes et ordinateur de bord"
            minHeight = dp(56)
            setOnClickListener { startActivity(Intent(this@SettingsActivity, VehicleActivity::class.java)) }
        })
        content.addView(TextView(this).apply {
            text = "Raccourcis de l’accueil"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(4))
        })
        content.addView(TextView(this).apply {
            text = "Choisissez l’ordre des destinations affichées sur l’accueil."
            setPadding(0, 0, 0, dp(8))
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
            text = "Info autoradio"
            setOnClickListener { startActivity(DiagnosticActivity.intent(this@SettingsActivity, LauncherTheme.isLight(this@SettingsActivity))) }
        })
        content.addView(Button(this).apply {
            text = "Retour au Launcher"
            setOnClickListener { finish() }
        })
    }

    private fun renderOpenHeadunitSettings(content: LinearLayout) {
        content.addView(TextView(this).apply {
            text = "Projection Android Auto"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(4))
        })
        content.addView(TextView(this).apply {
            text = "La projection Android Auto est intégrée à Blobora. Activez-la pour ajouter le widget au tableau de bord. Aucun appairage ni connexion ne démarre avant l’ouverture du widget."
            setPadding(0, 0, 0, dp(8))
        })
        content.addView(CheckBox(this).apply {
            text = "Activer Android Auto"
            contentDescription = "Activer la projection Android Auto dans Blobora"
            textSize = 16f
            minHeight = dp(56)
            isChecked = OpenHeadunitPreferences.enabled(this@SettingsActivity)
            setOnCheckedChangeListener { _, checked ->
                OpenHeadunitPreferences.setEnabled(this@SettingsActivity, checked)
            }
        })
    }

    private fun renderThemeSettings(content: LinearLayout) {
        content.addView(TextView(this).apply {
            text = "Thème de l’interface"
            textSize = 20f
            setPadding(0, dp(20), 0, dp(4))
        })
        content.addView(TextView(this).apply {
            text = "Clair et sombre peuvent être choisis manuellement, ou basculer automatiquement."
            setPadding(0, 0, 0, dp(6))
        })

        val selectedMode = LauncherTheme.mode(this)
        val modeGroup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        listOf(
            LauncherTheme.MANUAL_LIGHT to "Clair · manuel",
            LauncherTheme.MANUAL_DARK to "Sombre · manuel",
            LauncherTheme.AUTOMATIC to "Automatique"
        ).forEach { (value, label) ->
            modeGroup.addView(RadioButton(this).apply {
                id = ViewIds.next()
                tag = value
                text = label
                isChecked = value == selectedMode
                minHeight = dp(48)
            })
        }
        content.addView(modeGroup)
        modeGroup.setOnCheckedChangeListener { group, checkedId ->
            val value = group.findViewById<RadioButton>(checkedId)?.tag as? String ?: return@setOnCheckedChangeListener
            displayPreferences().edit().putString(LauncherTheme.MODE, value).apply()
            if (value == LauncherTheme.AUTOMATIC && LauncherTheme.trigger(this) == LauncherTheme.BY_SUN) {
                requestApproximateLocationIfNeeded()
            }
            renderShortcuts(content)
        }

        if (selectedMode == LauncherTheme.AUTOMATIC) {
            content.addView(TextView(this).apply {
                text = "Mode automatique"
                textSize = 16f
                setPadding(dp(16), dp(8), 0, dp(2))
            })
            val triggerGroup = RadioGroup(this).apply {
                orientation = RadioGroup.VERTICAL
                setPadding(dp(16), 0, 0, 0)
            }
            listOf(
                LauncherTheme.BY_SUN to "Selon le lever et le coucher du soleil",
                LauncherTheme.BY_HEADLIGHTS to "Selon l’allumage des phares"
            ).forEach { (value, label) ->
                triggerGroup.addView(RadioButton(this).apply {
                    id = ViewIds.next()
                    tag = value
                    text = label
                    isChecked = value == LauncherTheme.trigger(this@SettingsActivity)
                    minHeight = dp(48)
                })
            }
            content.addView(triggerGroup)
            triggerGroup.setOnCheckedChangeListener { group, checkedId ->
                val value = group.findViewById<RadioButton>(checkedId)?.tag as? String ?: return@setOnCheckedChangeListener
                displayPreferences().edit().putString(LauncherTheme.AUTO_TRIGGER, value).apply()
                if (value == LauncherTheme.BY_SUN) requestApproximateLocationIfNeeded()
                renderShortcuts(content)
            }
            content.addView(TextView(this).apply {
                text = LauncherTheme.description(this@SettingsActivity)
                setPadding(dp(16), dp(2), dp(16), dp(4))
            })
            content.addView(TextView(this).apply {
                text = "La position approximative sert uniquement au calcul local des horaires. Elle est arrondie et conservée sur cet appareil. Aucun service météo ni appel Internet n’est utilisé."
                setPadding(dp(16), 0, dp(16), dp(12))
            })
        }
    }

    private fun renderHomeRoleSettings(content: LinearLayout) {
        content.addView(TextView(this).apply {
            text = "Écran d’accueil Android"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(4))
        })
        content.addView(TextView(this).apply {
            text = "Pour afficher Blobora dès le démarrage, ouvrez le réglage Android puis choisissez « Blobora Launcher » comme application d’accueil. Le même réglage permet de revenir à l’accueil d’origine."
            setPadding(0, 0, 0, dp(6))
        })
        homeStatus = TextView(this).apply { setPadding(dp(8), 0, dp(8), dp(4)) }
        content.addView(homeStatus)
        refreshHomeStatus()
        content.addView(Button(this).apply {
            text = "Choisir l’application d’accueil"
            minHeight = dp(48)
            setOnClickListener { openHomeRoleSettings() }
        })
    }

    private fun renderStartupSettings(content: LinearLayout) {
        content.addView(TextView(this).apply {
            text = "Écran de démarrage"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(4))
        })
        val custom = StartupLogo.hasCustom(this)
        content.addView(TextView(this).apply {
            text = (if (custom) "Logo : image choisie." else "Logo : Blobora.") +
                " Vous pouvez choisir une image PNG, WebP ou JPEG, par exemple le logo de votre véhicule. Elle est copiée et conservée sur cet appareil."
            setPadding(0, 0, 0, dp(6))
        })
        LauncherJournal.last(this, LauncherJournal.STARTUP)?.let { line ->
            content.addView(TextView(this).apply {
                text = "Dernier démarrage : $line"
                setPadding(dp(8), 0, dp(8), dp(4))
            })
        }
        content.addView(Button(this).apply {
            text = "Choisir le logo de démarrage"
            minHeight = dp(48)
            setOnClickListener { pickStartupLogo() }
        })
        if (custom) content.addView(Button(this).apply {
            text = "Revenir au logo Blobora"
            minHeight = dp(48)
            setOnClickListener {
                StartupLogo.reset(this@SettingsActivity)
                renderShortcuts(content)
            }
        })
    }

    private fun pickStartupLogo() {
        val picker = Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("image/*")
            .putExtra(Intent.EXTRA_MIME_TYPES, StartupLogo.pickerTypes)
        try {
            startActivityForResult(picker, STARTUP_LOGO_REQUEST)
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Sélecteur de fichiers indisponible sur cet appareil", Toast.LENGTH_LONG).show()
        }
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        val uri = data?.data
        if (requestCode != STARTUP_LOGO_REQUEST || resultCode != RESULT_OK || uri == null) return
        kotlin.concurrent.thread(name = "startup-logo-import") {
            val imported = StartupLogo.import(applicationContext, uri)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                Toast.makeText(
                    this,
                    if (imported) "Logo enregistré. Il s’affichera au prochain démarrage." else "Image illisible ou format non accepté (PNG, WebP ou JPEG).",
                    Toast.LENGTH_LONG
                ).show()
                settingsContent?.let { renderShortcuts(it) }
            }
        }
    }

    private fun refreshHomeStatus() {
        homeStatus?.text = LauncherHomeRole.description(LauncherHomeRole.status(this))
    }

    private fun openHomeRoleSettings() {
        val opened = LauncherHomeRole.settingsIntents().any { intent ->
            try {
                startActivity(intent)
                true
            } catch (_: RuntimeException) {
                false
            }
        }
        if (!opened) Toast.makeText(
            this,
            "Réglage indisponible sur cet appareil. Appuyez sur la touche Accueil pour choisir Blobora Launcher.",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun renderHomeSettings(content: LinearLayout) {
        content.addView(TextView(this).apply {
            text = "Accueil et bibliothèque d’applications"
            tag = "launcher-customization-section"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(4))
        })
        content.addView(TextView(this).apply {
            text = "Les dispositions et le nombre de lignes sont enregistrés sur cet appareil. La bibliothèque ne répertorie que les applications qui déclarent un écran de lancement."
            setPadding(0, 0, 0, dp(8))
        })

        content.addView(TextView(this).apply {
            text = "Format de grille du bureau courant"
            textSize = 16f
        })
        val layoutGroup = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        val dashboard = LauncherDashboardPreferences.state(this)
        val currentLayout = dashboard.pages[dashboard.activePage].layout
        val layoutLabels = mapOf(
            LauncherDashboardPreferences.LEFT_LARGE to "Grand widget à gauche + quatre petits",
            LauncherDashboardPreferences.SINGLE to "Un widget plein écran",
            LauncherDashboardPreferences.TWO_LARGE to "Deux grands widgets côte à côte",
            LauncherDashboardPreferences.LEFT_STACKED_RIGHT_FOUR to "Deux zones empilées à gauche + quatre à droite",
            LauncherDashboardPreferences.FOUR_RECTANGLES to "Quatre rectangles",
            LauncherDashboardPreferences.EQUAL to "Huit zones égales"
        )
        LauncherDashboardPreferences.layouts.forEach { value ->
            val label = layoutLabels[value] ?: value
            layoutGroup.addView(RadioButton(this).apply {
                id = ViewIds.next()
                tag = value
                text = label
                isChecked = value == currentLayout
                minHeight = dp(48)
            })
        }
        content.addView(layoutGroup)
        layoutGroup.setOnCheckedChangeListener { group, checkedId ->
            val value = group.findViewById<RadioButton>(checkedId)?.tag as? String ?: return@setOnCheckedChangeListener
            LauncherDashboardPreferences.setLayout(this, value)
        }

        content.addView(TextView(this).apply {
            text = "Lignes de la bibliothèque"
            textSize = 16f
            setPadding(0, dp(12), 0, dp(2))
        })
        val rowGroup = RadioGroup(this).apply { orientation = RadioGroup.HORIZONTAL }
        (2..5).forEach { rows ->
            rowGroup.addView(RadioButton(this).apply {
                id = ViewIds.next()
                tag = rows
                text = rows.toString()
                contentDescription = "$rows lignes"
                isChecked = rows == LauncherHomePreferences.appRows(this@SettingsActivity)
                minWidth = dp(52)
                minHeight = dp(48)
            })
        }
        content.addView(rowGroup)
        rowGroup.setOnCheckedChangeListener { group, checkedId ->
            val rows = group.findViewById<RadioButton>(checkedId)?.tag as? Int ?: return@setOnCheckedChangeListener
            LauncherHomePreferences.setAppRows(this, rows)
        }
    }

    private fun renderGearAdviceSettings(content: LinearLayout) {
        content.addView(TextView(this).apply {
            text = "Conseil de rapport"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(4))
        })
        content.addView(TextView(this).apply {
            text = "Aide facultative et consultative. Elle ne commande jamais le véhicule et ne doit pas être utilisée comme consigne de conduite."
            setPadding(0, 0, 0, dp(6))
        })
        val status = TextView(this)
        val checkbox = CheckBox(this).apply {
            text = "Activer le widget consultatif"
            contentDescription = "Activer le widget consultatif de changement de rapport"
            minHeight = dp(48)
            isChecked = LauncherGearAdvicePreferences.enabled(this@SettingsActivity)
            setOnCheckedChangeListener { _, checked ->
                LauncherGearAdvicePreferences.setEnabled(this@SettingsActivity, checked)
                status.text = gearAdviceStatusText(checked)
            }
        }
        content.addView(checkbox)
        status.text = gearAdviceStatusText(checkbox.isChecked)
        status.setPadding(dp(8), 0, dp(8), dp(4))
        content.addView(status)
    }

    private fun gearAdviceStatusText(enabled: Boolean): String = if (enabled) {
        "État : indisponible. Aucune source véhicule qualifiée n’est connectée ; aucun rapport n’est estimé."
    } else {
        "État : désactivé. L’activation ne crée pas de source de données ; sans signaux valides, frais et cohérents, aucun conseil n’est affiché."
    }

    private fun requestApproximateLocationIfNeeded() {
        if (Build.VERSION.SDK_INT < 23) {
            LauncherTheme.rememberLastLocation(this)
            return
        }
        if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            LauncherTheme.rememberLastLocation(this)
        } else {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION), LOCATION_PERMISSION_REQUEST)
        }
    }

    private fun displayPreferences() = getSharedPreferences(LauncherTheme.PREFS, MODE_PRIVATE)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun shortcutLabel(id: String): String = when (id) {
        LauncherShortcuts.DIAGNOSTIC -> "Info autoradio"
        LauncherShortcuts.LAUNCHER_SETTINGS -> "Paramètres du Launcher"
        else -> "Paramètres Android"
    }

    private fun openShortcut(id: String) {
        when (id) {
            LauncherShortcuts.DIAGNOSTIC -> startSafely(DiagnosticActivity.intent(this, LauncherTheme.isLight(this)))
            LauncherShortcuts.LAUNCHER_SETTINGS -> finish()
            LauncherShortcuts.ANDROID_SETTINGS -> startSafely(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun startSafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (_: RuntimeException) {
            Toast.makeText(this, "Écran indisponible sur cet appareil", Toast.LENGTH_LONG).show()
        }
    }

    private object ViewIds {
        private var value = 10_000
        fun next(): Int = value++
    }

    companion object {
        private const val LOCATION_PERMISSION_REQUEST = 14
        private const val STARTUP_LOGO_REQUEST = 19
    }
}
