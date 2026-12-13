package org.blobora.automotive.launcher

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

/** Decodes the bounded gzip/TAR/BMP subset used by the bundled Pioneer .lkd clips. */
internal object OelLkdDecoder {
    data class Clip(val width: Int, val frameHeight: Int, val frames: List<IntArray>)

    private const val HEADER_SIZE = 20
    private const val TAR_BLOCK = 512
    private const val MAX_TAR_BYTES = 16 * 1024 * 1024
    private const val MAX_BMP_BYTES = 8 * 1024 * 1024
    private const val MAX_FRAME_COUNT = 300
    private const val MAX_DIMENSION = 512

    fun decode(input: InputStream): Clip {
        val header = ByteArray(HEADER_SIZE)
        input.readFully(header)
        require(header.copyOfRange(0, 4).contentEquals(byteArrayOf(0x7a, 0x4c, 0x4b, 0x44))) { "Invalid .lkd magic" }
        val frameCount = uint32le(header, 16).toInt()
        require(frameCount in 1..MAX_FRAME_COUNT) { "Invalid .lkd frame count" }

        val tar = GZIPInputStream(input).use { readBounded(it, MAX_TAR_BYTES) }
        val bmp = readSingleTarFile(tar)
        return decodeBmp(bmp, frameCount)
    }

    private fun readSingleTarFile(tar: ByteArray): ByteArray {
        var offset = 0
        var bmp: ByteArray? = null
        while (offset + TAR_BLOCK <= tar.size) {
            val header = tar.copyOfRange(offset, offset + TAR_BLOCK)
            if (header.all { it == 0.toByte() }) break
            val size = parseOctal(header, 124, 12)
            require(size in 0..MAX_BMP_BYTES.toLong()) { "Invalid TAR member size" }
            val type = header[156].toInt().toChar()
            val contentOffset = offset + TAR_BLOCK
            require(contentOffset.toLong() + size <= tar.size) { "Truncated TAR member" }
            if (type == '\u0000' || type == '0') {
                require(bmp == null) { "Expected one BMP member in TAR" }
                bmp = tar.copyOfRange(contentOffset, contentOffset + size.toInt())
            } else {
                require(type == '5') { "Unsupported TAR member type" }
            }
            offset = contentOffset + (((size + TAR_BLOCK - 1) / TAR_BLOCK) * TAR_BLOCK).toInt()
        }
        return requireNotNull(bmp) { "TAR has no BMP member" }
    }

    private fun decodeBmp(bytes: ByteArray, frameCount: Int): Clip {
        require(bytes.size >= 54 && bytes[0] == 'B'.code.toByte() && bytes[1] == 'M'.code.toByte()) { "Invalid BMP header" }
        val pixelOffset = uint32le(bytes, 10).toInt()
        val dibSize = uint32le(bytes, 14).toInt()
        val signedWidth = int32le(bytes, 18)
        val signedHeight = int32le(bytes, 22)
        val planes = uint16le(bytes, 26)
        val bitsPerPixel = uint16le(bytes, 28)
        val compression = uint32le(bytes, 30)
        require(dibSize >= 40 && signedWidth in 1..MAX_DIMENSION && signedHeight != 0) { "Unsupported BMP dimensions" }
        require(planes == 1 && bitsPerPixel == 24 && compression == 0L) { "Expected uncompressed 24-bit BMP" }
        val height = kotlin.math.abs(signedHeight.toLong()).toInt()
        require(height % frameCount == 0) { "BMP height does not match .lkd frame count" }
        val frameHeight = height / frameCount
        require(frameHeight in 1..MAX_DIMENSION) { "Unsupported BMP frame height" }
        val rowStride = ((signedWidth * 3 + 3) / 4) * 4
        require(pixelOffset >= 54 && pixelOffset.toLong() + rowStride.toLong() * height <= bytes.size) { "Truncated BMP pixels" }

        val frames = ArrayList<IntArray>(frameCount)
        for (frame in 0 until frameCount) {
            val pixels = IntArray(signedWidth * frameHeight)
            for (y in 0 until frameHeight) {
                val logicalY = frame * frameHeight + y
                val sourceY = if (signedHeight > 0) height - 1 - logicalY else logicalY
                var source = pixelOffset + sourceY * rowStride
                var destination = y * signedWidth
                for (x in 0 until signedWidth) {
                    val blue = bytes[source].toInt() and 0xff
                    val green = bytes[source + 1].toInt() and 0xff
                    val red = bytes[source + 2].toInt() and 0xff
                    pixels[destination] = (0xff shl 24) or (red shl 16) or (green shl 8) or blue
                    source += 3
                    destination++
                }
            }
            frames.add(pixels)
        }
        return Clip(signedWidth, frameHeight, frames)
    }

    private fun readBounded(input: InputStream, limit: Int): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            require(output.size() + read <= limit) { "Decompressed .lkd data exceeds limit" }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private fun parseOctal(bytes: ByteArray, offset: Int, length: Int): Long {
        var value = 0L
        var sawDigit = false
        for (index in offset until offset + length) {
            val byte = bytes[index].toInt() and 0xff
            if (byte == 0 || byte == 32) continue
            require(byte in '0'.code..'7'.code) { "Invalid TAR size" }
            value = value * 8 + (byte - '0'.code)
            sawDigit = true
        }
        return if (sawDigit) value else 0L
    }

    private fun uint16le(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xff) or ((bytes[offset + 1].toInt() and 0xff) shl 8)

    private fun uint32le(bytes: ByteArray, offset: Int): Long =
        (bytes[offset].toLong() and 0xff) or
            ((bytes[offset + 1].toLong() and 0xff) shl 8) or
            ((bytes[offset + 2].toLong() and 0xff) shl 16) or
            ((bytes[offset + 3].toLong() and 0xff) shl 24)

    private fun int32le(bytes: ByteArray, offset: Int): Int = uint32le(bytes, offset).toInt()

    private fun InputStream.readFully(target: ByteArray) {
        var offset = 0
        while (offset < target.size) {
            val read = read(target, offset, target.size - offset)
            require(read > 0) { "Truncated .lkd stream" }
            offset += read
        }
    }
}
