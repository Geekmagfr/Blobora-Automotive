package org.blobora.automotive.diagnostic

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

/** Standalone qualification UI; no network, identifiers or vehicle permissions. */
class DiagnosticActivity : Activity() {
    private lateinit var declared: EditText
    private lateinit var result: TextView
    private var report: JSONObject? = null
    private var pendingExport: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val p = (16 * resources.displayMetrics.density).toInt()
            setPadding(p,p,p,p)
        }
        scroll.addView(layout)
        setContentView(scroll)
        fun text(value: String, size: Float = 16f) = TextView(this).apply {
            text = value; textSize = size; layout.addView(this)
        }
        fun button(label: String, action: () -> Unit) {
            layout.addView(Button(this).apply { text = label; setOnClickListener { action() } })
        }
        text("Blobora Diagnostic", 26f)
        text("Qualification de l'autoradio — aucune connexion véhicule.")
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
            setText(savedInstanceState?.getString("declared") ?: "")
            layout.addView(this, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        button("Lancer le diagnostic") { refresh() }
        button("Exporter JSON") { refresh(); exportReport() }
        button("Copier le rapport JSON") {
            refresh()
            (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)?.setPrimaryClip(
                ClipData.newPlainText("Blobora diagnostic", report.toString()))
            toast("Rapport copié")
        }
        text("2. Résultats", 20f)
        result = text("")
        pendingExport = savedInstanceState?.getString("pendingExport")
        refresh()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("declared", declared.text.toString())
        outState.putString("pendingExport", pendingExport)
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
