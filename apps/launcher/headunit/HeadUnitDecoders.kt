package org.blobora.automotive.launcher.headunit

/**
 * Interpretation of what known head units already decoded. Pure Kotlin, no Android.
 * The formats are observations made on a few units: an unknown code or length gives nothing.
 */
object HeadUnitDecoders {
    const val PROPERTY_PREFIX = "persist.vendor.cem."
    const val SPEED_FROM_CAN = "persist.sys.cem.speed.from.can"

    private val propertyDoors = listOf(
        VehicleSignal.DOOR_FRONT_LEFT, VehicleSignal.DOOR_FRONT_RIGHT,
        VehicleSignal.DOOR_REAR_LEFT, VehicleSignal.DOOR_REAR_RIGHT, VehicleSignal.TAILGATE
    )

    /** Names worth polling on "hcn" units (Junsun and relatives). */
    val polledProperties: List<String> = propertyDoors.indices.map { "${PROPERTY_PREFIX}cardoor${it + 1}" } +
        listOf("${PROPERTY_PREFIX}light0", "${PROPERTY_PREFIX}light1", "${PROPERTY_PREFIX}speed", SPEED_FROM_CAN)

    /** 1 = closed or off, 2 = open or on; anything else is unknown. */
    fun properties(read: (String) -> String?): Map<VehicleSignal, Double> {
        val found = LinkedHashMap<VehicleSignal, Double>()
        fun switch(name: String, signal: VehicleSignal) {
            val state = read(PROPERTY_PREFIX + name)?.trim()
            if (state == "1" || state == "2") found[signal] = bit(state == "2")
        }
        propertyDoors.forEachIndexed { index, signal -> switch("cardoor${index + 1}", signal) }
        switch("light0", VehicleSignal.INDICATOR_LEFT)
        switch("light1", VehicleSignal.INDICATOR_RIGHT)
        if (read(SPEED_FROM_CAN)?.trim() == "1") {
            read("${PROPERTY_PREFIX}speed")?.trim()?.toDoubleOrNull()
                ?.takeIf(VehicleSignal.SPEED::accepts)?.let { found[VehicleSignal.SPEED] = it }
        }
        return found
    }

    /** TopWay: opening bits of messages 0x0505/0 and 0x0501/0x24. Tailgate and hood bits are assumed. */
    fun topWay(what: Int, arg1: Int, data: ByteArray?): Map<VehicleSignal, Double> {
        val message = what and 0xFFFF
        if (message == 0x9F1C) return mapOf(VehicleSignal.REVERSE to bit(arg1 == 1))
        val openings = (message == 0x0505 && arg1 == 0) || (message == 0x0501 && arg1 and 0xFF == 0x24)
        val state = data?.firstOrNull()?.toInt()
        if (!openings || state == null) return emptyMap()
        return mapOf(
            VehicleSignal.DOOR_FRONT_LEFT to bit(state and 0x40 != 0),
            VehicleSignal.DOOR_FRONT_RIGHT to bit(state and 0x80 != 0),
            VehicleSignal.DOOR_REAR_LEFT to bit(state and 0x10 != 0),
            VehicleSignal.DOOR_REAR_RIGHT to bit(state and 0x20 != 0),
            VehicleSignal.TAILGATE to bit(state and 0x08 != 0),
            VehicleSignal.HOOD to bit(state and 0x04 != 0)
        )
    }

    /** SimpleSoft frame `2E cmd len data chk` found in the journal, or null when it is damaged. */
    fun simpleSoft(hex: String): Map<VehicleSignal, Double>? {
        val frame = bytes(hex) ?: return null
        if (frame.size < 5 || u8(frame, 0) != 0x2E) return null
        val length = u8(frame, 2)
        if (frame.size < length + 4) return null
        val sum = (1 until length + 3).sumOf { u8(frame, it) }
        if ((sum and 0xFF) xor 0xFF != u8(frame, length + 3)) return null
        // Volkswagen profile: command 0x41, sub-type 2 carries the trip computer.
        if (u8(frame, 1) != 0x41 || length < 13 || u8(frame, 3) != 2) return emptyMap()
        fun u16(at: Int) = (u8(frame, at) shl 8) or u8(frame, at + 1)
        val values = mapOf(
            VehicleSignal.RPM to u16(4).toDouble(),
            VehicleSignal.SPEED to u16(6) * 0.01,
            VehicleSignal.BATTERY to u16(8) * 0.01,
            VehicleSignal.OUTSIDE to u16(10).toShort() * 0.1,
            VehicleSignal.ODOMETER to ((u8(frame, 12) shl 16) or u16(13)).toDouble(),
            VehicleSignal.FUEL_LITRES to u8(frame, 15).toDouble()
        )
        return values.filter { (signal, value) -> signal.accepts(value) }
    }

