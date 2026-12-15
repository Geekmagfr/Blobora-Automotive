package org.blobora.automotive.launcher.headunit

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.Process
import android.os.SystemClock
import org.blobora.automotive.launcher.LauncherJournal
import java.io.File
import java.util.concurrent.CopyOnWriteArraySet
import java.util.zip.ZipFile
import kotlin.concurrent.thread

/** Raw values as published by the head unit, for the learning screens. Called on background threads. */
interface RawSink {
    fun text(key: String, value: String)
    fun message(key: String, data: ByteArray)
}

/**
 * Reads what the CAN box and the head unit already decoded. It only listens: nothing is sent to the
 * vehicle, to the box or to the head unit. Absent sources cost one check and stay silent.
 */
object HeadUnitMonitor {
    private const val PREFS = "launcher-head-unit"
    private const val ENABLED = "enabled"
    private const val TOPIC = "véhicule"

    val store = VehicleStore()
    private val main = Handler(Looper.getMainLooper())
    private val listeners = CopyOnWriteArraySet<() -> Unit>()
    private val sinks = CopyOnWriteArraySet<RawSink>()
    private val notify = Runnable { listeners.forEach { it() } }

    private var context: Context? = null
    private var worker: HandlerThread? = null
    private var handler: Handler? = null
    private var fyt: FytLink? = null
    private var topWay: TopWayLink? = null
    private val fytOpenings = FytOpenings()
    @Volatile private var logcat: java.lang.Process? = null
    @Volatile private var running = false
    private var listenedActions = emptySet<String>()
    private val found = java.util.Collections.synchronizedSet(LinkedHashSet<HeadUnitSource>())

