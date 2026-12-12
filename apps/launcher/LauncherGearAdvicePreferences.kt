package org.blobora.automotive.launcher

import android.content.Context

/** The advice is opt-in and remains unavailable until a qualified input source is connected. */
internal object LauncherGearAdvicePreferences {
    private const val PREFS = "launcher-gear-advice"
    private const val ENABLED = "enabled"

    fun enabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            // Persist before SettingsActivity closes so the returning HomeActivity sees the choice.
            .edit().putBoolean(ENABLED, enabled).commit()
    }
}
