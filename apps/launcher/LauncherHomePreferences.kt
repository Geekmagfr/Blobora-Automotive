package org.blobora.automotive.launcher

import android.content.Context

/** Local presentation preferences for the Launcher home screen. */
internal object LauncherHomePreferences {
    private const val PREFS = "launcher-home"
    private const val LAYOUT = "layout"
    private const val APP_ROWS = "app-rows"

    const val SHOWCASE = "showcase"
    const val APPS = "apps"
    const val COMPACT = "compact"

    fun layout(context: Context): String = when (preferences(context).getString(LAYOUT, SHOWCASE)) {
        APPS -> APPS
        COMPACT -> COMPACT
        else -> SHOWCASE
    }

    fun setLayout(context: Context, value: String) {
        val safeValue = if (value == APPS || value == COMPACT) value else SHOWCASE
        preferences(context).edit().putString(LAYOUT, safeValue).apply()
    }

    fun appRows(context: Context): Int = preferences(context).getInt(APP_ROWS, 3).coerceIn(2, 5)

    fun setAppRows(context: Context, value: Int) {
        preferences(context).edit().putInt(APP_ROWS, value.coerceIn(2, 5)).apply()
    }

    private fun preferences(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
