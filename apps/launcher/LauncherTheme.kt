package org.blobora.automotive.launcher

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import java.util.Calendar
import java.util.TimeZone

/** Local display preference and offline sunrise/sunset calculation for the Launcher. */
object LauncherTheme {
    const val PREFS = "launcher-display"
    const val MODE = "appearance"
    const val AUTO_TRIGGER = "auto-trigger"
    const val MANUAL_LIGHT = "light"
    const val MANUAL_DARK = "dark"
    const val AUTOMATIC = "auto"
    const val BY_SUN = "sun"
    const val BY_HEADLIGHTS = "headlights"

    data class SunSchedule(
        val sunriseMillis: Long,
        val sunsetMillis: Long,
        val usesStoredLocation: Boolean
    )

    /** Background of the window, the startup screen, the web engine and the native home screen. */
    fun background(light: Boolean): Int =
        if (light) android.graphics.Color.rgb(220, 234, 240) else android.graphics.Color.rgb(16, 36, 58)

    fun mode(context: Context): String = preferences(context).getString(MODE, MANUAL_DARK) ?: MANUAL_DARK

    fun trigger(context: Context): String =
        preferences(context).getString(AUTO_TRIGGER, BY_SUN) ?: BY_SUN

    fun isLight(context: Context, now: Long = System.currentTimeMillis(), lowBeamOn: Boolean? = null): Boolean {
        return when (mode(context)) {
            MANUAL_LIGHT -> true
            MANUAL_DARK -> false
            else -> {
                if (trigger(context) == BY_HEADLIGHTS && lowBeamOn != null) return !lowBeamOn
                // Headlamp observations are not wired into the Launcher until a Vehicle API source is available.
                // Keep the option useful in the meantime by following the same offline solar schedule.
                val schedule = schedule(context, now)
                now >= schedule.sunriseMillis && now < schedule.sunsetMillis
            }
        }
    }

    fun description(context: Context, now: Long = System.currentTimeMillis()): String {
        return when (mode(context)) {
            MANUAL_LIGHT -> "Mode manuel : thème clair."
            MANUAL_DARK -> "Mode manuel : thème sombre."
            else -> if (trigger(context) == BY_HEADLIGHTS) {
                "Phares : le signal véhicule n’est pas encore connecté. En attendant, le thème suit le soleil."
            } else {
                val s = schedule(context, now)
                "Clair de ${clock(s.sunriseMillis)} à ${clock(s.sunsetMillis)} ; sombre le reste du temps. " +
                    if (s.usesStoredLocation) "Position approximative enregistrée localement." else
                        "Position approchée selon le fuseau horaire ; aucune position GPS disponible."
            }
        }
    }

