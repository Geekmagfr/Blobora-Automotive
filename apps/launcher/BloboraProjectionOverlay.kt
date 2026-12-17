package org.blobora.automotive.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import org.blobora.automotive.diagnostic.DiagnosticActivity
import org.blobora.automotive.launcher.headunit.VehicleActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Currency
import com.andrerinas.openheadunit.R

/** Blobora controls drawn in the projection window, so they never have to leave Android Auto. */
class BloboraProjectionOverlay(private val activity: Activity) {
    private val density = activity.resources.displayMetrics.density
    private lateinit var layer: FrameLayout
    private lateinit var sheet: LinearLayout
    private lateinit var backdrop: View
    private lateinit var title: TextView
    private lateinit var body: LinearLayout

    fun attach(container: FrameLayout) {
        layer = FrameLayout(activity).apply { isClickable = false }
        val rail = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(7), dp(8), dp(7), dp(8))
            background = rounded(0xE8172638.toInt(), dp(20))
            elevation = dp(12).toFloat()
        }
        rail.addView(iconButton(R.drawable.ic_blobora_fuel, "Saisir un plein") { showFuelSheet() })
        rail.addView(space(dp(8)))
        rail.addView(iconButton(R.drawable.ic_blobora_wrench, "Outils Blobora") { showToolsSheet() })
        layer.addView(rail, FrameLayout.LayoutParams(dp(62), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.START or Gravity.CENTER_VERTICAL).apply {
            leftMargin = dp(10)
        })
        backdrop = View(activity).apply {
            setBackgroundColor(0x66000000)
            visibility = View.GONE
            setOnClickListener { hideSheet() }
        }
        layer.addView(backdrop, 0, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        sheet = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(18), dp(22), dp(18))
            background = rounded(0xF20D1A29.toInt(), dp(22))
            elevation = dp(24).toFloat()
            visibility = View.GONE
        }
        val header = LinearLayout(activity).apply { gravity = Gravity.CENTER_VERTICAL }
        title = TextView(activity).apply { setTextColor(Color.WHITE); textSize = 20f; setTypeface(null, Typeface.BOLD) }
        header.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(actionButton("Fermer") { hideSheet() })
        sheet.addView(header)
        val scroll = ScrollView(activity)
        body = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(12), 0, 0) }
        scroll.addView(body)
        sheet.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        val panelWidth = minOf(dp(430), activity.resources.displayMetrics.widthPixels - dp(84)).coerceAtLeast(dp(230))
        layer.addView(sheet, FrameLayout.LayoutParams(
            panelWidth, ViewGroup.LayoutParams.MATCH_PARENT,
            Gravity.END or Gravity.CENTER_VERTICAL
        ).apply { marginEnd = dp(12); topMargin = dp(12); bottomMargin = dp(12) })
        container.addView(layer, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    }

    private fun showFuelSheet() {
        title.text = "Saisir un plein"
        body.removeAllViews()
        body.addView(label("Enregistrement local · reste au-dessus de la projection"))
        val vehicle = field("Véhicule", "Véhicule actuel")
        body.addView(label("Véhicule")); body.addView(vehicle, rowParams())
        val energy = Spinner(activity).apply {
            adapter = ArrayAdapter(activity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Essence SP95-E10", "Essence SP98", "Gazole", "GPL", "GNV", "Électricité"))
        }
        body.addView(label("Énergie")); body.addView(energy, rowParams())
        val quantity = field("Quantité (L ou kWh)", "")
        quantity.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        body.addView(label("Quantité (L ou kWh)")); body.addView(quantity, rowParams())
        val price = field("Prix unitaire (€)", "")
        price.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        body.addView(label("Prix unitaire (€)")); body.addView(price, rowParams())
        val odometer = field("Kilométrage (facultatif)", "")
        odometer.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        body.addView(label("Kilométrage (facultatif)")); body.addView(odometer, rowParams())
        val note = field("Commentaire (facultatif)", "")
        body.addView(label("Commentaire (facultatif)")); body.addView(note, rowParams())
        body.addView(label("Coût estimé"))
        val total = label("0,00 €").apply { textSize = 22f; setTypeface(null, Typeface.BOLD); setTextColor(0xFF75D8FF.toInt()) }
        body.addView(total)
        val updateTotal = {
            val amount = quantity.text.toString().replace(',', '.').toDoubleOrNull() ?: 0.0
            val unit = price.text.toString().replace(',', '.').toDoubleOrNull() ?: 0.0
            total.text = euro(amount * unit)
        }
        listOf(quantity, price).forEach { edit -> edit.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = updateTotal()
            override fun afterTextChanged(s: Editable?) = Unit
        }) }
        body.addView(actionButton("Enregistrer le plein") {
            val amount = quantity.text.toString().replace(',', '.').toDoubleOrNull()
            val unit = price.text.toString().replace(',', '.').toDoubleOrNull()
            if (amount == null || amount <= 0 || unit == null || unit < 0) {
                quantity.error = "Indiquez une quantité et un prix valides"
                return@actionButton
            }
            val entries = readEntries()
            entries.put(JSONObject().apply {
                put("date", System.currentTimeMillis())
                put("vehicle", vehicle.text.toString().trim())
                put("energy", energy.selectedItem.toString())
                put("quantity", amount)
                put("unitPrice", unit)
                put("odometer", odometer.text.toString().toLongOrNull() ?: JSONObject.NULL)
                put("comment", note.text.toString().trim())
            })
            activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE).edit().putString(ENTRIES, entries.toString()).apply()
            android.widget.Toast.makeText(activity, "Plein enregistré sur cet appareil", android.widget.Toast.LENGTH_SHORT).show()
            hideSheet()
        })
        val entries = readEntries()
        body.addView(label("Derniers pleins enregistrés"))
        if (entries.length() == 0) body.addView(label("Aucun plein enregistré."))
        else for (index in (entries.length() - 1 downTo maxOf(0, entries.length() - 5))) {
            val entry = entries.optJSONObject(index) ?: continue
            body.addView(label("${entry.optString("vehicle", "Véhicule actuel")} · ${entry.optString("energy")} · ${entry.optString("quantity")} · ${euro(entry.optDouble("quantity") * entry.optDouble("unitPrice"))}"))
        }
        openSheet()
    }

    private fun showToolsSheet() {
        title.text = "Outils Blobora"
        body.removeAllViews()
        addTool("Personnaliser", "Modifier l’accueil et ses widgets") {
            activity.startActivity(Intent(activity, SettingsActivity::class.java).putExtra(SettingsActivity.EXTRA_SHOW_CUSTOMIZATION, true))
        }
        addTool("Véhicule", "Données et apprentissages") {
            activity.startActivity(Intent(activity, VehicleActivity::class.java))
        }
        addTool("Paramètres", "Réglages de Blobora Launcher") {
            activity.startActivity(Intent(activity, SettingsActivity::class.java))
        }
        addTool("Infos autoradio", "Version Android et informations système") {
            activity.startActivity(DiagnosticActivity.intent(activity, LauncherTheme.isLight(activity)))
        }
        openSheet()
    }

    private fun addTool(text: String, description: String, action: () -> Unit) {
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(8))
            background = rounded(0xFF1C2C40.toInt(), dp(14))
            isClickable = true; isFocusable = true
            setOnClickListener { hideSheet(); action() }
        }
        row.addView(label(text).apply { textSize = 17f; setTypeface(null, Typeface.BOLD) })
        row.addView(label(description).apply { textSize = 13f; setTextColor(0xFFB8C8D9.toInt()) })
        body.addView(row, rowParams().apply { bottomMargin = dp(9) })
    }

    private fun openSheet() {
        sheet.visibility = View.VISIBLE
        backdrop.visibility = View.VISIBLE
        sheet.bringToFront()
    }

    private fun hideSheet() {
        sheet.visibility = View.GONE
        backdrop.visibility = View.GONE
    }

    fun dismissIfOpen(): Boolean {
        if (sheet.visibility != View.VISIBLE) return false
        hideSheet()
        return true
    }

    private fun readEntries(): JSONArray = try {
        JSONArray(activity.getSharedPreferences(PREFS, Activity.MODE_PRIVATE).getString(ENTRIES, "[]"))
    } catch (_: Exception) { JSONArray() }

    private fun iconButton(icon: Int, description: String, action: () -> Unit) = ImageView(activity).apply {
        setImageResource(icon)
        contentDescription = description
        scaleType = ImageView.ScaleType.CENTER_INSIDE
        setPadding(dp(15), dp(15), dp(15), dp(15))
        background = rounded(0xFF168FCA.toInt(), dp(16))
        isClickable = true; isFocusable = true
        layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
        setOnClickListener { action() }
    }

    private fun field(hint: String, value: String): EditText = EditText(activity).apply {
        this.hint = hint
        setText(value)
        setSingleLine(true)
        textSize = 16f
        setTextColor(Color.WHITE)
        setHintTextColor(0xFF91A4B8.toInt())
        setPadding(dp(12), 0, dp(12), 0)
        background = rounded(0xFF17263A.toInt(), dp(12))
        layoutParams = rowParams()
    }

    private fun label(text: String) = TextView(activity).apply {
        this.text = text; setTextColor(0xFFEAF6FF.toInt()); textSize = 14f
        setPadding(0, dp(8), 0, dp(4))
    }

    private fun actionButton(text: String, action: () -> Unit) = Button(activity).apply {
        this.text = text; setTextColor(Color.WHITE); isAllCaps = false
        background = rounded(0xFF168FCA.toInt(), dp(12))
        setOnClickListener { action() }
    }

    private fun rowParams() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)).apply { bottomMargin = dp(8) }
    private fun space(height: Int) = View(activity).apply { layoutParams = LinearLayout.LayoutParams(1, height) }
    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply { setColor(color); cornerRadius = radius.toFloat() }
    private fun dp(value: Int) = (value * density).toInt()
    private fun euro(value: Double) = NumberFormat.getCurrencyInstance().apply { currency = Currency.getInstance("EUR") }.format(value)

    private companion object {
        const val PREFS = "blobora-fuel-history"
        const val ENTRIES = "entries-v1"
    }
}
