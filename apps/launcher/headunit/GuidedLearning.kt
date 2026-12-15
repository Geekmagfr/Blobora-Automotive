package org.blobora.automotive.launcher.headunit

/** One published value: a text, or one byte of a message, possibly of one sub-message only. */
data class RawAddress(val key: String, val sub: Int? = null, val index: Int? = null) {
    /** Value at this address in a message, null when this message does not carry it. */
    fun read(data: ByteArray): String? {
        if (index == null || index >= data.size) return null
        if (sub != null && data[0].toInt() and 0xFF != sub) return null
        return (data[index].toInt() and 0xFF).toString()
    }
}

/** Splits messages into addresses. Some boxes multiplex several contents, told apart by their first byte. */
class RawExpander {
    private val firstBytes = HashMap<String, MutableSet<Int>>()

    fun expand(key: String, data: ByteArray): List<RawAddress> {
        if (data.isEmpty()) return emptyList()
        val whole = data.indices.map { RawAddress(key, null, it) }
        if (data.size < 3) return whole
        val first = data[0].toInt() and 0xFF
        val seen = firstBytes.getOrPut(key) { HashSet() }
        if (seen.size <= MAX_SUB_MESSAGES) seen.add(first)
        if (seen.size > MAX_SUB_MESSAGES) return whole
        return whole + (1 until data.size).map { RawAddress(key, first, it) }
    }

    private companion object { const val MAX_SUB_MESSAGES = 8 }
}

/** How one opening or light is read on this car. [mask] is null when the value is compared as a whole. */
data class SwitchRule(
    val signal: VehicleSignal,
    val address: RawAddress,
    val mask: Int?,
    val on: String,
    val off: String,
    /** The value names one opening among several: any other name means that this one is closed. */
    val exclusive: Boolean = false
) {
    /** Null when the value was never seen while learning. */
    fun decode(value: String): Boolean? {
        if (mask == null) return when (value) { on -> true; off -> false; else -> if (exclusive) false else null }
        val number = value.toIntOrNull() ?: return null
        return when (number and mask) {
            on.toInt() and mask -> true
            off.toInt() and mask -> false
            else -> if (exclusive) false else null
        }
    }
}

/**
 * Guided learning: the user opens then closes one opening at a time, and the values that follow are kept.
 * Kept means: quiet at rest, changed on opening, back on closing. Time is given by the caller.
 */
class GuidedLearning(val steps: List<VehicleSignal>, private val startedAt: Long) {
    enum class Phase { REST, ON, OFF, DONE }

    private class Candidate(val mask: Int?, val on: String, val off: String, val changes: Int, val hadReference: Boolean)

    var phase = Phase.REST
        private set
    var stepIndex = 0
        private set
    val step: VehicleSignal? get() = steps.getOrNull(stepIndex)
    private val detected = LinkedHashSet<VehicleSignal>()
    val recognised: Set<VehicleSignal> get() = detected

    private val current = HashMap<RawAddress, String>()
    private val noisyBits = HashMap<RawAddress, Int>()
    private val noisyTexts = HashSet<RawAddress>()
    private var reference: Map<RawAddress, String> = emptyMap()
    /** Value held away from rest during the step, whenever the user moved. */
    private val opened = HashMap<RawAddress, String>()
    private val openedAt = HashMap<RawAddress, Long>()
    private val changes = HashMap<RawAddress, Int>()
    private val changedAt = HashMap<RawAddress, Long>()
    private var phaseAt = startedAt
    private val found = LinkedHashMap<VehicleSignal, Map<RawAddress, Candidate>>()

    fun observe(address: RawAddress, value: String, now: Long) {
        if (phase == Phase.DONE || value.length > 40) return
        val before = if (current.size < MAX_ADDRESSES || address in current) current.put(address, value) else return
        if (before == value) return
        if (phase == Phase.REST) {
            if (before != null) ignore(address, before, value)
        } else {
            changes[address] = (changes[address] ?: 0) + 1
            val since = openedAt[address]
            val rest = reference[address]
            // A value passed through while closing does not replace the one that was held.
            val away = if (rest == null) since == null else rest != value && difference(address, rest, value) != 0
            if (away && (since == null || now - since < HELD_MILLIS)) {
                opened[address] = value
                openedAt[address] = now
            }
            changedAt[address] = now
        }
    }

    /** Advances on its own; call it a few times per second. True when the phase or step changed. */
    fun tick(now: Long): Boolean {
        val elapsed = now - phaseAt
        return when (phase) {
            Phase.REST -> if (elapsed >= REST_MILLIS) { begin(0, now); true } else false
            Phase.ON -> if (elapsed >= MIN_STEP_MILLIS && settled(moved(), now)) { close(now); true } else false
            Phase.OFF -> if (elapsed >= MIN_STEP_MILLIS && settled(returned().keys, now)) { finishStep(now); true } else false
            Phase.DONE -> false
        }
    }

    /** « C'est fait »: the user says the action is over, whether or not something was seen. */
    fun confirm(now: Long) {
        when (phase) {
            Phase.ON -> close(now)
            Phase.OFF -> finishStep(now)
            else -> Unit
        }
    }

    fun skip(now: Long) {
        if (phase == Phase.ON || phase == Phase.OFF) begin(stepIndex + 1, now)
    }

