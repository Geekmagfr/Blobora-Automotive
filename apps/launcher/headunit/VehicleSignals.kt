package org.blobora.automotive.launcher.headunit

/**
 * What the head unit can tell about the vehicle, in the units shown by the Launcher.
 * [contract] is the Vehicle API v1 name when one exists; the others stay local to the Launcher.
 */
enum class VehicleSignal(
    val key: String,
    val label: String,
    val unit: String,
    val contract: String?,
    val min: Double,
    val max: Double,
    val decimals: Int = 0
) {
    DOOR_FRONT_LEFT("fl", "Porte avant gauche", "", "vehicle.doors.driver", 0.0, 1.0),
    DOOR_FRONT_RIGHT("fr", "Porte avant droite", "", "vehicle.doors.passenger", 0.0, 1.0),
    DOOR_REAR_LEFT("rl", "Porte arrière gauche", "", "vehicle.doors.rearLeft", 0.0, 1.0),
    DOOR_REAR_RIGHT("rr", "Porte arrière droite", "", "vehicle.doors.rearRight", 0.0, 1.0),
    TAILGATE("trunk", "Coffre", "", "vehicle.tailgate", 0.0, 1.0),
    HOOD("hood", "Capot", "", "vehicle.hood", 0.0, 1.0),
    REVERSE("reverse", "Marche arrière", "", "vehicle.gear.reverse", 0.0, 1.0),
    LIGHTS("lights", "Feux", "", "vehicle.lights.lowBeam", 0.0, 1.0),
    INDICATOR_LEFT("ind_left", "Clignotant gauche", "", "vehicle.lights.leftIndicator", 0.0, 1.0),
    INDICATOR_RIGHT("ind_right", "Clignotant droit", "", "vehicle.lights.rightIndicator", 0.0, 1.0),
    SPEED("speed", "Vitesse", "km/h", "vehicle.speed", 0.0, 320.0),
    RPM("rpm", "Régime moteur", "tr/min", "vehicle.rpm", 0.0, 9_000.0),
    FUEL_LITRES("fuel", "Carburant restant", "L", null, 0.0, 150.0),
    FUEL_PERCENT("fuel_pct", "Niveau de carburant", "%", "vehicle.fuel.level", 0.0, 100.0),
    RANGE("range", "Autonomie", "km", "vehicle.fuel.range", 0.0, 2_500.0),
    OUTSIDE("outside", "Température extérieure", "°C", null, -50.0, 70.0, 1),
    COOLANT("coolant", "Température moteur", "°C", "vehicle.engine.temperature", -50.0, 160.0),
    BATTERY("battery", "Batterie", "V", null, 5.0, 30.0, 1),
    ODOMETER("odo", "Kilométrage total", "km", "vehicle.odometer", 0.0, 1_500_000.0),
    CONSUMPTION("cons", "Consommation moyenne", "L/100 km", null, 0.0, 60.0, 1),
    AVERAGE_SPEED("avg", "Vitesse moyenne", "km/h", null, 0.0, 250.0);

    val isSwitch: Boolean get() = ordinal <= INDICATOR_RIGHT.ordinal

    fun accepts(value: Double): Boolean = !value.isNaN() && value in min..max &&
        (!isSwitch || value == 0.0 || value == 1.0)

    companion object {
        val openings = listOf(DOOR_FRONT_LEFT, DOOR_FRONT_RIGHT, DOOR_REAR_LEFT, DOOR_REAR_RIGHT, TAILGATE, HOOD)
        fun of(key: String): VehicleSignal? = values().firstOrNull { it.key == key }
    }
}

/**
 * Where a reading comes from. The order is the priority: what the user taught on this very car wins,
 * then the structured services, then guesses on names, then values read on a screen minutes ago.
 * [holdMillis]: how long a value stays current after the last sign of life of its source.
 */
enum class HeadUnitSource(val label: String, val holdMillis: Long) {
    LEARNED("Apprentissage", 10_000L),
    FYT("Service FYT", 15_000L),
    TOPWAY("Boîtier CAN TopWay", 15_000L),
    SYSTEM_PROPERTIES("Propriétés de l’autoradio", 5_000L),
    CAN_JOURNAL("Journal du boîtier CAN", 60_000L),
    DOOR_WINDOW("Fenêtre des portes", 15_000L),
    BROADCAST("Diffusions de l’autoradio", 300_000L),
    LEARNED_VALUES("Valeurs retrouvées", 60_000L),
    VEHICLE_APP("Application véhicule", 1_200_000L)
}

data class VehicleReading(val signal: VehicleSignal, val value: Double, val source: HeadUnitSource, val atMillis: Long,
    val holdMillis: Long = source.holdMillis) {
    val isOn: Boolean get() = value != 0.0
}

/** Keeps the last reading of every source; never averages, never turns an absence into a zero. */
class VehicleStore {
    private val readings = HashMap<VehicleSignal, MutableMap<HeadUnitSource, VehicleReading>>()
    private val alive = HashMap<HeadUnitSource, Long>()

    /** True when the value shown for this signal may have changed. */
    @Synchronized
    fun publish(signal: VehicleSignal, value: Double, source: HeadUnitSource, now: Long, holdMillis: Long = source.holdMillis): Boolean {
        if (!signal.accepts(value)) return false
        val before = resolve(signal, now)
        readings.getOrPut(signal) { HashMap() }[source] = VehicleReading(signal, value, source, now, holdMillis)
        val after = resolve(signal, now)
        return before?.value != after?.value || before?.source != after?.source
    }

    fun publish(signal: VehicleSignal, on: Boolean, source: HeadUnitSource, now: Long) =
        publish(signal, if (on) 1.0 else 0.0, source, now)

    /** The source still answers: values it only sends on change remain current. */
    @Synchronized
    fun touch(source: HeadUnitSource, now: Long) {
        alive[source] = now
    }

    /** The source is gone or was re-learned: its values must not outlive it. */
    @Synchronized
    fun forget(source: HeadUnitSource) {
        alive.remove(source)
        readings.values.forEach { it.remove(source) }
    }

    @Synchronized
    fun resolve(signal: VehicleSignal, now: Long): VehicleReading? =
        readings[signal]?.values?.filter { isCurrent(it, now) }?.minByOrNull { it.source.ordinal }

    @Synchronized
    fun snapshot(now: Long): Map<VehicleSignal, VehicleReading> =
        VehicleSignal.values().mapNotNull { signal -> resolve(signal, now)?.let { signal to it } }.toMap()

    private fun isCurrent(reading: VehicleReading, now: Long): Boolean {
        val last = maxOf(reading.atMillis, alive[reading.source] ?: reading.atMillis)
        return now - last in 0 until reading.holdMillis
    }
}