    fun enabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(ENABLED, enabled).apply()
        if (enabled) start(context) else stop()
    }

    /** Main thread. */
    fun start(source: Context) {
        val app = source.applicationContext
        if (running || !enabled(app)) return
        running = true
        context = app
        val started = HandlerThread("head-unit", Process.THREAD_PRIORITY_BACKGROUND).apply { start() }
        val background = Handler(started.looper)
        worker = started
        handler = background
        background.post(propertyPoll)
        background.post {
            if (FytLink.isPresent(app)) {
                val link = FytLink(app, background, ::onFyt) { connected ->
                    if (!connected) {
                        fytOpenings.reset()
                        store.forget(HeadUnitSource.FYT)
                        changed()
                    }
                }
                fyt = link
                link.start()
            }
            if (TopWayLink.isPresent()) {
                topWay = TopWayLink(started.looper, ::onTopWay).also { if (!it.start()) LauncherJournal.append(app, TOPIC, "service TopWay présent mais refusé") }
            }
            listenToBroadcasts(app, background)
        }
        startJournalReader(app)
    }

    /** Main thread. */
    fun stop() {
        if (!running) return
        running = false
        try { context?.unregisterReceiver(receiver) } catch (_: IllegalArgumentException) { }
        val background = handler
        background?.removeCallbacks(propertyPoll)
        background?.post { fyt?.stop(); topWay?.stop(); fyt = null; topWay = null }
        worker?.quitSafely()
        logcat?.destroy()
        logcat = null
        worker = null
        handler = null
        HeadUnitSource.values().forEach(store::forget)
        found.clear()
        changed()
    }

    fun addListener(listener: () -> Unit) { listeners.add(listener) }
    fun removeListener(listener: () -> Unit) { listeners.remove(listener) }
    fun addSink(sink: RawSink) { sinks.add(sink) }
    fun removeSink(sink: RawSink) { sinks.remove(sink) }

    fun now(): Long = SystemClock.elapsedRealtime()
    fun reading(signal: VehicleSignal): VehicleReading? = store.resolve(signal, now())
    fun snapshot(): Map<VehicleSignal, VehicleReading> = store.snapshot(now())

    /** Short technical summary for the settings screen. */
    fun description(): String {
        if (!running) return "Lecture désactivée."
        val links = listOfNotNull(
            "service FYT relié".takeIf { fyt?.connected == true },
            "service FYT présent, en attente".takeIf { fyt != null && fyt?.connected != true },
            "service TopWay relié".takeIf { topWay?.connected == true },
            "journal du boîtier CAN autorisé".takeIf { logcat != null }
        )
        val heard = synchronized(found) { found.map { it.label } }
        return (if (heard.isEmpty()) "Aucune donnée véhicule reçue pour l’instant." else "Données reçues : ${heard.joinToString(", ")}.") +
            (if (links.isEmpty()) "" else " ${links.joinToString(", ").replaceFirstChar { it.uppercase() }}.") +
            " ${listenedActions.size} diffusions écoutées."
    }

    /** Any background thread. */
    internal fun publish(values: Map<VehicleSignal, Double>, source: HeadUnitSource) {
        if (!running || values.isEmpty()) return
        val now = now()
        if (found.add(source)) context?.let { LauncherJournal.append(it, TOPIC, "source active : ${source.label}") }
        // No short-circuit: every value must be stored.
        if (values.map { (signal, value) -> store.publish(signal, value, source, now) }.any { it }) changed()
    }

    private fun changed() {
        main.removeCallbacks(notify)
        main.postDelayed(notify, 60L)
    }

    internal fun rawText(key: String, value: String) = sinks.forEach { it.text(key, value) }
    internal fun rawMessage(key: String, data: ByteArray) = sinks.forEach { it.message(key, data) }

    /* ---- System properties ---- */

    private val propertyPoll = object : Runnable {
        override fun run() {
            if (!running) return
            val values = HeadUnitDecoders.properties(SystemProperties::get)
            publish(values, HeadUnitSource.SYSTEM_PROPERTIES)
            if (fyt?.connected == true) store.touch(HeadUnitSource.FYT, now())
            if (topWay?.connected == true) store.touch(HeadUnitSource.TOPWAY, now())
            handler?.postDelayed(this, if (values.isEmpty()) 5_000L else 250L)
        }
    }

    /* ---- FYT ---- */

    private fun onFyt(module: Int, code: Int, ints: IntArray) {
        if (code == FytLink.CODE_FRAME) {
            // `5A A5 length command data… sum`: one key per command, so that contents do not mix.
            if (ints.size >= 5 && ints[0] and 0xFF == 0x5A && ints[1] and 0xFF == 0xA5) {
                val data = ByteArray(ints.size - 5) { ints[it + 4].toByte() }
                rawMessage("Y:F/%02X".format(ints[3] and 0xFF), data)
            }
            return
        }
        rawMessage("Y:$module/$code", ByteArray(ints.size * 4) { (ints[it / 4] shr (24 - 8 * (it % 4))).toByte() })
        val openings = fytOpenings.update(code, ints[0])
        if (fytOpenings.disproved) {
            store.forget(HeadUnitSource.FYT)
            changed()
        }
        publish(openings, HeadUnitSource.FYT)
    }

    /* ---- TopWay ---- */

    private fun onTopWay(what: Int, arg1: Int, data: ByteArray?) {
        val message = what and 0xFFFF
        if (data != null) rawMessage("T:%04X/%02X/%d".format(message, arg1 and 0xFF, data.size), data)
        else rawText("T:%04X".format(message), arg1.toString())
        publish(HeadUnitDecoders.topWay(what, arg1, data), HeadUnitSource.TOPWAY)
    }

    /* ---- Broadcasts ---- */

    private val knownActions = setOf(
        "com.microntek.canbusdisplay", "com.syu.canbus.door", "com.nwd.action.ACTION_CAN_INFO", "com.can.doorinfo",
        "android.intent.action.CANBUS", "android.intent.action.BACKCAR", "com.android.backcar",
        "com.reglink.action.reverse_state_changed"
    )
    private val vehiclePackage = Regex("can|car|vehicle|radar|door|mcu|syu|microntek|\\btw\\b|\\bts\\b|nwd|hcn|fyt|reglink|junsun", RegexOption.IGNORE_CASE)
    private val privatePackage = Regex("phone|dialer|contact|sms|messag|bluetooth|mail|carrier|calendar|carplay|com\\.google|com\\.android", RegexOption.IGNORE_CASE)

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val values = LinkedHashMap<VehicleSignal, Double>()
            try {
                val extras = intent.extras ?: return
                for (name in extras.keySet()) {
                    @Suppress("DEPRECATION")
                    val value = extras.get(name) ?: continue
                    val key = "B:$action/$name"
                    when (value) {
                        is ByteArray -> if (value.size <= 256) rawMessage(key, value)
                        is Number, is Boolean -> rawText(key, value.toString())
                        is String -> if (value.length <= 40) rawText(key, value)
                        else -> Unit
                    }
                    HeadUnitDecoders.broadcastField(name, value)?.let { (signal, number) -> values[signal] = number }
                }
            } catch (_: RuntimeException) {
                return // an extra of an unknown class cannot be read outside its application
            }
            publish(values, HeadUnitSource.BROADCAST)
        }
    }

    private fun listenToBroadcasts(app: Context, background: Handler) {
        val actions = LinkedHashSet(knownActions)
        vehiclePackages(app).forEach { (name, sources) ->
            sources.forEach { source ->
                try {
                    actions += actionsIn(source)
                } catch (_: java.io.IOException) {
                } catch (_: RuntimeException) {
                } catch (_: OutOfMemoryError) {
                    LauncherJournal.append(app, TOPIC, "application trop volumineuse ignorée : $name")
                }
            }
        }
        if (!running) return
        val kept = actions.take(MAX_ACTIONS)
        val filter = IntentFilter().apply { kept.forEach(::addAction) }
        try {
            if (Build.VERSION.SDK_INT >= 33) app.registerReceiver(receiver, filter, null, background, Context.RECEIVER_EXPORTED)
            else app.registerReceiver(receiver, filter, null, background)
            listenedActions = kept.toSet()
        } catch (_: RuntimeException) {
            LauncherJournal.append(app, TOPIC, "écoute des diffusions refusée")
        }
    }

    /** Preinstalled vehicle applications only: never the phone, the messages nor the user's applications. */
    private fun vehiclePackages(app: Context): List<Pair<String, List<File>>> = try {
        app.packageManager.getInstalledApplications(0)
            .filter { it.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM != 0 }
            .filter { vehiclePackage.containsMatchIn(it.packageName) && !privatePackage.containsMatchIn(it.packageName) }
            .take(MAX_PACKAGES)
            .map { info ->
                val apk = File(info.sourceDir)
                // Android 7 to 9 often keep the code of preinstalled applications beside the APK.
                val compiled = File(apk.parentFile, "oat").walkTopDown().maxDepth(2)
                    .filter { it.isFile && it.extension in setOf("vdex", "odex") }.take(1).toList()
                info.packageName to listOf(apk) + compiled
            }
    } catch (_: RuntimeException) {
        emptyList()
    }

    private fun actionsIn(file: File): Set<String> {
        if (!file.canRead()) return emptySet()
        if (file.extension != "apk") {
            return if (file.length() <= MAX_CODE_BYTES) BroadcastDiscovery.inDex(file.readBytes()) else emptySet()
        }
        val names = LinkedHashSet<String>()
        ZipFile(file).use { archive ->
            archive.entries().asSequence().filter { it.size in 1..MAX_CODE_BYTES }.forEach { entry ->
                if (entry.name == "AndroidManifest.xml") names += BroadcastDiscovery.inManifest(archive.getInputStream(entry).use { it.readBytes() })
                else if (entry.name.matches(Regex("classes\\d*\\.dex"))) names += BroadcastDiscovery.inDex(archive.getInputStream(entry).use { it.readBytes() })
            }
        }
        return names
    }

    /* ---- Journal, only when the user granted READ_LOGS from a computer ---- */

    private fun startJournalReader(app: Context) {
        if (app.checkPermission(Manifest.permission.READ_LOGS, Process.myPid(), Process.myUid()) != PackageManager.PERMISSION_GRANTED) return
        thread(name = "head-unit-journal", isDaemon = true) {
            var reader: java.lang.Process? = null
            try {
                val process = Runtime.getRuntime().exec(arrayOf("logcat", "-v", "brief", "-T", "1", "CanService:I", "Reglink-Car:D", "*:S"))
                reader = process
                logcat = process
                process.inputStream.bufferedReader().useLines { lines ->
                    for (line in lines) {
                        if (!running) break
                        val text = line.substringAfter("): ", "")
                        if (text.startsWith("rev:")) {
                            val hex = text.removePrefix("rev:")
                            HeadUnitDecoders.simpleSoft(hex)?.let { publish(it, HeadUnitSource.CAN_JOURNAL) }
                            HeadUnitDecoders.bytes(hex)?.takeIf { it.size >= 5 }?.let { frame ->
                                rawMessage("L:%02X".format(frame[1].toInt() and 0xFF), frame.copyOfRange(3, frame.size - 1))
                            }
                        } else publish(HeadUnitDecoders.reglinkDoors(text), HeadUnitSource.CAN_JOURNAL)
                    }
                }
            } catch (_: java.io.IOException) {
                // The stream closes when the reading stops.
            } finally {
                reader?.destroy()
                if (logcat === reader) logcat = null
            }
        }
    }

    private const val MAX_ACTIONS = 400
    private const val MAX_PACKAGES = 40
    private const val MAX_CODE_BYTES = 24L * 1024 * 1024
}

/** Android's property table, readable without permission; an unavailable or refused name is null. */
internal object SystemProperties {
    private val getter = try {
        Class.forName("android.os.SystemProperties").getMethod("get", String::class.java)
    } catch (_: ReflectiveOperationException) {
        null
    }

    fun get(name: String): String? = try {
        (getter?.invoke(null, name) as? String)?.takeIf { it.isNotEmpty() }
    } catch (_: ReflectiveOperationException) {
        null
    }

    private val line = Regex("^\\[(.+?)]: \\[(.*)]$")

    /** Full table, for the learning screens. */
    fun all(): Map<String, String> = try {
        val process = Runtime.getRuntime().exec("getprop")
        try {
            process.inputStream.bufferedReader().useLines { lines ->
                lines.mapNotNull { line.find(it)?.destructured?.let { (name, value) -> name to value } }.toMap()
            }
        } finally {
            process.destroy()
        }
    } catch (_: java.io.IOException) {
        emptyMap()
    }
}
