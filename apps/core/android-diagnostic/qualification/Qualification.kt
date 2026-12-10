package org.blobora.automotive.diagnostic

import android.app.Activity
import android.app.Instrumentation
import android.os.Build
import android.os.Bundle
import android.util.Base64
import org.json.JSONArray

/** Test-only instrumentation; no production APK or vehicle access. */
class Qualification : Instrumentation() {
    override fun onCreate(arguments: Bundle?) {
        super.onCreate(arguments)
        start()
    }
    override fun onStart() {
        val result = Bundle()
        try {
            val coherent = AndroidDiagnostic.collect(targetContext, Build.VERSION.RELEASE)
            val inconsistent = AndroidDiagnostic.collect(targetContext, "synthetic-mismatch")
            val unknown = AndroidDiagnostic.collect(targetContext)
            check(coherent.getString("releaseConsistency") == "consistent")
            check(inconsistent.getString("releaseConsistency") == "inconsistent")
            check(unknown.getString("releaseConsistency") == "unknown")
            val reports = JSONArray().put(coherent).put(inconsistent).put(unknown)
            result.putString("reports", Base64.encodeToString(reports.toString().toByteArray(Charsets.UTF_8), Base64.NO_WRAP))
            finish(Activity.RESULT_OK, result)
        } catch (error: Exception) {
            result.putString("error", error.javaClass.simpleName)
            finish(Activity.RESULT_CANCELED, result)
        }
    }
}