    private val chineseDoors = listOf(
        Regex("(?:左前门|前左门)") to VehicleSignal.DOOR_FRONT_LEFT,
        Regex("(?:右前门|前右门)") to VehicleSignal.DOOR_FRONT_RIGHT,
        Regex("(?:左后门|后左门)") to VehicleSignal.DOOR_REAR_LEFT,
        Regex("(?:右后门|后右门)") to VehicleSignal.DOOR_REAR_RIGHT,
        Regex("(?:后备箱|行李箱|尾门)") to VehicleSignal.TAILGATE,
        Regex("(?:引擎盖|发动机盖)") to VehicleSignal.HOOD
    )

    /** Reglink journal line « door state change: front left closed, front right open… ». */
    fun reglinkDoors(line: String): Map<VehicleSignal, Double> {
        if ("状态" !in line) return emptyMap()
        val found = LinkedHashMap<VehicleSignal, Double>()
        chineseDoors.forEach { (name, signal) ->
            val end = name.find(line)?.range?.last ?: return@forEach
            val state = line.getOrNull(end + 1)
            if (state == '开' || state == '关') found[signal] = bit(state == '开')
        }
        return found
    }

    private val spokenOpenings = listOf(
        VehicleSignal.DOOR_FRONT_LEFT to setOf("fl", "lf", "frontleft", "leftfront", "driver"),
        VehicleSignal.DOOR_FRONT_RIGHT to setOf("fr", "rf", "frontright", "rightfront", "passenger"),
        VehicleSignal.DOOR_REAR_LEFT to setOf("rl", "lr", "bl", "lb", "rearleft", "leftrear", "backleft", "leftback"),
        VehicleSignal.DOOR_REAR_RIGHT to setOf("rr", "br", "rb", "rearright", "rightrear", "backright", "rightback")
    )
    private val spokenValues = mapOf(
        "speed" to VehicleSignal.SPEED, "carspeed" to VehicleSignal.SPEED, "vehiclespeed" to VehicleSignal.SPEED,
        "rpm" to VehicleSignal.RPM, "enginespeed" to VehicleSignal.RPM, "enginerpm" to VehicleSignal.RPM,
        "outtemp" to VehicleSignal.OUTSIDE, "outsidetemp" to VehicleSignal.OUTSIDE, "outdoortemp" to VehicleSignal.OUTSIDE,
        "watertemp" to VehicleSignal.COOLANT, "coolanttemp" to VehicleSignal.COOLANT,
        "mileage" to VehicleSignal.ODOMETER, "odometer" to VehicleSignal.ODOMETER, "totalmileage" to VehicleSignal.ODOMETER,
        "remainfuel" to VehicleSignal.FUEL_LITRES, "fuellevel" to VehicleSignal.FUEL_PERCENT,
        "range" to VehicleSignal.RANGE, "drivingrange" to VehicleSignal.RANGE, "batteryvoltage" to VehicleSignal.BATTERY
    )

    /** Meaning of one broadcast field from its name alone; only unambiguous names are accepted. */
    fun broadcastField(name: String, value: Any?): Pair<VehicleSignal, Double>? {
        val plain = name.lowercase().filter { it.isLetterOrDigit() }
        val opening = when {
            plain in setOf("trunk", "tailgate", "boot", "backdoor", "trunkdoor") -> VehicleSignal.TAILGATE
            plain in setOf("hood", "bonnet", "enginedoor", "hooddoor") -> VehicleSignal.HOOD
            plain in setOf("reverse", "isreverse", "backcar", "reversestate") -> VehicleSignal.REVERSE
            "door" in plain -> plain.replace("door", "").replace("car", "").replace("state", "").replace("is", "").let { rest ->
                spokenOpenings.firstOrNull { rest in it.second }?.first
            }
            else -> null
        }
        if (opening != null) return switchValue(value)?.let { opening to bit(it) }
        val signal = spokenValues[plain] ?: return null
        val number = when (value) {
            is Number -> value.toDouble()
            is String -> value.trim().replace(',', '.').toDoubleOrNull()
            else -> null
        } ?: return null
        return if (signal.accepts(number)) signal to number else null
    }

    private fun switchValue(value: Any?): Boolean? = when (value) {
        is Boolean -> value
        is Number -> when (value.toDouble()) { 0.0 -> false; 1.0 -> true; else -> null }
        is String -> when (value.trim().lowercase()) {
            "1", "true", "open", "on" -> true
            "0", "false", "close", "closed", "off" -> false
            else -> null
        }
        else -> null
    }

    fun bytes(hex: String): ByteArray? {
        val clean = hex.filter { !it.isWhitespace() }
        if (clean.isEmpty() || clean.length % 2 != 0 || clean.any { Character.digit(it, 16) < 0 }) return null
        return ByteArray(clean.length / 2) { clean.substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }

    private fun u8(data: ByteArray, at: Int) = data[at].toInt() and 0xFF
    private fun bit(on: Boolean) = if (on) 1.0 else 0.0
}

/**
 * Openings announced by the FYT main service. Codes 0..5 hold the openings on some CAN profiles and
 * trip data on others, so they count only while none of them ever held anything but 0 or 1.
 */
class FytOpenings {
    private val values = HashMap<Int, Int>()
    private var basicRejected = false
    private var additionalMoved = false
    private var confirmed = false
    private var mapping = 0

