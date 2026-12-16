package org.blobora.automotive.launcher.headunit

/** A decoded VanLiveConnect field, kept only while its source is fresh. */
enum class VanStalkButton {
    NEXT, PREVIOUS, VOLUME_UP, VOLUME_DOWN, SOURCE
}

/** Input events from the radio stalk. They are local UI events; they never write to VAN. */
sealed class VanStalkEvent {
    data class Button(val button: VanStalkButton, val pressed: Boolean, val atMillis: Long) : VanStalkEvent()
    data class Wheel(val position: Int, val rollover: Int, val atMillis: Long) : VanStalkEvent()
}

data class VanStalkState(
    val buttons: Map<VanStalkButton, Boolean>,
    val wheelPosition: Int,
    val wheelRollover: Int
)

/** VanLiveConnect identifiers and the fields its JSON display stream publishes. */
object VanLiveConnectDecoder {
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
    const val WHEEL_SPEED = 0x744
    const val ODOMETER = 0x8FC
    const val COM2000 = 0x450
    const val CD_CHANGER_COMMAND = 0x8EC
    const val MFD_TO_HEAD_UNIT = 0x8D4

    private val supportedPrefixes = listOf(
        "dash_", "contact_key_", "engine_", "economy_", "in_reverse", "trailer", "coolant_", "odometer_",
        "exterior_", "door_", "exp_", "inst_", "distance_", "avg_", "delivered_", "hazard_", "dashboard_",
        "esp", "fuel_", "instrument_cluster", "speed_regulator", "lights", "auto_gearbox", "oil_",
        "cruise_control", "ac_", "recirc", "rear_heater_", "reported_fan_speed", "set_fan_speed",
        "condenser_", "evaporator_", "mfd_", "vin", "head_unit_", "audio_", "tape_", "cd_", "volume",
        "ext_mute", "mute", "bass", "treble", "loudness", "fader", "balance", "auto_volume", "large_screen",
        "mfd_popup", "alarm_", "notification_", "doors_locked", "small_screen", "trip_computer_",
        "wheel_speed", "wheel_pulse", "wheel_pulses", "com2000_", "display_to_head_unit", "cd_changer_",
        "vehicle_speed", "vehicle_rpm", "device_report_", "radio_", "language", "temperature_unit",
        "distance_unit", "time_unit", "audio_settings_"
    )

    /** Do not retain navigation payloads; the Launcher has no navigation consumer. */
    fun supportsField(key: String): Boolean =
        !key.startsWith("satnav_") && !key.startsWith("navigation_") &&
            supportedPrefixes.any(key::startsWith)

