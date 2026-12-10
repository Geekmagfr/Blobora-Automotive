package org.blobora.automotive.launcher

import android.app.Application
import org.blobora.automotive.diagnostic.AndroidDiagnostic
import org.json.JSONObject

/** Collects local capability evidence before launcher screens are activated. */
class LauncherApplication : Application() {
    lateinit var startup: LauncherStartup
        private set

    override fun onCreate() {
        super.onCreate()
        startup = try {
            LauncherStartup.from(AndroidDiagnostic.collect(this))
        } catch (_: RuntimeException) {
            LauncherStartup.unavailable()
        } catch (_: LinkageError) {
            LauncherStartup.unavailable()
        }
    }
}

/** CORE-05-style decision: unknown optional evidence keeps the launcher degraded. */
data class LauncherStartup(val profile: String, val status: String, val detail: String) {
    companion object {
        fun from(report: JSONObject): LauncherStartup {
            val ram = report.optJSONObject("capabilities")
                ?.optJSONObject("ramBytes")
            val ramObserved = ram != null && ram.optString("status") == "observed" &&
                ram.optLong("value", 0L) > 0L
            return if (ramObserved) {
                LauncherStartup("léger", "compatible", "Capacités locales observées ; fonctions coûteuses inactives")
            } else {
                LauncherStartup("léger", "compatible dégradé", "Mémoire non observée ; profil léger conservé")
            }
        }

        fun unavailable() = LauncherStartup("léger", "compatible dégradé", "Diagnostic indisponible ; profil léger conservé")
    }
}
