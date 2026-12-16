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
    AVERAGE_SPEED("avg", "Vitesse moyenne", "km/h", null, 0.0, 250.0),
    INSTANT_CONSUMPTION("inst_cons", "Consommation instantanée", "L/100 km", null, 0.0, 60.0, 1),
    TRIP_DISTANCE_1("trip1", "Distance trajet 1", "km", null, 0.0, 100_000.0, 1),
    TRIP_DISTANCE_2("trip2", "Distance trajet 2", "km", null, 0.0, 100_000.0, 1),
    AVERAGE_CONSUMPTION_1("avg_cons1", "Consommation moyenne trajet 1", "L/100 km", null, 0.0, 60.0, 1),
    AVERAGE_CONSUMPTION_2("avg_cons2", "Consommation moyenne trajet 2", "L/100 km", null, 0.0, 60.0, 1),
    AVERAGE_SPEED_2("avg2", "Vitesse moyenne trajet 2", "km/h", null, 0.0, 250.0),
    OIL_LEVEL("oil_level", "Niveau d’huile", "%", null, 0.0, 100.0, 0),
    OIL_TEMPERATURE("oil_temp", "Température d’huile", "°C", null, -40.0, 160.0, 0),
    SERVICE_DISTANCE("service_distance", "Distance avant entretien", "km", null, -100_000.0, 100_000.0),
    CRUISE_SPEED("cruise_speed", "Consigne régulateur / limiteur", "km/h", null, 0.0, 300.0),
    KEY_POSITION("key_position", "Position de clé", "code", null, 0.0, 3.0),
    DASH_LIGHT_FULL("dash_light_full", "Éclairage plein du combiné", "", null, 0.0, 1.0),
    CLUSTER_ACTIVE("cluster_active", "Combiné actif", "", null, 0.0, 1.0),
    ENGINE_RUNNING("engine_running", "Moteur en marche", "", null, 0.0, 1.0),
    ECONOMY_MODE("economy", "Mode économie", "", null, 0.0, 1.0),
    TRAILER("trailer", "Remorque détectée", "", null, 0.0, 1.0),
    HAZARD_LIGHTS("hazards", "Feux de détresse", "", null, 0.0, 1.0),
    HAZARD_BUTTON("hazard_button", "Bouton de feux de détresse", "", null, 0.0, 1.0),
    DOOR_LOCKED("door_locked", "Verrouillage centralisé", "", null, 0.0, 1.0),
    ESP_ACTIVE("esp", "Contrôle de stabilité", "", null, 0.0, 1.0),
    GLOW_PLUGS("glow_plugs", "Préchauffage moteur", "", null, 0.0, 1.0),
    ANY_DOOR_OPEN("door_open", "Au moins un ouvrant ouvert", "", null, 0.0, 1.0),
    CRUISE_WHEEL("cruise_wheel", "Commande du régulateur au volant", "", null, 0.0, 1.0),
    LOW_BEAM("low_beam", "Feux de croisement", "", null, 0.0, 1.0),
    HIGH_BEAM("high_beam", "Feux de route", "", null, 0.0, 1.0),
    FOG_FRONT("fog_front", "Antibrouillard avant", "", null, 0.0, 1.0),
    FOG_REAR("fog_rear", "Antibrouillard arrière", "", null, 0.0, 1.0),
    AVERAGE_SPEED_RECENT("avg_recent", "Vitesse moyenne récente", "km/h", null, 0.0, 250.0),
    DASHBOARD_BRIGHTNESS("dash_brightness", "Luminosité du combiné", "niveau", null, 0.0, 15.0),
    DASHBOARD_PROGRAMMED_BRIGHTNESS("dash_brightness_set", "Luminosité programmée du combiné", "niveau", null, 0.0, 15.0),
    CRUISE_MODE("cruise_mode", "Régulateur / limiteur", "", null, 0.0, 4.0),
    AC_ICON("ac_icon", "Témoin de climatisation", "", null, 0.0, 1.0),
    AC_ENABLED("ac_enabled", "Climatisation activée", "", null, 0.0, 1.0),
    AIR_RECIRCULATION("air_recirc", "Recyclage d’air", "", null, 0.0, 1.0),
    REAR_WINDOW_HEATER("rear_heater_1", "Dégivrage de lunette arrière", "", null, 0.0, 1.0),
    REAR_HEATER_2("rear_heater_2", "Chauffage arrière", "", null, 0.0, 1.0),
    AC_COMPRESSOR("ac_compressor", "Compresseur de climatisation", "", null, 0.0, 1.0),
    AC_CONTACT_ON("ac_contact_on", "Contact vu par la climatisation", "", null, 0.0, 1.0),
    AC_CONTACT_TRANSITION("ac_contact_transition", "Transition de contact (climatisation)", "code", null, 0.0, 3.0),
    FAN_SPEED_REPORTED("fan_reported", "Soufflerie rapportée (code VAN)", "code", null, 0.0, 255.0),
    FAN_SPEED_SET("fan_set", "Soufflerie calculée par VanLiveConnect", "niveau", null, 0.0, 7.0),
    CONDENSER_PRESSURE("condenser_pressure", "Pression du condenseur", "bar", null, 0.0, 63.5, 1),
    EVAPORATOR_TEMPERATURE("evaporator_temp", "Température de l’évaporateur", "°C", null, -40.0, 300.0, 1);

    val isSwitch: Boolean get() = this in codedSwitches

    fun accepts(value: Double): Boolean = !value.isNaN() && value in min..max &&
        (this !in codedSwitches || value == 0.0 || value == 1.0)

    companion object {
        val openings = listOf(DOOR_FRONT_LEFT, DOOR_FRONT_RIGHT, DOOR_REAR_LEFT, DOOR_REAR_RIGHT, TAILGATE, HOOD)
        private val codedSwitches = setOf(
            DOOR_FRONT_LEFT, DOOR_FRONT_RIGHT, DOOR_REAR_LEFT, DOOR_REAR_RIGHT, TAILGATE, HOOD,
            REVERSE, LIGHTS, INDICATOR_LEFT, INDICATOR_RIGHT, ENGINE_RUNNING, ECONOMY_MODE, TRAILER,
            HAZARD_LIGHTS, DASH_LIGHT_FULL, CLUSTER_ACTIVE, HAZARD_BUTTON, DOOR_LOCKED, ESP_ACTIVE, GLOW_PLUGS, ANY_DOOR_OPEN,
            CRUISE_WHEEL, LOW_BEAM, HIGH_BEAM, FOG_FRONT, FOG_REAR, AC_ICON, AC_ENABLED, AIR_RECIRCULATION,
            REAR_WINDOW_HEATER, REAR_HEATER_2, AC_COMPRESSOR, AC_CONTACT_ON
        )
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
    VAN_LIVE_CONNECT("Passerelle VAN", 15_000L),
    VAN_LIVE_CONNECT_PACKETS("Trames VAN", 15_000L),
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

/** A source-labelled scalar preserved from VanLiveConnect's already-decoded JSON display events. */
data class VanLiveConnectField(val key: String, val value: String, val atMillis: Long, val iden: Int? = null)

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