    fun idenForField(key: String): Int? = when {
        key == "vin" -> VIN
        key.startsWith("head_unit_stalk_") -> HEAD_UNIT_STALK
        key.startsWith("com2000_") -> COM2000
        key.startsWith("device_report_") || key.startsWith("radio_") -> DEVICE_REPORT
        key.startsWith("head_unit_update_") -> MFD_TO_HEAD_UNIT
        key == "alarm_list" || key.startsWith("notification_") || key == "doors_locked" -> CAR_STATUS_2
        key == "mfd_language" || key == "mfd_temperature_unit" || key == "mfd_distance_unit" || key == "mfd_time_unit" -> MFD_LANGUAGE_UNITS
        key == "mfd_status" || key == "small_screen" || key == "trip_computer_screen_tab" -> MFD_STATUS
        key.startsWith("head_unit_report") || key == "head_unit_button_pressed" -> DEVICE_REPORT
        key.startsWith("cd_changer_command") -> CD_CHANGER_COMMAND
        key.startsWith("cd_changer") -> CD_CHANGER
        key.startsWith("cd_") || key.startsWith("tape_") -> HEAD_UNIT
        key == "display_to_head_unit" || key.startsWith("display_to_head_unit_") -> MFD_TO_HEAD_UNIT
        key.startsWith("wheel_speed") || key.startsWith("wheel_pulse") -> WHEEL_SPEED
        key == "odometer_2" -> ODOMETER
        key == "vehicle_speed" || key == "vehicle_rpm" || key == "engine_rpm" -> DASHBOARD
        key.startsWith("audio_") || key == "volume" || key == "volume_update" || key == "volume_perc" ||
            key == "head_unit_power" || key == "tape_present" || key == "cd_present" || key == "ext_mute" ||
            key == "mute" || key == "bass" || key == "bass_update" || key == "treble" || key == "treble_update" ||
            key == "loudness" || key == "fader" || key == "fader_update" || key == "balance" || key == "balance_update" ||
            key == "auto_volume" || key == "large_screen" || key == "mfd_popup" -> AUDIO_SETTINGS
        key.startsWith("head_unit_") -> HEAD_UNIT
        key == "language" -> MFD_LANGUAGE_UNITS
        key.startsWith("mfd_") -> MFD_STATUS
        key.startsWith("aircon_") || key.startsWith("ac_") || key.startsWith("recirc") || key.startsWith("rear_heater_") ||
            key.startsWith("reported_fan") || key.startsWith("set_fan") || key.startsWith("condenser_") || key.startsWith("evaporator_") -> AIRCON_1
        key.startsWith("wheel_") -> WHEEL_SPEED
        key.startsWith("odometer") -> ENGINE
        key.startsWith("lights") || key.startsWith("cruise_control") || key.startsWith("fuel_level") || key.startsWith("oil_") -> LIGHTS_STATUS
        key == "hazard_lights_button" || key == "door_lock" -> DASHBOARD_BUTTONS
        key == "door_open" -> LIGHTS_STATUS
        key.startsWith("trip_computer_") || key.startsWith("door_") || key.startsWith("avg_") || key.startsWith("distance_") || key.startsWith("inst_") || key.startsWith("exp_") -> CAR_STATUS_1
        key.startsWith("contact_key_") || key.startsWith("economy_") || key.startsWith("dash_") || key.startsWith("engine_") || key.startsWith("coolant_") || key.startsWith("exterior_") || key.startsWith("in_reverse") || key == "trailer" -> ENGINE
        else -> null
    }

    /** VanLiveConnect 0x9C4 payload: two data bytes after the transport has checked the packet CRC. */
    fun stalk(iden: Int, payload: ByteArray): VanStalkState? {
        if (iden != HEAD_UNIT_STALK || payload.size != 2) return null
        val flags = payload[0].toInt() and 0xFF
        return VanStalkState(
            buttons = linkedMapOf(
                VanStalkButton.NEXT to (flags and 0x80 != 0),
                VanStalkButton.PREVIOUS to (flags and 0x40 != 0),
                VanStalkButton.VOLUME_UP to (flags and 0x08 != 0),
                VanStalkButton.VOLUME_DOWN to (flags and 0x04 != 0),
                VanStalkButton.SOURCE to (flags and 0x02 != 0)
            ),
            wheelPosition = (payload[1].toInt() and 0xFF) - 0x80,
            wheelRollover = (flags ushr 4) and 0x03
        )
    }