    fun schedule(context: Context, now: Long = System.currentTimeMillis()): SunSchedule {
        val coordinates = coordinates(context)
        val calendar = Calendar.getInstance().apply { timeInMillis = now }
        val n = calendar.get(Calendar.DAY_OF_YEAR)
        val latitude = Math.toRadians(coordinates.first)
        val longitude = coordinates.second

        // NOAA's compact solar-position equations. No weather service, network or location request is used here.
        val gamma = 2.0 * Math.PI / 365.0 * (n - 1)
        val equation = 229.18 * (0.000075 + 0.001868 * Math.cos(gamma) - 0.032077 * Math.sin(gamma) -
            0.014615 * Math.cos(2 * gamma) - 0.040849 * Math.sin(2 * gamma))
        val declination = 0.006918 - 0.399912 * Math.cos(gamma) + 0.070257 * Math.sin(gamma) -
            0.006758 * Math.cos(2 * gamma) + 0.000907 * Math.sin(2 * gamma) -
            0.002697 * Math.cos(3 * gamma) + 0.00148 * Math.sin(3 * gamma)
        val cosHourAngle = (Math.cos(Math.toRadians(90.833)) - Math.sin(latitude) * Math.sin(declination)) /
            (Math.cos(latitude) * Math.cos(declination))
        val hourAngle = if (cosHourAngle in -1.0..1.0) Math.toDegrees(Math.acos(cosHourAngle)) else null

        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, calendar.get(Calendar.YEAR))
            set(Calendar.DAY_OF_YEAR, n)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val utcMidnight = utc.timeInMillis
        // Solar equations return UTC minutes; adding the device offset would shift the instant twice.
        // At polar latitudes there is no sunrise/set, so use a separate 07:00–20:00 local fallback.
        val sunriseMillis: Long
        val sunsetMillis: Long
        if (hourAngle == null) {
            sunriseMillis = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, 7)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            sunsetMillis = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, 20)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        } else {
            val riseMinute = 720.0 - 4.0 * longitude - equation - 4.0 * hourAngle
            val setMinute = 720.0 - 4.0 * longitude - equation + 4.0 * hourAngle
            sunriseMillis = utcMidnight + (riseMinute * 60_000).toLong()
            sunsetMillis = utcMidnight + (setMinute * 60_000).toLong()
        }
        return SunSchedule(
            sunriseMillis,
            sunsetMillis,
            coordinates.third
        )
    }

    fun nextTransitionMillis(context: Context, now: Long = System.currentTimeMillis()): Long {
        val today = schedule(context, now)
        val candidates = listOf(today.sunriseMillis, today.sunsetMillis).filter { it > now }
        if (candidates.isNotEmpty()) return candidates.minOrNull()!!
        val tomorrow = Calendar.getInstance().apply { timeInMillis = now; add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
        return schedule(context, tomorrow).sunriseMillis
    }

    fun rememberLastLocation(context: Context) {
        if (Build.VERSION.SDK_INT >= 23 && context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return
        try {
            val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return
            val location = manager.getProviders(true)
                .mapNotNull { provider -> try { manager.getLastKnownLocation(provider) } catch (_: SecurityException) { null } }
                .filter { it.time > 0L && System.currentTimeMillis() - it.time < 30L * 24L * 60L * 60L * 1000L }
                .maxByOrNull { it.time } ?: return
            val lat = Math.round(location.latitude * 10.0) / 10.0
            val lon = Math.round(location.longitude * 10.0) / 10.0
            if (lat !in -90.0..90.0 || lon !in -180.0..180.0 || (lat == 0.0 && lon == 0.0)) return
            preferences(context).edit().putFloat("latitude", lat.toFloat()).putFloat("longitude", lon.toFloat()).apply()
        } catch (_: SecurityException) {
            // Permission may have been revoked between checking and reading the provider.
        } catch (_: RuntimeException) {
            // Location is optional; the timezone estimate remains available offline.
        }
    }

    private fun coordinates(context: Context): Triple<Double, Double, Boolean> {
        val prefs = preferences(context)
        if (prefs.contains("latitude") && prefs.contains("longitude")) {
            return Triple(prefs.getFloat("latitude", 46.6f).toDouble(), prefs.getFloat("longitude", 2.5f).toDouble(), true)
        }
        val zone = TimeZone.getDefault().id
        val known = when (zone) {
            "Europe/Paris" -> 46.6 to 2.5
            "Europe/Brussels" -> 50.8 to 4.4
            "Europe/London" -> 51.5 to 0.0
            "Europe/Berlin" -> 51.0 to 10.0
            "Europe/Rome" -> 41.9 to 12.5
            "Europe/Madrid" -> 40.4 to -3.7
            "America/Montreal" -> 45.5 to -73.6
            "America/Toronto" -> 43.7 to -79.4
            "America/New_York" -> 40.7 to -74.0
            else -> null
        }
        if (known != null) return Triple(known.first, known.second, false)
        val longitude = TimeZone.getDefault().rawOffset / 3_600_000.0 * 15.0
        return Triple(45.0, longitude.coerceIn(-180.0, 180.0), false)
    }

    private fun preferences(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun clock(millis: Long): String = Calendar.getInstance().apply { timeInMillis = millis }.let {
        "${it.get(Calendar.HOUR_OF_DAY)} h ${it.get(Calendar.MINUTE).toString().padStart(2, '0')}"
    }
}
