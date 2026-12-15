package org.blobora.automotive.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings

/** Reads which application is the Android home screen; only the user can change it. */
object LauncherHomeRole {
    enum class State { BLOBORA, OTHER, UNDECIDED }

    data class Status(val state: State, val label: String?)

    fun status(context: Context): Status {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val activity = try {
            context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo
        } catch (_: RuntimeException) {
            null
        }
        return when {
            // Android answers with its own chooser ("android") when no default is set.
            activity == null || activity.packageName == "android" -> Status(State.UNDECIDED, null)
            activity.packageName == context.packageName -> Status(State.BLOBORA, null)
            else -> Status(State.OTHER, activity.loadLabel(context.packageManager).toString())
        }
    }

    fun description(status: Status): String = when (status.state) {
        State.BLOBORA -> "État : Blobora Launcher est l’écran d’accueil Android."
        State.OTHER -> "État : l’écran d’accueil Android est « ${status.label} »."
        State.UNDECIDED -> "État : aucun écran d’accueil par défaut. Android vous demandera de choisir à l’appui sur la touche Accueil."
    }

    /** From the precise screen to the general one: some head units remove the first entries. */
    fun settingsIntents(): List<Intent> = listOf(
        Settings.ACTION_HOME_SETTINGS,
        Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS,
        Settings.ACTION_SETTINGS
    ).map { Intent(it).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
}
