package org.blobora.automotive.launcher.headunit

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.Spinner

/** « Ordinateur de bord depuis l’application véhicule »: choose, capture, confirm. */
class VehicleAppActivity : LearningScreen() {
    private val likely = Regex("can|car|vehicle|syu|\\btw\\b|\\bts\\b|hcn|obd|trip", RegexOption.IGNORE_CASE)
    private var showAll = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepare("Ordinateur de bord de l’application véhicule")
    }

    override fun onResume() {
        super.onResume()
        val captured = VehicleAppService.lastCapture
        if (captured != null) confirm(captured) else introduce()
    }

    private fun introduce(message: String? = null) {
        content.removeAllViews()
        message?.let { content.addView(style.text(it, 18f, style.accent), style.spaced()) }
        content.addView(style.text("Si votre autoradio a une application qui affiche l’ordinateur de bord, montrez une fois au Launcher comment y aller. Il relira ensuite ces valeurs lui-même. Comptez deux minutes.", 18f))
        if (Build.VERSION.SDK_INT < 24) {
            content.addView(style.text("Cet apprentissage demande Android 7 ou plus récent. Utilisez « Ordinateur de bord sans application ».", 16f, style.alert), style.spaced(16))
            return
        }
        VehicleAppProfile.load(this)?.let(::showKnown)
        if (!VehicleAppService.enabled(this)) {
            content.addView(style.text("Android doit d’abord autoriser la lecture de l’écran. Dans les réglages d’accessibilité, activez « Blobora — application véhicule ». Seule l’application que vous choisissez est lue ; rien n’est envoyé.", 16f), style.spaced(16))
            content.addView(style.button("Ouvrir les réglages d’accessibilité", true) {
                try {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                } catch (_: ActivityNotFoundException) {
                    introduce("Cet autoradio n’a pas de réglages d’accessibilité.")
                }
            }, style.spaced(12))
            return
        }
        content.addView(style.text("Choisissez l’application", 20f), style.spaced(20))
        content.addView(style.text("Vos gestes seront rejoués à chaque lecture : ouvrez seulement des pages, ne touchez aucun bouton qui commande la voiture.", 16f, style.alert), style.spaced())
        val all = packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .filter { it.activityInfo.packageName != packageName }
            .map { it.activityInfo.packageName to it.loadLabel(packageManager).toString() }.distinctBy { it.first }.sortedBy { it.second.lowercase() }
        val (probable, others) = all.partition { likely.containsMatchIn(it.first) || it.second.contains("véhicule", true) || it.second.contains("voiture", true) }
        (if (showAll) probable + others else probable).forEach { (name, label) ->
            content.addView(style.button(if (name to label in probable) "$label   ·   Probable" else label) { capture(name, label) }, style.spaced())
        }
        if (probable.isEmpty() && !showAll) content.addView(style.text("Aucune application véhicule reconnue.", 16f, style.muted), style.spaced())
        if (!showAll) content.addView(style.button("Voir toutes les applications") { showAll = true; introduce() }, style.spaced())
    }

    private fun shown(value: ScreenValue) = java.text.DecimalFormat("0.##", java.text.DecimalFormatSymbols(java.util.Locale.FRANCE)).format(value.value)

    private fun showKnown(profile: VehicleAppProfile) {
        content.addView(style.text("Appris : ${profile.label}, ${profile.fields.size} valeur(s).", 18f), style.spaced(16))
        content.addView(CheckBox(this).apply {
            text = "Relire au démarrage et toutes les 15 minutes, quand le Launcher est affiché"
            textSize = 16f
            setTextColor(style.ink)
            minHeight = style.dp(56)
            isChecked = VehicleAppProfile.automatic(this@VehicleAppActivity)
            setOnCheckedChangeListener { _, on -> VehicleAppProfile.setAutomatic(this@VehicleAppActivity, on) }
        })
        content.addView(style.row().apply {
            addView(style.button("Lire maintenant", true) {
                if (VehicleAppService.instance?.readNow() != true) introduce("La lecture n’a pas pu démarrer. Vérifiez l’autorisation d’accessibilité.")
            }, style.share())
            addView(style.button("Oublier") {
                VehicleAppProfile.forget(this@VehicleAppActivity)
                HeadUnitMonitor.store.forget(HeadUnitSource.VEHICLE_APP)
                introduce()
            }, style.share(12))
        }, style.spaced())
    }

    private fun capture(name: String, label: String) {
        if (moving()) return introduce("La voiture roule. Arrêtez-vous avant de commencer.")
        if (VehicleAppService.instance?.startCapture(name, label) != true) introduce("La capture n’a pas pu démarrer. Désactivez puis réactivez l’autorisation d’accessibilité.")
    }

    /** The user confirms or corrects the meaning of every value before anything is kept. */
    private fun confirm(captured: VehicleAppService.Captured) {
        content.removeAllViews()
        content.addView(style.text("Vérifiez ce que le Launcher a compris. Corrigez ou ignorez ce qui est faux.", 18f))
        val meanings = VehicleSignal.values().filter { !it.isSwitch }
        val choices = ArrayList<Triple<Int, ScreenValue, Spinner>>()
        val taken = HashSet<VehicleSignal>()
        captured.pages.forEachIndexed { page, values ->
            values.forEach { value ->
                val spinner = Spinner(this).apply {
                    adapter = ArrayAdapter(this@VehicleAppActivity, android.R.layout.simple_spinner_dropdown_item,
                        listOf("Ignorer") + meanings.map { "${it.label} (${it.unit})" })
                    setBackgroundColor(android.graphics.Color.WHITE)
                    minimumHeight = style.dp(56)
                    contentDescription = "Signification de ${shown(value)} ${value.unit}"
                    val guess = ScreenReader.guess(value)?.takeIf(taken::add)
                    setSelection(if (guess == null) 0 else meanings.indexOf(guess) + 1)
                }
                choices += Triple(page, value, spinner)
                content.addView(style.row().apply {
                    background = style.card()
                    setPadding(style.dp(16), style.dp(8), style.dp(16), style.dp(8))
                    addView(style.column().apply {
                        addView(style.text("${shown(value)} ${value.unit}", 20f))
                        addView(style.text(value.label.ifEmpty { "Sans libellé" }, 14f, style.muted))
                    }, style.share())
                    addView(spinner, style.share(12))
                }, style.spaced())
            }
        }
        val warning = style.text("", 16f, style.alert).apply { visibility = View.GONE }
        content.addView(warning, style.spaced())
        content.addView(style.row().apply {
            addView(style.button("Enregistrer", true) {
                val fields = choices.filter { it.third.selectedItemPosition > 0 }.map { (page, value, spinner) ->
                    ScreenField(meanings[spinner.selectedItemPosition - 1], page, value.label, value.id, value.order, value.unit)
                }
                val twice = fields.groupBy { it.signal }.filterValues { it.size > 1 }.keys
                val wrong = fields.filter { !ScreenReader.compatible(it.signal, it.unit) }
                val lost = fields.filter { ScreenReader.find(it, captured.pages[it.page]) == null }
                val problem = when {
                    fields.isEmpty() -> "Gardez au moins une valeur."
                    wrong.isNotEmpty() -> "L’unité ne correspond pas : ${wrong.joinToString(", ") { it.signal.label }}."
                    lost.isNotEmpty() -> "Impossible à distinguer d’une autre valeur de la page, à ignorer : ${lost.joinToString(", ") { it.signal.label }}."
                    twice.isNotEmpty() -> "Choisie deux fois : ${twice.joinToString(", ") { it.label }}."
                    !VehicleAppProfile(captured.packageName, captured.label, captured.steps, fields).save(this@VehicleAppActivity) -> "L’enregistrement a échoué. Vérifiez l’espace libre."
                    else -> null
                }
                if (problem != null) {
                    warning.text = problem
                    warning.visibility = View.VISIBLE
                } else {
                    VehicleAppService.lastCapture = null
                    val now = fields.mapNotNull { field ->
                        ScreenReader.find(field, captured.pages[field.page])?.let { field.signal to it }
                    }.toMap()
                    HeadUnitMonitor.publish(now, HeadUnitSource.VEHICLE_APP)
                    introduce("Enregistré. Les valeurs s’affichent sur l’accueil.")
                }
            }, style.share())
            addView(style.button("Abandonner") { VehicleAppService.lastCapture = null; introduce() }, style.share(12))
        }, style.spaced(20))
    }
}
