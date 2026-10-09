package it.privapic.data.metadata

import it.privapic.domain.model.CleanOptions
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject

/**
 * RIFF/WebP: drops EXIF and XMP chunks, clears the E/X flag bits in VP8X,
 * and fixes the RIFF size header.
 */
class WebpCleaner @Inject constructor() : MetadataCleaner {

    override fun supports(mimeType: String) = mimeType == "image/webp"

    override fun clean(input: InputStream, output: OutputStream, options: CleanOptions) {
        val din = DataInputStream(input)
        val riff = ByteArray(4).also { din.readFully(it) }
        require(riff.contentEquals("RIFF".toByteArray())) { "Not a RIFF file" }
        din.readInt() // original size (little endian); recomputed below
        val webp = ByteArray(4).also { din.readFully(it) }
        require(webp.contentEquals("WEBP".toByteArray())) { "Not a WebP" }

        val body = ByteArrayOutputStream()
        while (din.available() > 0) {
            val fourcc = ByteArray(4).also { din.readFully(it) }
            val sizeBytes = ByteArray(4).also { din.readFully(it) }
            val size = ByteBuffer.wrap(sizeBytes).order(ByteOrder.LITTLE_ENDIAN).int
            val padded = size + (size and 1)
            val data = ByteArray(padded).also { din.readFully(it) }
            val name = String(fourcc, Charsets.US_ASCII)
            when (name) {
                "EXIF", "XMP " -> Unit // drop
                "ICCP" -> if (options.keepIccProfile && !options.removeAll) body.writeChunk(fourcc, sizeBytes, data)
                "VP8X" -> {
                    data[0] = (data[0].toInt() and (EXIF_FLAG or XMP_FLAG).inv()).toByte()
                    if (!options.keepIccProfile || options.removeAll) data[0] = (data[0].toInt() and ICC_FLAG.inv()).toByte()
                    body.writeChunk(fourcc, sizeBytes, data)
                }
                else -> body.writeChunk(fourcc, sizeBytes, data)
            }
        }

        val bodyBytes = body.toByteArray()
        output.write(riff)
        output.write(ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(bodyBytes.size + 4).array())
        output.write(webp)
        output.write(bodyBytes)
        output.flush()
    }

    private fun ByteArrayOutputStream.writeChunk(fourcc: ByteArray, size: ByteArray, data: ByteArray) {
        write(fourcc); write(size); write(data)
    }

    private companion object {
        const val ICC_FLAG = 0x20
        const val EXIF_FLAG = 0x08
        const val XMP_FLAG = 0x04
    }
}
