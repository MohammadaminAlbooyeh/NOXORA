package it.privapic.data.metadata

import java.io.DataInputStream
import java.io.EOFException
import java.io.InputStream

/** Minimal PNG chunk walker shared by [MetadataReader] and [PngCleaner]. */
internal object PngChunkScanner {
    val SIGNATURE = byteArrayOf(-119, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)

    /** Calls [block] with (type, data, crc) for each chunk. Returns after IEND. */
    fun forEach(input: InputStream, block: (type: String, data: ByteArray) -> Unit) {
        val din = DataInputStream(input)
        val sig = ByteArray(8).also { din.readFully(it) }
        require(sig.contentEquals(SIGNATURE)) { "Not a PNG" }
        try {
            while (true) {
                val length = din.readInt()
                val type = ByteArray(4).also { din.readFully(it) }.toString(Charsets.US_ASCII)
                val data = ByteArray(length).also { din.readFully(it) }
                din.readInt() // crc
                block(type, data)
                if (type == "IEND") return
            }
        } catch (_: EOFException) {
            // truncated file: stop gracefully
        }
    }
}
