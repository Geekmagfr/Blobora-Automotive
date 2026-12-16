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

    /** IDEN table from VanLiveConnect/VanIden.h (MIT, Erik Tromp). */
    object VanLiveConnectIden {
        const val VIN = 0xE24
        const val ENGINE = 0x8A4
        const val HEAD_UNIT_STALK = 0x9C4
        const val LIGHTS_STATUS = 0x4FC
        const val DEVICE_REPORT = 0x8C4
        const val CAR_STATUS_1 = 0x564
        const val CAR_STATUS_2 = 0x524
        const val DASHBOARD = 0x824
        const val DASHBOARD_BUTTONS = 0x664
        const val HEAD_UNIT = 0x554
        const val MFD_LANGUAGE_UNITS = 0x984
        const val AUDIO_SETTINGS = 0x4D4
        const val MFD_STATUS = 0x5E4
        const val AIRCON_1 = 0x464
        const val AIRCON_2 = 0x4DC
        const val CD_CHANGER = 0x4EC
        const val SATNAV_STATUS_1 = 0x54E
        const val SATNAV_STATUS_2 = 0x7CE
        const val SATNAV_STATUS_3 = 0x8CE
        const val SATNAV_GUIDANCE_DATA = 0x9CE
        const val SATNAV_GUIDANCE = 0x64E
        const val SATNAV_REPORT = 0x6CE
        const val MFD_TO_SATNAV = 0x94E
        const val SATNAV_TO_MFD = 0x74E
        const val SATNAV_DOWNLOADING = 0x6F4
        const val SATNAV_DOWNLOADED_1 = 0xA44
        const val SATNAV_DOWNLOADED_2 = 0xAC4
        const val WHEEL_SPEED = 0x744
        const val ODOMETER = 0x8FC
        const val COM2000 = 0x450
        const val CD_CHANGER_COMMAND = 0x8EC
        const val MFD_TO_HEAD_UNIT = 0x8D4
        const val AIRCON_DIAGNOSTIC = 0xADC
        const val AIRCON_DIAGNOSTIC_COMMAND = 0xA5C
        const val SATNAV_GPS_INFO = 0xB0E
    }

    /** Decodes vehicle signals from the raw payloads documented by VanLiveConnect. */
    fun vanLiveConnect(iden: Int, data: ByteArray): Map<VehicleSignal, Double> {
        fun u8(at: Int) = data[at].toInt() and 0xFF
        fun u16(at: Int) = (u8(at) shl 8) or u8(at + 1)

        if (iden == VanLiveConnectIden.CAR_STATUS_1) {
            // VanLiveConnect expects 27 data bytes for 0x564; byte 7 has five door/boot bits.
            if (data.size != 27) return emptyMap()
            val openings = u8(7)
            val readings = linkedMapOf(
                VehicleSignal.DOOR_FRONT_RIGHT to bit(openings and 0x80 != 0),
                VehicleSignal.DOOR_FRONT_LEFT to bit(openings and 0x40 != 0),
                VehicleSignal.DOOR_REAR_RIGHT to bit(openings and 0x20 != 0),
                VehicleSignal.DOOR_REAR_LEFT to bit(openings and 0x10 != 0),
                VehicleSignal.TAILGATE to bit(openings and 0x08 != 0)
            )
            fun add(signal: VehicleSignal, value: Double, valid: Boolean = true) {
                if (valid && signal.accepts(value)) readings[signal] = value
            }
            add(VehicleSignal.AVERAGE_SPEED, u8(11).toDouble())
            add(VehicleSignal.AVERAGE_SPEED_2, u8(12).toDouble())
            add(VehicleSignal.AVERAGE_SPEED_RECENT, u8(13).toDouble())
            add(VehicleSignal.TRIP_DISTANCE_1, u16(14).toDouble(), u16(14) != 0xFFFF)
            add(VehicleSignal.AVERAGE_CONSUMPTION_1, u16(16) / 10.0, u16(16) != 0xFFFF)
            add(VehicleSignal.TRIP_DISTANCE_2, u16(18).toDouble(), u16(18) != 0xFFFF)
            add(VehicleSignal.AVERAGE_CONSUMPTION_2, u16(20) / 10.0, u16(20) != 0xFFFF)
            add(VehicleSignal.INSTANT_CONSUMPTION, u16(22) / 10.0, u16(22) != 0xFFFF)
            add(VehicleSignal.RANGE, u16(24).toDouble(), u16(24) != 0xFFFF)
            return readings
        }

        if (iden == VanLiveConnectIden.DASHBOARD) {
            if (data.size != 7) return emptyMap()
            val rpmRaw = u16(0)
            val speedRaw = u16(2)
            return buildMap {
                if (rpmRaw != 0xFFFF) put(VehicleSignal.RPM, rpmRaw / 8.0)
                if (speedRaw != 0xFFFF) put(VehicleSignal.SPEED, speedRaw / 100.0)
            }
        }

        if (iden == VanLiveConnectIden.ENGINE) {
            if (data.size != 7) return emptyMap()
            val status = u8(1)
            val dash = u8(0)
            val coolant = u8(2)
            val odometerRaw = (u8(3) shl 16) or (u8(4) shl 8) or u8(5)
            val exteriorRaw = u8(6)
            return buildMap {
                put(VehicleSignal.DASHBOARD_BRIGHTNESS, (dash and 0x0F).toDouble())
                put(VehicleSignal.DASH_LIGHT_FULL, bit(dash and 0x80 != 0))
                put(VehicleSignal.KEY_POSITION, (status and 0x03).toDouble())
                put(VehicleSignal.ENGINE_RUNNING, bit(status and 0x04 != 0))
                put(VehicleSignal.ECONOMY_MODE, bit(status and 0x10 != 0))
                put(VehicleSignal.REVERSE, bit(status and 0x20 != 0))
                put(VehicleSignal.TRAILER, bit(status and 0x40 != 0))
                if (coolant != 0xFF) put(VehicleSignal.COOLANT, (coolant - 38).toDouble())
                if (odometerRaw != 0xFFFFFF) put(VehicleSignal.ODOMETER, odometerRaw / 10.0)
                if (exteriorRaw != 0xFF) put(VehicleSignal.OUTSIDE, exteriorRaw / 2.0 - 40.0)
            }.filter { (signal, value) -> signal.accepts(value) }
        }

        if (iden == VanLiveConnectIden.DASHBOARD_BUTTONS) {
            if (data.size != 11 && data.size != 12) return emptyMap()
            val fuelHalfLitres = u8(4)
            return buildMap {
                put(VehicleSignal.HAZARD_BUTTON, bit(u8(0) and 0x02 != 0))
                put(VehicleSignal.DOOR_LOCKED, bit(u8(2) and 0x40 != 0))
                put(VehicleSignal.DASHBOARD_PROGRAMMED_BRIGHTNESS, (u8(2) and 0x0F).toDouble())
                put(VehicleSignal.ESP_ACTIVE, bit(u8(3) and 0x02 != 0))
                if (fuelHalfLitres in 1..200) put(VehicleSignal.FUEL_LITRES, fuelHalfLitres / 2.0)
            }
        }

        if (iden == VanLiveConnectIden.LIGHTS_STATUS) {
            if (data.size != 11 && data.size != 14) return emptyMap()
            val readings = LinkedHashMap<VehicleSignal, Double>()
            val cluster = u8(0)
            val lightFlags = u8(5)
            readings[VehicleSignal.LIGHTS] = bit(lightFlags and 0x80 != 0)
            readings[VehicleSignal.LOW_BEAM] = bit(lightFlags and 0x80 != 0)
            readings[VehicleSignal.HIGH_BEAM] = bit(lightFlags and 0x40 != 0)
            readings[VehicleSignal.FOG_FRONT] = bit(lightFlags and 0x20 != 0)
            readings[VehicleSignal.FOG_REAR] = bit(lightFlags and 0x10 != 0)
            readings[VehicleSignal.INDICATOR_RIGHT] = bit(lightFlags and 0x08 != 0)
            readings[VehicleSignal.INDICATOR_LEFT] = bit(lightFlags and 0x04 != 0)
            readings[VehicleSignal.HAZARD_LIGHTS] = bit(cluster and 0x20 != 0)
            readings[VehicleSignal.CLUSTER_ACTIVE] = bit(cluster and 0x80 != 0)
            readings[VehicleSignal.GLOW_PLUGS] = bit(cluster and 0x04 != 0)
            readings[VehicleSignal.CRUISE_WHEEL] = bit(cluster and 0x40 != 0)
            readings[VehicleSignal.ANY_DOOR_OPEN] = bit(u8(1) and 0x01 != 0)
            val distanceToService20 = ((u8(2) and 0x7F) shl 8) or u8(3)
            val overdue = u8(2) and 0x80 != 0
            readings[VehicleSignal.SERVICE_DISTANCE] = (distanceToService20 * 20.0) * if (overdue) -1 else 1
            if (data.size == 14) {
                val cruiseRaw = u8(11)
                val cruiseMode = when (cruiseRaw) {
                    0x41 -> 0.0
                    0x49 -> 1.0
                    0x59 -> 2.0
                    0x81 -> 3.0
                    0x89 -> 4.0
                    else -> null
                }
                if (cruiseMode != null) readings[VehicleSignal.CRUISE_MODE] = cruiseMode
                if (cruiseRaw in setOf(0x49, 0x59, 0x81, 0x89)) readings[VehicleSignal.CRUISE_SPEED] = u8(12).toDouble()
            }
            val fuelPercent = u8(7)
            if (fuelPercent <= 120) readings[VehicleSignal.FUEL_PERCENT] = minOf(fuelPercent, 100).toDouble()
            val oilLevelRaw = u8(8)
            readings[VehicleSignal.OIL_LEVEL] = (oilLevelRaw * 100.0 / 85.0).coerceAtMost(100.0)
            val oilTempRaw = u8(6)
            if (oilTempRaw != 0xFF) readings[VehicleSignal.OIL_TEMPERATURE] = (oilTempRaw - 40).toDouble()
            return readings.filter { (signal, value) -> signal.accepts(value) }
        }

        if (iden == VanLiveConnectIden.AIRCON_1) {
            if (data.size != 5) return emptyMap()
            val flags = u8(0)
            val rearHeater = flags and 0x01 != 0
            val acIcon = flags and 0x10 != 0
            val reportedFan = u8(4)
            val adjustedFan = (reportedFan - (if (rearHeater) 12 else 0) - (if (acIcon) 2 else 0)) and 0xFF
            val normalizedFan = when {
                adjustedFan >= 18 -> 7
                adjustedFan >= 10 -> 6
                adjustedFan >= 8 -> 5
                adjustedFan == 7 -> 4
                adjustedFan >= 5 -> 3
                adjustedFan == 4 -> 2
                adjustedFan == 3 -> 1
                else -> 0
            }
            return mapOf(
                VehicleSignal.AC_ICON to bit(acIcon),
                VehicleSignal.AIR_RECIRCULATION to bit(flags and 0x04 != 0),
                VehicleSignal.REAR_WINDOW_HEATER to bit(rearHeater),
                VehicleSignal.FAN_SPEED_REPORTED to reportedFan.toDouble(),
                VehicleSignal.FAN_SPEED_SET to normalizedFan.toDouble()
            )
        }

        if (iden == VanLiveConnectIden.AIRCON_2) {
            if (data.size != 7) return emptyMap()
            val status = u8(0)
            val contact = when (u8(1)) {
                0x1C -> 0.0 // ACC_OR_OFF
                0x18 -> 1.0 // ACC -> OFF
                0x04 -> 2.0 // ON -> ACC
                0x00 -> 3.0 // ON
                else -> null
            }
            val pressure = u8(2)
            val evaporatorRaw = u16(3)
            return buildMap {
                put(VehicleSignal.AC_CONTACT_ON, bit(status and 0x80 != 0))
                put(VehicleSignal.AC_ENABLED, bit(status and 0x40 != 0))
                put(VehicleSignal.REAR_HEATER_2, bit(status and 0x20 != 0))
                put(VehicleSignal.AC_COMPRESSOR, bit(status and 0x01 != 0))
                if (contact != null) put(VehicleSignal.AC_CONTACT_TRANSITION, contact)
                if (pressure != 0xFF) put(VehicleSignal.CONDENSER_PRESSURE, pressure / 4.0)
                if (evaporatorRaw != 0xFFFF) put(VehicleSignal.EVAPORATOR_TEMPERATURE, evaporatorRaw / 10.0 - 40.0)
            }
        }

        return emptyMap()
    }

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
