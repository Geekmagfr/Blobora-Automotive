package org.blobora.automotive.diagnostic

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import java.io.File
import java.io.FileNotFoundException

/** Non-exported content provider: only read grants for an individual report URI. */
class ReportProvider : ContentProvider() {
    override fun onCreate() = true
    private fun file(uri: Uri): File {
        val token = uri.pathSegments.singleOrNull() ?: throw FileNotFoundException()
        if (!token.matches(Regex("[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}")))
            throw FileNotFoundException()
        val f = File(context!!.cacheDir, "shared-reports/" + token + ".json")
        if (!f.isFile) throw FileNotFoundException()
        return f
    }
    override fun getType(uri: Uri) = "application/json"
    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor {
        if (mode != "r") throw FileNotFoundException()
        return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.MODE_READ_ONLY)
    }
    override fun query(uri: Uri, projection: Array<out String>?, selection: String?,
                       selectionArgs: Array<out String>?, sortOrder: String?): Cursor {
        val f = file(uri)
        val columns = projection?.toList() ?: listOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        return MatrixCursor(columns.toTypedArray()).apply {
            addRow(columns.map { when(it) {
                OpenableColumns.DISPLAY_NAME -> "blobora-android-diagnostic.json"
                OpenableColumns.SIZE -> f.length()
                else -> null
            } }.toTypedArray<Any?>())
        }
    }
    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException()
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = throw UnsupportedOperationException()
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = throw UnsupportedOperationException()
}
