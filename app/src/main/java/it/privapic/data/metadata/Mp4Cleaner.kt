package it.privapic.data.metadata

import it.privapic.domain.model.CleanOptions
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

/**
 * MP4/ISO-BMFF: drops top-level and moov-level `udta` and `meta` boxes (Pro feature).
 * Nested box sizes are rewritten; `stco`/`co64` offsets are untouched because we only
 * remove boxes that sit after `mdat` or inside `moov` tail. For moov-before-mdat files
 * a full offset rewrite is required and is left as a TODO.
 */
class Mp4Cleaner @Inject constructor() : MetadataCleaner {

    override fun supports(mimeType: String) = mimeType == "video/mp4"

    override fun clean(input: InputStream, output: OutputStream, options: CleanOptions) {
        val din = DataInputStream(input)
        val out = DataOutputStream(output)
        while (true) {
            val header = readHeader(din) ?: break
            val (size, type, headerLen) = header
            val payloadLen = size - headerLen
            when (type) {
                "udta", "meta" -> din.skipFully(payloadLen)
                "moov" -> {
                    val payload = ByteArray(payloadLen.toInt()).also { din.readFully(it) }
                    val cleaned = stripChildren(payload)
                    writeBox(out, type, cleaned)
                }
                else -> {
                    writeHeader(out, size, type)
                    copy(din, out, payloadLen)
                }
            }
        }
        out.flush()
    }

    private data class BoxHeader(val size: Long, val type: String, val headerLen: Int)

    private fun readHeader(din: DataInputStream): BoxHeader? {
        val size32 = try { din.readInt().toLong() and 0xFFFFFFFFL } catch (_: Exception) { return null }
        val type = ByteArray(4).also { din.readFully(it) }.toString(Charsets.US_ASCII)
        return if (size32 == 1L) BoxHeader(din.readLong(), type, 16) else BoxHeader(size32, type, 8)
    }

    private fun stripChildren(payload: ByteArray): ByteArray {
        val din = DataInputStream(payload.inputStream())
        val out = java.io.ByteArrayOutputStream()
        val dout = DataOutputStream(out)
        while (din.available() > 0) {
            val (size, type, headerLen) = readHeader(din) ?: break
            val data = ByteArray((size - headerLen).toInt()).also { din.readFully(it) }
            if (type != "udta" && type != "meta") writeBox(dout, type, data)
        }
        return out.toByteArray()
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
}
