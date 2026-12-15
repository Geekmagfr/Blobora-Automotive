package org.blobora.automotive.launcher.headunit

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.Gravity
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.blobora.automotive.launcher.LauncherTheme
import java.util.Locale

/** Frame shared by the learning screens: title, scrollable content, screen kept on. */
abstract class LearningScreen : Activity() {
    internal lateinit var style: VehicleStyle
    internal lateinit var content: LinearLayout

    protected fun prepare(title: String) {
        style = VehicleStyle(this)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        content = style.column()
        val page = style.column().apply {
            setPadding(style.dp(24), style.dp(20), style.dp(24), style.dp(24))
            addView(style.row().apply {
                addView(style.text(title, 26f), style.share())
                addView(style.button("Fermer") { finish() })
            })
            addView(content, style.spaced(12))
        }
        val scroll = ScrollView(this).apply {
            setBackgroundColor(LauncherTheme.background(style.light))
            isFillViewport = true
            addView(page)
        }
        setContentView(scroll)
        if (Build.VERSION.SDK_INT >= 35) scroll.setOnApplyWindowInsetsListener { view, insets ->
            val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime())
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
    }

    /** Learning is for a parked car. An unknown speed is not a proof that it moves. */
    protected fun moving(): Boolean = (HeadUnitMonitor.reading(VehicleSignal.SPEED)?.value ?: 0.0) > 3.0
}

/** « Apprendre ma voiture »: the user opens and closes each door, the Launcher finds the matching values. */
class DoorLearningActivity : LearningScreen() {
    private val handler = Handler(Looper.getMainLooper())
    private var learning: GuidedLearning? = null
    private val expander = RawExpander()
    private var instruction: TextView? = null
    private var help: TextView? = null
    private var progress: TextView? = null

    private val sink = object : RawSink {
        override fun text(key: String, value: String) { handler.post { learning?.observe(RawAddress(key), value, HeadUnitMonitor.now()) } }
        override fun message(key: String, data: ByteArray) {
            handler.post {
                val current = learning ?: return@post
                expander.expand(key, data).forEach { address -> address.read(data)?.let { current.observe(address, it, HeadUnitMonitor.now()) } }
            }
        }
    }

