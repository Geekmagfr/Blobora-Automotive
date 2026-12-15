package org.blobora.automotive.launcher.headunit

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException

/** What was taught on this car. Local file, never sent anywhere. */
internal class VehicleProfile(val switches: List<SwitchRule>, val values: Map<VehicleSignal, ValueSearch>) {
    fun withSwitches(rules: List<SwitchRule>) = VehicleProfile(rules, values)
    fun withValues(found: Map<VehicleSignal, ValueSearch>) = VehicleProfile(switches, found)

    fun save(context: Context): Boolean {
        val root = JSONObject().put("format", FORMAT)
        root.put("switches", JSONArray().apply {
            switches.forEach { rule ->
                put(address(rule.address).put("signal", rule.signal.key).put("mask", rule.mask ?: JSONObject.NULL)
                    .put("on", rule.on).put("off", rule.off).put("exclusive", rule.exclusive))
            }
        })
        root.put("values", JSONObject().apply {
            values.forEach { (signal, search) ->
                put(signal.key, JSONObject().put("state", search.state.name).put("typed", search.typed)
                    .put("encodings", JSONArray().apply {
                        search.encodings.forEach {
                            put(address(it.address).put("size", it.size).put("little", it.littleEndian)
                                .put("signed", it.signed).put("factor", it.factor).put("shift", it.shift))
                        }
                    }))
            }
        })
        val target = File(context.filesDir, FILE)
        val draft = File(context.filesDir, "$FILE.tmp")
        return try {
            draft.writeText(root.toString())
            draft.renameTo(target)
        } catch (_: IOException) {
            false
        }
    }

    companion object {
        private const val FORMAT = 1
        private const val FILE = "vehicle-profile.json"
        val empty = VehicleProfile(emptyList(), emptyMap())

        /** An unreadable file counts as nothing learned; it is replaced by the next learning. */
        fun load(context: Context): VehicleProfile {
            val file = File(context.filesDir, FILE)
            if (!file.isFile) return empty
            return try {
                val root = JSONObject(file.readText())
                if (root.getInt("format") != FORMAT) return empty
                val rules = root.getJSONArray("switches").objects().mapNotNull { json ->
                    val signal = VehicleSignal.of(json.getString("signal"))?.takeIf { it.isSwitch } ?: return@mapNotNull null
                    val mask = if (json.isNull("mask")) null else json.getInt("mask")
                    val on = json.getString("on")
                    val off = json.getString("off")
                    if (mask != null && (on.toIntOrNull() == null || off.toIntOrNull() == null)) return@mapNotNull null
                    SwitchRule(signal, address(json), mask, on, off, json.getBoolean("exclusive"))
                }
                val values = LinkedHashMap<VehicleSignal, ValueSearch>()
                val stored = root.getJSONObject("values")
                ValueFinder.signals.forEach { signal ->
                    val json = stored.optJSONObject(signal.key) ?: return@forEach
                    val state = ValueState.values().firstOrNull { it.name == json.getString("state") } ?: return@forEach
                    values[signal] = ValueSearch(state, json.getDouble("typed"), json.getJSONArray("encodings").objects().mapNotNull {
                        val size = it.getInt("size")
                        if (size !in 0..4) null else ValueEncoding(
                            address(it), size, it.getBoolean("little"), it.getBoolean("signed"), it.getDouble("factor"), it.getDouble("shift")
                        )
                    })
                }
                VehicleProfile(rules, values)
            } catch (_: JSONException) {
                empty
            } catch (_: IOException) {
                empty
            }
        }

        private fun address(value: RawAddress) = JSONObject().put("key", value.key)
            .put("sub", value.sub ?: JSONObject.NULL).put("index", value.index ?: JSONObject.NULL)

        private fun address(json: JSONObject) = RawAddress(
            json.getString("key"), if (json.isNull("sub")) null else json.getInt("sub"), if (json.isNull("index")) null else json.getInt("index")
        )

        private fun JSONArray.objects() = (0 until length()).map { getJSONObject(it) }
    }
}
