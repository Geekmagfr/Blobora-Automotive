package org.blobora.automotive.launcher

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/** Small technical journal kept on this device only: no identifier, position or vehicle data. */
object LauncherJournal {
    private const val FILE = "launcher-journal.txt"
    private const val MAX_LINES = 200
    const val STARTUP = "démarrage"
    private val writer = Executors.newSingleThreadExecutor()

    fun append(context: Context, topic: String, message: String) {
        val file = file(context)
        val line = "${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())} $topic : $message"
        writer.execute {
            try {
                val kept = if (file.exists()) file.readLines().takeLast(MAX_LINES - 1) else emptyList()
                file.writeText((kept + line).joinToString("\n", postfix = "\n"))
            } catch (_: java.io.IOException) {
                // The journal is optional: a full or read-only storage never disturbs the home screen.
            }
        }
    }

    fun last(context: Context, topic: String): String? = try {
        file(context).takeIf { it.exists() }?.readLines()?.lastOrNull { " $topic : " in it }
    } catch (_: java.io.IOException) {
        null
    }

    private fun file(context: Context) = File(context.applicationContext.filesDir, FILE)
}
