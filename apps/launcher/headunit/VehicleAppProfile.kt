package org.blobora.automotive.launcher.headunit

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException

/** How to reach and read the pages of the vehicle application chosen by the user. Local file. */
internal class VehicleAppProfile(val packageName: String, val label: String, val steps: List<AppStep>, val fields: List<ScreenField>) {
    fun save(context: Context): Boolean {
        val root = JSONObject().put("format", 1).put("package", packageName).put("label", label)
        root.put("steps", JSONArray().apply {
            steps.forEach { put(JSONObject().put("read", it.read).put("x1", it.x1).put("y1", it.y1).put("x2", it.x2).put("y2", it.y2).put("millis", it.millis)) }
        })
        root.put("fields", JSONArray().apply {
            fields.forEach {
                put(JSONObject().put("signal", it.signal.key).put("page", it.page).put("label", it.label).put("id", it.id).put("order", it.order).put("unit", it.unit))
            }
        })
        val draft = File(context.filesDir, "$FILE.tmp")
        return try {
            draft.writeText(root.toString())
            draft.renameTo(File(context.filesDir, FILE))
        } catch (_: IOException) {
            false
        }
    }

    companion object {
        private const val FILE = "vehicle-application.json"
        private const val PREFS = "launcher-head-unit"
        private const val AUTOMATIC = "application-automatic"

        fun load(context: Context): VehicleAppProfile? {
            val file = File(context.filesDir, FILE)
            if (!file.isFile) return null
            return try {
                val root = JSONObject(file.readText())
                if (root.getInt("format") != 1) return null
                val steps = root.getJSONArray("steps")
                val fields = root.getJSONArray("fields")
                VehicleAppProfile(root.getString("package"), root.getString("label"),
                    (0 until steps.length()).map { steps.getJSONObject(it) }.map {
                        AppStep(it.getBoolean("read"), it.getDouble("x1"), it.getDouble("y1"), it.getDouble("x2"), it.getDouble("y2"), it.getLong("millis"))
                    },
                    (0 until fields.length()).map { fields.getJSONObject(it) }.mapNotNull { json ->
                        VehicleSignal.of(json.getString("signal"))?.let {
                            ScreenField(it, json.getInt("page"), json.getString("label"), json.getString("id"), json.getInt("order"), json.getString("unit"))
                        }
                    })
            } catch (_: JSONException) {
                null
            } catch (_: IOException) {
                null
            }
        }

        fun forget(context: Context) { File(context.filesDir, FILE).delete() }

        fun automatic(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(AUTOMATIC, true)
        fun setAutomatic(context: Context, on: Boolean) =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(AUTOMATIC, on).apply()
    }
}
