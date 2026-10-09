package it.privapic.data.metadata

import it.privapic.domain.model.CleanOptions
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/**
 * MP4 / ISO-BMFF metadata stripper (Pro feature).
 *
 * `udta` and `meta` boxes (top level, inside `moov`, inside `trak`) carry location,
 * device, author and creation info. Removing bytes *before* `mdat` would shift every
 * sample offset in `stco`/`co64`, so we use a two-mode strategy that keeps the file
 * streaming-friendly and never touches chunk offset tables:
 *
 *  - Box appears **before** `mdat` (moov-first / "fast start" files):
 *    overwrite it in place with a zero-filled `free` box of identical size.
 *  - Box appears **after** `mdat`: drop it entirely (nothing after it is offset-sensitive).
 *
 * Both modes leave zero bytes of metadata in the output.
 */
class Mp4Cleaner @Inject constructor() : MetadataCleaner {

    override fun supports(mimeType: String) = mimeType == "video/mp4" || mimeType == "video/quicktime"

    override fun clean(input: InputStream, output: OutputStream, options: CleanOptions) {
        val din = DataInputStream(input)
        val out = DataOutputStream(output)
        var mdatSeen = false

        while (true) {
            val header = readHeader(din) ?: break
            val payloadLen = header.size - header.headerLen
            when (header.type) {
                in STRIP -> {
                    if (mdatSeen) din.skipFully(payloadLen)
                    else { din.skipFully(payloadLen); writeFree(out, header.size) }
                }
                in CONTAINERS -> {
                    val payload = ByteArray(payloadLen.toInt()).also { din.readFully(it) }
                    val cleaned = stripContainer(payload, replaceWithFree = !mdatSeen)
                    writeBox(out, header.type, cleaned)
                }
                else -> {
                    if (header.type == "mdat") mdatSeen = true
                    writeHeader(out, header.size, header.type)
                    copy(din, out, payloadLen)
                }
            }
        }
        out.flush()
    }

    /** Recursively rewrites a container's children. */
    private fun stripContainer(payload: ByteArray, replaceWithFree: Boolean): ByteArray {
        val din = DataInputStream(payload.inputStream())
        val bytes = ByteArrayOutputStream()
        val out = DataOutputStream(bytes)
        while (din.available() > 0) {
            val header = readHeader(din) ?: break
            val data = ByteArray((header.size - header.headerLen).toInt()).also { din.readFully(it) }
            when (header.type) {
                in STRIP -> if (replaceWithFree) writeFree(out, header.size)
                in CONTAINERS -> writeBox(out, header.type, stripContainer(data, replaceWithFree))
                else -> writeBox(out, header.type, data)
            }
        }
        return bytes.toByteArray()
    }

    private data class BoxHeader(val size: Long, val type: String, val headerLen: Int)

    private fun readHeader(din: DataInputStream): BoxHeader? {
        val size32 = try { din.readInt().toLong() and 0xFFFFFFFFL } catch (_: Exception) { return null }
        val type = ByteArray(4).also { din.readFully(it) }.toString(Charsets.US_ASCII)
        return when (size32) {
            1L -> BoxHeader(din.readLong(), type, 16)
            0L -> throw UnsupportedOperationException("Box extending to EOF is not supported")
            else -> BoxHeader(size32, type, 8)
        }
    }

    private fun writeFree(out: DataOutputStream, totalSize: Long) {
        writeHeader(out, totalSize, "free")
        val headerLen = if (totalSize > 0xFFFFFFFFL) 16 else 8
        var left = totalSize - headerLen
        val zeros = ByteArray(64 * 1024)
        while (left > 0) {
            val n = minOf(zeros.size.toLong(), left).toInt()
            out.write(zeros, 0, n); left -= n
        }
    }

    private fun writeBox(out: DataOutputStream, type: String, data: ByteArray) {
        writeHeader(out, data.size + 8L, type)
        out.write(data)
    }

    private fun writeHeader(out: DataOutputStream, size: Long, type: String) {
        if (size > 0xFFFFFFFFL) {
            out.writeInt(1); out.write(type.toByteArray(Charsets.US_ASCII)); out.writeLong(size)
        } else {
            out.writeInt(size.toInt()); out.write(type.toByteArray(Charsets.US_ASCII))
        }
    }

    private fun copy(din: DataInputStream, out: OutputStream, count: Long) {
        val buf = ByteArray(64 * 1024)
        var left = count
        while (left > 0) {
            val n = din.read(buf, 0, minOf(buf.size.toLong(), left).toInt())
            if (n < 0) break
            out.write(buf, 0, n); left -= n
        }
    }

    private fun DataInputStream.skipFully(count: Long) {
        var left = count
        while (left > 0) { val s = skip(left); if (s <= 0) break; left -= s }
    }

    private companion object {
        val STRIP = setOf("udta", "meta")
        val CONTAINERS = setOf("moov", "trak")
    }
}
