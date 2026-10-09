package it.privapic.data.metadata

import it.privapic.domain.model.CleanOptions
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/**
 * Streams a JPEG and drops APP1 (EXIF/XMP), APP13 (IPTC) and other APPn segments.
 * APP2 ICC profile is kept when [CleanOptions.keepIccProfile] is true.
 * APP0 (JFIF) is always kept so the file stays valid.
 */
class JpegCleaner @Inject constructor() : MetadataCleaner {

    override fun supports(mimeType: String) = mimeType == "image/jpeg" || mimeType == "image/jpg"

    override fun clean(input: InputStream, output: OutputStream, options: CleanOptions) {
        val din = DataInputStream(BufferedInputStream(input))
        val out = BufferedOutputStream(output)

        require(din.readUnsignedByte() == 0xFF && din.readUnsignedByte() == 0xD8) { "Not a JPEG" }
        out.write(0xFF); out.write(0xD8)

        while (true) {
            var marker = din.readUnsignedByte()
            while (marker != 0xFF) marker = din.readUnsignedByte()
            var type = din.readUnsignedByte()
            while (type == 0xFF) type = din.readUnsignedByte()

            when {
                type == SOS -> { // start of scan: copy rest of file verbatim
                    out.write(0xFF); out.write(type)
                    din.copyTo(out)
                    out.flush()
                    return
                }
                type == EOI -> { out.write(0xFF); out.write(type); out.flush(); return }
                type in APP0..APP15 -> {
                    val length = din.readUnsignedShort()
                    val payload = ByteArray(length - 2).also { din.readFully(it) }
                    if (shouldKeep(type, payload, options)) {
                        out.write(0xFF); out.write(type)
                        out.write(length shr 8); out.write(length and 0xFF)
                        out.write(payload)
                    }
                }
                type == COM -> { // comment: drop
                    val length = din.readUnsignedShort()
                    din.skipBytes(length - 2)
                }
                else -> { // any other segment with length: copy
                    val length = din.readUnsignedShort()
                    val payload = ByteArray(length - 2).also { din.readFully(it) }
                    out.write(0xFF); out.write(type)
                    out.write(length shr 8); out.write(length and 0xFF)
                    out.write(payload)
                }
            }
        }
    }

    private fun shouldKeep(type: Int, payload: ByteArray, options: CleanOptions): Boolean = when (type) {
        APP0 -> true
        APP2 -> options.keepIccProfile && !options.removeAll && payload.startsWith(ICC_PREFIX)
        else -> false
    }

    private fun ByteArray.startsWith(prefix: ByteArray) =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }

    private companion object {
        const val SOS = 0xDA
        const val EOI = 0xD9
        const val COM = 0xFE
        const val APP0 = 0xE0
        const val APP2 = 0xE2
        const val APP15 = 0xEF
        val ICC_PREFIX = "ICC_PROFILE\u0000".toByteArray(Charsets.US_ASCII)
    }
}