    fun restRemaining(now: Long): Long = if (phase == Phase.REST) (REST_MILLIS - (now - phaseAt)).coerceAtLeast(0) else 0
    fun needsHint(now: Long): Boolean = (phase == Phase.ON || phase == Phase.OFF) && now - phaseAt >= HINT_MILLIS

    /** Best rule of each step. A value shared by several steps cannot tell them apart and is refused. */
    fun rules(): List<SwitchRule> = found.mapNotNull { (signal, candidates) ->
        candidates.mapNotNull { (address, candidate) -> rule(signal, address, candidate)?.let { Triple(it, candidate, address) } }
            .minWithOrNull(
                compareBy(
                    { if (isGeneral(it.third.key)) 1 else 0 }, { if (it.first.exclusive) 1 else 0 }, { if (it.second.hadReference) 0 else 1 }, { it.second.changes },
                    { Integer.bitCount(it.first.mask ?: 0xFFFF) }, { sourceRank(it.third.key) }, { it.third.toString() }
                )
            )?.first
    }

    private fun rule(signal: VehicleSignal, address: RawAddress, own: Candidate): SwitchRule? {
        val others = found.filterKeys { it != signal }.values.mapNotNull { it[address] }
        if (own.mask == null) {
            if (others.any { it.on == own.on }) return null
            return SwitchRule(signal, address, null, own.on, own.off, others.isNotEmpty())
        }
        val shared = others.fold(0) { bits, other -> bits or (other.mask ?: 0) }
        val alone = own.mask and shared.inv()
        if (alone != 0) return SwitchRule(signal, address, alone, own.on, own.off)
        // Numbered openings: 1, 2, 3, 4 share bits but remain distinct values.
        val union = own.mask or shared
        val code = own.on.toInt() and union
        if (others.any { (it.on.toInt() and union) == code }) return null
        return SwitchRule(signal, address, union, own.on, own.off, true)
    }

    private fun begin(index: Int, now: Long) {
        stepIndex = index
        phase = if (index < steps.size) Phase.ON else Phase.DONE
        phaseAt = now
        reference = HashMap(current)
        changes.clear()
        changedAt.clear()
        opened.clear()
        openedAt.clear()
    }

    private fun close(now: Long) {
        phase = Phase.OFF
        phaseAt = now
    }

    private fun finishStep(now: Long) {
        val signal = step ?: return
        val candidates = returned()
        if (candidates.isNotEmpty()) {
            found[signal] = candidates
            detected.add(signal)
        }
        begin(stepIndex + 1, now)
    }

    private fun moved(): Set<RawAddress> = changes.keys.filterTo(HashSet()) { address ->
        val value = current[address]
        val before = reference[address]
        address !in noisyTexts && value != null && value != before &&
            (before == null || difference(address, before, value) != 0)
    }

    private fun returned(): Map<RawAddress, Candidate> {
        val result = HashMap<RawAddress, Candidate>()
        for ((address, on) in opened) {
            val off = current[address] ?: continue
            val before = reference[address]
            val count = changes[address] ?: continue
            if (address in noisyTexts || count > MAX_CHANGES || on == off) continue
            val mask = if (on.isBits() && off.isBits()) difference(address, off, on) else null
            if (mask == 0) continue
            // At rest the value must have been the closed one.
            val back = before == null || if (mask != null && before.isBits()) before.toInt() and mask == off.toInt() and mask else before == off
            if (back) result[address] = Candidate(mask, on, off, count, before != null)
        }
        return result
    }

    /** One steady value is enough: a counter beside it must not hold the step back. */
    private fun settled(addresses: Set<RawAddress>, now: Long): Boolean =
        addresses.any { !isGeneral(it.key) && now - (changedAt[it] ?: now) >= STABLE_MILLIS }

    private fun ignore(address: RawAddress, before: String, after: String) {
        if (before.isBits() && after.isBits()) noisyBits[address] = (noisyBits[address] ?: 0) or (before.toInt() xor after.toInt())
        else noisyTexts.add(address)
    }

    private fun difference(address: RawAddress, from: String, to: String): Int =
        if (from.isBits() && to.isBits()) (from.toInt() xor to.toInt()) and (noisyBits[address] ?: 0).inv() else -1

    private fun String.isBits() = length <= 9 && isNotEmpty() && all { it in '0'..'9' }

    companion object {
        const val REST_MILLIS = 8_000L
        const val HINT_MILLIS = 12_000L
        private const val MIN_STEP_MILLIS = 2_500L
        private const val STABLE_MILLIS = 1_500L
        private const val HELD_MILLIS = 1_000L
        private const val MAX_CHANGES = 6
        private const val MAX_ADDRESSES = 40_000

        /**
         * Android changes its own properties and settings at any time. One that does not name the vehicle
         * never moves the screen on by itself: it counts only if the user confirms the step.
         */
        private fun isGeneral(key: String) = (key.startsWith("P:") || key.startsWith("S:")) && !vehicleName.containsMatchIn(key)
        private val vehicleName = Regex(
            "door|trunk|tailgate|bonnet|backcar|canbus|vehicle|headlight|(?:^|[._/:])(?:can|car|cem|mcu|hood|reverse)(?:[._/]|$)", RegexOption.IGNORE_CASE
        )

        /** Continuous sources first: they also tell the state at startup. */
        private fun sourceRank(key: String) = "YTPSLBA".indexOf(key.firstOrNull() ?: ' ').let { if (it < 0) 9 else it }
    }
}
