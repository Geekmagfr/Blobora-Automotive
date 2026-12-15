package org.blobora.automotive.launcher

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import java.io.File
import java.io.InputStream

/** The logo shown at startup: an image chosen by the user, otherwise the Blobora logo. */
object StartupLogo {
    class Loaded(val bitmap: Bitmap, val source: String)

    private const val FILE = "brand-logo.webp"
    private const val MAX_SIDE = 2048
    private val accepted = setOf("image/png", "image/webp", "image/jpeg")
    val pickerTypes: Array<String> get() = accepted.toTypedArray()

    fun hasCustom(context: Context): Boolean = file(context).exists()

    fun reset(context: Context) {
        file(context).delete()
    }

    /** Decodes near the display size. An unreadable image falls back to the Blobora logo. */
    fun load(context: Context, light: Boolean, width: Int, height: Int): Loaded? {
        val custom = file(context)
        if (custom.exists()) decode(width, height) { custom.inputStream() }?.let { return Loaded(it, "image choisie") }
        val asset = "startup/blobora-logo-${if (light) "light" else "dark"}.webp"
        return decode(width, height) { context.assets.open(asset) }?.let { Loaded(it, "Blobora") }
    }

    /** Copies a PNG, WebP or JPEG as a lossless image of at most 2048 px. SVG is refused. */
    fun import(context: Context, uri: Uri): Boolean {
        val target = file(context)
        val temporary = File(target.path + ".tmp")
        return try {
            val open = { context.contentResolver.openInputStream(uri) ?: throw java.io.FileNotFoundException() }
            val bounds = readBounds(open)
            if (bounds.outMimeType !in accepted) return false
            val decoded = decode(MAX_SIDE, MAX_SIDE, open) ?: return false
            val scale = MAX_SIDE.toFloat() / maxOf(decoded.width, decoded.height)
            val image = if (scale >= 1f) decoded else Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            )
            val written = temporary.outputStream().use { image.compress(losslessFormat(), 100, it) }
            written && temporary.renameTo(target)
        } catch (_: Exception) {
            false
        } catch (_: OutOfMemoryError) {
            false
        } finally {
            temporary.delete()
        }
    }

    /** Android writes lossless WebP from version 10 on; older versions keep a PNG, also lossless. */
    @Suppress("DEPRECATION")
    private fun losslessFormat(): Bitmap.CompressFormat = when {
        Build.VERSION.SDK_INT >= 30 -> Bitmap.CompressFormat.WEBP_LOSSLESS
        Build.VERSION.SDK_INT == 29 -> Bitmap.CompressFormat.WEBP
        else -> Bitmap.CompressFormat.PNG
    }

    private fun readBounds(open: () -> InputStream) = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
        open().use { BitmapFactory.decodeStream(it, null, this) }
    }

    private fun decode(width: Int, height: Int, open: () -> InputStream): Bitmap? = try {
        val bounds = readBounds(open)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else {
            // Halve while the image still covers the box it will be fitted into.
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= width || bounds.outHeight / (sample * 2) >= height) sample *= 2
            open().use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) }
        }
    } catch (_: Exception) {
        null
    } catch (_: OutOfMemoryError) {
        null
    }

    private fun file(context: Context) = File(context.applicationContext.filesDir, FILE)
}