    /** True once after the meaning of the codes changed: openings published before it must be withdrawn. */
    var disproved = false
        private set

    /** Openings after this update; empty until the profile announces them or one is seen open. */
    fun update(code: Int, value: Int): Map<VehicleSignal, Double> {
        val previous = values.put(code, value)
        if (code in basic.values && value !in 0..1) basicRejected = true
        if (code in additional.values && previous != null && previous != value) additionalMoved = true
        val useAdditional = values[ADDITIONAL_ENABLED] == 1 || additionalMoved
        val used = if (useAdditional) 1 else if (basicRejected) 2 else 0
        disproved = used != mapping
        mapping = used
        val table = when {
            useAdditional -> additional
            basicRejected -> return emptyMap()
            else -> basic
        }
        val known = table.mapNotNull { (signal, at) ->
            values[at]?.takeIf { it in 0..1 }?.let { signal to it.toDouble() }
        }.toMap()
        if ((values[PROFILE_HAS_DOORS] ?: 0) != 0 || known.values.any { it == 1.0 }) confirmed = true
        return if (confirmed) known else emptyMap()
    }

    fun reset() {
        values.clear(); basicRejected = false; additionalMoved = false; confirmed = false
        mapping = 0; disproved = false
    }

    private companion object {
        const val ADDITIONAL_ENABLED = 550
        const val PROFILE_HAS_DOORS = 1004
        val basic = linkedMapOf(
            VehicleSignal.HOOD to 0, VehicleSignal.DOOR_FRONT_LEFT to 1, VehicleSignal.DOOR_FRONT_RIGHT to 2,
            VehicleSignal.DOOR_REAR_LEFT to 3, VehicleSignal.DOOR_REAR_RIGHT to 4, VehicleSignal.TAILGATE to 5
        )
        val additional = basic.mapValues { it.value + 553 }
    }
}

/** Broadcast actions named in an application: the strings of its code and manifest. */
object BroadcastDiscovery {
    private val action = Regex("[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z0-9_]+){2,8}")
    private val topic = Regex("can|car|door|radar|temp|mcu|reverse|back|trip|vehicle|meter|fuel|oil|light|acc|mileage", RegexOption.IGNORE_CASE)
    private val excluded = Regex(
        "phone|call|contact|sms|mms|message|bluetooth|\\bbt\\b|account|password|location|gps|calendar|clipboard|notification|" +
            "^android\\.(?:permission|hardware|media|net|provider|telephony|util|view|widget|graphics)|^(?:java|javax|kotlin|androidx)\\.",
        RegexOption.IGNORE_CASE
    )

    /** Personal topics are never listened to, whatever the application. */
    fun accepts(name: String): Boolean =
        name.length <= 120 && action.matches(name) && topic.containsMatchIn(name) && !excluded.containsMatchIn(name)

    /** String table of every dex image in a file: plain dex, or dex embedded in an Android 8+ vdex. */
    fun inDex(data: ByteArray): Set<String> {
        val found = LinkedHashSet<String>()
        var at = 0
        while (true) {
            at = nextDex(data, at)
            if (at < 0) return found
            readStrings(data, at, found)
            at += 8
        }
    }

    /** The compiled manifest keeps its strings in UTF-16 or UTF-8. */
    fun inManifest(data: ByteArray): Set<String> =
        (action.findAll(String(data, Charsets.UTF_16LE)) + action.findAll(String(data, Charsets.ISO_8859_1)))
            .map { it.value }.filter(::accepts).toCollection(LinkedHashSet())

    private fun nextDex(data: ByteArray, from: Int): Int {
        for (i in from..data.size - 0x70) {
            if (data[i] == 'd'.code.toByte() && data[i + 1] == 'e'.code.toByte() &&
                data[i + 2] == 'x'.code.toByte() && data[i + 3] == '\n'.code.toByte() && data[i + 7] == 0.toByte()
            ) return i
        }
        return -1
    }

    private fun readStrings(data: ByteArray, base: Int, into: MutableSet<String>) {
        val count = i32(data, base + 0x38)
        val table = i32(data, base + 0x3C)
        if (count !in 1..1_000_000 || table < 0x70) return
        for (index in 0 until count) {
            val entry = base.toLong() + table + index * 4L
            if (entry + 4 > data.size) return
            val start = base.toLong() + i32(data, entry.toInt())
            if (start < base || start >= data.size) continue
            var cursor = start.toInt()
            while (cursor < data.size && data[cursor].toInt() and 0x80 != 0) cursor++
            cursor++
            var end = cursor
            while (end < data.size && data[end] != 0.toByte() && end - cursor <= 121) end++
            if (end - cursor !in 5..120) continue
            val text = String(data, cursor, end - cursor, Charsets.ISO_8859_1)
            if (accepts(text)) into.add(text)
        }
    }

    private fun i32(data: ByteArray, at: Int): Int =
        (data[at].toInt() and 0xFF) or ((data[at + 1].toInt() and 0xFF) shl 8) or
            ((data[at + 2].toInt() and 0xFF) shl 16) or ((data[at + 3].toInt() and 0xFF) shl 24)
}
