package org.blobora.automotive.diagnostic

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.StatFs
import android.webkit.WebView
import org.json.JSONObject

/** Read-only snapshot. No identifiers, permissions, network or vehicle access. */
object AndroidDiagnostic {
    fun collect(context: Context, declaredRelease: String? = null): JSONObject {
        val caps = JSONObject()
        fun field(name: String, method: String, unit: String? = null,
                  status: String = "observed", read: () -> Any?) {
            val value = try {
                read()
            } catch (_: RuntimeException) {
                null
            } catch (_: LinkageError) {
                null
            }
            caps.put(name, JSONObject()
                .put("value", value ?: JSONObject.NULL)
                .put("method", method)
                .put("status", if (value == null) "unknown" else status)
                .put("confidence", if (value == null) "unknown" else if (status == "reported") "reported" else "api-observed")
                .put("unit", unit ?: JSONObject.NULL))
        }
        fun clean(value: String?) = value?.trim()?.takeIf { it.isNotEmpty() && it != "unknown" }
        field("sdk", "Build.VERSION.SDK_INT", "API", "reported") { Build.VERSION.SDK_INT.takeIf { it > 0 } }
        field("release", "Build.VERSION.RELEASE", status = "reported") { clean(Build.VERSION.RELEASE) }
        field("manufacturer", "Build.MANUFACTURER", status = "reported") { clean(Build.MANUFACTURER) }
        field("model", "Build.MODEL", status = "reported") { clean(Build.MODEL) }
        field("hardware", "Build.HARDWARE", status = "reported") { clean(Build.HARDWARE) }
        field("board", "Build.BOARD", status = "reported") { clean(Build.BOARD) }
        field("abis", "Build.SUPPORTED_ABIS (API 21+)", status = "reported") {
            if (Build.VERSION.SDK_INT >= 21) {
                Build.SUPPORTED_ABIS.filter { it.isNotBlank() }.takeIf { it.isNotEmpty() }?.let { org.json.JSONArray(it) }
            } else null
        }
        fun manager() = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        field("ramBytes", "ActivityManager.MemoryInfo.totalMem (API 16+)", "bytes") {
            if (Build.VERSION.SDK_INT >= 16) manager()?.let {
                val info = ActivityManager.MemoryInfo()
                it.getMemoryInfo(info)
                info.totalMem.takeIf { n -> n > 0 }
            } else null
        }
        field("storageBytes", "StatFs.totalBytes (API 18+, app data volume)", "bytes") {
            if (Build.VERSION.SDK_INT >= 18) StatFs(context.filesDir.path).totalBytes.takeIf { it > 0 } else null
        }
                field("widthPx", "Resources.displayMetrics.widthPixels", "px") { context.resources.displayMetrics.widthPixels.takeIf { it > 0 } }
        field("heightPx", "Resources.displayMetrics.heightPixels", "px") { context.resources.displayMetrics.heightPixels.takeIf { it > 0 } }
        field("densityDpi", "Resources.displayMetrics.densityDpi", "dpi") { context.resources.displayMetrics.densityDpi.takeIf { it > 0 } }
        field("webViewVersion", "WebView.getCurrentWebViewPackage (API 26+)") {
            if (Build.VERSION.SDK_INT >= 26) clean(WebView.getCurrentWebViewPackage()?.versionName) else null
        }
        field("glEsVersion", "ActivityManager.deviceConfigurationInfo.glEsVersion", status = "reported") {
            clean(manager()?.deviceConfigurationInfo?.glEsVersion)?.takeUnless { it == "0.0" }
        }
        val declared = clean(declaredRelease)
        val reported = caps.getJSONObject("release").optString("value", "").takeUnless { it == "null" || it.isBlank() }
        val consistency = when {
            declared == null || reported == null -> "unknown"
            declared == reported -> "consistent"
            else -> "inconsistent"
        }
        return JSONObject().put("schemaVersion", 1).put("origin", "ANDROID")
            .put("declaredRelease", declared ?: JSONObject.NULL)
            .put("releaseConsistency", consistency).put("capabilities", caps)
    }
}