    /** Convert the corresponding VanLiveConnect JSON fields to the Launcher’s existing common signals. */
    fun vehicleSignals(fields: Map<String, String>): Map<VehicleSignal, Double> {
        fun number(key: String): Double? = fields[key]?.replace(',', '.')?.toDoubleOrNull()
        fun switch(key: String): Double? = when (fields[key]?.uppercase()) {
            "YES", "ON", "OPEN", "TRUE", "1" -> 1.0
            "NO", "OFF", "CLOSED", "FALSE", "0" -> 0.0
            else -> null
        }
        val metric = fields["mfd_distance_unit"] != "MILES_YARDS"
        val celsius = fields["mfd_temperature_unit"] != "FAHRENHEIT"
        fun distance(value: Double) = if (metric) value else value * 1.609344
        fun temperature(value: Double) = if (celsius) value else (value - 32.0) * 5.0 / 9.0
        val values = linkedMapOf<VehicleSignal, Double>()
        fun numeric(signal: VehicleSignal, key: String, convert: (Double) -> Double = { it }) {
            number(key)?.let(convert)?.takeIf(signal::accepts)?.let { values[signal] = it }
        }
        fun binary(signal: VehicleSignal, key: String) { switch(key)?.let { values[signal] = it } }

        numeric(VehicleSignal.SPEED, "vehicle_speed", ::distance)
        numeric(VehicleSignal.RPM, "vehicle_rpm")
        if (VehicleSignal.RPM !in values) numeric(VehicleSignal.RPM, "engine_rpm")
        numeric(VehicleSignal.COOLANT, "coolant_temp", ::temperature)
        numeric(VehicleSignal.OUTSIDE, "exterior_temp", ::temperature)
        numeric(VehicleSignal.ODOMETER, "odometer_1", ::distance)
        if (VehicleSignal.ODOMETER !in values) numeric(VehicleSignal.ODOMETER, "odometer_2", ::distance)
        numeric(VehicleSignal.RANGE, "distance_to_empty", ::distance)
        numeric(VehicleSignal.AVERAGE_SPEED, "avg_speed_1", ::distance)
        numeric(VehicleSignal.CONSUMPTION, "inst_consumption")
        if ("fuel_level_perc" in fields) {
            number("fuel_level_perc")?.takeIf(VehicleSignal.FUEL_PERCENT::accepts)?.let { values[VehicleSignal.FUEL_PERCENT] = it }
        }
        if ("fuel_level" in fields) {
            number("fuel_level")?.let { amount ->
                val litres = if (fields["fuel_level_unit"] == "gl") amount * 3.785412 else amount
                if (VehicleSignal.FUEL_LITRES.accepts(litres)) values[VehicleSignal.FUEL_LITRES] = litres
            }
        }
        binary(VehicleSignal.DOOR_FRONT_LEFT, "door_front_left")
        binary(VehicleSignal.DOOR_FRONT_RIGHT, "door_front_right")
        binary(VehicleSignal.DOOR_REAR_LEFT, "door_rear_left")
        binary(VehicleSignal.DOOR_REAR_RIGHT, "door_rear_right")
        binary(VehicleSignal.TAILGATE, "door_boot")
        binary(VehicleSignal.REVERSE, "in_reverse")
        binary(VehicleSignal.LIGHTS, "lights")
        binary(VehicleSignal.INDICATOR_LEFT, "com2000_turn_signal_left")
        binary(VehicleSignal.INDICATOR_RIGHT, "com2000_turn_signal_right")
        return values
    }

    fun stalk(fields: Map<String, String>): VanStalkState? {
        val buttons = linkedMapOf(
            VanStalkButton.NEXT to "head_unit_stalk_button_next",
            VanStalkButton.PREVIOUS to "head_unit_stalk_button_prev",
            VanStalkButton.VOLUME_UP to "head_unit_stalk_button_volume_up",
            VanStalkButton.VOLUME_DOWN to "head_unit_stalk_button_volume_down",
            VanStalkButton.SOURCE to "head_unit_stalk_button_source"
        )
        if (buttons.values.none(fields::containsKey) && "head_unit_stalk_wheel" !in fields) return null
        val states = buttons.mapValues { (_, key) -> fields[key]?.uppercase() in setOf("ON", "YES", "TRUE", "1") }
        val wheel = fields["head_unit_stalk_wheel"]?.toIntOrNull() ?: 0
        val rollover = fields["head_unit_stalk_wheel_rollover"]?.toIntOrNull()?.takeIf { it in 0..3 } ?: 0
        return VanStalkState(states, wheel, rollover)
    }
}
