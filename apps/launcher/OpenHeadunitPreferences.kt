package org.blobora.automotive.launcher

import android.content.Context

/** Local availability gate for the embedded Open Headunit receiver. It never auto-connects. */
internal object OpenHeadunitPreferences {
    private const val PREFS = "launcher-open-headunit"
    private const val ENABLED = "enabled-v1"

    fun enabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(ENABLED, enabled)
            .apply()
    }
}
