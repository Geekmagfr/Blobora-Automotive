package org.blobora.automotive.launcher.headunit

import kotlin.math.abs

/** One text seen on a page of the vehicle application. Pure Kotlin, no Android. */
data class ScreenText(val text: String, val id: String, val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val centerX get() = (left + right) / 2
    val centerY get() = (top + bottom) / 2
}

/** A number on the page with its unit and the words that name it. [order] is its rank on the page. */
data class ScreenValue(val value: Double, val unit: String, val label: String, val id: String, val order: Int)

/** How a taught value is found again: by its words, else by its identifier, else by its rank. */
data class ScreenField(val signal: VehicleSignal, val page: Int, val label: String, val id: String, val order: Int, val unit: String)

object ScreenReader {
    private val number = Regex("(?<![\\d:/])(-?\\d{1,3}(?:[  ]\\d{3})+|-?\\d+)(?:[.,](\\d{1,3}))?(?![\\d:/])")
    private val units = listOf(
        "l/100km" to "L/100 km", "km/h" to "km/h", "mph" to "mph", "tr/min" to "tr/min", "r/min" to "tr/min", "rpm" to "tr/min",
        "°c" to "°C", "℃" to "°C", "°f" to "°F", "km" to "km", "mi" to "mi", "v" to "V", "l" to "L", "%" to "%"
    )

    fun values(texts: List<ScreenText>): List<ScreenValue> {
        val ordered = texts.filter { it.text.isNotBlank() }.sortedWith(compareBy({ it.top }, { it.left }))
        val words = ordered.filter { item -> item.text.any { it.isLetter() } && number.find(item.text) == null && unitOf(item.text, true) == null }
        val result = ArrayList<ScreenValue>()
        ordered.forEach { item ->
            val match = number.find(item.text) ?: return@forEach
            val whole = match.groupValues[1].filter { it.isDigit() || it == '-' }
            val value = (whole + if (match.groupValues[2].isEmpty()) "" else "." + match.groupValues[2]).toDoubleOrNull() ?: return@forEach
            val after = item.text.substring(match.range.last + 1)
            val unit = unitOf(after, false) ?: nearestUnit(item, ordered) ?: ""
            val before = item.text.substring(0, match.range.first).trim(' ', ':', '-')
            val label = before.ifEmpty { nearestLabel(item, words)?.text?.trim().orEmpty() }
            result += ScreenValue(value, unit, label, item.id, result.size)
        }
        return result
    }

    /** Most likely meaning, offered to the user, who confirms or corrects it. */
    fun guess(value: ScreenValue): VehicleSignal? {
        val words = value.label.lowercase()
        fun has(vararg parts: String) = parts.any { it in words }
        val signal = when (value.unit) {
            "L/100 km" -> VehicleSignal.CONSUMPTION
            "tr/min" -> VehicleSignal.RPM
            "V" -> VehicleSignal.BATTERY
            "L" -> VehicleSignal.FUEL_LITRES
            "%" -> if (has("carburant", "fuel", "油", "kraftstoff", "топлив")) VehicleSignal.FUEL_PERCENT else null
            "°C" -> if (has("eau", "moteur", "water", "coolant", "engine", "水温", "kühl")) VehicleSignal.COOLANT else VehicleSignal.OUTSIDE
            "km/h" -> if (has("moy", "average", "avg", "平均", "durchschnitt")) VehicleSignal.AVERAGE_SPEED else VehicleSignal.SPEED
            "km" -> when {
                has("autonomie", "range", "续航", "reichweite", "autonom") -> VehicleSignal.RANGE
                has("total", "odo", "compteur", "kilom", "总里程", "gesamt") -> VehicleSignal.ODOMETER
                else -> null
            }
            "" -> when {
                has("régime", "rpm", "转速") -> VehicleSignal.RPM
                has("batter", "电压") -> VehicleSignal.BATTERY
                else -> null
            }
            else -> null // miles and °F: never shown as if they were metric
        }
        return signal?.takeIf { it.accepts(value.value) }
    }

    fun find(field: ScreenField, values: List<ScreenValue>): Double? {
        fun List<ScreenValue>.same() = filter { it.unit == field.unit }
        val named = if (field.label.isEmpty()) emptyList() else values.filter { it.label == field.label }.same()
        val identified = if (field.id.isEmpty()) emptyList() else values.filter { it.id == field.id }.same()
        val ranked = values.filter { it.order == field.order }.same()
        val match = when {
            named.size == 1 -> named[0]
            named.size > 1 -> named.firstOrNull { it.order == field.order }
            identified.size == 1 -> identified[0]
            // A rank alone is only trusted when nothing better was ever known.
            field.label.isEmpty() && field.id.isEmpty() -> ranked.singleOrNull()
            else -> null
        }
        return match?.value?.takeIf(field.signal::accepts)
    }

    private fun unitOf(text: String, whole: Boolean): String? {
        val plain = text.lowercase().filter { !it.isWhitespace() }.trim('(', ')')
        return units.firstOrNull { (written, _) ->
            if (whole) plain == written else plain.startsWith(written) && plain.getOrNull(written.length)?.isLetter() != true
        }?.second
    }

    private fun nearestUnit(item: ScreenText, all: List<ScreenText>): String? = all
        .filter { it !== item && it.left >= item.left && sameLine(it, item) && it.left - item.right < 3 * (item.bottom - item.top) }
        .sortedBy { it.left - item.right }
        .firstNotNullOfOrNull { unitOf(it.text, true) }

    /** The words on the same line at the left, else the closest above or below in the same column. */
    private fun nearestLabel(item: ScreenText, words: List<ScreenText>): ScreenText? =
        words.filter { it.right <= item.left && sameLine(it, item) }.maxByOrNull { it.right }
            ?: words.filter { it.left < item.right && it.right > item.left }.minByOrNull { abs(it.centerY - item.centerY) }

    private fun sameLine(one: ScreenText, other: ScreenText) = one.centerY in other.top..other.bottom || other.centerY in one.top..one.bottom
}

/** One recorded action in the vehicle application, in fractions of the screen; a read when there is no path. */
data class AppStep(val read: Boolean, val x1: Double = 0.0, val y1: Double = 0.0, val x2: Double = 0.0, val y2: Double = 0.0, val millis: Long = 80L)
