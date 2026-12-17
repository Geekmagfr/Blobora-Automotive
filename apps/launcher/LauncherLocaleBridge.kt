package org.blobora.automotive.launcher

import android.content.Context
import android.os.Build
import com.andrerinas.openheadunit.utils.Settings

/** Makes the projection's initial locale follow the Launcher unless its setup wizard chose one. */
object LauncherLocaleBridge {
    private const val PREFS = "blobora-launcher-locale"
    private const val EXPLICIT = "projection-language-explicit"

    fun syncBeforeProjection(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(EXPLICIT, false)) return
        val config = context.resources.configuration
        @Suppress("DEPRECATION")
        val locale = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) config.locales[0] else config.locale
        Settings(context).appLanguage = locale?.toLanguageTag()?.takeIf(String::isNotBlank).orEmpty()
    }

    /** Blank means “use the Launcher/system language”; a translated choice remains user-owned. */
    fun onboardingLanguageSelected(context: Context, language: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(EXPLICIT, language.isNotBlank())
            .apply()
        Settings(context).appLanguage = language
    }
}
