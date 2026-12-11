package org.blobora.automotive.launcher

import android.content.Context

/** Closed catalog of destinations supported by this Launcher build. */
internal object LauncherShortcuts {
    const val DIAGNOSTIC = "diagnostic"
    const val LAUNCHER_SETTINGS = "launcher-settings"
    const val ANDROID_SETTINGS = "android-settings"

    val ids = listOf(DIAGNOSTIC, LAUNCHER_SETTINGS, ANDROID_SETTINGS)

    fun ordered(context: Context): List<String> {
        val saved = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .getString(ORDER_KEY, null)
            ?.split(',')
            .orEmpty()
            .filter { it in ids }
            .distinct()
        return saved + ids.filterNot { it in saved }
    }

    fun move(context: Context, id: String, delta: Int) {
        val order = ordered(context).toMutableList()
        val from = order.indexOf(id)
        val to = (from + delta).coerceIn(0, order.lastIndex)
        if (from < 0 || from == to) return
        val item = order.removeAt(from)
        order.add(to, item)
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(ORDER_KEY, order.joinToString(","))
            .apply()
    }

    fun position(context: Context, id: String): Int = ordered(context).indexOf(id)

    private const val PREFERENCES = "launcher-settings"
    private const val ORDER_KEY = "shortcut-order-v1"
}
