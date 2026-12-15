package org.blobora.automotive.launcher.headunit

import kotlin.math.abs

/** Where and how a number is written in what the head unit publishes. [size] 0 means a text. */
data class ValueEncoding(
    val address: RawAddress,
    val size: Int,
    val littleEndian: Boolean,
    val signed: Boolean,
    val factor: Double,
    val shift: Double
) {
    fun decode(text: String): Double? = if (size != 0) null else text.trim().replace(',', '.').toDoubleOrNull()?.let { it * factor + shift }

    fun decode(data: ByteArray): Double? {
        val start = address.index ?: return null
        if (size == 0 || start + size > data.size) return null
        if (address.sub != null && data[0].toInt() and 0xFF != address.sub) return null
        var raw = 0L
        for (i in 0 until size) raw = (raw shl 8) or (data[if (littleEndian) start + size - 1 - i else start + i].toLong() and 0xFF)
        if (signed && raw shr (size * 8 - 1) != 0L) raw -= 1L shl (size * 8)
        return raw * factor + shift
    }
}

enum class ValueState(val label: String) {
    FOUND("Trouvé"),
    PROBABLE("Probable"),
    NOTHING_READ("À confirmer"),
    NOT_FOUND("Introuvable")
}

/** What successive readings of the dashboard left possible for one value. */
data class ValueSearch(val state: ValueState, val typed: Double, val encodings: List<ValueEncoding>)

/**
 * Finds the numbers shown by the dashboard among the values published by the head unit. One reading gives
 * candidates; a second one, taken with another value, keeps those that followed.
 */
object ValueFinder {
    private class Scale(val size: Int, val factor: Double, val signed: Boolean = false, val shift: Double = 0.0)

    /** Values that the user can read on the dashboard while parked. */
    val signals = listOf(
        VehicleSignal.ODOMETER, VehicleSignal.OUTSIDE, VehicleSignal.RANGE, VehicleSignal.FUEL_LITRES,
        VehicleSignal.BATTERY, VehicleSignal.RPM, VehicleSignal.CONSUMPTION, VehicleSignal.AVERAGE_SPEED
    )

    private val scales = mapOf(
        VehicleSignal.ODOMETER to listOf(Scale(3, 1.0), Scale(4, 1.0), Scale(3, 0.1), Scale(4, 0.1), Scale(4, 0.001)),
        VehicleSignal.OUTSIDE to listOf(Scale(1, 1.0, true), Scale(1, 1.0, shift = -40.0), Scale(1, 0.5, shift = -40.0), Scale(2, 0.1, true)),
        VehicleSignal.RANGE to listOf(Scale(2, 1.0), Scale(2, 0.1)),
        VehicleSignal.FUEL_LITRES to listOf(Scale(1, 1.0), Scale(2, 1.0), Scale(2, 0.1)),
        VehicleSignal.BATTERY to listOf(Scale(2, 0.01), Scale(2, 0.001), Scale(1, 0.1)),
        VehicleSignal.RPM to listOf(Scale(2, 1.0), Scale(2, 0.25), Scale(2, 0.125)),
        VehicleSignal.CONSUMPTION to listOf(Scale(1, 0.1), Scale(2, 0.1), Scale(2, 0.01)),
        VehicleSignal.AVERAGE_SPEED to listOf(Scale(1, 1.0), Scale(2, 1.0), Scale(2, 0.1), Scale(2, 0.01))
    )
    private val textFactors = listOf(1.0, 0.1, 0.01, 0.001)

    /** [messages]: the variants known for each key, the current one last. */
    fun search(
        signal: VehicleSignal, typed: Double, texts: Map<String, String>, messages: Map<String, Collection<ByteArray>>, previous: ValueSearch?
    ): ValueSearch {
        if (texts.isEmpty() && messages.isEmpty()) return previous?.copy(state = ValueState.NOTHING_READ) ?: ValueSearch(ValueState.NOTHING_READ, typed, emptyList())
        val matching = candidates(signal, typed, texts, messages)
        val known = previous?.encodings.orEmpty()
        val confirming = known.isNotEmpty() && abs(previous!!.typed - typed) > 2 * tolerance(signal)
        val kept = if (known.isEmpty()) matching else known.filter { it in matching }
        return when {
            matching.isEmpty() -> ValueSearch(ValueState.NOT_FOUND, typed, emptyList())
            // The former candidates were coincidences: start again from this reading.
            kept.isEmpty() -> first(signal, typed, matching)
            previous?.state == ValueState.FOUND -> ValueSearch(ValueState.FOUND, typed, kept)
            confirming -> ValueSearch(ValueState.FOUND, typed, kept)
            // The same value again proves nothing more: keep the first reference.
            known.isNotEmpty() -> previous!!.copy(encodings = kept)
            else -> first(signal, typed, kept)
        }
    }

    /** A large exact odometer on three bytes or more cannot be a coincidence. */
    private fun first(signal: VehicleSignal, typed: Double, encodings: List<ValueEncoding>): ValueSearch {
        val certain = signal == VehicleSignal.ODOMETER && typed >= 1_000.0 && encodings.any { it.size >= 3 || it.size == 0 }
        return ValueSearch(if (certain) ValueState.FOUND else ValueState.PROBABLE, typed, encodings)
    }

    private fun candidates(
        signal: VehicleSignal, typed: Double, texts: Map<String, String>, messages: Map<String, Collection<ByteArray>>
    ): List<ValueEncoding> {
        val found = ArrayList<ValueEncoding>()
        texts.forEach { (key, text) ->
            textFactors.forEach { factor ->
                val encoding = ValueEncoding(RawAddress(key), 0, littleEndian = false, signed = false, factor = factor, shift = 0.0)
                if (matches(signal, typed, encoding.decode(text))) found += encoding
            }
        }
        messages.forEach { (key, variants) ->
            // Several first bytes: either a message number, or a value that moves. Both readings are kept.
            val readings = variants.filter { variants.size > 1 }.map { it to (it[0].toInt() and 0xFF) } +
                listOfNotNull(variants.lastOrNull()?.let { it to null })
            readings.forEach { (data, sub) ->
                for (scale in scales[signal].orEmpty()) for (start in (if (sub != null) 1 else 0)..data.size - scale.size) {
                    for (little in if (scale.size == 1) listOf(false) else listOf(false, true)) {
                        val encoding = ValueEncoding(RawAddress(key, sub, start), scale.size, little, scale.signed, scale.factor, scale.shift)
                        if (matches(signal, typed, encoding.decode(data))) found += encoding
                    }
                }
            }
        }
        // A field tied to its message number is safer: it goes silent rather than wrong. Then plain scales, then the widest field.
        return found.sortedWith(compareBy({ if (it.address.sub == null && (messages[it.address.key]?.size ?: 0) > 1) 1 else 0 }, { if (it.factor == 1.0) 0 else 1 }, { -it.size })).take(MAX_CANDIDATES)
    }

    private fun matches(signal: VehicleSignal, typed: Double, value: Double?): Boolean {
        if (value == null || !signal.accepts(value)) return false
        // The dashboard cuts the kilometre, it does not round it.
        if (signal == VehicleSignal.ODOMETER) return value >= typed - 1e-6 && value < typed + 1.0
        return abs(value - typed) <= tolerance(signal) + 1e-6
    }

    private fun tolerance(signal: VehicleSignal): Double = when (signal) {
        VehicleSignal.RPM -> 60.0
        VehicleSignal.BATTERY -> 0.15
        VehicleSignal.CONSUMPTION -> 0.05
        else -> 0.5
    }

    private const val MAX_CANDIDATES = 300
}
