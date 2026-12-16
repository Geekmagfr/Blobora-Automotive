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
import org.json.JSONArray
import org.json.JSONObject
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
    private val stalkListeners = CopyOnWriteArraySet<(VanStalkEvent) -> Unit>()
    @Volatile private var stalkState: VanStalkState? = null
    private val notify = Runnable { listeners.forEach { it() } }

    private var context: Context? = null
    private var worker: HandlerThread? = null
    private var handler: Handler? = null
    private var fyt: FytLink? = null
    private var topWay: TopWayLink? = null
    private val fytOpenings = FytOpenings()
    @Volatile private var profile = VehicleProfile.empty
    private val lastTexts = java.util.concurrent.ConcurrentHashMap<String, String>()
    /** Last message of each key, one per first byte: some boxes multiplex several contents. */
    private val lastMessages = java.util.concurrent.ConcurrentHashMap<String, java.util.concurrent.ConcurrentHashMap<Int, ByteArray>>()
    /** When each key was last received: replaying a kept value must not make it look new. */
    private val receivedAt = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private val vanFields = java.util.concurrent.ConcurrentHashMap<String, VanLiveConnectField>()
    /** Keep only fields emitted by the seven supported vehicle, dashboard and climate messages. */
    private val supportedVanDisplayKeys = setOf(
        "dash_light", "dash_actual_brightness", "contact_key_position", "engine_running", "economy_mode",
        "in_reverse", "trailer", "coolant_temp", "coolant_temp_perc", "odometer_1", "exterior_temp",
        "exterior_temp_loc", "door_front_right", "door_front_left", "door_rear_right", "door_rear_left",
        "door_boot", "exp_moving_avg_speed", "inst_consumption", "distance_to_empty", "avg_speed_1",
        "avg_speed_2", "distance_1", "avg_consumption_1", "distance_2", "avg_consumption_2",
        "delivered_power", "delivered_torque", "hazard_lights_button", "door_lock",
        "dashboard_programmed_brightness", "esp", "fuel_level", "fuel_level_unit", "fuel_level_perc",
        "fuel_level_raw", "fuel_level_raw_unit", "instrument_cluster", "speed_regulator_wheel",
        "hazard_lights", "diesel_glow_plugs", "door_open", "distance_to_service", "distance_to_service_dash",
        "distance_to_service_perc", "lights", "auto_gearbox", "oil_temp", "oil_level_raw",
        "oil_level_raw_perc", "oil_level_dash", "cruise_control", "cruise_control_speed", "ac_icon",
        "recirc", "rear_heater_1", "reported_fan_speed", "set_fan_speed", "contact_key_on",
        "ac_enabled", "rear_heater_2", "ac_compressor", "contact_key_position_ac", "condenser_pressure_bar",
        "condenser_pressure_psi", "evaporator_temp", "engine_rpm", "vehicle_speed",
        "mfd_distance_unit", "mfd_temperature_unit"
    )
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
        profile = VehicleProfile.load(app)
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
        lastTexts.clear()
        lastMessages.clear()
        latest.clear()
        receivedAt.clear()
        vanFields.clear()
        stalkState = null
        changed()
    }

    internal fun profile(context: Context): VehicleProfile = if (running) profile else VehicleProfile.load(context)

    /** Saves what was taught and uses it at once. */
    internal fun useProfile(context: Context, updated: VehicleProfile): Boolean {
        if (!updated.save(context)) return false
        profile = updated
        store.forget(HeadUnitSource.LEARNED)
        store.forget(HeadUnitSource.LEARNED_VALUES)
        lastTexts.forEach { (key, value) -> learnedText(key, value, receivedAt[key] ?: 0L) }
        taughtAddresses(updated).forEach { replayMessage(it, receivedAt[it.key] ?: 0L) }
        changed()
        return true
    }

    fun texts(): Map<String, String> = HashMap(lastTexts)
    fun messages(): Map<String, Collection<ByteArray>> = lastMessages.mapValues { (key, variants) ->
        // Too many first bytes: the first byte is a value, not a message number. Only the last one is current.
        val last = latest[key]
        if (variants.size <= MAX_SUB_MESSAGES) variants.values.filter { it !== last } + listOfNotNull(last) else listOfNotNull(last)
    }

    fun addListener(listener: () -> Unit) { listeners.add(listener) }
    fun removeListener(listener: () -> Unit) { listeners.remove(listener) }
    fun addStalkListener(listener: (VanStalkEvent) -> Unit) { stalkListeners.add(listener) }
    fun removeStalkListener(listener: (VanStalkEvent) -> Unit) { stalkListeners.remove(listener) }

    @Synchronized
    private fun updateStalk(next: VanStalkState, at: Long) {
        val previous = stalkState
        stalkState = next
        next.buttons.forEach { (button, pressed) ->
            if (previous?.buttons?.get(button) != pressed) {
                val event = VanStalkEvent.Button(button, pressed, at)
                main.post { stalkListeners.forEach { it(event) } }
            }
        }
        if (previous != null && (previous.wheelPosition != next.wheelPosition || previous.wheelRollover != next.wheelRollover)) {
            val event = VanStalkEvent.Wheel(next.wheelPosition, next.wheelRollover, at)
            main.post { stalkListeners.forEach { it(event) } }
        }
    }
    /** The sink first receives the values already known, then every new one. */
    fun addSink(sink: RawSink) {
        messages().forEach { (key, variants) -> variants.forEach { sink.message(key, it) } }
        texts().forEach { (key, value) -> sink.text(key, value) }
        sinks.add(sink)
        handler?.let { it.removeCallbacks(fullSampling); it.post(fullSampling) }
    }
    fun removeSink(sink: RawSink) { sinks.remove(sink) }

    fun now(): Long = SystemClock.elapsedRealtime()
    fun reading(signal: VehicleSignal): VehicleReading? = store.resolve(signal, now())
    fun snapshot(): Map<VehicleSignal, VehicleReading> = store.snapshot(now())

    /** Accepts VanLiveConnect's {event:"display", data:{...}} JSON without losing unknown UI fields. */
    internal fun ingestVanJson(json: String, at: Long = now()) {
        if (!running) return
        val data = try {
            val event = JSONObject(json)
            if (event.optString("event") != "display") return
            event.optJSONObject("data") ?: return
        } catch (_: Exception) {
            return
        }
        val decoded = LinkedHashMap<String, String>()
        fun flatten(prefix: String, value: Any?) {
            when (value) {
                is JSONObject -> value.keys().forEach { key ->
                    if (key != "style" && key != "transform") flatten(if (prefix.isEmpty()) key else "${prefix}_$key", value.opt(key))
                }
                is JSONArray -> if ((prefix in supportedVanDisplayKeys || VanLiveConnectDecoder.supportsField(prefix))) {
                    decoded[prefix] = value.toString()
                } else {
                    (0 until value.length()).forEach { index -> flatten("$prefix[$index]", value.opt(index)) }
                }
                null, JSONObject.NULL -> Unit
                else -> if ((prefix in supportedVanDisplayKeys || VanLiveConnectDecoder.supportsField(prefix))) decoded[prefix] = value.toString()
            }
        }
        flatten("", data)
        vanFields.replaceAll { _, field -> field.copy(atMillis = at) }
        decoded.forEach { (key, value) -> vanFields[key] = VanLiveConnectField(key, value, at, VanLiveConnectDecoder.idenForField(key)) }
        VanLiveConnectDecoder.stalk(decoded)?.let { updateStalk(it, at) }
        fun gaugePercent(key: String): Double? {
            val transform = data.optJSONObject(key)?.optJSONObject("style")?.optString("transform") ?: return null
            return Regex("scaleX\\(([0-9]+(?:\\.[0-9]+)?)\\)").find(transform)
                ?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.times(100.0)
        }
        val fuelGaugePercent = gaugePercent("fuel_level_perc")
        if (decoded.isNotEmpty() || fuelGaugePercent != null) {
            val metric = vanFields["mfd_distance_unit"]?.value != "MILES_YARDS"
            val celsius = vanFields["mfd_temperature_unit"]?.value != "FAHRENHEIT"
            fun number(key: String): Double? = decoded[key]?.replace(',', '.')?.toDoubleOrNull()
            fun switch(key: String): Double? = when (decoded[key]?.uppercase()) {
                "YES", "ON", "OPEN", "TRUE", "1" -> 1.0
                "NO", "OFF", "CLOSED", "FALSE", "0" -> 0.0
                else -> null
            }
            fun distance(value: Double) = if (metric) value else value * 1.609344
            fun temperature(value: Double) = if (celsius) value else (value - 32.0) * 5.0 / 9.0
            fun consumption(value: Double) = if (metric) value else 235.214583 / value
            val values = LinkedHashMap<VehicleSignal, Double>()
            fun numeric(signal: VehicleSignal, key: String, convert: (Double) -> Double = { it }) {
                number(key)?.let { convert(it) }?.takeIf(signal::accepts)?.let { values[signal] = it }
            }
            fun binary(signal: VehicleSignal, key: String) { switch(key)?.let { values[signal] = it } }
            numeric(VehicleSignal.SPEED, "vehicle_speed", ::distance)
            numeric(VehicleSignal.RPM, "engine_rpm")
            numeric(VehicleSignal.COOLANT, "coolant_temp", ::temperature)
            numeric(VehicleSignal.OUTSIDE, "exterior_temp", ::temperature)
            numeric(VehicleSignal.OIL_TEMPERATURE, "oil_temp", ::temperature)
            numeric(VehicleSignal.EVAPORATOR_TEMPERATURE, "evaporator_temp", ::temperature)
            numeric(VehicleSignal.CONDENSER_PRESSURE, "condenser_pressure_bar")
            numeric(VehicleSignal.FAN_SPEED_REPORTED, "reported_fan_speed")
            numeric(VehicleSignal.FAN_SPEED_SET, "set_fan_speed")
            numeric(VehicleSignal.AVERAGE_SPEED_RECENT, "exp_moving_avg_speed", ::distance)
            numeric(VehicleSignal.DASHBOARD_BRIGHTNESS, "dash_actual_brightness")
            numeric(VehicleSignal.DASHBOARD_PROGRAMMED_BRIGHTNESS, "dashboard_programmed_brightness")
            numeric(VehicleSignal.ODOMETER, "odometer_1", ::distance)
            if ("odometer_1" !in decoded) numeric(VehicleSignal.ODOMETER, "odometer_2", ::distance)
            numeric(VehicleSignal.RANGE, "distance_to_empty", ::distance)
            numeric(VehicleSignal.SERVICE_DISTANCE, "distance_to_service", ::distance)
            numeric(VehicleSignal.TRIP_DISTANCE_1, "distance_1", ::distance)
            numeric(VehicleSignal.TRIP_DISTANCE_2, "distance_2", ::distance)
            numeric(VehicleSignal.AVERAGE_SPEED, "avg_speed_1", ::distance)
            numeric(VehicleSignal.AVERAGE_SPEED_2, "avg_speed_2", ::distance)
            numeric(VehicleSignal.INSTANT_CONSUMPTION, "inst_consumption", ::consumption)
            numeric(VehicleSignal.AVERAGE_CONSUMPTION_1, "avg_consumption_1", ::consumption)
            numeric(VehicleSignal.AVERAGE_CONSUMPTION_2, "avg_consumption_2", ::consumption)
            decoded["fuel_level"]?.let { fuel ->
                fuel.replace(',', '.').toDoubleOrNull()?.let { amount ->
                    val litres = if (decoded["fuel_level_unit"] == "gl") amount * 3.785412 else amount
                    if (VehicleSignal.FUEL_LITRES.accepts(litres)) values[VehicleSignal.FUEL_LITRES] = litres
                }
            }
            fuelGaugePercent?.takeIf(VehicleSignal.FUEL_PERCENT::accepts)
                ?.let { values[VehicleSignal.FUEL_PERCENT] = it }
            number("oil_level_raw")?.let { (it * 100.0 / 85.0).coerceIn(0.0, 100.0) }
                ?.takeIf(VehicleSignal.OIL_LEVEL::accepts)?.let { values[VehicleSignal.OIL_LEVEL] = it }
            val contactPosition = when (decoded["contact_key_position"]?.uppercase()) {
                "OFF" -> 0.0
                "ACC" -> 1.0
                "START" -> 2.0
                "ON" -> 3.0
                else -> null
            }
            if (contactPosition != null) values[VehicleSignal.KEY_POSITION] = contactPosition
            val contactTransition = when (decoded["contact_key_position_ac"]?.uppercase()) {
                "ACC_OR_OFF" -> 0.0
                "ACC-->OFF" -> 1.0
                "ON-->ACC" -> 2.0
                "ON" -> 3.0
                else -> null
            }
            if (contactTransition != null) values[VehicleSignal.AC_CONTACT_TRANSITION] = contactTransition
            val dashboardLight = when (decoded["dash_light"]?.uppercase()) {
                "FULL" -> 1.0
                "DIMMED (LIGHTS ON)" -> 0.0
                else -> null
            }
            if (dashboardLight != null) values[VehicleSignal.DASH_LIGHT_FULL] = dashboardLight
            if ("instrument_cluster" in decoded) {
                values[VehicleSignal.CLUSTER_ACTIVE] = if (decoded["instrument_cluster"]?.startsWith("NOT") != true) 1.0 else 0.0
            }
            val cruise = decoded["cruise_control"]?.lowercase()
            val cruiseMode = when {
                cruise == null -> null
                cruise.contains("limiter") && cruise.contains("speed") -> 4.0
                cruise.contains("limiter") -> 3.0
                cruise.contains("cruise") && cruise.contains("speed") -> 2.0
                cruise.contains("cruise") -> 1.0
                cruise == "off" -> 0.0
                else -> null
            }
            if (cruiseMode != null) values[VehicleSignal.CRUISE_MODE] = cruiseMode
            numeric(VehicleSignal.CRUISE_SPEED, "cruise_control_speed", ::distance)
            listOf(
                VehicleSignal.DOOR_FRONT_RIGHT to "door_front_right",
                VehicleSignal.DOOR_FRONT_LEFT to "door_front_left",
                VehicleSignal.DOOR_REAR_RIGHT to "door_rear_right",
                VehicleSignal.DOOR_REAR_LEFT to "door_rear_left",
                VehicleSignal.TAILGATE to "door_boot",
                VehicleSignal.REVERSE to "in_reverse",
                VehicleSignal.ENGINE_RUNNING to "engine_running",
                VehicleSignal.TRAILER to "trailer",
                VehicleSignal.ECONOMY_MODE to "economy_mode",
                VehicleSignal.HAZARD_LIGHTS to "hazard_lights",
                VehicleSignal.HAZARD_BUTTON to "hazard_lights_button",
                VehicleSignal.DOOR_LOCKED to "door_lock",
                VehicleSignal.ESP_ACTIVE to "esp",
                VehicleSignal.ANY_DOOR_OPEN to "door_open",
                VehicleSignal.CRUISE_WHEEL to "speed_regulator_wheel",
                VehicleSignal.AC_ICON to "ac_icon",
                VehicleSignal.AC_ENABLED to "ac_enabled",
                VehicleSignal.AIR_RECIRCULATION to "recirc",
                VehicleSignal.REAR_WINDOW_HEATER to "rear_heater_1",
                VehicleSignal.REAR_HEATER_2 to "rear_heater_2",
                VehicleSignal.AC_COMPRESSOR to "ac_compressor",
                VehicleSignal.AC_CONTACT_ON to "contact_key_on"
            ).forEach { (signal, key) -> binary(signal, key) }
            val lightNames = decoded["lights"].orEmpty()
            listOf(
                VehicleSignal.LOW_BEAM to "DIPPED_BEAM",
                VehicleSignal.HIGH_BEAM to "HIGH_BEAM",
                VehicleSignal.FOG_FRONT to "FOG_FRONT",
                VehicleSignal.FOG_REAR to "FOG_REAR"
            ).forEach { (signal, name) ->
                if ("lights" in decoded) values[signal] = if (name in lightNames) 1.0 else 0.0
            }
            val glow = switch("diesel_glow_plugs")
            if (glow != null) values[VehicleSignal.GLOW_PLUGS] = glow
            if (values.isNotEmpty()) publish(values, HeadUnitSource.VAN_LIVE_CONNECT, now = at)
            store.touch(HeadUnitSource.VAN_LIVE_CONNECT, at)
            if (found.add(HeadUnitSource.VAN_LIVE_CONNECT)) context?.let { LauncherJournal.append(it, TOPIC, "source active : ${HeadUnitSource.VAN_LIVE_CONNECT.label}") }
            changed()
        }
    }

    internal fun vanJsonFields(at: Long = now()): List<VanLiveConnectField> =
        vanFields.values.filter { at - it.atMillis in 0L..HeadUnitSource.VAN_LIVE_CONNECT.holdMillis }
            .sortedBy { it.key }

    internal fun clearVanJson() {
        vanFields.clear()
        stalkState = null
        store.forget(HeadUnitSource.VAN_LIVE_CONNECT)
        found.remove(HeadUnitSource.VAN_LIVE_CONNECT)
        changed()
    }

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
    internal fun publish(values: Map<VehicleSignal, Double>, source: HeadUnitSource, holdMillis: Long = source.holdMillis, now: Long = now()) {
        if (!running || values.isEmpty()) return
        if (found.add(source)) context?.let { LauncherJournal.append(it, TOPIC, "source active : ${source.label}") }
        // No short-circuit: every value must be stored.
        if (values.map { (signal, value) -> store.publish(signal, value, source, now, holdMillis) }.any { it }) changed()
    }

    /** Entry point for a future passive VAN transport after it has checked the packet CRC. */
    internal fun ingestVanPacket(iden: Int, payload: ByteArray, at: Long = now()) {
        if (!running) return
        VanLiveConnectDecoder.stalk(iden, payload)?.let { state ->
            updateStalk(state, at)
            if (found.add(HeadUnitSource.VAN_LIVE_CONNECT_PACKETS)) context?.let { LauncherJournal.append(it, TOPIC, "source active : ${HeadUnitSource.VAN_LIVE_CONNECT_PACKETS.label}") }
            changed()
            return
        }
        val readings = HeadUnitDecoders.vanLiveConnect(iden, payload)
        if (readings.isEmpty()) return
        publish(readings, HeadUnitSource.VAN_LIVE_CONNECT_PACKETS, now = at)
        if (found.add(HeadUnitSource.VAN_LIVE_CONNECT_PACKETS)) {
            context?.let { LauncherJournal.append(it, TOPIC, "source active : ${HeadUnitSource.VAN_LIVE_CONNECT_PACKETS.label}") }
        }
        changed()
    }

    private fun changed() {
        main.removeCallbacks(notify)
        main.postDelayed(notify, 60L)
    }

    internal fun rawText(key: String, value: String) {
        if (!running) return
        val before = if (lastTexts.size < MAX_KEYS || lastTexts.containsKey(key)) lastTexts.put(key, value) else null
        receivedAt[key] = now()
        if (before != value) sinks.forEach { it.text(key, value) }
        learnedText(key, value)
    }

    internal fun rawMessage(key: String, data: ByteArray) {
        if (!running || data.isEmpty()) return
        if (lastMessages.size < MAX_KEYS || lastMessages.containsKey(key)) {
            val variants = lastMessages.getOrPut(key) { java.util.concurrent.ConcurrentHashMap() }
            // FYT values are numbers on four bytes, never multiplexed.
            val variant = if (data.size < 3 || NUMBER_KEY.matches(key)) 0 else data[0].toInt() and 0xFF
            if (variants.size <= MAX_SUB_MESSAGES || variants.containsKey(variant)) variants[variant] = data
            val before = latest.put(key, data)
            receivedAt[key] = now()
            if (before == null || !before.contentEquals(data)) sinks.forEach { it.message(key, data) }
        }
        learnedMessage(key, data)
    }

    /* ---- What was taught on this car ---- */

    private val latest = java.util.concurrent.ConcurrentHashMap<String, ByteArray>()

    private fun learnedText(key: String, value: String, at: Long = now()) {
        val known = profile
        publishLearned(key, known.switches.filter { it.address.key == key && it.address.index == null }
            .mapNotNull { rule -> rule.decode(value)?.let { rule.signal to if (it) 1.0 else 0.0 } }, HeadUnitSource.LEARNED, at)
        publishLearned(key, confirmed(known, key).mapNotNull { (signal, encoding) -> encoding.decode(value)?.let { signal to it } }, HeadUnitSource.LEARNED_VALUES, at)
    }

    private fun learnedMessage(key: String, data: ByteArray, at: Long = now()) {
        val known = profile
        publishLearned(key, known.switches.filter { it.address.key == key }
            .mapNotNull { rule -> rule.address.read(data)?.let(rule::decode)?.let { rule.signal to if (it) 1.0 else 0.0 } }, HeadUnitSource.LEARNED, at)
        publishLearned(key, confirmed(known, key).mapNotNull { (signal, encoding) -> encoding.decode(data)?.let { signal to it } }, HeadUnitSource.LEARNED_VALUES, at)
    }

    /** Only values confirmed by the user's readings are shown; a probable one is not. */
    private fun confirmed(known: VehicleProfile, key: String): List<Pair<VehicleSignal, ValueEncoding>> =
        known.values.filterValues { it.state == ValueState.FOUND }
            .mapNotNull { (signal, search) -> search.encodings.firstOrNull()?.takeIf { it.address.key == key }?.let { signal to it } }

    private fun publishLearned(key: String, values: List<Pair<VehicleSignal, Double>>, source: HeadUnitSource, at: Long) {
        // A broadcast only says what changes; polled and linked values are repeated while their source lives.
        if (values.isNotEmpty()) publish(values.toMap(), source, if (key.startsWith("B:")) HeadUnitSource.BROADCAST.holdMillis else source.holdMillis, at)
    }

    /** Repeats the taught values whose source is still there. */
    private fun refreshLearned(): Boolean {
        val known = profile
        val addresses = taughtAddresses(known)
        addresses.forEach { address ->
            val key = address.key
            when (key.take(2)) {
                "P:" -> SystemProperties.get(key.substring(2))?.let { rawText(key, it) }
                "S:" -> setting(key)?.let { rawText(key, it) }
                "Y:" -> if (fyt?.connected == true) replayMessage(address)
                "T:" -> if (topWay?.connected == true) {
                    replayMessage(address)
                    lastTexts[key]?.let { learnedText(key, it) }
                }
            }
        }
        return addresses.isNotEmpty()
    }

    private fun taughtAddresses(known: VehicleProfile): Set<RawAddress> = (known.switches.map { it.address } +
        known.values.values.filter { it.state == ValueState.FOUND }.mapNotNull { it.encodings.firstOrNull()?.address })
        .map { it.copy(index = null) }.toSet()

    /** Only the current message counts: an older variant would bring back a door that was closed since. */
    private fun replayMessage(address: RawAddress, at: Long = now()) {
        val data = if (address.sub != null) lastMessages[address.key]?.get(address.sub) else latest[address.key]
        if (data != null) learnedMessage(address.key, data, at)
    }

    /* ---- Full sampling, only while a learning screen listens ---- */

    private val fullSampling = object : Runnable {
        override fun run() {
            if (!running || sinks.isEmpty()) return
            SystemProperties.all().forEach { (name, value) ->
                if (value.length <= 40 && !PRIVATE_NAME.containsMatchIn(name)) rawText("P:$name", value)
            }
            context?.let { app ->
                listOf("system" to android.provider.Settings.System.CONTENT_URI, "global" to android.provider.Settings.Global.CONTENT_URI).forEach { (table, uri) ->
                    try {
                        app.contentResolver.query(uri, arrayOf("name", "value"), null, null, null)?.use { rows ->
                            while (rows.moveToNext()) {
                                val name = rows.getString(0) ?: continue
                                val value = rows.getString(1) ?: continue
                                if (value.length <= 40 && !PRIVATE_NAME.containsMatchIn(name)) rawText("S:$table/$name", value)
                            }
                        }
                    } catch (_: RuntimeException) {
                        // Some units refuse the listing; the other sources remain.
                    }
                }
            }
            handler?.postDelayed(this, 700L)
        }
    }

    private fun setting(key: String): String? {
        val resolver = context?.contentResolver ?: return null
        val name = key.substringAfter('/')
        return try {
            if (key.startsWith("S:system/")) android.provider.Settings.System.getString(resolver, name)
            else android.provider.Settings.Global.getString(resolver, name)
        } catch (_: RuntimeException) {
            null
        }
    }

    private const val MAX_KEYS = 6_000
    private const val MAX_SUB_MESSAGES = 8
    private val NUMBER_KEY = Regex("Y:\\d+/\\d+")
    /** Identifiers and accounts have nothing to do with the vehicle. */
    private val PRIVATE_NAME = Regex("serial|imei|imsi|iccid|phone|account|email|password|token|ssid|bluetooth|mac|android_id|device_name|location", RegexOption.IGNORE_CASE)

    /* ---- System properties ---- */

    private val propertyPoll = object : Runnable {
        override fun run() {
            if (!running) return
            val values = HeadUnitDecoders.properties(SystemProperties::get)
            publish(values, HeadUnitSource.SYSTEM_PROPERTIES)
            if (fyt?.connected == true) store.touch(HeadUnitSource.FYT, now())
            if (topWay?.connected == true) store.touch(HeadUnitSource.TOPWAY, now())
            val taught = refreshLearned()
            handler?.postDelayed(this, if (values.isNotEmpty()) 250L else if (taught) 500L else 5_000L)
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
