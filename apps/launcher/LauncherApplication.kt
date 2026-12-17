package org.blobora.automotive.launcher

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import com.andrerinas.openheadunit.App
import org.blobora.automotive.diagnostic.AndroidDiagnostic
import org.blobora.automotive.launcher.headunit.HeadUnitMonitor
import org.json.JSONObject
import kotlin.concurrent.thread

/** Collects local capability evidence in the background, without delaying the startup screen. */
class LauncherApplication : App() {
    private val main = Handler(Looper.getMainLooper())
    private val waiting = ArrayList<(LauncherStartup) -> Unit>()
    private var trace: StartupTrace? = null
    var startup: LauncherStartup? = null
        private set

    override fun onCreate() {
        super.onCreate()
        main.postDelayed({ publish(LauncherStartup.unavailable()) }, DIAGNOSTIC_LIMIT_MILLIS)
        thread(name = "startup-diagnostic") {
            val result = try {
                LauncherStartup.from(AndroidDiagnostic.collect(this))
            } catch (_: RuntimeException) {
                LauncherStartup.unavailable()
            } catch (_: LinkageError) {
                LauncherStartup.unavailable()
            }
            main.post { publish(result) }
        }
        // After the first screens: reading the vehicle must not delay the startup.
        main.postDelayed({ HeadUnitMonitor.start(this) }, VEHICLE_DELAY_MILLIS)
    }

    /** Main thread only. Runs at once when the diagnostic is already known. */
    fun whenReady(callback: (LauncherStartup) -> Unit) {
        val known = startup
        if (known != null) callback(known) else waiting.add(callback)
    }

    fun cancel(callback: (LauncherStartup) -> Unit) {
        waiting.remove(callback)
    }

    /** One startup per process; counted from the process start when the home screen opened it. */
    fun startupTrace(): StartupTrace = trace ?: run {
        val now = SystemClock.elapsedRealtime()
        val process = if (Build.VERSION.SDK_INT >= 24) Process.getStartElapsedRealtime() else now
        StartupTrace(if (now - process < StartupTrace.MAX_MILLIS) process else now).also { trace = it }
    }

    private fun publish(result: LauncherStartup) {
        if (startup != null) return
        startup = result
        val callbacks = waiting.toList()
        waiting.clear()
        callbacks.forEach { it(result) }
    }

    private companion object {
        const val DIAGNOSTIC_LIMIT_MILLIS = 3_000L
        const val VEHICLE_DELAY_MILLIS = 1_500L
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
