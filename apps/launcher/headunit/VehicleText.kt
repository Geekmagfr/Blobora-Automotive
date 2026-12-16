package org.blobora.automotive.launcher.headunit

import java.util.Locale

/** Wording of the readings; pure Kotlin so that rounding and absences are tested. */
object VehicleText {
    const val NOTHING = "Véhicule · Indisponible · Aucune source connectée"

    fun number(reading: VehicleReading?): String =
        if (reading == null) "—" else String.format(Locale.FRANCE, "%.${reading.signal.decimals}f", reading.value)

    fun value(reading: VehicleReading): String = when {
        reading.signal == VehicleSignal.CRUISE_MODE -> listOf("Désactivé", "Régulateur", "Régulateur avec consigne", "Limiteur", "Limiteur avec consigne")[reading.value.toInt()]
        reading.signal == VehicleSignal.KEY_POSITION -> listOf("Arrêt", "Accessoires", "Démarrage", "Contact")[reading.value.toInt()]
        reading.signal == VehicleSignal.AC_CONTACT_TRANSITION -> listOf("Accessoires ou arrêt", "Accessoires vers arrêt", "Contact vers accessoires", "Contact établi")[reading.value.toInt()]
        !reading.signal.isSwitch -> "${number(reading)} ${reading.signal.unit}"
        reading.signal == VehicleSignal.REVERSE || reading.signal == VehicleSignal.LIGHTS ||
            reading.signal == VehicleSignal.INDICATOR_LEFT || reading.signal == VehicleSignal.INDICATOR_RIGHT ||
            reading.signal == VehicleSignal.ENGINE_RUNNING || reading.signal == VehicleSignal.ECONOMY_MODE ||
            reading.signal == VehicleSignal.TRAILER || reading.signal == VehicleSignal.HAZARD_LIGHTS ||
            reading.signal == VehicleSignal.DASH_LIGHT_FULL || reading.signal == VehicleSignal.CLUSTER_ACTIVE ||
            reading.signal == VehicleSignal.HAZARD_BUTTON ||
            reading.signal == VehicleSignal.DOOR_LOCKED || reading.signal == VehicleSignal.ESP_ACTIVE ||
            reading.signal == VehicleSignal.GLOW_PLUGS || reading.signal == VehicleSignal.ANY_DOOR_OPEN ||
            reading.signal == VehicleSignal.CRUISE_WHEEL || reading.signal == VehicleSignal.LOW_BEAM ||
            reading.signal == VehicleSignal.HIGH_BEAM || reading.signal == VehicleSignal.FOG_FRONT ||
            reading.signal == VehicleSignal.FOG_REAR || reading.signal == VehicleSignal.AC_ICON ||
            reading.signal == VehicleSignal.AC_ENABLED || reading.signal == VehicleSignal.AIR_RECIRCULATION ||
            reading.signal == VehicleSignal.REAR_WINDOW_HEATER || reading.signal == VehicleSignal.REAR_HEATER_2 ||
            reading.signal == VehicleSignal.AC_COMPRESSOR || reading.signal == VehicleSignal.AC_CONTACT_ON ->
            if (reading.isOn) "Oui" else "Non"
        reading.signal in masculine -> if (reading.isOn) "Ouvert" else "Fermé"
        else -> if (reading.isOn) "Ouverte" else "Fermée"
    }

    /** One line for the home screen: open doors first, then that all is closed, then that data arrives. */
    fun summary(readings: Map<VehicleSignal, VehicleReading>): String {
        if (readings.isEmpty()) return NOTHING
        val openings = VehicleSignal.openings.mapNotNull { readings[it] }
        val open = openings.filter { it.isOn }
        return when {
            open.isNotEmpty() -> "Véhicule · " + open.joinToString(", ") { "${it.signal.label} ${value(it).lowercase(Locale.FRANCE)}" }
            // Only the openings that are really reported are said to be closed.
            openings.size == VehicleSignal.openings.size -> "Véhicule · Tout est fermé"
            openings.isNotEmpty() -> "Véhicule · Ouvrants suivis fermés (${openings.size} sur ${VehicleSignal.openings.size})"
            else -> "Véhicule · Données reçues de l’autoradio"
        }
    }

    private val masculine = setOf(VehicleSignal.TAILGATE, VehicleSignal.HOOD)
}