    private val clock = object : Runnable {
        override fun run() {
            val current = learning ?: return
            current.tick(HeadUnitMonitor.now())
            if (current.phase == GuidedLearning.Phase.DONE) showResult(current) else {
                showStep(current)
                handler.postDelayed(this, 250L)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepare("Apprendre ma voiture")
        showIntroduction()
    }

    override fun onStop() {
        // Values would be missed in the background: a learning in progress is abandoned, nothing is saved.
        if (learning != null && learning?.phase != GuidedLearning.Phase.DONE) {
            halt()
            showIntroduction()
        }
        super.onStop()
    }

    override fun onDestroy() {
        halt()
        super.onDestroy()
    }

    private fun halt() {
        HeadUnitMonitor.removeSink(sink)
        handler.removeCallbacks(clock)
        learning = null
    }

    private fun showIntroduction(warning: String? = null) {
        content.removeAllViews()
        warning?.let { content.addView(style.text(it, 18f, style.alert)) }
        content.addView(style.text("Ouvrez puis refermez chaque porte quand l’écran vous le demande. Le Launcher repère ce qui change dans l’autoradio. Comptez trois minutes.", 18f), style.spaced())
        content.addView(style.text("Voiture à l’arrêt, frein à main serré, contact mis. Commencez toutes portes fermées et feux éteints.", 16f, style.muted), style.spaced(12))
        if (!HeadUnitMonitor.enabled(this)) {
            content.addView(style.text("La lecture des données de l’autoradio est coupée. Réactivez-la dans « Mon véhicule ».", 16f, style.alert), style.spaced(16))
            return
        }
        content.addView(style.text("Combien de portes a votre voiture ?", 18f), style.spaced(20))
        content.addView(style.row().apply {
            addView(style.button("3 portes", true) { start(rearDoors = false) }, style.share())
            addView(style.button("5 portes", true) { start(rearDoors = true) }, style.share(12))
        }, style.spaced())
        if (HeadUnitMonitor.profile(this).switches.isNotEmpty()) content.addView(style.button("Oublier ce qui a été appris") {
            HeadUnitMonitor.useProfile(this, HeadUnitMonitor.profile(this).withSwitches(emptyList()))
            showIntroduction()
        }, style.spaced(20))
    }

    private fun start(rearDoors: Boolean) {
        if (moving()) return showIntroduction("La voiture roule. Arrêtez-vous avant de commencer.")
        val steps = VehicleSignal.openings.filter { rearDoors || (it != VehicleSignal.DOOR_REAR_LEFT && it != VehicleSignal.DOOR_REAR_RIGHT) } +
            VehicleSignal.REVERSE + VehicleSignal.LIGHTS
        halt()
        learning = GuidedLearning(steps, HeadUnitMonitor.now())
        HeadUnitMonitor.addSink(sink)
        content.removeAllViews()
        progress = style.text("", 16f, style.muted).also { content.addView(it) }
        instruction = style.text("", 30f).apply { accessibilityLiveRegion = TextView.ACCESSIBILITY_LIVE_REGION_POLITE }
            .also { content.addView(it, style.spaced(16)) }
        help = style.text("", 16f, style.muted).also { content.addView(it, style.spaced()) }
        content.addView(style.row().apply {
            addView(style.button("C’est fait", true) { learning?.confirm(HeadUnitMonitor.now()) }, style.share())
            addView(style.button("Passer") { learning?.skip(HeadUnitMonitor.now()) }, style.share(12))
            addView(style.button("Arrêter") { halt(); showIntroduction() }, style.share(12))
        }, style.spaced(28))
        handler.post(clock)
    }

    private fun showStep(current: GuidedLearning) {
        val now = HeadUnitMonitor.now()
        val signal = current.step
        set(progress, "Étape ${current.stepIndex + 1} sur ${current.steps.size}   " + current.steps.mapIndexed { index, step ->
            if (step in current.recognised) "✓" else if (index < current.stepIndex) "–" else if (index == current.stepIndex) "●" else "○"
        }.joinToString(" "))
        if (current.phase == GuidedLearning.Phase.REST || signal == null) {
            set(instruction, "Ne touchez à rien")
            set(help, "Observation au repos : encore ${(current.restRemaining(now) + 999) / 1000} s.")
            return
        }
        val opening = current.phase == GuidedLearning.Phase.ON
        set(instruction, when (signal) {
            VehicleSignal.REVERSE -> if (opening) "Passez la marche arrière" else "Revenez au point mort"
            VehicleSignal.LIGHTS -> if (opening) "Allumez les feux de croisement" else "Éteignez les feux"
            else -> (if (opening) "Ouvrez " else "Refermez ") + place(signal)
        })
        set(help, when {
            current.needsHint(now) -> "Rien n’a été repéré. Si c’est déjà fait, touchez « C’est fait ». Si votre voiture n’a pas cet élément, touchez « Passer »."
            signal == VehicleSignal.REVERSE && opening -> "Pied sur le frein, moteur arrêté. Si la caméra de recul s’affiche, l’apprentissage est abandonné : recommencez en passant cette étape."
            else -> "L’écran avance seul dès que le changement est repéré."
        })
    }

    private fun place(signal: VehicleSignal) = when (signal) {
        VehicleSignal.TAILGATE -> "le coffre"
        VehicleSignal.HOOD -> "le capot"
        else -> "la " + signal.label.lowercase(Locale.FRANCE)
    }

    private fun set(view: TextView?, text: String) { if (view?.text?.toString() != text) view?.text = text }

    private fun showResult(current: GuidedLearning) {
        val rules = current.rules()
        val learned = rules.map { it.signal }
        HeadUnitMonitor.removeSink(sink)
        content.removeAllViews()
        content.addView(style.text(if (rules.isEmpty()) "Rien n’a été reconnu" else "${rules.size} élément(s) sur ${current.steps.size} reconnu(s)", 26f))
        current.steps.forEach { step ->
            content.addView(style.text((if (step in learned) "✓  " else "–  ") + step.label + if (step in learned) "" else " : non reconnu", 18f, if (step in learned) style.ink else style.muted), style.spaced())
        }
        if (rules.isEmpty()) content.addView(style.text("L’autoradio ne publie peut-être pas l’état des portes, ou le boîtier CAN n’est pas réglé sur votre voiture. Vérifiez d’abord que l’autoradio affiche lui-même les portes ouvertes.", 16f, style.muted), style.spaced(16))
        content.addView(style.row().apply {
            if (rules.isNotEmpty()) addView(style.button("Enregistrer", true) {
                val before = HeadUnitMonitor.profile(this@DoorLearningActivity)
                // A partial learning completes the former one.
                val kept = before.switches.filter { it.signal !in learned }
                if (HeadUnitMonitor.useProfile(this@DoorLearningActivity, before.withSwitches(kept + rules))) finish()
                else showIntroduction("L’enregistrement a échoué. Vérifiez l’espace libre de l’autoradio.")
            }, style.share())
            addView(style.button("Recommencer") { halt(); showIntroduction() }, style.share(if (rules.isEmpty()) 0 else 12))
        }, style.spaced(24))
    }
}

/** « Ordinateur de bord sans application »: the user copies the dashboard, the Launcher finds the same numbers. */
class TripComputerActivity : LearningScreen() {
    private val fields = LinkedHashMap<VehicleSignal, EditText>()
    private val states = HashMap<VehicleSignal, TextView>()
    private var message: TextView? = null
    private val vehicleName = Regex("(?:^|[._/:])(?:can|canbus|car|cem|vehicle|mcu|obd|trip|fuel|outtemp|mileage|odometer|battery_volt)", RegexOption.IGNORE_CASE)
    private val sink = object : RawSink {
        override fun text(key: String, value: String) = Unit
        override fun message(key: String, data: ByteArray) = Unit
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prepare("Ordinateur de bord sans application")
        content.addView(style.text("Recopiez ce qu’affiche le tableau de bord. Le Launcher cherche ces nombres parmi les données de l’autoradio. Laissez vide ce que vous ne voyez pas.", 18f))
        content.addView(style.text("Voiture à l’arrêt, contact mis. Une valeur « probable » n’est affichée sur l’accueil qu’après un second relevé, fait quand elle a changé : par exemple après un trajet.", 16f, style.muted), style.spaced())
        ValueFinder.signals.forEach { signal ->
            val field = EditText(this).apply {
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
                // The numeric keyboard of some units only offers one of the two separators.
                keyListener = android.text.method.DigitsKeyListener.getInstance("0123456789.,-")
                textSize = 20f
                minHeight = style.dp(56)
                gravity = Gravity.END
                setTextColor(style.ink)
                contentDescription = "${signal.label}, en ${signal.unit}"
            }
            fields[signal] = field
            val state = style.text("", 14f, style.muted)
            states[signal] = state
            content.addView(style.row().apply {
                background = style.card()
                setPadding(style.dp(16), style.dp(6), style.dp(16), style.dp(6))
                addView(style.column().apply {
                    addView(style.text(signal.label, 18f))
                    addView(state)
                }, style.share())
                addView(field, LinearLayout.LayoutParams(style.dp(150), LinearLayout.LayoutParams.WRAP_CONTENT))
                addView(style.text("  ${signal.unit}", 16f, style.muted), LinearLayout.LayoutParams(style.dp(90), LinearLayout.LayoutParams.WRAP_CONTENT))
            }, style.spaced())
        }
        message = style.text("", 16f).apply { accessibilityLiveRegion = TextView.ACCESSIBILITY_LIVE_REGION_POLITE }.also { content.addView(it, style.spaced(16)) }
        content.addView(style.row().apply {
            addView(style.button("Chercher", true) { search() }, style.share())
            addView(style.button("Oublier les relevés") {
                HeadUnitMonitor.useProfile(this@TripComputerActivity, HeadUnitMonitor.profile(this@TripComputerActivity).withValues(emptyMap()))
                message?.text = "Relevés oubliés."
                showStates()
            }, style.share(12))
        }, style.spaced())
        showStates()
    }

    override fun onStart() {
        super.onStart()
        HeadUnitMonitor.addSink(sink) // asks for the full sampling while the screen is open
    }

    override fun onStop() {
        HeadUnitMonitor.removeSink(sink)
        super.onStop()
    }

    private fun search() {
        if (moving()) { message?.text = "La voiture roule. Arrêtez-vous avant de faire un relevé."; return }
        val typed = fields.mapNotNull { (signal, field) ->
            field.text.toString().trim().takeIf { it.isNotEmpty() }?.let { signal to it.replace(',', '.').toDoubleOrNull() }
        }
        val wrong = typed.filter { (signal, value) -> value == null || !signal.accepts(value) }
        if (wrong.isNotEmpty()) { message?.text = "Valeur à corriger : ${wrong.joinToString(", ") { it.first.label }}."; return }
        if (typed.isEmpty()) { message?.text = "Saisissez au moins une valeur."; return }
        val profile = HeadUnitMonitor.profile(this)
        // Every unit has hundreds of properties: only those that name the vehicle count as something read.
        val texts = HeadUnitMonitor.texts().filterKeys { it.startsWith("B:") || it.startsWith("T:") || vehicleName.containsMatchIn(it) }
        val messages = HeadUnitMonitor.messages()
        val results = LinkedHashMap(profile.values)
        typed.forEach { (signal, value) -> results[signal] = ValueFinder.search(signal, value!!, texts, messages, profile.values[signal]) }
        val saved = HeadUnitMonitor.useProfile(this, profile.withValues(results))
        val shown = typed.count { results[it.first]?.state == ValueState.FOUND }
        message?.text = if (!saved) "L’enregistrement a échoué. Vérifiez l’espace libre de l’autoradio." else
            "$shown valeur(s) trouvée(s) sur ${typed.size}. " + if (shown < typed.size) "Refaites un relevé quand les autres auront changé." else "Elles s’affichent sur l’accueil."
        fields.values.forEach { it.setText("") }
        showStates()
    }

    private fun showStates() {
        val known = HeadUnitMonitor.profile(this).values
        states.forEach { (signal, view) ->
            view.text = when (known[signal]?.state) {
                null -> "Pas encore cherché"
                ValueState.FOUND -> "Trouvé"
                ValueState.PROBABLE -> "Probable : refaites un relevé avec une autre valeur"
                ValueState.NOTHING_READ -> "À confirmer : l’autoradio n’a rien publié"
                ValueState.NOT_FOUND -> "Introuvable dans les données de l’autoradio"
            }
        }
    }
}
