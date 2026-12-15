package org.blobora.automotive.launcher.headunit

import java.util.Locale

/** Wording of the readings; pure Kotlin so that rounding and absences are tested. */
object VehicleText {
    const val NOTHING = "Véhicule · Indisponible · Aucune source connectée"

    fun number(reading: VehicleReading?): String =
        if (reading == null) "—" else String.format(Locale.FRANCE, "%.${reading.signal.decimals}f", reading.value)

    fun value(reading: VehicleReading): String = when {
        !reading.signal.isSwitch -> "${number(reading)} ${reading.signal.unit}"
        reading.signal == VehicleSignal.REVERSE || reading.signal == VehicleSignal.LIGHTS ||
            reading.signal == VehicleSignal.INDICATOR_LEFT || reading.signal == VehicleSignal.INDICATOR_RIGHT ->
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
