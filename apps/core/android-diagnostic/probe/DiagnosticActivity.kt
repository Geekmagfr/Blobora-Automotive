package org.blobora.automotive.diagnostic

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.net.Uri
import java.io.File
import java.util.UUID
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

/** Standalone qualification UI; no network, identifiers or vehicle permissions. */
class DiagnosticActivity : Activity() {
    companion object {
        private const val EXTRA_LIGHT = "org.blobora.automotive.diagnostic.light"
        /** Launcher resolves its own offline theme; standalone qualification defaults to dark. */
        fun intent(context: Context, light: Boolean): Intent =
            Intent(context, DiagnosticActivity::class.java).putExtra(EXTRA_LIGHT, light)
    }

    // Same palette and rounded surfaces as launcher/ui/index.html; no WebView or new dependency.
    private val light: Boolean get() = intent.getBooleanExtra(EXTRA_LIGHT, false)
    private val ink: Int get() = Color.parseColor(if (light) "#172633" else "#F7FAFB")
    private val muted: Int get() = Color.parseColor(if (light) "#506575" else "#C1CCD3")
    private val line: Int get() = Color.parseColor(if (light) "#380E1F2D" else "#38FFFFFF")
    private val panel: Int get() = Color.parseColor(if (light) "#F9FCFD" else "#0A131E")
    private val accent: Int get() = Color.parseColor("#55C8FA")
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
    private fun surface(fill: Int, radius: Int, border: Int = line): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill); cornerRadius = dp(radius).toFloat(); setStroke(dp(1), border)
        }
    private fun control(primary: Boolean = false): StateListDrawable {
        val normal = if (primary) Color.parseColor(if (light) "#D5F1FC" else "#234E64")
            else Color.parseColor(if (light) "#E5EDF1" else "#202A35")
        return StateListDrawable().apply {
            addState(intArrayOf(-android.R.attr.state_enabled), surface(panel, 13))
            addState(intArrayOf(android.R.attr.state_pressed), surface(normal, 13, accent))
            addState(intArrayOf(android.R.attr.state_focused), surface(normal, 13, accent))
            addState(intArrayOf(), surface(normal, 13, if (primary) accent else line))
        }
    }
    private fun styleButton(button: Button, primary: Boolean = false) = button.apply {
        setAllCaps(false)
        textSize = 15f
        setTextColor(ColorStateList(arrayOf(intArrayOf(-android.R.attr.state_enabled), intArrayOf()), intArrayOf(muted, ink)))
        background = control(primary)
        minHeight = dp(48)
        minimumHeight = dp(48)
        setPadding(dp(12), dp(8), dp(12), dp(8))
        gravity = Gravity.CENTER
    }
    private fun gapParams(): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dp(8)
        }

    private lateinit var declared: EditText
    private lateinit var result: TextView
    private var report: JSONObject? = null
    private var pendingExport: String? = null
    private var pendingCapture: String? = null
    private var email: String? = null
    private lateinit var contact: TextView
    private lateinit var mailButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.setBackgroundDrawable(ColorDrawable(panel))
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                if (light) intArrayOf(Color.parseColor("#DCEAF0"), Color.parseColor("#839BAB"), Color.parseColor("#506576"))
                else intArrayOf(Color.parseColor("#10243A"), Color.parseColor("#30495C"), Color.parseColor("#111A26")))
            setPadding(dp(10), dp(10), dp(10), dp(10))
            clipToPadding = false
        }
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = surface(panel, 22)
            isFocusableInTouchMode = true
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }
        scroll.addView(layout, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        setContentView(scroll)
        layout.requestFocus()
        // Android 15+ enforces edge-to-edge for this target; keep controls clear of bars and cutouts.
        if (Build.VERSION.SDK_INT >= 35) {
            scroll.setOnApplyWindowInsetsListener { view, insets ->
                val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime())
                view.setPadding(safe.left + dp(10), safe.top + dp(10), safe.right + dp(10), safe.bottom + dp(10))
                insets
            }
            scroll.requestApplyInsets()
        }
        fun text(value: String, size: Float = 16f) = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(if (size >= 20f) ink else muted)
            if (size >= 20f) typeface = Typeface.DEFAULT_BOLD
            setLineSpacing(dp(2).toFloat(), 1f)
            layout.addView(this, gapParams())
        }
        fun section(value: String) {
            layout.addView(View(this).apply { setBackgroundColor(line) },
                LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)).apply {
                    topMargin = dp(8); bottomMargin = dp(12)
                })
            text(value, 20f)
        }
        fun button(label: String, primary: Boolean = false, action: () -> Unit): Button =
            styleButton(Button(this), primary).apply {
                text = label; setOnClickListener { action() }; layout.addView(this, gapParams())
            }
        fun pair(first: String, firstAction: () -> Unit, second: String, secondAction: () -> Unit): Pair<Button, Button> {
            // Narrow portrait devices stack actions; head units retain two columns.
            val wide = resources.configuration.screenWidthDp >= 480
            val row = LinearLayout(this).apply {
                orientation = if (wide) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            }
            layout.addView(row, gapParams())
            fun cell(label: String, action: () -> Unit, firstCell: Boolean) = styleButton(Button(this)).apply {
                text = label
                setOnClickListener { action() }
                val params = if (wide) LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    else LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                if (firstCell) { if (wide) params.rightMargin = dp(8) else params.bottomMargin = dp(8) }
                row.addView(this, params)
            }
            return Pair(cell(first, firstAction, true), cell(second, secondAction, false))
        }
        text("Blobora Diagnostic", 26f)
        text("Qualification Android — autoradio, smartphone ou Blobbox ; aucune connexion véhicule.")
        text("1. Consultez la version Android dans les paramètres, puis saisissez exactement la valeur affichée (facultatif).")
        button("Ouvrir les paramètres Android") {
            try { startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)) }
            catch (_: RuntimeException) {
                try { startActivity(Intent(Settings.ACTION_SETTINGS)) }
                catch (_: RuntimeException) { toast("Paramètres indisponibles") }
            }
        }
        declared = EditText(this).apply {
            hint = "Version affichée, ex. 13"
            isSingleLine = true
            setTextColor(ink)
            setHintTextColor(muted)
            background = control()
            minHeight = dp(48)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setText(savedInstanceState?.getString("declared") ?: "")
            layout.addView(this, gapParams())
        }
        button("Lancer le diagnostic", primary = true) { refresh() }
        section("Configuration privée")
        contact = text("")
        email = savedInstanceState?.getString("email")
        pair("Importer info-perso.json", { importPersonal() }, "Effacer", { email = null; showContact() })
        section("Rapport et partage")
        mailButton = pair("Exporter JSON", { refresh(); exportReport() }, "Envoyer par mail", { sendMail() }).second
        pair("Capturer écran", { captureScreen() }, "Partager JSON", { refresh(); shareReport(null) })
        showContact()
        button("Copier le rapport JSON") {
            refresh()
            (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(
                ClipData.newPlainText("Blobora diagnostic", report.toString()))
            toast("Rapport copié")
        }
        section("2. Résultats")
        result = text("").apply { setTextColor(ink); background = surface(if (light) Color.parseColor("#E5EDF1") else Color.parseColor("#202A35"), 13); setPadding(dp(12), dp(12), dp(12), dp(12)); setTextIsSelectable(true) }
        pendingExport = savedInstanceState?.getString("pendingExport")
        pendingCapture = savedInstanceState?.getString("pendingCapture")
        refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("declared", declared.text.toString())
        outState.putString("pendingExport", pendingExport)
        outState.putString("pendingCapture", pendingCapture)
        outState.putString("email", email)
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    private fun refresh() {
        val core = AndroidDiagnostic.collect(this, declared.text.toString())
        val caps = core.getJSONObject("capabilities")
        val sdk = caps.getJSONObject("sdk").optInt("value", -1)
        val probes = ApiProbes.run()
        val conflicts = JSONArray()
        for (i in 0 until probes.length()) {
            val p = probes.getJSONObject(i)
            val introduced = p.getInt("introducedApi")
            if (sdk > 0 && ((p.getString("status") == "success" && introduced > sdk) ||
                (p.getString("status") == "missing" && introduced <= sdk))) conflicts.put(p.getString("name"))
        }
        val sdkRelease = when(sdk) {
            19 -> "4.4"; 20 -> "4.4W"; 21 -> "5.0"; 22 -> "5.1"; 23 -> "6.0"; 24 -> "7.0"; 25 -> "7.1"
            26 -> "8.0"; 27 -> "8.1"; 28 -> "9"; 29 -> "10"; 30 -> "11"; 31,32 -> "12"; 33 -> "13"
            34 -> "14"; 35 -> "15"; 36 -> "16"; 37 -> "17"; else -> null
        }
        val buildRelease = caps.getJSONObject("release").optString("value", "")
        fun matches(value: String, family: String): Boolean = value == family || value.startsWith(family + ".")
        val entered = declared.text.toString().trim()
        val sdkReleaseConsistency = if (sdkRelease == null || buildRelease.isBlank() || buildRelease == "null") "unknown"
            else if (matches(buildRelease,sdkRelease)) "consistent" else "inconsistent"
        val displayedSdkConsistency = if (sdkRelease == null || entered.isBlank()) "unknown"
            else if (matches(entered,sdkRelease)) "consistent" else "inconsistent"
        report = JSONObject().put("probeVersion",1).put("diagnostic",core)
            .put("sdkExpectedRelease",sdkRelease ?: JSONObject.NULL)
            .put("sdkReleaseConsistency",sdkReleaseConsistency)
            .put("displayedSdkConsistency",displayedSdkConsistency)
            .put("apiProbes",probes).put("apiSdkConflicts",conflicts)
        val names = linkedMapOf("sdk" to "SDK/API annoncé", "release" to "Version système RELEASE",
            "manufacturer" to "Fabricant", "model" to "Modèle", "hardware" to "Matériel", "board" to "Carte",
            "abis" to "ABI", "ramBytes" to "RAM accessible (octets)", "storageBytes" to "Stockage applicatif (octets)",
            "widthPx" to "Largeur (px)", "heightPx" to "Hauteur (px)", "densityDpi" to "Densité (dpi)",
            "webViewVersion" to "WebView", "glEsVersion" to "OpenGL ES")
        fun status(s:String) = when(s) { "consistent" -> "cohérent"; "inconsistent" -> "incohérence"; else -> "inconnu" }
        result.text = buildString {
            append("Version saisie : ").append(if(entered.isBlank()) "non renseignée" else entered).append('\n')
            append("Version attendue d'après SDK : ").append(sdkRelease ?: "inconnue").append('\n')
            append("Saisie / RELEASE : ").append(status(core.getString("releaseConsistency"))).append('\n')
            append("Saisie / SDK : ").append(status(displayedSdkConsistency)).append('\n')
            append("RELEASE / SDK : ").append(status(sdkReleaseConsistency)).append("\n\n")
            for ((key,label) in names) {
                val field = caps.getJSONObject(key)
                append(label).append(" : ").append(if (field.isNull("value")) "indisponible" else field.get("value")).append('\n')
                append("  Nature : ").append(when(field.optString("status")) {
                    "reported" -> "déclarée par le système"
                    "observed" -> "observée via API"
                    else -> "inconnue"
                }).append(" · ").append(field.optString("method"))
                    .append(" · confiance : ").append(field.optString("confidence")).append('\n')
            }
            append("\nTests d'API (exécution réelle, sans action matérielle)\n")
            for (i in 0 until probes.length()) {
                val p=probes.getJSONObject(i)
                append("API ").append(p.getInt("introducedApi")).append(" — ").append(p.getString("name"))
                    .append(" : ").append(when(p.getString("status")) {"success" -> "réussi"; "missing" -> "absent"; else -> "erreur"}).append('\n')
            }
            append("Contradictions API / SDK : ").append(conflicts.length()).append("\n\n")
            append("Les métadonnées peuvent être modifiées par le firmware. Les sondes vérifient des capacités, pas une version exacte ni une certification de compatibilité.")
        }
    }

    private fun showContact() {
        contact.text = email?.let { "Destinataire : " + it } ?: "Aucun destinataire importé"
        mailButton.isEnabled = email != null
    }

    private fun importPersonal() {
        try {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }, 102)
        } catch (_: RuntimeException) { toast("Sélecteur de fichiers indisponible") }
    }

    private fun sendMail() {
        val recipient = email ?: return
        refresh()
        AlertDialog.Builder(this).setTitle("Préparer un e-mail")
            .setMessage("Destinataire : " + recipient + "\nPièce jointe : rapport JSON de diagnostic. Vérifiez le rapport avant partage. Aucun envoi automatique.")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Choisir la messagerie") { _, _ -> shareReport(recipient) }.show()
    }

    private fun shareReport(recipient: String?) {
        try {
            val mailPackages = if (recipient == null) emptySet<String>() else
                packageManager.queryIntentActivities(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")), 0)
                    .map { it.activityInfo.packageName }.toSet()
            val base = Intent(Intent.ACTION_SEND).apply { type = "application/json" }
            val candidates = if (recipient == null) emptyList() else
                packageManager.queryIntentActivities(base, 0).map { it.activityInfo.packageName }
                    .filter { it in mailPackages }.distinct()
            if (recipient != null && candidates.isEmpty()) {
                toast("Aucune messagerie compatible avec une pièce jointe. Export JSON ou Partager JSON disponible.")
                return
            }
            val dir = File(cacheDir, "shared-reports").apply { mkdirs() }
            dir.listFiles()?.filter { System.currentTimeMillis() - it.lastModified() > 86400000L }?.forEach { it.delete() }
            val token = UUID.randomUUID().toString()
            File(dir, token + ".json").writeText(report?.toString(2) ?: error("No report"), Charsets.UTF_8)
            val uri = Uri.parse("content://" + packageName + ".reports/" + token)
            base.apply {
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Blobora Diagnostic — rapport Android")
                if (recipient != null) putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
                clipData = ClipData.newRawUri("Rapport JSON", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = if (recipient == null) Intent.createChooser(base, "Partager le rapport") else
                Intent.createChooser(Intent(base).setPackage(candidates.first()), "Choisir la messagerie").apply {
                    putExtra(Intent.EXTRA_INITIAL_INTENTS, candidates.drop(1).map { Intent(base).setPackage(it) }.toTypedArray())
                }
            chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(chooser)
        } catch (_: Exception) { toast("Partage indisponible : utilisez Exporter JSON.") }
    }

    private fun captureScreen() {
        var bitmap: Bitmap? = null
        try {
            val view = window.decorView
            if (view.width <= 0 || view.height <= 0 || view.width.toLong() * view.height > 8_000_000L)
                error("Capture incompatible")
            val image = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            bitmap = image
            view.draw(Canvas(image))
            val file = File(cacheDir, "diagnostic-capture.png")
            file.outputStream().use { if (!image.compress(Bitmap.CompressFormat.PNG, 100, it)) error("PNG") }
            pendingCapture = file.name
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/png"
                putExtra(Intent.EXTRA_TITLE, "blobora-diagnostic.png")
            }, 103)
        } catch (_: Exception) { pendingCapture = null; toast("Capture indisponible") }
        catch (_: OutOfMemoryError) { pendingCapture = null; toast("Mémoire insuffisante pour capturer") }
        finally { bitmap?.recycle() }
    }

    private fun exportReport() {
        pendingExport = report?.toString(2)
        try {
            startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "application/json"
                putExtra(Intent.EXTRA_TITLE, "blobora-android-diagnostic.json")
            }, 101)
        } catch (_: RuntimeException) { pendingExport = null; toast("Gestionnaire de fichiers indisponible : utilisez Copier le rapport JSON.") }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if (requestCode == 102) {
            if (resultCode != RESULT_OK) return
            try {
                val uri = data?.data ?: error("No file")
                val value = contentResolver.openInputStream(uri)?.use { PersonalConfig.readEmail(it) }
                    ?: error("No stream")
                email = value
                showContact()
                toast("Destinataire importé")
            } catch (_: Exception) { toast("Fichier info-perso.json invalide ; configuration conservée") }
            return
        }
        if (requestCode == 103) {
            val name = pendingCapture
            pendingCapture = null
            val file = File(cacheDir, "diagnostic-capture.png")
            try {
                if (resultCode == RESULT_OK && name == file.name) {
                    val uri = data?.data ?: error("No destination")
                    val stream = contentResolver.openOutputStream(uri) ?: error("No stream")
                    stream.use { out -> file.inputStream().use { it.copyTo(out) } }
                    toast("Capture PNG enregistrée")
                }
            } catch (_: Exception) { toast("Échec de l'export PNG") }
            finally { file.delete() }
            return
        }
        if (requestCode != 101) return
        val content = pendingExport
        pendingExport = null
        if(resultCode != RESULT_OK || content == null) return
        try {
            val uri = data?.data ?: error("No destination")
            val stream = contentResolver.openOutputStream(uri) ?: error("No stream")
            stream.use { it.write(content.toByteArray(Charsets.UTF_8)) }
            toast("Diagnostic JSON enregistré")
        } catch (_: Exception) { toast("Échec de l'export ; utilisez Copier le rapport JSON.") }
    }
}
